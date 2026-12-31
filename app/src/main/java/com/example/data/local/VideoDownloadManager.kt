package com.example.data.local

import android.content.Context
import com.example.data.model.DownloadHistoryStatus
import com.example.data.model.DownloadQuality
import com.example.data.model.DownloadStatus
import com.example.data.model.VideoItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

class VideoDownloadManager(
    context: Context,
    private val dao: KinoDao
) {
    private val downloadsDir = File(context.applicationContext.filesDir, "downloads").apply {
        if (!exists()) mkdirs()
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJobs = ConcurrentHashMap<String, Job>()
    private val activeMeta = ConcurrentHashMap<String, Triple<String, String, String>>() // title, genre, qualityLabel

    fun startDownload(
        video: VideoItem,
        quality: DownloadQuality = DownloadQuality.HD_720P,
        onComplete: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        if (activeJobs[video.id]?.isActive == true) return
        val resolvedUrl = resolveQualityUrl(video.streamUrl, quality)
        val extension = resolvedUrl
            .substringBefore('?')
            .substringAfterLast('.', "mp4")
            .lowercase()
            .takeIf { it in setOf("mp4", "mov", "webm", "mkv") }
            ?: "mp4"
        val safeId = video.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val targetFile = File(downloadsDir, "$safeId.$extension")
        val tempFile = File(downloadsDir, "$safeId.$extension.part")
        activeMeta[video.id] = Triple(video.title, video.genre, quality.shortLabel)

        val job = scope.launch {
            val startedAt = System.currentTimeMillis()
            var connection: HttpURLConnection? = null
            try {
                dao.upsertDownload(
                    VideoDownloadEntity(
                        videoId = video.id,
                        localFilePath = targetFile.absolutePath,
                        status = DownloadStatus.DOWNLOADING.name,
                        downloadedBytes = 0L,
                        totalBytes = 0L,
                        errorMessage = "",
                        qualityLabel = quality.shortLabel,
                        createdAt = startedAt
                    )
                )

                connection = openFollowingRedirects(resolvedUrl)
                val code = connection.responseCode
                if (code !in 200..299) {
                    throw IllegalStateException("Server returned HTTP $code")
                }

                val totalBytes = connection.contentLengthLong.coerceAtLeast(0L)
                var downloadedBytes = 0L
                var lastEmitTime = 0L

                if (tempFile.exists()) tempFile.delete()
                connection.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(32 * 1024)
                        while (isActive) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmitTime >= 350L) {
                                lastEmitTime = now
                                dao.upsertDownload(
                                    VideoDownloadEntity(
                                        videoId = video.id,
                                        localFilePath = targetFile.absolutePath,
                                        status = DownloadStatus.DOWNLOADING.name,
                                        downloadedBytes = downloadedBytes,
                                        totalBytes = totalBytes,
                                        errorMessage = "",
                                        qualityLabel = quality.shortLabel,
                                        createdAt = startedAt
                                    )
                                )
                            }
                        }
                        output.flush()
                    }
                }

                if (!isActive) {
                    tempFile.delete()
                    return@launch
                }

                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }

                dao.upsertDownload(
                    VideoDownloadEntity(
                        videoId = video.id,
                        localFilePath = targetFile.absolutePath,
                        status = DownloadStatus.COMPLETED.name,
                        downloadedBytes = downloadedBytes,
                        totalBytes = if (totalBytes > 0L) totalBytes else downloadedBytes,
                        errorMessage = "",
                        qualityLabel = quality.shortLabel,
                        createdAt = startedAt
                    )
                )
                dao.insertDownloadHistory(
                    DownloadHistoryEntity(
                        videoId = video.id,
                        videoTitle = video.title,
                        genre = video.genre,
                        qualityLabel = quality.shortLabel,
                        sizeBytes = downloadedBytes,
                        status = DownloadHistoryStatus.COMPLETED.name,
                        message = "Saved offline in ${quality.shortLabel}",
                        timestamp = System.currentTimeMillis()
                    )
                )
                onComplete(true, "Saved \"${video.title}\" (${quality.shortLabel}) for offline viewing")
            } catch (ce: CancellationException) {
                tempFile.delete()
                dao.deleteDownloadById(video.id)
                dao.insertDownloadHistory(
                    DownloadHistoryEntity(
                        videoId = video.id,
                        videoTitle = video.title,
                        genre = video.genre,
                        qualityLabel = quality.shortLabel,
                        sizeBytes = 0L,
                        status = DownloadHistoryStatus.CANCELLED.name,
                        message = "Cancelled by user",
                        timestamp = System.currentTimeMillis()
                    )
                )
                throw ce
            } catch (e: Exception) {
                tempFile.delete()
                val message = e.localizedMessage ?: "Download failed"
                dao.upsertDownload(
                    VideoDownloadEntity(
                        videoId = video.id,
                        localFilePath = targetFile.absolutePath,
                        status = DownloadStatus.FAILED.name,
                        downloadedBytes = 0L,
                        totalBytes = 0L,
                        errorMessage = message,
                        qualityLabel = quality.shortLabel,
                        createdAt = startedAt
                    )
                )
                dao.insertDownloadHistory(
                    DownloadHistoryEntity(
                        videoId = video.id,
                        videoTitle = video.title,
                        genre = video.genre,
                        qualityLabel = quality.shortLabel,
                        sizeBytes = 0L,
                        status = DownloadHistoryStatus.FAILED.name,
                        message = message,
                        timestamp = System.currentTimeMillis()
                    )
                )
                onComplete(false, "Download failed: $message")
            } finally {
                connection?.disconnect()
                activeJobs.remove(video.id)
                activeMeta.remove(video.id)
            }
        }
        activeJobs[video.id] = job
    }

    fun cancelAndDelete(
        videoId: String,
        videoTitle: String? = null,
        genre: String = ""
    ) {
        val wasRunning = activeJobs.remove(videoId)?.let { job ->
            job.cancel()
            true
        } ?: false
        val meta = activeMeta.remove(videoId)
        scope.launch {
            val existing = dao.getDownloadOnce(videoId)
            val savedBytes = existing?.downloadedBytes ?: 0L
            val savedQuality = existing?.qualityLabel ?: meta?.third ?: DownloadQuality.HD_720P.shortLabel
            if (existing != null) {
                File(existing.localFilePath).takeIf { it.exists() }?.delete()
                File("${existing.localFilePath}.part").takeIf { it.exists() }?.delete()
            }
            dao.deleteDownloadById(videoId)
            if (!wasRunning && existing != null && existing.status == DownloadStatus.COMPLETED.name) {
                dao.insertDownloadHistory(
                    DownloadHistoryEntity(
                        videoId = videoId,
                        videoTitle = videoTitle ?: meta?.first ?: videoId,
                        genre = genre.ifBlank { meta?.second.orEmpty() },
                        qualityLabel = savedQuality,
                        sizeBytes = savedBytes,
                        status = DownloadHistoryStatus.REMOVED.name,
                        message = "Removed from offline storage",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    private fun resolveQualityUrl(baseUrl: String, quality: DownloadQuality): String {
        val lower = baseUrl.lowercase()
        return when {
            lower.contains("sintel_trailer-") -> {
                val target = if (quality == DownloadQuality.FHD_1080P) "1080p" else "720p"
                baseUrl.replace(Regex("(1080p|720p|480p)", RegexOption.IGNORE_CASE), target)
            }
            else -> baseUrl
        }
    }

    private fun openFollowingRedirects(urlString: String, maxRedirects: Int = 5): HttpURLConnection {
        var currentUrl = urlString
        repeat(maxRedirects) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "DonghuaHindi/1.0 (Linux; Android)")
            }
            val code = conn.responseCode
            if (code in listOf(HttpURLConnection.HTTP_MOVED_PERM, HttpURLConnection.HTTP_MOVED_TEMP, HttpURLConnection.HTTP_SEE_OTHER, 307, 308)) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) throw IllegalStateException("Redirect missing Location")
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many redirects")
    }
}
