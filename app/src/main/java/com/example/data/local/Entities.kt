package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.AccountRole
import com.example.data.model.BillingCycle
import com.example.data.model.CatalogSeed
import com.example.data.model.CategoryItem
import com.example.data.model.ContentType
import com.example.data.model.DownloadHistoryEntry
import com.example.data.model.DownloadHistoryStatus
import com.example.data.model.DownloadStatus
import com.example.data.model.EpisodeItem
import com.example.data.model.MemberProfile
import com.example.data.model.MembershipPlan
import com.example.data.model.MembershipTier
import com.example.data.model.PaymentRequest
import com.example.data.model.PaymentRequestStatus
import com.example.data.model.UserAccount
import com.example.data.model.VideoComment
import com.example.data.model.VideoDownload
import com.example.data.model.VideoItem
import com.example.data.model.VideoReaction
import com.example.data.model.WatchProgress

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val synopsis: String,
    val genre: String,
    val releaseYear: Int,
    val durationSeconds: Int,
    val requiredTier: String,
    val type: String,
    val streamUrl: String,
    val posterRes: Int,
    val backdropRes: Int,
    val accentHex: Long,
    val rating: String,
    val director: String,
    val castCsv: String,
    val isFeatured: Boolean,
    val isOriginal: Boolean,
    val isAwardWinner: Boolean,
    val qualityTag: String,
    val tagsCsv: String,
    val thumbnailUrl: String = ""
) {
    fun toDomain(): VideoItem = VideoItem(
        id = id,
        title = title,
        synopsis = synopsis,
        genre = genre,
        releaseYear = releaseYear,
        durationSeconds = durationSeconds,
        requiredTier = MembershipTier.fromName(requiredTier),
        type = ContentType.fromName(type),
        streamUrl = streamUrl,
        posterRes = CatalogSeed.resolveArtworkRes(id, posterRes),
        backdropRes = CatalogSeed.resolveArtworkRes(id, backdropRes),
        accentHex = accentHex,
        rating = rating,
        director = director,
        cast = castCsv.split("|").filter { it.isNotBlank() },
        isFeatured = isFeatured,
        isOriginal = isOriginal,
        isAwardWinner = isAwardWinner,
        qualityTag = qualityTag,
        tags = tagsCsv.split("|").filter { it.isNotBlank() },
        thumbnailUrl = thumbnailUrl
    )
}

@Entity(tableName = "episodes")
data class EpisodeEntity(
    @PrimaryKey val id: String,
    val seriesId: String,
    val episodeNumber: Int,
    val title: String,
    val durationSeconds: Int,
    val synopsis: String,
    val streamUrl: String
) {
    fun toDomain(): EpisodeItem = EpisodeItem(
        id = id,
        seriesId = seriesId,
        episodeNumber = episodeNumber,
        title = title,
        durationSeconds = durationSeconds,
        synopsis = synopsis,
        streamUrl = streamUrl
    )
}

@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey val videoId: String,
    val addedAt: Long
)

@Entity(tableName = "watch_progress")
data class WatchProgressEntity(
    @PrimaryKey val videoId: String,
    val positionMs: Long,
    val durationMs: Long,
    val lastWatchedAt: Long,
    val completed: Boolean
) {
    fun toDomain(): WatchProgress = WatchProgress(
        videoId = videoId,
        positionMs = positionMs,
        durationMs = durationMs,
        lastWatchedAt = lastWatchedAt,
        completed = completed
    )
}

@Entity(tableName = "member_profile")
data class MemberProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String,
    val activeTier: String,
    val billingCycle: String,
    val memberSince: Long
) {
    fun toDomain(): MemberProfile = MemberProfile(
        id = id,
        displayName = displayName,
        activeTier = MembershipTier.fromName(activeTier),
        billingCycle = BillingCycle.fromName(billingCycle),
        memberSince = memberSince
    )
}

@Entity(
    tableName = "accounts",
    indices = [Index(value = ["email"], unique = true)]
)
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val displayName: String,
    val email: String,
    val passwordHash: String,
    val role: String,
    val activeTier: String,
    val billingCycle: String,
    val createdAt: Long
) {
    fun toDomain(): UserAccount = UserAccount(
        id = id,
        displayName = displayName,
        email = email,
        role = AccountRole.fromName(role),
        activeTier = MembershipTier.fromName(activeTier),
        billingCycle = BillingCycle.fromName(billingCycle),
        createdAt = createdAt
    )
}

