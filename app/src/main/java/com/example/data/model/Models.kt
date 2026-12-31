package com.example.data.model

import androidx.annotation.DrawableRes

enum class MembershipTier(
    val rank: Int,
    val label: String,
    val monthlyPrice: String,
    val annualPrice: String,
    val tagline: String,
    val qualityLabel: String,
    val perks: List<String>
) {
    FREE(
        rank = 0,
        label = "Free",
        monthlyPrice = "₹0",
        annualPrice = "₹0",
        tagline = "Curated indie shorts & open screenings",
        qualityLabel = "720p HD",
        perks = listOf(
            "Selected free films & shorts",
            "15-second previews on locked originals",
            "Online streaming only (no offline downloads)"
        )
    ),
    PLUS(
        rank = 1,
        label = "Plus",
        monthlyPrice = "₹199",
        annualPrice = "₹1,910",
        tagline = "Ad-free cinema, drama series & documentaries",
        qualityLabel = "1080p Full HD",
        perks = listOf(
            "Everything in Free",
            "Full access to Plus films & series",
            "Offline downloads up to 720p HD",
            "Priority AI Curator mood picks"
        )
    ),
    PREMIER(
        rank = 2,
        label = "Premier",
        monthlyPrice = "₹399",
        annualPrice = "₹3,830",
        tagline = "The complete vault, early originals & 4K masters",
        qualityLabel = "4K HDR",
        perks = listOf(
            "Unlock every film, series & original",
            "Offline downloads up to 1080p Full HD",
            "4K HDR badge & director notes",
            "Unlimited AI Curator sessions"
        )
    );

    val canDownloadOffline: Boolean
        get() = rank >= PLUS.rank

    val maxDownloadQuality: DownloadQuality?
        get() = when (this) {
            FREE -> null
            PLUS -> DownloadQuality.HD_720P
            PREMIER -> DownloadQuality.FHD_1080P
        }

    val downloadAccessLabel: String
        get() = when (this) {
            FREE -> "Upgrade to Plus to download offline"
            PLUS -> "Offline downloads unlocked up to 720p HD"
            PREMIER -> "Unlimited offline downloads up to 1080p Full HD"
        }

    companion object {
        fun fromName(value: String): MembershipTier =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: FREE
    }
}

data class MembershipPlan(
    val tier: MembershipTier,
    val displayName: String,
    val monthlyPrice: String,
    val annualPrice: String,
    val tagline: String,
    val qualityLabel: String,
    val perks: List<String>
) {
    companion object {
        fun fromDefault(tier: MembershipTier): MembershipPlan = MembershipPlan(
            tier = tier,
            displayName = tier.label,
            monthlyPrice = tier.monthlyPrice,
            annualPrice = tier.annualPrice,
            tagline = tier.tagline,
            qualityLabel = tier.qualityLabel,
            perks = tier.perks
        )
    }
}

data class PaymentSettings(
    val currencyCode: String = "INR",
    val currencySymbol: String = "₹",
    val upiId: String = "",
    val payeeName: String = "Donghua Hindi",
    val paymentNote: String = "Scan the QR code or pay via UPI app, then enter your UTR reference to verify.",
    val showUpiCheckout: Boolean = true,
    val requireAdminApproval: Boolean = true
) {
    val hasUpiConfigured: Boolean
        get() = showUpiCheckout && upiId.isNotBlank() && upiId.contains("@")
}

