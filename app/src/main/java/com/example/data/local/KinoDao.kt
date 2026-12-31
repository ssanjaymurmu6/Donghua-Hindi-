package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KinoDao {
    @Query("SELECT * FROM videos ORDER BY isFeatured DESC, releaseYear DESC")
    fun observeAllVideos(): Flow<List<VideoEntity>>

    @Query("SELECT COUNT(*) FROM videos")
    suspend fun countVideos(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideos(videos: List<VideoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVideo(video: VideoEntity)

    @Query("DELETE FROM videos WHERE id = :videoId")
    suspend fun deleteVideoById(videoId: String)

    @Query("UPDATE videos SET isFeatured = 0")
    suspend fun clearFeaturedFlags()

    @Query("UPDATE videos SET isFeatured = 1 WHERE id = :videoId")
    suspend fun setFeatured(videoId: String)

    @Query("UPDATE videos SET requiredTier = :requiredTier WHERE id = :videoId")
    suspend fun updateVideoRequiredTier(videoId: String, requiredTier: String)

    @Query("SELECT * FROM episodes ORDER BY seriesId ASC, episodeNumber ASC")
    fun observeAllEpisodes(): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes WHERE seriesId = :seriesId ORDER BY episodeNumber ASC")
    fun observeEpisodes(seriesId: String): Flow<List<EpisodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodes(episodes: List<EpisodeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEpisode(episode: EpisodeEntity)

    @Query("DELETE FROM episodes WHERE id = :episodeId")
    suspend fun deleteEpisodeById(episodeId: String)

    @Query("DELETE FROM episodes WHERE seriesId = :seriesId")
    suspend fun deleteEpisodesBySeriesId(seriesId: String)

    @Query("SELECT videoId FROM watchlist ORDER BY addedAt DESC")
    fun observeWatchlistIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToWatchlist(entry: WatchlistEntity)

    @Query("DELETE FROM watchlist WHERE videoId = :videoId")
    suspend fun removeFromWatchlist(videoId: String)

    @Query("DELETE FROM watchlist")
    suspend fun clearAllWatchlist()

    @Query("SELECT * FROM watch_progress ORDER BY lastWatchedAt DESC")
    fun observeAllProgress(): Flow<List<WatchProgressEntity>>

    @Query("SELECT * FROM watch_progress WHERE videoId = :videoId LIMIT 1")
    suspend fun getProgress(videoId: String): WatchProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: WatchProgressEntity)

    @Query("DELETE FROM watch_progress WHERE videoId = :videoId")
    suspend fun deleteProgress(videoId: String)

    @Query("DELETE FROM watch_progress")
    suspend fun clearAllProgress()

    @Query("SELECT * FROM member_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<MemberProfileEntity?>

    @Query("SELECT * FROM member_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): MemberProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: MemberProfileEntity)

    @Query("SELECT * FROM accounts ORDER BY role ASC, createdAt DESC")
    fun observeAllAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE id = :id LIMIT 1")
    fun observeAccountById(id: Int): Flow<AccountEntity?>

    @Query("SELECT * FROM accounts WHERE id = :id LIMIT 1")
    suspend fun getAccountById(id: Int): AccountEntity?

    @Query("SELECT * FROM accounts WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getAccountByEmail(email: String): AccountEntity?

    @Query("SELECT COUNT(*) FROM accounts WHERE role = 'ADMIN'")
    fun observeAdminCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM accounts WHERE role = 'ADMIN'")
    suspend fun countAdmins(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: AccountEntity): Long

    @Query("UPDATE accounts SET activeTier = :tier, billingCycle = :cycle WHERE id = :accountId")
    suspend fun updateAccountTier(accountId: Int, tier: String, cycle: String)

    @Query("UPDATE accounts SET displayName = :name WHERE id = :accountId")
    suspend fun updateAccountName(accountId: Int, name: String)

    @Query(
        "UPDATE accounts SET displayName = :displayName, email = :email, role = :role, " +
            "activeTier = :activeTier, billingCycle = :billingCycle WHERE id = :accountId"
    )
    suspend fun updateAccountDetails(
        accountId: Int,
        displayName: String,
        email: String,
        role: String,
        activeTier: String,
        billingCycle: String
    )

    @Query("UPDATE accounts SET passwordHash = :passwordHash WHERE id = :accountId")
    suspend fun updateAccountPassword(accountId: Int, passwordHash: String)

    @Query("DELETE FROM accounts WHERE id = :accountId")
    suspend fun deleteAccountById(accountId: Int)

    @Query("SELECT * FROM membership_plans")
    fun observeAllPlans(): Flow<List<MembershipPlanEntity>>

    @Query("SELECT COUNT(*) FROM membership_plans")
    suspend fun countPlans(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(plans: List<MembershipPlanEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlan(plan: MembershipPlanEntity)

    @Query("SELECT * FROM payment_requests ORDER BY CASE WHEN status = 'PENDING' THEN 0 ELSE 1 END, createdAt DESC")
    fun observeAllPaymentRequests(): Flow<List<PaymentRequestEntity>>

    @Query("SELECT * FROM payment_requests WHERE id = :requestId LIMIT 1")
    suspend fun getPaymentRequestById(requestId: Int): PaymentRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentRequest(request: PaymentRequestEntity): Long

    @Query("UPDATE payment_requests SET status = :status WHERE id = :requestId")
    suspend fun updatePaymentRequestStatus(requestId: Int, status: String)

    @Query("DELETE FROM payment_requests WHERE id = :requestId")
    suspend fun deletePaymentRequestById(requestId: Int)

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    fun observeAllCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun countCategories(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: CategoryEntity)

    @Query("UPDATE categories SET isVisible = :isVisible WHERE id = :categoryId")
    suspend fun updateCategoryVisibility(categoryId: String, isVisible: Boolean)

    @Query("DELETE FROM categories WHERE id = :categoryId")
    suspend fun deleteCategoryById(categoryId: String)

    @Query("UPDATE videos SET genre = :newGenre WHERE LOWER(genre) = LOWER(:oldGenre)")
    suspend fun updateVideoGenre(oldGenre: String, newGenre: String)

    @Query("SELECT * FROM video_reactions")
    fun observeAllReactions(): Flow<List<VideoReactionEntity>>

    @Query("SELECT * FROM video_reactions WHERE videoId = :videoId LIMIT 1")
    suspend fun getReactionOnce(videoId: String): VideoReactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReaction(reaction: VideoReactionEntity)

    @Query("DELETE FROM video_reactions WHERE videoId = :videoId")
    suspend fun deleteReactionByVideoId(videoId: String)

    @Query("SELECT * FROM video_comments WHERE videoId = :videoId ORDER BY createdAt DESC")
    fun observeComments(videoId: String): Flow<List<VideoCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: VideoCommentEntity): Long

    @Query("UPDATE video_comments SET likes = likes + 1 WHERE id = :commentId")
    suspend fun incrementCommentLike(commentId: Int)

    @Query("DELETE FROM video_comments WHERE id = :commentId")
    suspend fun deleteCommentById(commentId: Int)

    @Query("DELETE FROM video_comments WHERE videoId = :videoId")
    suspend fun deleteCommentsByVideoId(videoId: String)

    @Query("SELECT * FROM video_downloads ORDER BY createdAt DESC")
    fun observeAllDownloads(): Flow<List<VideoDownloadEntity>>

    @Query("SELECT * FROM video_downloads WHERE videoId = :videoId LIMIT 1")
    suspend fun getDownloadOnce(videoId: String): VideoDownloadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownload(download: VideoDownloadEntity)

    @Query("DELETE FROM video_downloads WHERE videoId = :videoId")
    suspend fun deleteDownloadById(videoId: String)

    @Query("SELECT * FROM download_history ORDER BY timestamp DESC")
    fun observeDownloadHistory(): Flow<List<DownloadHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadHistory(entry: DownloadHistoryEntity): Long

    @Query("DELETE FROM download_history WHERE id = :id")
    suspend fun deleteDownloadHistoryById(id: Int)

    @Query("DELETE FROM download_history")
    suspend fun clearDownloadHistory()
}