@Entity(tableName = "membership_plans")
data class MembershipPlanEntity(
    @PrimaryKey val tierName: String,
    val displayName: String,
    val monthlyPrice: String,
    val annualPrice: String,
    val tagline: String,
    val qualityLabel: String,
    val perksLines: String
) {
    fun toDomain(): MembershipPlan = MembershipPlan(
        tier = MembershipTier.fromName(tierName),
        displayName = displayName,
        monthlyPrice = monthlyPrice,
        annualPrice = annualPrice,
        tagline = tagline,
        qualityLabel = qualityLabel,
        perks = perksLines.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
    )

    companion object {
        fun fromDomain(plan: MembershipPlan): MembershipPlanEntity = MembershipPlanEntity(
            tierName = plan.tier.name,
            displayName = plan.displayName.trim(),
            monthlyPrice = plan.monthlyPrice.trim(),
            annualPrice = plan.annualPrice.trim(),
            tagline = plan.tagline.trim(),
            qualityLabel = plan.qualityLabel.trim(),
            perksLines = plan.perks.map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n")
        )
    }
}

@Entity(tableName = "payment_requests")
data class PaymentRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val accountId: Int?,
    val userName: String,
    val userEmail: String,
    val requestedTier: String,
    val billingCycle: String,
    val amountDisplay: String,
    val currencyCode: String,
    val upiRefId: String,
    val status: String,
    val createdAt: Long
) {
    fun toDomain(): PaymentRequest = PaymentRequest(
        id = id,
        accountId = accountId,
        userName = userName,
        userEmail = userEmail,
        requestedTier = MembershipTier.fromName(requestedTier),
        billingCycle = BillingCycle.fromName(billingCycle),
        amountDisplay = amountDisplay,
        currencyCode = currencyCode,
        upiRefId = upiRefId,
        status = PaymentRequestStatus.fromName(status),
        createdAt = createdAt
    )
}

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val sortOrder: Int,
    val isVisible: Boolean
) {
    fun toDomain(): CategoryItem = CategoryItem(
        id = id,
        name = name,
        description = description,
        sortOrder = sortOrder,
        isVisible = isVisible
    )

    companion object {
        fun fromDomain(item: CategoryItem): CategoryEntity = CategoryEntity(
            id = item.id,
            name = item.name.trim(),
            description = item.description.trim(),
            sortOrder = item.sortOrder,
            isVisible = item.isVisible
        )
    }
}

@Entity(tableName = "video_reactions")
data class VideoReactionEntity(
    @PrimaryKey val videoId: String,
    val likeCount: Int,
    val dislikeCount: Int,
    val isLiked: Boolean,
    val isDisliked: Boolean,
    val viewCount: Int = 0
) {
    fun toDomain(): VideoReaction = VideoReaction(
        videoId = videoId,
        likeCount = likeCount,
        dislikeCount = dislikeCount,
        isLiked = isLiked,
        isDisliked = isDisliked,
        viewCount = viewCount
    )
}

@Entity(tableName = "video_comments")
data class VideoCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val videoId: String,
    val authorName: String,
    val isAdmin: Boolean,
    val body: String,
    val likes: Int,
    val createdAt: Long
) {
    fun toDomain(): VideoComment = VideoComment(
        id = id,
        videoId = videoId,
        authorName = authorName,
        isAdmin = isAdmin,
        body = body,
        likes = likes,
        createdAt = createdAt
    )
}

@Entity(tableName = "video_downloads")
data class VideoDownloadEntity(
    @PrimaryKey val videoId: String,
    val localFilePath: String,
    val status: String,
    val downloadedBytes: Long,
    val totalBytes: Long,
    val errorMessage: String,
    val qualityLabel: String = "720p",
    val createdAt: Long
) {
    fun toDomain(): VideoDownload = VideoDownload(
        videoId = videoId,
        localFilePath = localFilePath,
        status = DownloadStatus.fromName(status),
        downloadedBytes = downloadedBytes,
        totalBytes = totalBytes,
        errorMessage = errorMessage,
        qualityLabel = qualityLabel,
        createdAt = createdAt
    )
}

@Entity(tableName = "download_history")
data class DownloadHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val videoId: String,
    val videoTitle: String,
    val genre: String,
    val qualityLabel: String,
    val sizeBytes: Long,
    val status: String,
    val message: String,
    val timestamp: Long
) {
    fun toDomain(): DownloadHistoryEntry = DownloadHistoryEntry(
        id = id,
        videoId = videoId,
        videoTitle = videoTitle,
        genre = genre,
        qualityLabel = qualityLabel,
        sizeBytes = sizeBytes,
        status = DownloadHistoryStatus.fromName(status),
        message = message,
        timestamp = timestamp
    )
}