data class SupportSettings(
    val supportEmail: String = "",
    val telegramHandle: String = "",
    val youtubeHandle: String = "",
    val instagramHandle: String = "",
    val supportNote: String = "Need help with membership, payments, or playback? Reach us anytime."
) {
    val hasEmail: Boolean
        get() = supportEmail.trim().let { it.contains("@") && it.contains(".") }

    val cleanTelegramUsername: String
        get() = telegramHandle.trim()
            .removePrefix("https://t.me/")
            .removePrefix("http://t.me/")
            .removePrefix("https://telegram.me/")
            .removePrefix("http://telegram.me/")
            .removePrefix("t.me/")
            .removePrefix("telegram.me/")
            .trimStart('@')
            .trim('/')
            .trim()

    val hasTelegram: Boolean
        get() = cleanTelegramUsername.isNotEmpty()

    val telegramDisplay: String
        get() = if (hasTelegram) "@$cleanTelegramUsername" else ""

    val telegramUrl: String
        get() = if (hasTelegram) "https://t.me/$cleanTelegramUsername" else ""

    val youtubeUrl: String
        get() = normalizeSocialUrl(
            raw = youtubeHandle,
            allowedHosts = listOf("youtube.com", "youtu.be"),
            defaultPrefix = "https://youtube.com/@"
        )

    val hasYoutube: Boolean
        get() = youtubeUrl.isNotEmpty()

    val youtubeDisplay: String
        get() {
            val raw = youtubeHandle.trim()
            if (raw.isEmpty()) return ""
            return when {
                raw.startsWith("http://", ignoreCase = true) || raw.startsWith("https://", ignoreCase = true) -> {
                    val afterHost = raw.substringAfter("youtube.com/", "").substringAfter("youtu.be/", "").trim('/')
                    if (afterHost.isNotEmpty()) afterHost else raw.removePrefix("https://").removePrefix("http://").removePrefix("www.")
                }
                raw.startsWith("@") -> raw
                raw.contains("youtube.com/", ignoreCase = true) || raw.contains("youtu.be/", ignoreCase = true) ->
                    raw.substringAfter("youtube.com/", "").substringAfter("youtu.be/", "").trim('/').ifEmpty { raw }
                else -> "@$raw"
            }
        }

    val instagramUrl: String
        get() = normalizeSocialUrl(
            raw = instagramHandle,
            allowedHosts = listOf("instagram.com"),
            defaultPrefix = "https://instagram.com/"
        )

    val hasInstagram: Boolean
        get() = instagramUrl.isNotEmpty()

    val instagramDisplay: String
        get() {
            val raw = instagramHandle.trim()
            if (raw.isEmpty()) return ""
            val clean = raw
                .removePrefix("https://www.instagram.com/")
                .removePrefix("http://www.instagram.com/")
                .removePrefix("https://instagram.com/")
                .removePrefix("http://instagram.com/")
                .removePrefix("www.instagram.com/")
                .removePrefix("instagram.com/")
                .trimStart('@')
                .trim('/')
                .substringBefore('?')
                .trim()
            return if (clean.isNotEmpty()) "@$clean" else ""
        }

    val isConfigured: Boolean
        get() = hasEmail || hasTelegram

    val hasSocialLinks: Boolean
        get() = hasYoutube || hasInstagram || hasTelegram

    val hasAnyConfigured: Boolean
        get() = hasEmail || hasSocialLinks

    companion object {
        fun isValidSocialInput(raw: String): Boolean {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return true
            if (trimmed.contains("://")) {
                return trimmed.startsWith("https://", ignoreCase = true) ||
                    trimmed.startsWith("http://", ignoreCase = true)
            }
            return !trimmed.contains(':') && !trimmed.contains(' ')
        }

        private fun normalizeSocialUrl(
            raw: String,
            allowedHosts: List<String>,
            defaultPrefix: String
        ): String {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return ""
            if (trimmed.contains("://")) {
                val upgraded = when {
                    trimmed.startsWith("https://", ignoreCase = true) -> trimmed
                    trimmed.startsWith("http://", ignoreCase = true) -> "https://" + trimmed.removePrefix(trimmed.substring(0, 7))
                    else -> return ""
                }
                return upgraded
            }
            val lower = trimmed.lowercase()
            if (allowedHosts.any { lower.startsWith("$it/") || lower.startsWith("www.$it/") }) {
                return "https://$trimmed"
            }
            if (trimmed.contains(':') || trimmed.contains(' ')) return ""
            val handle = trimmed.trimStart('@').trim('/')
            return if (handle.isNotEmpty()) "$defaultPrefix$handle" else ""
        }
    }
}

enum class PaymentRequestStatus(val label: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    companion object {
        fun fromName(value: String): PaymentRequestStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PENDING
    }
}

data class PaymentRequest(
    val id: Int,
    val accountId: Int?,
    val userName: String,
    val userEmail: String,
    val requestedTier: MembershipTier,
    val billingCycle: BillingCycle,
    val amountDisplay: String,
    val currencyCode: String,
    val upiRefId: String,
    val status: PaymentRequestStatus,
    val createdAt: Long
)

data class CategoryItem(
    val id: String,
    val name: String,
    val description: String = "",
    val sortOrder: Int = 0,
    val isVisible: Boolean = true
)

enum class VideoQuality(
    val shortLabel: String,
    val fullLabel: String,
    val maxWidth: Int?,
    val maxHeight: Int?,
    val maxBitrate: Int?
) {
    LOW_360P("360p", "360p · Data Saver", 640, 360, 700_000),
    SD_480P("480p", "480p · Standard", 854, 480, 1_400_000),
    HD_720P("720p", "720p · HD", 1280, 720, 2_800_000),
    FHD_1080P("1080p", "1080p · Full HD", 1920, 1080, 6_000_000),
    AUTO("Auto", "Auto · Best Available", null, null, null);

    companion object {
        fun fromName(value: String): VideoQuality =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: AUTO
    }
}

