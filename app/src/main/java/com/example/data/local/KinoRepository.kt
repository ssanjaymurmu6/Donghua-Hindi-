package com.example.data.local

import android.util.Base64
import com.example.data.model.AccountRole
import com.example.data.model.BillingCycle
import com.example.data.model.CatalogSeed
import com.example.data.model.CategoryItem
import com.example.data.model.DownloadHistoryEntry
import com.example.data.model.DownloadQuality
import com.example.data.model.EpisodeItem
import com.example.data.model.MemberProfile
import com.example.data.model.MembershipPlan
import com.example.data.model.MembershipTier
import com.example.data.model.PaymentRequest
import com.example.data.model.PaymentRequestStatus
import com.example.data.model.PaymentSettings
import com.example.data.model.PlaybackPreferences
import com.example.data.model.SupportSettings
import com.example.data.model.UserAccount
import com.example.data.model.VideoComment
import com.example.data.model.VideoDownload
import com.example.data.model.VideoItem
import com.example.data.model.VideoQuality
import com.example.data.model.VideoReaction
import com.example.data.model.WatchProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.security.SecureRandom

@OptIn(ExperimentalCoroutinesApi::class)
class KinoRepository(
    private val dao: KinoDao,
    private val prefsStore: PreferencesStore,
    private val downloadManager: VideoDownloadManager
) {
    val videos: Flow<List<VideoItem>> = dao.observeAllVideos().map { list ->
        list.map { it.toDomain() }
    }

    val allEpisodes: Flow<List<EpisodeItem>> = dao.observeAllEpisodes().map { list ->
        list.map { it.toDomain() }
    }

    val watchlistIds: Flow<Set<String>> = dao.observeWatchlistIds().map { it.toSet() }

    val progressMap: Flow<Map<String, WatchProgress>> = dao.observeAllProgress().map { list ->
        list.associate { it.videoId to it.toDomain() }
    }

    val memberProfile: Flow<MemberProfile> = dao.observeProfile().map { entity ->
        entity?.toDomain() ?: CatalogSeed.defaultProfile.toDomain()
    }

    val playbackPreferences: Flow<PlaybackPreferences> = prefsStore.preferences

    val paymentSettings: Flow<PaymentSettings> = prefsStore.paymentSettings
    val supportSettings: Flow<SupportSettings> = prefsStore.supportSettings

    val paymentRequests: Flow<List<PaymentRequest>> = dao.observeAllPaymentRequests().map { list ->
        list.map { it.toDomain() }
    }

    val categories: Flow<List<CategoryItem>> = dao.observeAllCategories().map { list ->
        list.map { it.toDomain() }
    }

    val videoQuality: Flow<VideoQuality> = prefsStore.videoQuality

    val downloadQuality: Flow<DownloadQuality> = prefsStore.downloadQuality

    val captionsEnabled: Flow<Boolean> = prefsStore.captionsEnabled

    val captionsLanguage: Flow<String> = prefsStore.captionsLanguage

    val appLanguage: Flow<String> = prefsStore.appLanguage

    val videoReactions: Flow<Map<String, VideoReaction>> = dao.observeAllReactions().map { list ->
        list.associate { it.videoId to it.toDomain() }
    }

    val downloads: Flow<Map<String, VideoDownload>> = dao.observeAllDownloads().map { list ->
        list.associate { it.videoId to it.toDomain() }
    }

    val downloadHistory: Flow<List<DownloadHistoryEntry>> = dao.observeDownloadHistory().map { list ->
        list.map { it.toDomain() }
    }

    fun observeComments(videoId: String): Flow<List<VideoComment>> =
        dao.observeComments(videoId).map { list -> list.map { it.toDomain() } }

    val allAccounts: Flow<List<UserAccount>> = dao.observeAllAccounts().map { list ->
        list.map { it.toDomain() }
    }

    val hasAdminAccount: Flow<Boolean> = dao.observeAdminCount().map { it > 0 }

    val currentAccount: Flow<UserAccount?> = prefsStore.loggedInAccountId.flatMapLatest { id ->
        if (id == null) {
            flowOf(null)
        } else {
            dao.observeAccountById(id).map { it?.toDomain() }
        }
    }

    val sessionState: Flow<AccountSessionState> = prefsStore.loggedInAccountId.flatMapLatest { id ->
        if (id == null) {
            flowOf(AccountSessionState.SignedOut)
        } else {
            dao.observeAccountById(id).map { entity ->
                if (entity != null) {
                    AccountSessionState.SignedIn(entity.toDomain())
                } else {
                    AccountSessionState.SignedOut
                }
            }
        }
    }

    val membershipPlans: Flow<List<MembershipPlan>> = dao.observeAllPlans().map { list ->
        if (list.isEmpty()) {
            MembershipTier.entries.map { MembershipPlan.fromDefault(it) }
        } else {
            val mapped = list.associate { it.tierName to it.toDomain() }
            MembershipTier.entries.map { tier ->
                mapped[tier.name] ?: MembershipPlan.fromDefault(tier)
            }
        }
    }

    fun observeEpisodes(seriesId: String): Flow<List<EpisodeItem>> =
        dao.observeEpisodes(seriesId).map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded() {
        val currentVersion = prefsStore.getSeedVersion()
        if (currentVersion < CURRENT_SEED_VERSION || dao.countVideos() == 0) {
            dao.insertVideos(CatalogSeed.videos)
            dao.insertEpisodes(CatalogSeed.episodes)
            prefsStore.setSeedVersion(CURRENT_SEED_VERSION)
        }
        if (dao.countPlans() == 0) {
            dao.insertPlans(CatalogSeed.defaultPlans)
            prefsStore.setPlansCurrencyVersion(CURRENT_PLANS_CURRENCY_VERSION)
        } else if (prefsStore.getPlansCurrencyVersion() < CURRENT_PLANS_CURRENCY_VERSION) {
            // Migrate untouched legacy USD defaults to INR while preserving any custom admin edits
            val existing = dao.observeAllPlans().first()
            existing.forEach { entity ->
                val tier = MembershipTier.fromName(entity.tierName)
                val isLegacyUsd = when (tier) {
                    MembershipTier.FREE -> entity.monthlyPrice == "$0"
                    MembershipTier.PLUS -> entity.monthlyPrice == "$9.99" || entity.annualPrice == "$95"
                    MembershipTier.PREMIER -> entity.monthlyPrice == "$14.99" || entity.annualPrice == "$144"
                }
                if (isLegacyUsd) {
                    dao.upsertPlan(
                        entity.copy(
                            monthlyPrice = tier.monthlyPrice,
                            annualPrice = tier.annualPrice
                        )
                    )
                }
            }
            prefsStore.setPlansCurrencyVersion(CURRENT_PLANS_CURRENCY_VERSION)
        }
        if (dao.countCategories() == 0) {
            dao.insertCategories(CatalogSeed.defaultCategories)
        }
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(CatalogSeed.defaultProfile)
        }
    }

    suspend fun toggleWatchlist(videoId: String, currentlySaved: Boolean) {
        if (currentlySaved) {
            dao.removeFromWatchlist(videoId)
        } else {
            dao.addToWatchlist(WatchlistEntity(videoId = videoId, addedAt = System.currentTimeMillis()))
        }
    }

    suspend fun saveProgress(videoId: String, positionMs: Long, durationMs: Long) {
        val safeDuration = durationMs.coerceAtLeast(1L)
        val clampedPos = positionMs.coerceIn(0L, safeDuration)
        val completed = clampedPos.toFloat() / safeDuration.toFloat() >= 0.92f
        dao.upsertProgress(
            WatchProgressEntity(
                videoId = videoId,
                positionMs = if (completed) safeDuration else clampedPos,
                durationMs = safeDuration,
                lastWatchedAt = System.currentTimeMillis(),
                completed = completed
            )
        )
    }

    suspend fun touchWatchHistory(videoId: String, durationSeconds: Int) {
        val existing = dao.getProgress(videoId)
        val fallbackDuration = (durationSeconds * 1000L).coerceAtLeast(1_000L)
        val now = System.currentTimeMillis()
        dao.upsertProgress(
            existing?.copy(lastWatchedAt = now)
                ?: WatchProgressEntity(
                    videoId = videoId,
                    positionMs = 0L,
                    durationMs = fallbackDuration,
                    lastWatchedAt = now,
                    completed = false
                )
        )
    }

    suspend fun clearProgress(videoId: String) {
        dao.deleteProgress(videoId)
    }

    suspend fun updateMembershipTier(tier: MembershipTier, cycle: BillingCycle) {
        val signedInId = prefsStore.loggedInAccountId.first() ?: return
        val account = dao.getAccountById(signedInId) ?: return
        dao.updateAccountTier(signedInId, tier.name, cycle.name)
        dao.upsertProfile(
            MemberProfileEntity(
                id = 1,
                displayName = account.displayName,
                activeTier = tier.name,
                billingCycle = cycle.name,
                memberSince = account.createdAt
            )
        )
    }

    suspend fun updateDisplayName(name: String) {
        val clean = name.trim().take(32)
        if (clean.isEmpty()) return
        val current = dao.getProfileOnce() ?: CatalogSeed.defaultProfile
        dao.upsertProfile(current.copy(displayName = clean))
        val signedInId = prefsStore.loggedInAccountId.first()
        if (signedInId != null) {
            dao.updateAccountName(signedInId, clean)
        }
    }

    suspend fun updateOwnAccount(
        displayName: String,
        newEmail: String,
        currentPassword: String,
        newPassword: String?
    ): Result<UserAccount> = runCatching {
        val accountId = prefsStore.loggedInAccountId.first()
            ?: throw IllegalStateException("Please sign in to edit email or password.")
        val existing = dao.getAccountById(accountId)
            ?: throw IllegalStateException("Account not found.")
        val cleanName = displayName.trim().take(32)
        val cleanEmail = newEmail.trim().lowercase()
        if (cleanName.length < 2) {
            throw IllegalArgumentException("Display name must be at least 2 characters.")
        }
        val emailChanged = !cleanEmail.equals(existing.email, ignoreCase = true)
        val cleanNewPassword = newPassword?.takeIf { it.isNotEmpty() }
        val wantsSensitiveChange = emailChanged || cleanNewPassword != null

        if (wantsSensitiveChange) {
            if (currentPassword.isBlank()) {
                throw IllegalArgumentException("Enter your current password to change email or password.")
            }
            val passwordValid = withContext(Dispatchers.Default) {
                PasswordHasher.verify(currentPassword, existing.passwordHash)
            }
            if (!passwordValid) {
                throw IllegalArgumentException("Current password is incorrect.")
            }
        }

        if (emailChanged) {
            val conflict = dao.getAccountByEmail(cleanEmail)
            if (conflict != null && conflict.id != accountId) {
                throw IllegalArgumentException("Another account already uses this email.")
            }
        }

        val role = AccountRole.fromName(existing.role)
        if (cleanNewPassword != null) {
            val minLen = if (role == AccountRole.ADMIN) 8 else 6
            if (cleanNewPassword.length < minLen) {
                throw IllegalArgumentException("New password must be at least $minLen characters.")
            }
            val newHash = withContext(Dispatchers.Default) {
                PasswordHasher.hash(cleanNewPassword)
            }
            dao.updateAccountPassword(accountId, newHash)
        }

        dao.updateAccountDetails(
            accountId = accountId,
            displayName = cleanName,
            email = cleanEmail,
            role = existing.role,
            activeTier = existing.activeTier,
            billingCycle = existing.billingCycle
        )

        val currentProfile = dao.getProfileOnce() ?: CatalogSeed.defaultProfile
        dao.upsertProfile(currentProfile.copy(displayName = cleanName))

        dao.getAccountById(accountId)!!.toDomain()
    }

    // --- Local Auth (Salted PBKDF2-HMAC) ---

    suspend fun signUpUser(displayName: String, email: String, password: String): Result<UserAccount> =
        registerAccount(
            displayName = displayName,
            email = email,
            password = password,
            role = AccountRole.USER,
            defaultTier = MembershipTier.FREE
        )

    suspend fun setupAdmin(displayName: String, email: String, password: String): Result<UserAccount> {
        if (dao.countAdmins() > 0) {
            return Result.failure(IllegalStateException("An admin account is already configured on this device."))
        }
        return registerAccount(
            displayName = displayName,
            email = email,
            password = password,
            role = AccountRole.ADMIN,
            defaultTier = MembershipTier.PREMIER
        )
    }

    private suspend fun registerAccount(
        displayName: String,
        email: String,
        password: String,
        role: AccountRole,
        defaultTier: MembershipTier
    ): Result<UserAccount> = runCatching {
        val cleanName = displayName.trim()
        val cleanEmail = email.trim().lowercase()
        val existing = dao.getAccountByEmail(cleanEmail)
        if (existing != null) {
            throw IllegalArgumentException("An account with this email already exists.")
        }
        val passwordHash = withContext(Dispatchers.Default) {
            PasswordHasher.hash(password)
        }
        val now = System.currentTimeMillis()
        val entity = AccountEntity(
            displayName = cleanName,
            email = cleanEmail,
            passwordHash = passwordHash,
            role = role.name,
            activeTier = defaultTier.name,
            billingCycle = BillingCycle.MONTHLY.name,
            createdAt = now
        )
        val newId = dao.insertAccount(entity).toInt()
        val saved = entity.copy(id = newId)
        activateSession(saved)
        saved.toDomain()
    }

    suspend fun loginUser(email: String, password: String): Result<UserAccount> =
        verifyLogin(email = email, password = password, requireAdmin = false)

    suspend fun loginAdmin(email: String, password: String): Result<UserAccount> =
        verifyLogin(email = email, password = password, requireAdmin = true)

    private suspend fun verifyLogin(
        email: String,
        password: String,
        requireAdmin: Boolean
    ): Result<UserAccount> = runCatching {
        val cleanEmail = email.trim().lowercase()
        val account = dao.getAccountByEmail(cleanEmail)
            ?: throw IllegalArgumentException("Invalid email or password.")
        val valid = withContext(Dispatchers.Default) {
            PasswordHasher.verify(password, account.passwordHash)
        }
        if (!valid) {
            throw IllegalArgumentException("Invalid email or password.")
        }
        if (requireAdmin && AccountRole.fromName(account.role) != AccountRole.ADMIN) {
            throw SecurityException("This account does not have Admin access.")
        }
        activateSession(account)
        account.toDomain()
    }

    private suspend fun activateSession(account: AccountEntity) {
        prefsStore.setLoggedInAccountId(account.id)
        dao.upsertProfile(
            MemberProfileEntity(
                id = 1,
                displayName = account.displayName,
                activeTier = account.activeTier,
                billingCycle = account.billingCycle,
                memberSince = account.createdAt
            )
        )
    }

    val verifiedEmails: Flow<Set<String>> = prefsStore.verifiedEmails

    suspend fun markEmailVerified(email: String) {
        prefsStore.markEmailVerified(email)
    }

    suspend fun signInOrCreateWithGoogle(
        email: String,
        displayName: String
    ): Result<Pair<UserAccount, Boolean>> = runCatching {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            throw IllegalArgumentException("Google did not return a valid email address.")
        }
        val cleanName = displayName.trim().take(32).ifBlank {
            cleanEmail.substringBefore("@").ifBlank { "Member" }
        }
        prefsStore.markEmailVerified(cleanEmail)
        val existing = dao.getAccountByEmail(cleanEmail)
        if (existing != null) {
            activateSession(existing)
            existing.toDomain() to false
        } else {
            val randomBytes = ByteArray(32)
            SecureRandom().nextBytes(randomBytes)
            val generatedSecret = Base64.encodeToString(randomBytes, Base64.NO_WRAP)
            val passwordHash = withContext(Dispatchers.Default) {
                PasswordHasher.hash(generatedSecret)
            }
            val now = System.currentTimeMillis()
            val entity = AccountEntity(
                displayName = cleanName,
                email = cleanEmail,
                passwordHash = passwordHash,
                role = AccountRole.USER.name,
                activeTier = MembershipTier.FREE.name,
                billingCycle = BillingCycle.MONTHLY.name,
                createdAt = now
            )
            val newId = dao.insertAccount(entity).toInt()
            val saved = entity.copy(id = newId)
            activateSession(saved)
            saved.toDomain() to true
        }
    }

    suspend fun logout() {
        prefsStore.setLoggedInAccountId(null)
        dao.upsertProfile(
            MemberProfileEntity(
                id = 1,
                displayName = "",
                activeTier = MembershipTier.FREE.name,
                billingCycle = BillingCycle.MONTHLY.name,
                memberSince = 0L
            )
        )
    }

    // --- Admin Panel CRUD operations ---

    suspend fun saveVideo(video: VideoEntity) {
        if (video.isFeatured) {
            dao.clearFeaturedFlags()
        }
        dao.upsertVideo(video)
    }

    suspend fun setFeaturedHero(videoId: String) {
        dao.clearFeaturedFlags()
        dao.setFeatured(videoId)
    }

    suspend fun deleteVideo(videoId: String) {
        downloadManager.cancelAndDelete(videoId)
        dao.deleteVideoById(videoId)
        dao.deleteEpisodesBySeriesId(videoId)
        dao.removeFromWatchlist(videoId)
        dao.deleteProgress(videoId)
        dao.deleteReactionByVideoId(videoId)
        dao.deleteCommentsByVideoId(videoId)
    }

    fun startVideoDownload(
        video: VideoItem,
        quality: DownloadQuality,
        onComplete: (Boolean, String) -> Unit
    ) {
        downloadManager.startDownload(video, quality, onComplete)
    }

    fun cancelOrDeleteDownload(videoId: String, videoTitle: String? = null, genre: String = "") {
        downloadManager.cancelAndDelete(videoId, videoTitle, genre)
    }

    suspend fun deleteDownloadHistoryEntry(id: Int) {
        dao.deleteDownloadHistoryById(id)
    }

    suspend fun clearDownloadHistory() {
        dao.clearDownloadHistory()
    }

    suspend fun saveEpisode(episode: EpisodeEntity) {
        dao.upsertEpisode(episode)
    }

    suspend fun deleteEpisode(episodeId: String) {
        dao.deleteEpisodeById(episodeId)
    }

    suspend fun updateVideoRequiredTier(videoId: String, tier: MembershipTier) {
        dao.updateVideoRequiredTier(videoId, tier.name)
    }

    suspend fun saveMembershipPlan(plan: MembershipPlan) {
        dao.upsertPlan(MembershipPlanEntity.fromDomain(plan))
    }

    suspend fun resetMembershipPlans() {
        dao.insertPlans(CatalogSeed.defaultPlans)
        prefsStore.setPlansCurrencyVersion(CURRENT_PLANS_CURRENCY_VERSION)
    }

    suspend fun savePaymentSettings(settings: PaymentSettings) {
        prefsStore.savePaymentSettings(settings)
    }

    suspend fun saveSupportSettings(settings: SupportSettings) {
        prefsStore.saveSupportSettings(settings)
    }

    suspend fun submitPaymentRequest(
        account: UserAccount?,
        profile: MemberProfile,
        tier: MembershipTier,
        cycle: BillingCycle,
        amountDisplay: String,
        currencyCode: String,
        upiRefId: String,
        autoApprove: Boolean
    ) {
        val status = if (autoApprove) PaymentRequestStatus.APPROVED else PaymentRequestStatus.PENDING
        val cleanRef = upiRefId.trim().ifEmpty { "UPI-${System.currentTimeMillis().toString().takeLast(6)}" }
        dao.insertPaymentRequest(
            PaymentRequestEntity(
                accountId = account?.id,
                userName = account?.displayName ?: profile.displayName,
                userEmail = account?.email ?: "guest@local.device",
                requestedTier = tier.name,
                billingCycle = cycle.name,
                amountDisplay = amountDisplay,
                currencyCode = currencyCode,
                upiRefId = cleanRef,
                status = status.name,
                createdAt = System.currentTimeMillis()
            )
        )
        if (autoApprove) {
            updateMembershipTier(tier, cycle)
        }
    }

    suspend fun approvePaymentRequest(requestId: Int) {
        val req = dao.getPaymentRequestById(requestId) ?: return
        dao.updatePaymentRequestStatus(requestId, PaymentRequestStatus.APPROVED.name)
        val tier = MembershipTier.fromName(req.requestedTier)
        val cycle = BillingCycle.fromName(req.billingCycle)
        val accountId = req.accountId
        if (accountId != null) {
            dao.updateAccountTier(accountId, tier.name, cycle.name)
        }
        val signedInId = prefsStore.loggedInAccountId.first()
        if (accountId != null && signedInId == accountId) {
            val currentProfile = dao.getProfileOnce() ?: CatalogSeed.defaultProfile
            dao.upsertProfile(
                currentProfile.copy(
                    activeTier = tier.name,
                    billingCycle = cycle.name
                )
            )
        }
    }

    suspend fun rejectPaymentRequest(requestId: Int) {
        dao.updatePaymentRequestStatus(requestId, PaymentRequestStatus.REJECTED.name)
    }

    suspend fun deletePaymentRequest(requestId: Int) {
        dao.deletePaymentRequestById(requestId)
    }

    suspend fun recordManualPayment(
        accountId: Int?,
        userName: String,
        userEmail: String,
        tier: MembershipTier,
        cycle: BillingCycle,
        amountDisplay: String,
        currencyCode: String,
        referenceId: String,
        status: PaymentRequestStatus,
        applyMembership: Boolean
    ) {
        val cleanRef = referenceId.trim().ifEmpty {
            "MANUAL-${System.currentTimeMillis().toString().takeLast(6)}"
        }
        dao.insertPaymentRequest(
            PaymentRequestEntity(
                accountId = accountId,
                userName = userName.trim(),
                userEmail = userEmail.trim().lowercase().ifEmpty { "member@donghuahindi.local" },
                requestedTier = tier.name,
                billingCycle = cycle.name,
                amountDisplay = amountDisplay.trim(),
                currencyCode = currencyCode,
                upiRefId = cleanRef,
                status = status.name,
                createdAt = System.currentTimeMillis()
            )
        )
        if (applyMembership && status == PaymentRequestStatus.APPROVED) {
            if (accountId != null) {
                dao.updateAccountTier(accountId, tier.name, cycle.name)
            }
            val signedInId = prefsStore.loggedInAccountId.first()
            if (accountId != null && signedInId == accountId) {
                val currentProfile = dao.getProfileOnce() ?: CatalogSeed.defaultProfile
                dao.upsertProfile(
                    currentProfile.copy(
                        activeTier = tier.name,
                        billingCycle = cycle.name
                    )
                )
            }
        }
    }

    suspend fun updateAccountTierByAdmin(accountId: Int, tier: MembershipTier) {
        val account = dao.getAccountById(accountId) ?: return
        dao.updateAccountTier(accountId, tier.name, account.billingCycle)
        val signedInId = prefsStore.loggedInAccountId.first()
        if (signedInId == accountId) {
            val currentProfile = dao.getProfileOnce() ?: CatalogSeed.defaultProfile
            dao.upsertProfile(currentProfile.copy(activeTier = tier.name))
        }
    }

    suspend fun updateAccountByAdmin(
        accountId: Int,
        displayName: String,
        email: String,
        role: AccountRole,
        activeTier: MembershipTier,
        billingCycle: BillingCycle,
        newPassword: String?
    ): Result<Unit> = runCatching {
        val existing = dao.getAccountById(accountId)
            ?: throw IllegalStateException("Account not found.")
        val cleanName = displayName.trim().take(32)
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) {
            throw IllegalArgumentException("Display name must be at least 2 characters.")
        }
        val conflict = dao.getAccountByEmail(cleanEmail)
        if (conflict != null && conflict.id != accountId) {
            throw IllegalArgumentException("Another account already uses this email.")
        }
        val currentRole = AccountRole.fromName(existing.role)
        if (currentRole == AccountRole.ADMIN && role != AccountRole.ADMIN && dao.countAdmins() <= 1) {
            throw IllegalStateException("Cannot demote the only Admin account.")
        }
        val cleanPassword = newPassword?.takeIf { it.isNotEmpty() }
        if (cleanPassword != null) {
            val minLen = if (role == AccountRole.ADMIN) 8 else 6
            if (cleanPassword.length < minLen) {
                throw IllegalArgumentException("Password must be at least $minLen characters.")
            }
            val newHash = withContext(Dispatchers.Default) {
                PasswordHasher.hash(cleanPassword)
            }
            dao.updateAccountPassword(accountId, newHash)
        }
        dao.updateAccountDetails(
            accountId = accountId,
            displayName = cleanName,
            email = cleanEmail,
            role = role.name,
            activeTier = activeTier.name,
            billingCycle = billingCycle.name
        )
        val signedInId = prefsStore.loggedInAccountId.first()
        if (signedInId == accountId) {
            val currentProfile = dao.getProfileOnce() ?: CatalogSeed.defaultProfile
            dao.upsertProfile(
                currentProfile.copy(
                    displayName = cleanName,
                    activeTier = activeTier.name,
                    billingCycle = billingCycle.name
                )
            )
        }
    }

    suspend fun deleteAccountByAdmin(accountId: Int): Result<Unit> = runCatching {
        val target = dao.getAccountById(accountId) ?: return@runCatching
        if (AccountRole.fromName(target.role) == AccountRole.ADMIN && dao.countAdmins() <= 1) {
            throw IllegalStateException("Cannot delete the only Admin account.")
        }
        dao.deleteAccountById(accountId)
        val signedInId = prefsStore.loggedInAccountId.first()
        if (signedInId == accountId) {
            prefsStore.setLoggedInAccountId(null)
        }
    }

    suspend fun clearAllProgress() {
        dao.clearAllProgress()
    }

    suspend fun clearAllWatchlist() {
        dao.clearAllWatchlist()
    }

    suspend fun restoreDefaultCatalog() {
        dao.insertVideos(CatalogSeed.videos)
        dao.insertEpisodes(CatalogSeed.episodes)
        prefsStore.setSeedVersion(CURRENT_SEED_VERSION)
    }

    suspend fun saveCategory(category: CategoryItem, previousName: String? = null): Result<Unit> = runCatching {
        val cleanName = category.name.trim()
        if (cleanName.isEmpty()) {
            throw IllegalArgumentException("Category name is required.")
        }
        val existingList = dao.observeAllCategories().first()
        val duplicate = existingList.firstOrNull {
            it.id != category.id && it.name.equals(cleanName, ignoreCase = true)
        }
        if (duplicate != null) {
            throw IllegalArgumentException("A category named \"${duplicate.name}\" already exists.")
        }
        dao.upsertCategory(CategoryEntity.fromDomain(category.copy(name = cleanName)))
        if (!previousName.isNullOrBlank() && !previousName.equals(cleanName, ignoreCase = true)) {
            dao.updateVideoGenre(previousName.trim(), cleanName)
        }
    }

    suspend fun toggleCategoryVisibility(categoryId: String, isVisible: Boolean) {
        dao.updateCategoryVisibility(categoryId, isVisible)
    }

    suspend fun moveCategoryOrder(categoryId: String, moveUp: Boolean) {
        val ordered = dao.observeAllCategories().first().toMutableList()
        val index = ordered.indexOfFirst { it.id == categoryId }
        if (index == -1) return
        val targetIndex = if (moveUp) index - 1 else index + 1
        if (targetIndex !in ordered.indices) return
        val moved = ordered.removeAt(index)
        ordered.add(targetIndex, moved)
        ordered.forEachIndexed { idx, entity ->
            if (entity.sortOrder != idx) {
                dao.upsertCategory(entity.copy(sortOrder = idx))
            }
        }
    }

    suspend fun deleteCategory(categoryId: String) {
        dao.deleteCategoryById(categoryId)
    }

    suspend fun restoreDefaultCategories() {
        dao.insertCategories(CatalogSeed.defaultCategories)
    }

    suspend fun setAutoplayNext(enabled: Boolean) = prefsStore.setAutoplayNext(enabled)
    suspend fun setShowHdBadge(enabled: Boolean) = prefsStore.setShowHdBadge(enabled)
    suspend fun setShowPreviewCountdown(enabled: Boolean) = prefsStore.setShowPreviewCountdown(enabled)

    suspend fun setVideoQuality(quality: VideoQuality) = prefsStore.setVideoQuality(quality)

    suspend fun setDownloadQuality(quality: DownloadQuality) = prefsStore.setDownloadQuality(quality)

    suspend fun setCaptionsEnabled(enabled: Boolean) = prefsStore.setCaptionsEnabled(enabled)

    suspend fun setCaptionsLanguage(languageCode: String) = prefsStore.setCaptionsLanguage(languageCode)

    suspend fun setAppLanguage(languageCode: String) = prefsStore.setAppLanguage(languageCode)

    suspend fun recordVideoView(videoId: String) {
        val current = dao.getReactionOnce(videoId) ?: VideoReactionEntity(
            videoId = videoId,
            likeCount = 0,
            dislikeCount = 0,
            isLiked = false,
            isDisliked = false,
            viewCount = 0
        )
        dao.upsertReaction(current.copy(viewCount = current.viewCount + 1))
    }

    suspend fun toggleVideoLike(videoId: String) {
        val current = dao.getReactionOnce(videoId) ?: VideoReactionEntity(
            videoId = videoId,
            likeCount = 0,
            dislikeCount = 0,
            isLiked = false,
            isDisliked = false
        )
        val nextLiked = !current.isLiked
        val nextLikes = (current.likeCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
        val nextDislikes = if (nextLiked && current.isDisliked) {
            (current.dislikeCount - 1).coerceAtLeast(0)
        } else {
            current.dislikeCount
        }
        dao.upsertReaction(
            current.copy(
                likeCount = nextLikes,
                dislikeCount = nextDislikes,
                isLiked = nextLiked,
                isDisliked = if (nextLiked) false else current.isDisliked
            )
        )
    }

    suspend fun toggleVideoDislike(videoId: String) {
        val current = dao.getReactionOnce(videoId) ?: VideoReactionEntity(
            videoId = videoId,
            likeCount = 0,
            dislikeCount = 0,
            isLiked = false,
            isDisliked = false
        )
        val nextDisliked = !current.isDisliked
        val nextDislikes = (current.dislikeCount + if (nextDisliked) 1 else -1).coerceAtLeast(0)
        val nextLikes = if (nextDisliked && current.isLiked) {
            (current.likeCount - 1).coerceAtLeast(0)
        } else {
            current.likeCount
        }
        dao.upsertReaction(
            current.copy(
                likeCount = nextLikes,
                dislikeCount = nextDislikes,
                isLiked = if (nextDisliked) false else current.isLiked,
                isDisliked = nextDisliked
            )
        )
    }

    suspend fun addComment(videoId: String, authorName: String, isAdmin: Boolean, body: String) {
        val cleanBody = body.trim().take(400)
        if (cleanBody.isEmpty()) return
        dao.insertComment(
            VideoCommentEntity(
                videoId = videoId,
                authorName = authorName.trim().ifEmpty { "Viewer" },
                isAdmin = isAdmin,
                body = cleanBody,
                likes = 0,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun likeComment(commentId: Int) {
        dao.incrementCommentLike(commentId)
    }

    suspend fun deleteComment(commentId: Int) {
        dao.deleteCommentById(commentId)
    }

    companion object {
        const val PREVIEW_LIMIT_MS = 15_000L
        private const val CURRENT_SEED_VERSION = 3
        private const val CURRENT_PLANS_CURRENCY_VERSION = 1

        fun canPlayFull(activeTier: MembershipTier, video: VideoItem): Boolean =
            activeTier.rank >= video.requiredTier.rank
    }
}

sealed interface AccountSessionState {
    data object Loading : AccountSessionState
    data object SignedOut : AccountSessionState
    data class SignedIn(val account: UserAccount) : AccountSessionState
}
