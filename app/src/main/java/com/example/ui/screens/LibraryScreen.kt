package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DownloadStatus
import com.example.data.model.VideoDownload
import com.example.data.model.VideoItem
import com.example.data.model.VideoReaction
import com.example.ui.components.KinoArtwork
import com.example.ui.components.TierBadge
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LockedRose
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.OffWhite
import com.example.ui.theme.RaisedGraphite
import com.example.viewmodel.KinoUiState

@Composable
fun LibraryScreen(
    uiState: KinoUiState,
    downloadsMap: Map<String, VideoDownload>,
    videoReactions: Map<String, VideoReaction> = emptyMap(),
    openHistoryTrigger: Int = 0,
    onOpenDetail: (String) -> Unit,
    onPlayVideo: (VideoItem) -> Unit,
    onRemoveWatchlist: (VideoItem) -> Unit,
    onRemoveProgress: (String) -> Unit,
    onClearWatchHistory: () -> Unit = {},
    onStartDownload: (VideoItem) -> Unit,
    onRemoveDownload: (String, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSegment by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(openHistoryTrigger) {
        if (openHistoryTrigger > 0) {
            selectedSegment = 1
        }
    }

    val videoById = remember(uiState.videos) { uiState.videos.associateBy { it.id } }
    val downloadEntries = remember(downloadsMap, videoById) {
        downloadsMap.values
            .mapNotNull { dl -> videoById[dl.videoId]?.let { video -> video to dl } }
            .sortedWith(
                compareBy<Pair<VideoItem, VideoDownload>> {
                    when (it.second.status) {
                        DownloadStatus.DOWNLOADING -> 0
                        DownloadStatus.FAILED -> 1
                        DownloadStatus.COMPLETED -> 2
                    }
                }.thenByDescending { it.second.createdAt }
            )
    }
    val totalOfflineBytes = remember(downloadEntries) {
        downloadEntries
            .filter { it.second.status == DownloadStatus.COMPLETED }
            .sumOf { it.second.downloadedBytes }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("library_screen")
    ) {
        item(key = "header") {
            Text(
                text = stringResource(R.string.library_title),
                style = MaterialTheme.typography.displayMedium,
                color = OffWhite
            )
        }

        item(key = "segments") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item(key = "seg_watchlist") {
                    FilterChip(
                        selected = selectedSegment == 0,
                        onClick = { selectedSegment = 0 },
                        label = {
                            Text("${stringResource(R.string.library_tab_watchlist)} (${uiState.watchlistVideos.size})")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ElevatedSlate,
                            labelColor = MoonlightSilver,
                            selectedContainerColor = CinemaAmber.copy(alpha = 0.2f),
                            selectedLabelColor = CinemaAmber
                        ),
                        modifier = Modifier.testTag("library_tab_watchlist")
                    )
                }
                item(key = "seg_progress") {
                    FilterChip(
                        selected = selectedSegment == 1,
                        onClick = { selectedSegment = 1 },
                        label = {
                            Text("${stringResource(R.string.library_tab_progress)} (${uiState.watchHistory.size})")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ElevatedSlate,
                            labelColor = MoonlightSilver,
                            selectedContainerColor = CinemaAmber.copy(alpha = 0.2f),
                            selectedLabelColor = CinemaAmber
                        ),
                        modifier = Modifier.testTag("library_tab_progress")
                    )
                }
                item(key = "seg_downloads") {
                    FilterChip(
                        selected = selectedSegment == 2,
                        onClick = { selectedSegment = 2 },
                        label = {
                            Text("${stringResource(R.string.library_tab_downloads)} (${downloadEntries.size})")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ElevatedSlate,
                            labelColor = MoonlightSilver,
                            selectedContainerColor = CinemaAmber.copy(alpha = 0.2f),
                            selectedLabelColor = CinemaAmber
                        ),
                        modifier = Modifier.testTag("library_tab_downloads")
                    )
                }
            }
        }

        if (selectedSegment == 0) {
            if (uiState.watchlistVideos.isEmpty()) {
                item(key = "empty_watchlist") {
                    LibraryEmptyState(
                        icon = Icons.Rounded.VideoLibrary,
                        title = stringResource(R.string.library_empty_watchlist_title),
                        body = stringResource(R.string.library_empty_watchlist_body)
                    )
                }
            } else {
                items(uiState.watchlistVideos, key = { it.id }) { video ->
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.75.dp, CardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenDetail(video.id) }
                            .testTag("watchlist_item_${video.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(86.dp)
                                    .aspectRatio(16f / 10f)
                                    .clip(RoundedCornerShape(10.dp))
                            ) {
                                KinoArtwork(
                                    resId = video.backdropRes,
                                    imageUrl = video.thumbnailUrl,
                                    contentDescription = video.title,
                                    tintHex = video.accentHex,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = video.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OffWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${video.genre} · ${video.formattedDuration}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlightSilver
                                )
                                Spacer(Modifier.height(6.dp))
                                TierBadge(tier = video.requiredTier, locked = !uiState.isUnlocked(video))
                            }
                            IconButton(
                                onClick = { onPlayVideo(video) },
                                modifier = Modifier.testTag("watchlist_play_${video.id}")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play ${video.title}", tint = CinemaAmber)
                            }
                            IconButton(
                                onClick = { onRemoveWatchlist(video) },
                                modifier = Modifier.testTag("watchlist_remove_${video.id}")
                            ) {
                                Icon(Icons.Rounded.BookmarkRemove, contentDescription = "Remove from watchlist", tint = MoonlightSilver)
                            }
                        }
                    }
                }
            }
        } else if (selectedSegment == 1) {
            if (uiState.watchHistory.isEmpty()) {
                item(key = "empty_progress") {
                    LibraryEmptyState(
                        icon = Icons.Rounded.History,
                        title = stringResource(R.string.library_empty_progress_title),
                        body = stringResource(R.string.library_empty_progress_body)
                    )
                }
            } else {
                item(key = "watch_history_header") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${uiState.watchHistory.size} watched titles",
                            style = MaterialTheme.typography.labelLarge,
                            color = MoonlightSilver
                        )
                        TextButton(
                            onClick = onClearWatchHistory,
                            modifier = Modifier.testTag("library_clear_history_button")
                        ) {
                            Text("Clear All", color = LockedRose)
                        }
                    }
                }
                items(uiState.watchHistory, key = { "hist_${it.first.id}" }) { (video, progress) ->
                    val views = videoReactions[video.id]?.viewCount ?: 0
                    val barColor = if (progress.completed) EmeraldSuccess else CinemaAmber
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.75.dp, CardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayVideo(video) }
                            .testTag("progress_item_${video.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .width(86.dp)
                                        .aspectRatio(16f / 10f)
                                        .clip(RoundedCornerShape(10.dp))
                                ) {
                                    KinoArtwork(
                                        resId = video.backdropRes,
                                        imageUrl = video.thumbnailUrl,
                                        contentDescription = video.title,
                                        tintHex = video.accentHex,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = video.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OffWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = progress.remainingLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = barColor,
                                            fontWeight = if (progress.completed) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                        Text("•", style = MaterialTheme.typography.labelSmall, color = MoonlightSilver)
                                        Text(
                                            text = progress.lastWatchedLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MoonlightSilver
                                        )
                                    }
                                    if (views > 0) {
                                        Spacer(Modifier.height(2.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Visibility,
                                                contentDescription = null,
                                                tint = MoonlightSilver,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = VideoReaction.formatViewCount(views),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MoonlightSilver
                                            )
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { onPlayVideo(video) },
                                    modifier = Modifier.testTag("progress_resume_${video.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = if (progress.completed) "Watch ${video.title} again" else "Resume ${video.title}",
                                        tint = barColor
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveProgress(video.id) },
                                    modifier = Modifier.testTag("progress_remove_${video.id}")
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove from watch history", tint = MoonlightSilver)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { if (progress.completed) 1f else progress.fraction },
                                color = barColor,
                                trackColor = RaisedGraphite,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }
        } else {
            if (downloadEntries.isEmpty()) {
                item(key = "empty_downloads") {
                    LibraryEmptyState(
                        icon = Icons.Rounded.DownloadForOffline,
                        title = stringResource(R.string.library_empty_downloads_title),
                        body = stringResource(R.string.library_empty_downloads_body)
                    )
                }
            } else {
                val completedCount = downloadEntries.count { it.second.status == DownloadStatus.COMPLETED }
                if (completedCount > 0 || totalOfflineBytes > 0L) {
                    item(key = "downloads_storage_summary") {
                        Surface(
                            color = ElevatedSlate,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.75.dp, EmeraldSuccess.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("downloads_storage_summary")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.DownloadForOffline,
                                        contentDescription = null,
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Offline Storage",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = OffWhite
                                        )
                                        Text(
                                            text = "$completedCount saved · private app storage",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MoonlightSilver
                                        )
                                    }
                                }
                                Text(
                                    text = VideoDownload.formatBytes(totalOfflineBytes),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                items(downloadEntries, key = { "dl_${it.first.id}" }) { (video, dl) ->
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            0.75.dp,
                            when (dl.status) {
                                DownloadStatus.COMPLETED -> EmeraldSuccess.copy(alpha = 0.4f)
                                DownloadStatus.DOWNLOADING -> CinemaAmber.copy(alpha = 0.4f)
                                DownloadStatus.FAILED -> LockedRose.copy(alpha = 0.45f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (dl.status == DownloadStatus.COMPLETED) onPlayVideo(video) else onOpenDetail(video.id)
                            }
                            .testTag("download_item_${video.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .width(86.dp)
                                        .aspectRatio(16f / 10f)
                                        .clip(RoundedCornerShape(10.dp))
                                ) {
                                    KinoArtwork(
                                        resId = video.backdropRes,
                                        imageUrl = video.thumbnailUrl,
                                        contentDescription = video.title,
                                        tintHex = video.accentHex,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = video.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OffWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    when (dl.status) {
                                        DownloadStatus.DOWNLOADING -> {
                                            Text(
                                                text = "Downloading · ${dl.percent}% · ${dl.formattedSize}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CinemaAmber
                                            )
                                        }
                                        DownloadStatus.COMPLETED -> {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    color = EmeraldSuccess.copy(alpha = 0.16f),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = "OFFLINE",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = EmeraldSuccess,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Text(
                                                    text = dl.formattedSize,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MoonlightSilver
                                                )
                                            }
                                        }
                                        DownloadStatus.FAILED -> {
                                            Text(
                                                text = dl.errorMessage.ifBlank { "Download failed" },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = LockedRose,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                when (dl.status) {
                                    DownloadStatus.DOWNLOADING -> {
                                        IconButton(
                                            onClick = { onRemoveDownload(video.id, video.title) },
                                            modifier = Modifier.testTag("download_cancel_${video.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Cancel download of ${video.title}",
                                                tint = MoonlightSilver
                                            )
                                        }
                                    }
                                    DownloadStatus.COMPLETED -> {
                                        IconButton(
                                            onClick = { onPlayVideo(video) },
                                            modifier = Modifier.testTag("download_play_${video.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PlayArrow,
                                                contentDescription = "Play ${video.title} offline",
                                                tint = EmeraldSuccess
                                            )
                                        }
                                        IconButton(
                                            onClick = { onRemoveDownload(video.id, video.title) },
                                            modifier = Modifier.testTag("download_delete_${video.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete offline download of ${video.title}",
                                                tint = MoonlightSilver
                                            )
                                        }
                                    }
                                    DownloadStatus.FAILED -> {
                                        IconButton(
                                            onClick = { onStartDownload(video) },
                                            modifier = Modifier.testTag("download_retry_${video.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = "Retry download of ${video.title}",
                                                tint = CinemaAmber
                                            )
                                        }
                                        IconButton(
                                            onClick = { onRemoveDownload(video.id, video.title) },
                                            modifier = Modifier.testTag("download_delete_${video.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete failed download of ${video.title}",
                                                tint = MoonlightSilver
                                            )
                                        }
                                    }
                                }
                            }
                            if (dl.status == DownloadStatus.DOWNLOADING) {
                                Spacer(Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { dl.progressFraction },
                                    color = CinemaAmber,
                                    trackColor = RaisedGraphite,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryEmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(0.75.dp, CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(28.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CinemaAmber.copy(alpha = 0.8f),
                modifier = Modifier.size(44.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = OffWhite, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(text = body, style = MaterialTheme.typography.bodyMedium, color = MoonlightSilver, textAlign = TextAlign.Center)
        }
    }
}