data class VideoReaction(
    val videoId: String,
    val likeCount: Int = 0,
    val dislikeCount: Int = 0,
    val isLiked: Boolean = false,
    val isDisliked: Boolean = false,
    val viewCount: Int = 0
) {
    fun formattedViews(): String = formatViewCount(viewCount)

    companion object {
        fun formatViewCount(count: Int): String {
            val safe = count.coerceAtLeast(0)
            return when {
                safe == 1 -> "1 view"
                safe < 1_000 -> "$safe views"
                safe < 10_000 -> "%.1fK views".format(safe / 1_000.0).replace(".0K", "K")
                safe < 1_000_000 -> "${safe / 1_000}K views"
                safe < 10_000_000 -> "%.1fM views".format(safe / 1_000_000.0).replace(".0M", "M")
                else -> "${safe / 1_000_000}M views"
            }
        }
    }
}

data class VideoComment(
    val id: Int,
    val videoId: String,
    val authorName: String,
    val isAdmin: Boolean,
    val body: String,
    val likes: Int,
    val createdAt: Long
)

enum class DownloadQuality(
    val shortLabel: String,
    val fullLabel: String,
    val description: String,
    val mbPerMinute: Double,
    val requiredTier: MembershipTier
) {
    LOW_360P("360p", "360p · Data Saver", "Smallest file · ideal for mobile data", 4.0, MembershipTier.PLUS),
    SD_480P("480p", "480p · Standard", "Balanced clarity and storage", 8.0, MembershipTier.PLUS),
    HD_720P("720p", "720p · HD", "Crisp HD for phones & tablets", 16.0, MembershipTier.PLUS),
    FHD_1080P("1080p", "1080p · Full HD", "Best detail · uses more storage", 30.0, MembershipTier.PREMIER);

    fun isUnlockedFor(tier: MembershipTier): Boolean = tier.rank >= requiredTier.rank

    fun estimateSizeLabel(durationSeconds: Int): String {
        val minutes = (durationSeconds / 60.0).coerceAtLeast(1.0)
        val estimatedMb = minutes * mbPerMinute
        return if (estimatedMb >= 1000.0) {
            "~%.1f GB".format(estimatedMb / 1024.0)
        } else {
            "~%.0f MB".format(estimatedMb)
        }
    }

    companion object {
        fun fromName(value: String): DownloadQuality =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: HD_720P
    }
}

enum class DownloadStatus {
    DOWNLOADING,
    COMPLETED,
    FAILED;

    companion object {
        fun fromName(value: String): DownloadStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: FAILED
    }
}

enum class DownloadHistoryStatus(val label: String) {
    COMPLETED("Saved"),
    FAILED("Failed"),
    CANCELLED("Cancelled"),
    REMOVED("Removed");

    companion object {
        fun fromName(value: String): DownloadHistoryStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: COMPLETED
    }
}

data class DownloadHistoryEntry(
    val id: Int,
    val videoId: String,
    val videoTitle: String,
    val genre: String,
    val qualityLabel: String,
    val sizeBytes: Long,
    val status: DownloadHistoryStatus,
    val message: String,
    val timestamp: Long
) {
    val formattedSize: String
        get() = if (sizeBytes > 0L) VideoDownload.formatBytes(sizeBytes) else "—"
}

