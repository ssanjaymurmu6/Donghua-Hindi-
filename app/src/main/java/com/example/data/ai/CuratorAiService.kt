package com.example.data.ai

import android.util.Log
import com.example.data.model.CuratorRecommendation
import com.example.data.model.VideoItem
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "CuratorAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class CuratorResult(
    val headline: String,
    val recommendations: List<CuratorRecommendation>
)

class CuratorAiService {

    private val curationSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "A short 4-8 word poetic curation headline matching the mood"),
            "picks" to Schema.array(
                description = "3 to 4 recommended titles selected ONLY from the provided catalog video IDs",
                items = Schema.obj(
                    properties = mapOf(
                        "videoId" to Schema.string(description = "Exact videoId from the supplied catalog"),
                        "matchScore" to Schema.integer(description = "Match percentage between 75 and 99"),
                        "moodTag" to Schema.string(description = "1-2 word mood label such as Slow-Burn or Luminous"),
                        "curatorReason" to Schema.string(description = "One concise sentence explaining why this fits the user's request")
                    )
                )
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = curationSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps latency low safely.
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun curate(
        userQuery: String,
        catalog: List<VideoItem>,
        recentTitles: List<String>,
        watchlistTitles: List<String>,
        onStreamingStatus: (String) -> Unit
    ): CuratorResult {
        val catalogLines = catalog.joinToString("\n") { v ->
            "- id=${v.id} | title=${v.title} | genre=${v.genre} | type=${v.type.label} | " +
                "tier=${v.requiredTier.label} | duration=${v.formattedDuration} | " +
                "tags=${v.tags.joinToString(",")} | synopsis=${v.synopsis}"
        }

        val prompt = """
            You are Donghua Curator, an editorial streaming programmer for Donghua Hindi.
            Recommend 3 to 4 distinct titles ONLY from the catalog below that best fit the viewer's request.
            Use exact `id` values from the catalog for `videoId`.

            Viewer request: "$userQuery"
            Recently watched: ${if (recentTitles.isEmpty()) "none yet" else recentTitles.joinToString(", ")}
            Saved in watchlist: ${if (watchlistTitles.isEmpty()) "none yet" else watchlistTitles.joinToString(", ")}

            Catalog:
            $catalogLines
        """.trimIndent()

        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            var emittedStatus = false
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    if (!emittedStatus) {
                        emittedStatus = true
                        onStreamingStatus("Selecting matching films from the vault…")
                    }
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("Curator returned an empty response. Please try again.")
        }

        val json = JSONObject(rawJson)
        val headline = json.optString("headline", "Curated For Tonight").ifBlank { "Curated For Tonight" }
        val picksArray = json.getJSONArray("picks")
        val videoById = catalog.associateBy { it.id }

        val recommendations = buildList {
            val seenIds = mutableSetOf<String>()
            for (i in 0 until picksArray.length()) {
                val obj = picksArray.getJSONObject(i)
                val videoId = obj.optString("videoId")
                val video = videoById[videoId] ?: continue
                if (!seenIds.add(videoId)) continue
                add(
                    CuratorRecommendation(
                        video = video,
                        matchScore = obj.optInt("matchScore", 90).coerceIn(70, 99),
                        moodTag = obj.optString("moodTag", video.genre).ifBlank { video.genre },
                        curatorReason = obj.optString("curatorReason", "A compelling match for your request.")
                    )
                )
            }
        }

        if (recommendations.isEmpty()) {
            throw IllegalStateException("No matching catalog titles were returned. Try another mood prompt.")
        }

        return CuratorResult(headline = headline, recommendations = recommendations)
    }
}