data class VideoDownload(
    val videoId: String,
    val localFilePath: String,
    val status: DownloadStatus,
    val downloadedBytes: Long,
    val totalBytes: Long,
    val errorMessage: String = "",
    val qualityLabel: String = DownloadQuality.HD_720P.shortLabel,
    val createdAt: Long
) {
    val progressFraction: Float
        get() = when {
            status == DownloadStatus.COMPLETED -> 1f
            totalBytes > 0L -> (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            else -> 0f
        }

    val percent: Int
        get() = (progressFraction * 100f).toInt().coerceIn(0, 100)

    val formattedSize: String
        get() = if (totalBytes > 0L && status == DownloadStatus.DOWNLOADING) {
            "${formatBytes(downloadedBytes)} / ${formatBytes(totalBytes)}"
        } else {
            formatBytes(if (downloadedBytes > 0L) downloadedBytes else totalBytes)
        }

    companion object {
        fun formatBytes(bytes: Long): String {
            val safe = bytes.coerceAtLeast(0L)
            val mb = safe / (1024.0 * 1024.0)
            return if (mb >= 1.0) {
                "%.1f MB".format(mb)
            } else {
                "${(safe / 1024L).coerceAtLeast(1L)} KB"
            }
        }
    }
}

enum class ContentType(val label: String) {
    MOVIE("Film"),
    SERIES("Series"),
    DOCUMENTARY("Doc"),
    SHORT("Short");

    companion object {
        fun fromName(value: String): ContentType =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: MOVIE
    }
}

enum class BillingCycle(val label: String) {
    MONTHLY("Monthly"),
    ANNUAL("Annual · Save 20%");

    companion object {
        fun fromName(value: String): BillingCycle =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: MONTHLY
    }
}

data class VideoItem(
    val id: String,
    val title: String,
    val synopsis: String,
    val genre: String,
    val releaseYear: Int,
    val durationSeconds: Int,
    val requiredTier: MembershipTier,
    val type: ContentType,
    val streamUrl: String,
    @param:DrawableRes val posterRes: Int,
    @param:DrawableRes val backdropRes: Int,
    val accentHex: Long,
    val rating: String,
    val director: String,
    val cast: List<String>,
    val isFeatured: Boolean,
    val isOriginal: Boolean,
    val isAwardWinner: Boolean,
    val qualityTag: String,
    val tags: List<String>,
    val thumbnailUrl: String = ""
) {
    val formattedDuration: String
        get() {
            val mins = (durationSeconds / 60).coerceAtLeast(1)
            return if (mins >= 60) {
                "${mins / 60}h ${mins % 60}m"
            } else {
                "${mins}m"
            }
        }
}

data class EpisodeItem(
    val id: String,
    val seriesId: String,
    val episodeNumber: Int,
    val title: String,
    val durationSeconds: Int,
    val synopsis: String,
    val streamUrl: String
) {
    val formattedDuration: String
        get() = "${(durationSeconds / 60).coerceAtLeast(1)}m"
}

data class WatchProgress(
    val videoId: String,
    val positionMs: Long,
    val durationMs: Long,
    val lastWatchedAt: Long,
    val completed: Boolean
) {
    val fraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val remainingLabel: String
        get() {
            val remSec = ((durationMs - positionMs) / 1000L).coerceAtLeast(0L)
            val mins = remSec / 60L
            return when {
                completed -> "Watched"
                mins >= 60 -> "${mins / 60}h ${mins % 60}m left"
                mins > 0 -> "${mins}m left"
                else -> "${remSec}s left"
            }
        }

    val lastWatchedLabel: String
        get() {
            val diffSec = ((System.currentTimeMillis() - lastWatchedAt) / 1000L).coerceAtLeast(0L)
            return when {
                diffSec < 60L -> "Just now"
                diffSec < 3_600L -> "${diffSec / 60L}m ago"
                diffSec < 86_400L -> "${diffSec / 3_600L}h ago"
                diffSec < 604_800L -> "${diffSec / 86_400L}d ago"
                else -> "${diffSec / 604_800L}w ago"
            }
        }
}

data class MemberProfile(
    val id: Int = 1,
    val displayName: String,
    val activeTier: MembershipTier,
    val billingCycle: BillingCycle,
    val memberSince: Long
) {
    val initials: String
        get() {
            val parts = displayName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                parts.isEmpty() -> "KM"
                parts.size == 1 -> parts[0].take(2).uppercase()
                else -> "${parts[0].first()}${parts[1].first()}".uppercase()
            }
        }
}

data class CuratorRecommendation(
    val video: VideoItem,
    val matchScore: Int,
    val curatorReason: String,
    val moodTag: String
)

data class PlaybackPreferences(
    val autoplayNext: Boolean = true,
    val showHdBadge: Boolean = true,
    val showPreviewCountdown: Boolean = true
)

sealed interface AiCuratorState {
    data object Idle : AiCuratorState
    data object Loading : AiCuratorState
    data class Streaming(val statusText: String) : AiCuratorState
    data class Success(
        val query: String,
        val headline: String,
        val recommendations: List<CuratorRecommendation>
    ) : AiCuratorState
    data class Error(val message: String) : AiCuratorState
}

enum class AccountRole(val label: String) {
    USER("Member"),
    ADMIN("Admin");

    companion object {
        fun fromName(value: String): AccountRole =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: USER
    }
}

enum class AuthMode {
    USER_LOGIN,
    USER_SIGNUP,
    ADMIN_LOGIN,
    ADMIN_SETUP
}

data class UserAccount(
    val id: Int,
    val displayName: String,
    val email: String,
    val role: AccountRole,
    val activeTier: MembershipTier,
    val billingCycle: BillingCycle,
    val createdAt: Long
) {
    val initials: String
        get() {
            val parts = displayName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                parts.isEmpty() -> if (role == AccountRole.ADMIN) "AD" else "DH"
                parts.size == 1 -> parts[0].take(2).uppercase()
                else -> "${parts[0].first()}${parts[1].first()}".uppercase()
            }
        }
}
