package com.example.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import java.io.File
import com.example.data.ai.CuratorAiService
import com.example.data.local.AccountSessionState
import com.example.data.local.EpisodeEntity
import com.example.data.local.KinoRepository
import android.util.Patterns
import com.example.data.local.VideoEntity
import com.example.data.model.AccountRole
import com.example.data.model.AiCuratorState
import com.example.data.model.AuthMode
import com.example.data.model.BillingCycle
import com.example.data.model.CatalogSeed
import com.example.data.model.CategoryItem
import com.example.data.model.ContentType
import com.example.data.model.DownloadHistoryEntry
import com.example.data.model.DownloadQuality
import com.example.data.model.DownloadStatus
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "KinoViewModel"

enum class KinoTab {
    HOME,
    DISCOVER,
    LIBRARY,
    DOWNLOADS,
    PROFILE
}

data class ActivePlaybackSession(
    val video: VideoItem,
    val episode: EpisodeItem? = null,
    val streamUrl: String,
    val startPositionMs: Long,
    val isPreviewOnly: Boolean,
    val isOfflinePlayback: Boolean = false
)

data class KinoUiState(
    val isLoading: Boolean = true,
    val videos: List<VideoItem> = emptyList(),
    val watchlistIds: Set<String> = emptySet(),
    val progressMap: Map<String, WatchProgress> = emptyMap(),
    val profile: MemberProfile = CatalogSeed.defaultProfile.toDomain(),
    val preferences: PlaybackPreferences = PlaybackPreferences(),
    val currentTab: KinoTab = KinoTab.HOME,
    val selectedVideoId: String? = null,
    val activePlayback: ActivePlaybackSession? = null,
    val showUpgradeSheet: Boolean = false,
    val upgradeHighlightTier: MembershipTier? = null,
    val showAdminPanel: Boolean = false,
    val searchQuery: String = "",
    val selectedGenre: String = "All",
    val selectedHomeCategory: String = "All",
    val categories: List<CategoryItem> = emptyList(),
    val curatorPrompt: String = ""
) {
    val featuredVideo: VideoItem?
        get() = videos.firstOrNull { it.isFeatured } ?: videos.firstOrNull()

    val continueWatching: List<Pair<VideoItem, WatchProgress>>
        get() = progressMap.values
            .filter { !it.completed && it.positionMs > 1500L }
            .sortedByDescending { it.lastWatchedAt }
            .mapNotNull { progress ->
                videos.firstOrNull { it.id == progress.videoId }?.let { it to progress }
            }

    val watchHistory: List<Pair<VideoItem, WatchProgress>>
        get() = progressMap.values
            .sortedByDescending { it.lastWatchedAt }
            .mapNotNull { progress ->
                videos.firstOrNull { it.id == progress.videoId }?.let { it to progress }
            }

    val watchlistVideos: List<VideoItem>
        get() = videos.filter { it.id in watchlistIds }

    val completedCount: Int
        get() = progressMap.values.count { it.completed }

    val totalMinutesWatched: Int
        get() = (progressMap.values.sumOf { it.positionMs } / 60_000L).toInt()

    val selectedVideo: VideoItem?
        get() = selectedVideoId?.let { id -> videos.firstOrNull { it.id == id } }

    val visibleCategories: List<CategoryItem>
        get() = categories.filter { it.isVisible }

    val genres: List<String>
        get() {
            val orderedVisible = visibleCategories.map { it.name }
            val hiddenNamesLower = categories.filter { !it.isVisible }.map { it.name.lowercase() }.toSet()
            val extraFromVideos = videos.map { it.genre }.distinct().filter { videoGenre ->
                val lower = videoGenre.lowercase()
                orderedVisible.none { it.equals(videoGenre, ignoreCase = true) } && lower !in hiddenNamesLower
            }.sorted()
            return listOf("All") + orderedVisible + extraFromVideos
        }

    val filteredDiscoverVideos: List<VideoItem>
        get() = videos.filter { video ->
            val genreMatch = selectedGenre == "All" || video.genre.equals(selectedGenre, ignoreCase = true)
            val q = searchQuery.trim()
            val queryMatch = q.isEmpty() ||
                video.title.contains(q, ignoreCase = true) ||
                video.director.contains(q, ignoreCase = true) ||
                video.genre.contains(q, ignoreCase = true) ||
                video.synopsis.contains(q, ignoreCase = true) ||
                video.type.label.contains(q, ignoreCase = true) ||
                video.cast.any { it.contains(q, ignoreCase = true) } ||
                video.tags.any { it.contains(q, ignoreCase = true) }
            genreMatch && queryMatch
        }

    fun isUnlocked(video: VideoItem): Boolean =
        KinoRepository.canPlayFull(profile.activeTier, video)
}

@OptIn(ExperimentalCoroutinesApi::class)
class KinoViewModel(
    private val repository: KinoRepository,
    private val curatorAiService: CuratorAiService
) : ViewModel() {

    private val _currentTab = MutableStateFlow(KinoTab.HOME)
    private val _selectedVideoId = MutableStateFlow<String?>(null)
    private val _activePlayback = MutableStateFlow<ActivePlaybackSession?>(null)
    private val _showUpgradeSheet = MutableStateFlow(false)
    private val _upgradeHighlightTier = MutableStateFlow<MembershipTier?>(null)
    private val _showAdminPanel = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedGenre = MutableStateFlow("All")
    private val _selectedHomeCategory = MutableStateFlow("All")
    private val _curatorPrompt = MutableStateFlow("")
    private val _curatorState = MutableStateFlow<AiCuratorState>(AiCuratorState.Idle)
    val curatorState: StateFlow<AiCuratorState> = _curatorState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _authMode = MutableStateFlow<AuthMode?>(null)
    val authMode: StateFlow<AuthMode?> = _authMode.asStateFlow()

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _discoverSearchFocusTrigger = MutableStateFlow(0)
    val discoverSearchFocusTrigger: StateFlow<Int> = _discoverSearchFocusTrigger.asStateFlow()

    val sessionState: StateFlow<AccountSessionState> = repository.sessionState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AccountSessionState.Loading)

    val currentAccount: StateFlow<UserAccount?> = repository.currentAccount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val hasAdminAccount: StateFlow<Boolean> = repository.hasAdminAccount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val allAccounts: StateFlow<List<UserAccount>> = repository.allAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val membershipPlans: StateFlow<List<MembershipPlan>> = repository.membershipPlans
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            MembershipTier.entries.map { MembershipPlan.fromDefault(it) }
        )

    val paymentSettings: StateFlow<PaymentSettings> = repository.paymentSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PaymentSettings())

    val supportSettings: StateFlow<SupportSettings> = repository.supportSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SupportSettings())

    val verifiedEmails: StateFlow<Set<String>> = repository.verifiedEmails
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val paymentRequests: StateFlow<List<PaymentRequest>> = repository.paymentRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val videoQuality: StateFlow<VideoQuality> = repository.videoQuality
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VideoQuality.AUTO)

    val downloadQuality: StateFlow<DownloadQuality> = repository.downloadQuality
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DownloadQuality.HD_720P)

    val captionsEnabled: StateFlow<Boolean> = repository.captionsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val captionsLanguage: StateFlow<String> = repository.captionsLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "auto")

    val appLanguage: StateFlow<String> = repository.appLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "en")

    val videoReactions: StateFlow<Map<String, VideoReaction>> = repository.videoReactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val downloadsMap: StateFlow<Map<String, VideoDownload>> = repository.downloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val downloadHistory: StateFlow<List<DownloadHistoryEntry>> = repository.downloadHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEpisodes: StateFlow<List<EpisodeItem>> = repository.allEpisodes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedEpisodes: StateFlow<List<EpisodeItem>> = _selectedVideoId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeEpisodes(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeVideoComments: StateFlow<List<VideoComment>> = combine(_activePlayback, _selectedVideoId) { play, detailId ->
        play?.video?.id ?: detailId
    }.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.observeComments(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val navFilterFlow = combine(
        combine(_currentTab, _selectedVideoId, _activePlayback) { tab, id, play -> Triple(tab, id, play) },
        combine(_showUpgradeSheet, _upgradeHighlightTier, _showAdminPanel) { sheet, tier, admin -> Triple(sheet, tier, admin) }
    ) { main, overlays ->
        NavState(main.first, main.second, main.third, overlays.first, overlays.second, overlays.third)
    }

    private val searchFlow = combine(
        _searchQuery,
        _selectedGenre,
        _selectedHomeCategory,
        _curatorPrompt,
        repository.categories
    ) { query, genre, homeCategory, prompt, categories ->
        SearchState(query, genre, homeCategory, prompt, categories)
    }

    private val dataFlow = combine(
        repository.videos,
        repository.watchlistIds,
        repository.progressMap,
        repository.currentAccount,
        repository.playbackPreferences
    ) { videos, watchlist, progress, account, prefs ->
        // Membership tier & identity strictly follow the signed-in user account (no shared guest tier leakage)
        val scopedProfile = if (account != null) {
            MemberProfile(
                id = account.id,
                displayName = account.displayName,
                activeTier = account.activeTier,
                billingCycle = account.billingCycle,
                memberSince = account.createdAt
            )
        } else {
            MemberProfile(
                id = 0,
                displayName = "",
                activeTier = MembershipTier.FREE,
                billingCycle = BillingCycle.MONTHLY,
                memberSince = 0L
            )
        }
        DataSnapshot(videos, watchlist, progress, scopedProfile, prefs)
    }

    val uiState: StateFlow<KinoUiState> = combine(
        dataFlow,
        navFilterFlow,
        searchFlow
    ) { data, nav, search ->
        KinoUiState(
            isLoading = data.videos.isEmpty(),
            videos = data.videos,
            watchlistIds = data.watchlistIds,
            progressMap = data.progressMap,
            profile = data.profile,
            preferences = data.preferences,
            currentTab = nav.tab,
            selectedVideoId = nav.selectedVideoId,
            activePlayback = nav.activePlayback,
            showUpgradeSheet = nav.showUpgradeSheet,
            upgradeHighlightTier = nav.upgradeHighlightTier,
            showAdminPanel = nav.showAdminPanel,
            searchQuery = search.query,
            selectedGenre = search.genre,
            selectedHomeCategory = search.homeCategory,
            categories = search.categories,
            curatorPrompt = search.prompt
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KinoUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: KinoTab) {
        _currentTab.value = tab
    }

    fun openDetail(videoId: String) {
        _selectedVideoId.value = videoId
    }

    fun closeDetail() {
        _selectedVideoId.value = null
    }

    fun openDiscoverWithSearch() {
        _currentTab.value = KinoTab.DISCOVER
        _discoverSearchFocusTrigger.value += 1
    }

    fun startPlayback(video: VideoItem, episode: EpisodeItem? = null, forcePreview: Boolean = false) {
        val state = uiState.value
        val unlocked = state.isUnlocked(video)
        val previewOnly = forcePreview || !unlocked
        val savedPos = if (previewOnly) {
            0L
        } else {
            val existing = state.progressMap[video.id]
            if (existing != null && !existing.completed) existing.positionMs else 0L
        }
        val offlineRecord = if (episode == null && !previewOnly) {
            downloadsMap.value[video.id]
        } else {
            null
        }
        val offlineFile = offlineRecord
            ?.takeIf { it.status == DownloadStatus.COMPLETED && it.localFilePath.isNotBlank() }
            ?.let { File(it.localFilePath) }
            ?.takeIf { it.exists() && it.length() > 0L }

        val targetUrl = offlineFile?.let { Uri.fromFile(it).toString() } ?: (episode?.streamUrl ?: video.streamUrl)
        val isLocal = offlineFile != null || targetUrl.trim().lowercase().startsWith("file://")

        _activePlayback.value = ActivePlaybackSession(
            video = video,
            episode = episode,
            streamUrl = targetUrl,
            startPositionMs = savedPos,
            isPreviewOnly = previewOnly,
            isOfflinePlayback = isLocal
        )

        viewModelScope.launch {
            repository.recordVideoView(video.id)
            if (!previewOnly) {
                repository.touchWatchHistory(video.id, video.durationSeconds)
            }
        }
    }

    fun startAdminPreviewStream(video: VideoItem, episode: EpisodeItem? = null) {
        val targetUrl = episode?.streamUrl ?: video.streamUrl
        val isLocal = targetUrl.trim().lowercase().startsWith("file://")
        _activePlayback.value = ActivePlaybackSession(
            video = video,
            episode = episode,
            streamUrl = targetUrl,
            startPositionMs = 0L,
            isPreviewOnly = false,
            isOfflinePlayback = isLocal
        )
    }

    fun setDownloadQuality(quality: DownloadQuality) {
        viewModelScope.launch {
            repository.setDownloadQuality(quality)
            _snackbarMessage.value = "Download quality set to ${quality.fullLabel}"
        }
    }

    fun startDownload(video: VideoItem, quality: DownloadQuality = downloadQuality.value) {
        if (video.streamUrl.trim().lowercase().startsWith("file://")) {
            _snackbarMessage.value = "\"${video.title}\" is already stored locally on this device"
            return
        }
        val activeTier = uiState.value.profile.activeTier
        if (!activeTier.canDownloadOffline) {
            _snackbarMessage.value = "Offline downloads require a Plus or Premier membership"
            openUpgradeSheet(MembershipTier.PLUS)
            return
        }
        if (!uiState.value.isUnlocked(video)) {
            _snackbarMessage.value = "Upgrade to ${video.requiredTier.label} to download \"${video.title}\""
            openUpgradeSheet(video.requiredTier)
            return
        }
        if (!quality.isUnlockedFor(activeTier)) {
            _snackbarMessage.value = "${quality.shortLabel} downloads require a ${quality.requiredTier.label} membership"
            openUpgradeSheet(quality.requiredTier)
            return
        }
        val existing = downloadsMap.value[video.id]
        if (existing?.status == DownloadStatus.DOWNLOADING) return
        if (existing?.status == DownloadStatus.COMPLETED && File(existing.localFilePath).exists()) {
            _snackbarMessage.value = "\"${video.title}\" is already saved offline (${existing.qualityLabel})"
            return
        }
        _snackbarMessage.value = "Downloading \"${video.title}\" in ${quality.shortLabel}…"
        repository.startVideoDownload(video, quality) { _, msg ->
            _snackbarMessage.value = msg
        }
    }

    fun removeDownload(videoId: String, videoTitle: String? = null) {
        val genre = uiState.value.videos.firstOrNull { it.id == videoId }?.genre.orEmpty()
        repository.cancelOrDeleteDownload(videoId, videoTitle, genre)
        _snackbarMessage.value = if (videoTitle != null) {
            "Removed offline copy of \"$videoTitle\""
        } else {
            "Removed offline download"
        }
    }

    fun deleteDownloadHistoryEntry(id: Int) {
        viewModelScope.launch {
            repository.deleteDownloadHistoryEntry(id)
        }
    }

    fun clearDownloadHistory() {
        viewModelScope.launch {
            repository.clearDownloadHistory()
            _snackbarMessage.value = "Cleared download history"
        }
    }

    fun closePlayback() {
        _activePlayback.value = null
    }

    fun saveProgress(videoId: String, positionMs: Long, durationMs: Long) {
        viewModelScope.launch {
            repository.saveProgress(videoId, positionMs, durationMs)
        }
    }

    fun removeProgress(videoId: String) {
        viewModelScope.launch {
            repository.clearProgress(videoId)
            _snackbarMessage.value = "Removed from Watch History"
        }
    }

    fun clearWatchHistory() {
        viewModelScope.launch {
            repository.clearAllProgress()
            _snackbarMessage.value = "Watch history cleared"
        }
    }

    fun setCaptionsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setCaptionsEnabled(enabled)
        }
    }

    fun setCaptionsLanguage(languageCode: String) {
        viewModelScope.launch {
            repository.setCaptionsLanguage(languageCode)
            repository.setCaptionsEnabled(true)
        }
    }

    fun setAppLanguage(languageCode: String) {
        viewModelScope.launch {
            repository.setAppLanguage(languageCode)
        }
    }

    fun toggleWatchlist(video: VideoItem) {
        val saved = video.id in uiState.value.watchlistIds
        viewModelScope.launch {
            repository.toggleWatchlist(video.id, currentlySaved = saved)
            _snackbarMessage.value = if (saved) {
                "Removed ${video.title} from My List"
            } else {
                "Added ${video.title} to My List"
            }
        }
    }

    fun openUpgradeSheet(highlightTier: MembershipTier? = null) {
        _upgradeHighlightTier.value = highlightTier
        _showUpgradeSheet.value = true
    }

    fun closeUpgradeSheet() {
        _showUpgradeSheet.value = false
        _upgradeHighlightTier.value = null
    }

    fun openUserLogin() {
        _authError.value = null
        _authMode.value = AuthMode.USER_LOGIN
    }

    fun openUserSignUp() {
        _authError.value = null
        _authMode.value = AuthMode.USER_SIGNUP
    }

    fun openAdminPanel() {
        if (currentAccount.value?.role == AccountRole.ADMIN) {
            _showAdminPanel.value = true
        } else {
            _authError.value = null
            _authMode.value = if (hasAdminAccount.value) AuthMode.ADMIN_LOGIN else AuthMode.ADMIN_SETUP
        }
    }

    fun switchAuthMode(mode: AuthMode) {
        _authError.value = null
        _authMode.value = mode
    }

    fun closeAuthScreen() {
        _authError.value = null
        _authMode.value = null
    }

    fun submitUserLogin(email: String, password: String) {
        if (!isValidEmail(email)) {
            _authError.value = "Please enter a valid email address."
            return
        }
        if (password.isBlank()) {
            _authError.value = "Please enter your password."
            return
        }
        runAuthAction(onSuccess = { account ->
            _authMode.value = null
            _snackbarMessage.value = "Welcome back, ${account.displayName}!"
        }) {
            repository.loginUser(email, password)
        }
    }

    fun submitUserSignUp(name: String, email: String, password: String, confirm: String) {
        if (name.trim().length < 2) {
            _authError.value = "Please enter your full name."
            return
        }
        if (!isValidEmail(email)) {
            _authError.value = "Please enter a valid email address."
            return
        }
        if (password.length < 6) {
            _authError.value = "Password must be at least 6 characters."
            return
        }
        if (password != confirm) {
            _authError.value = "Passwords do not match."
            return
        }
        runAuthAction(onSuccess = { account ->
            _authMode.value = null
            _snackbarMessage.value = "Account created! Welcome, ${account.displayName}."
        }) {
            repository.signUpUser(name, email, password)
        }
    }

    fun submitAdminLogin(email: String, password: String) {
        if (!isValidEmail(email)) {
            _authError.value = "Please enter a valid admin email."
            return
        }
        if (password.isBlank()) {
            _authError.value = "Please enter the admin password."
            return
        }
        runAuthAction(onSuccess = { account ->
            _authMode.value = null
            _showAdminPanel.value = true
            _snackbarMessage.value = "Admin unlocked (${account.displayName})"
        }) {
            repository.loginAdmin(email, password)
        }
    }

    fun submitAdminSetup(name: String, email: String, password: String, confirm: String) {
        if (name.trim().length < 2) {
            _authError.value = "Please enter an admin name."
            return
        }
        if (!isValidEmail(email)) {
            _authError.value = "Please enter a valid email address."
            return
        }
        if (password.length < 8) {
            _authError.value = "Admin password must be at least 8 characters."
            return
        }
        if (password != confirm) {
            _authError.value = "Passwords do not match."
            return
        }
        runAuthAction(onSuccess = { account ->
            _authMode.value = null
            _showAdminPanel.value = true
            _snackbarMessage.value = "Admin account created (${account.displayName})"
        }) {
            repository.setupAdmin(name, email, password)
        }
    }

    fun completeGoogleVerification(email: String, displayName: String) {
        _authBusy.value = true
        _authError.value = null
        viewModelScope.launch {
            repository.signInOrCreateWithGoogle(email, displayName)
                .onSuccess { (account, isNew) ->
                    _authBusy.value = false
                    _authMode.value = null
                    _snackbarMessage.value = if (isNew) {
                        "Verified Gmail! Account created for ${account.displayName}."
                    } else {
                        "Gmail verified! Welcome back, ${account.displayName}."
                    }
                }
                .onFailure { err ->
                    _authBusy.value = false
                    _authError.value = err.message ?: "Could not finish Google verification."
                }
        }
    }

    fun markEmailVerified(email: String) {
        viewModelScope.launch {
            repository.markEmailVerified(email)
            _snackbarMessage.value = "Gmail verified with Google: $email"
        }
    }

    fun setAuthError(message: String?) {
        _authError.value = message
    }

    fun logout() {
        viewModelScope.launch {
            _activePlayback.value = null
            _selectedVideoId.value = null
            _showUpgradeSheet.value = false
            _showAdminPanel.value = false
            _authError.value = null
            _authMode.value = AuthMode.USER_LOGIN
            repository.logout()
            _snackbarMessage.value = "Signed out"
        }
    }

    fun adminUpdateUserTier(account: UserAccount, tier: MembershipTier) {
        viewModelScope.launch {
            repository.updateAccountTierByAdmin(account.id, tier)
            _snackbarMessage.value = "${account.displayName} set to ${tier.label}"
        }
    }

    fun adminUpdateUser(
        accountId: Int,
        displayName: String,
        email: String,
        role: AccountRole,
        tier: MembershipTier,
        cycle: BillingCycle,
        newPassword: String?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isValidEmail(email)) {
            onError("Please enter a valid email address.")
            return
        }
        viewModelScope.launch {
            repository.updateAccountByAdmin(
                accountId = accountId,
                displayName = displayName,
                email = email,
                role = role,
                activeTier = tier,
                billingCycle = cycle,
                newPassword = newPassword
            )
                .onSuccess {
                    _snackbarMessage.value = "Updated user \"$displayName\""
                    onSuccess()
                }
                .onFailure { err ->
                    onError(err.message ?: "Could not update account.")
                }
        }
    }

    fun adminUpdateVideoTier(video: VideoItem, tier: MembershipTier) {
        viewModelScope.launch {
            repository.updateVideoRequiredTier(video.id, tier)
            _snackbarMessage.value = "\"${video.title}\" set to ${tier.label}"
        }
    }

    fun adminSavePlan(plan: MembershipPlan) {
        viewModelScope.launch {
            repository.saveMembershipPlan(plan)
            _snackbarMessage.value = "Saved \"${plan.displayName}\" plan"
        }
    }

    fun adminResetPlans() {
        viewModelScope.launch {
            repository.resetMembershipPlans()
            _snackbarMessage.value = "Membership plans reset to default (INR)"
        }
    }

    fun adminSavePaymentSettings(settings: PaymentSettings) {
        viewModelScope.launch {
            repository.savePaymentSettings(settings)
            _snackbarMessage.value = "Payment settings saved (${settings.currencyCode})"
        }
    }

    fun adminSaveSupportSettings(settings: SupportSettings) {
        viewModelScope.launch {
            repository.saveSupportSettings(settings)
            _snackbarMessage.value = "Help & support contacts saved"
        }
    }

    fun showSnackbar(message: String) {
        _snackbarMessage.value = message
    }

    fun submitUpiPayment(
        plan: MembershipPlan,
        cycle: BillingCycle,
        upiRefId: String,
        autoApprove: Boolean
    ) {
        val amountDisplay = if (cycle == BillingCycle.MONTHLY) plan.monthlyPrice else plan.annualPrice
        viewModelScope.launch {
            repository.submitPaymentRequest(
                account = currentAccount.value,
                profile = uiState.value.profile,
                tier = plan.tier,
                cycle = cycle,
                amountDisplay = amountDisplay,
                currencyCode = paymentSettings.value.currencyCode,
                upiRefId = upiRefId,
                autoApprove = autoApprove
            )
            _showUpgradeSheet.value = false
            _upgradeHighlightTier.value = null
            _snackbarMessage.value = if (autoApprove) {
                "Payment recorded! Switched to ${plan.displayName}."
            } else {
                "UPI payment submitted for Admin verification."
            }
        }
    }

    fun adminApprovePayment(request: PaymentRequest) {
        viewModelScope.launch {
            repository.approvePaymentRequest(request.id)
            _snackbarMessage.value = "Approved ${request.userName} → ${request.requestedTier.label}"
        }
    }

    fun adminRejectPayment(request: PaymentRequest) {
        viewModelScope.launch {
            repository.rejectPaymentRequest(request.id)
            _snackbarMessage.value = "Rejected payment from ${request.userName}"
        }
    }

    fun adminDeletePayment(request: PaymentRequest) {
        viewModelScope.launch {
            repository.deletePaymentRequest(request.id)
            _snackbarMessage.value = "Removed payment record"
        }
    }

    fun adminAddPaymentRecord(
        account: UserAccount?,
        userName: String,
        userEmail: String,
        tier: MembershipTier,
        cycle: BillingCycle,
        amountDisplay: String,
        referenceId: String,
        status: PaymentRequestStatus,
        applyMembership: Boolean
    ) {
        viewModelScope.launch {
            repository.recordManualPayment(
                accountId = account?.id,
                userName = userName,
                userEmail = userEmail,
                tier = tier,
                cycle = cycle,
                amountDisplay = amountDisplay,
                currencyCode = paymentSettings.value.currencyCode,
                referenceId = referenceId,
                status = status,
                applyMembership = applyMembership
            )
            _snackbarMessage.value = if (applyMembership && status == PaymentRequestStatus.APPROVED) {
                "Recorded $amountDisplay payment & switched ${userName.trim()} to ${tier.label}"
            } else {
                "Added $amountDisplay payment history entry for ${userName.trim()}"
            }
        }
    }

    fun adminDeleteUser(account: UserAccount) {
        viewModelScope.launch {
            repository.deleteAccountByAdmin(account.id)
                .onSuccess {
                    if (currentAccount.value?.id == account.id) {
                        _showAdminPanel.value = false
                    }
                    _snackbarMessage.value = "Removed account ${account.email}"
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.message ?: "Could not delete account"
                }
        }
    }

    private fun runAuthAction(
        onSuccess: (UserAccount) -> Unit,
        block: suspend () -> Result<UserAccount>
    ) {
        if (_authBusy.value) return
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            val result = block()
            _authBusy.value = false
            result
                .onSuccess(onSuccess)
                .onFailure { err ->
                    _authError.value = err.message ?: "Authentication failed. Please try again."
                }
        }
    }

    private fun isValidEmail(email: String): Boolean =
        Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    fun closeAdminPanel() {
        _showAdminPanel.value = false
    }

    fun adminSaveVideo(video: VideoEntity) {
        viewModelScope.launch {
            repository.saveVideo(video)
            _snackbarMessage.value = "Saved \"${video.title}\""
        }
    }

    fun adminDeleteVideo(video: VideoItem) {
        viewModelScope.launch {
            repository.deleteVideo(video.id)
            if (_selectedVideoId.value == video.id) {
                _selectedVideoId.value = null
            }
            _snackbarMessage.value = "Deleted \"${video.title}\""
        }
    }

    fun adminSetFeatured(video: VideoItem) {
        viewModelScope.launch {
            repository.setFeaturedHero(video.id)
            _snackbarMessage.value = "\"${video.title}\" set as Home Hero"
        }
    }

    fun adminSaveEpisode(episode: EpisodeEntity) {
        viewModelScope.launch {
            repository.saveEpisode(episode)
            _snackbarMessage.value = "Saved episode \"${episode.title}\""
        }
    }

    fun adminDeleteEpisode(episode: EpisodeItem) {
        viewModelScope.launch {
            repository.deleteEpisode(episode.id)
            _snackbarMessage.value = "Deleted episode \"${episode.title}\""
        }
    }

    fun adminClearAllProgress() {
        viewModelScope.launch {
            repository.clearAllProgress()
            _snackbarMessage.value = "All watch progress cleared"
        }
    }

    fun adminClearAllWatchlist() {
        viewModelScope.launch {
            repository.clearAllWatchlist()
            _snackbarMessage.value = "Watchlist cleared"
        }
    }

    fun adminRestoreDefaultCatalog() {
        viewModelScope.launch {
            repository.restoreDefaultCatalog()
            _snackbarMessage.value = "Default catalog restored"
        }
    }

    fun selectHomeCategory(categoryName: String) {
        _selectedHomeCategory.value = categoryName
    }

    fun adminSaveCategory(
        existing: CategoryItem?,
        name: String,
        description: String,
        sortOrder: Int,
        isVisible: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanName = name.trim()
        val id = existing?.id ?: "cat_${UUID.randomUUID().toString().take(8)}"
        val item = CategoryItem(
            id = id,
            name = cleanName,
            description = description.trim(),
            sortOrder = sortOrder,
            isVisible = isVisible
        )
        viewModelScope.launch {
            repository.saveCategory(item, previousName = existing?.name)
                .onSuccess {
                    if (existing != null && _selectedHomeCategory.value.equals(existing.name, ignoreCase = true)) {
                        _selectedHomeCategory.value = cleanName
                    }
                    if (existing != null && _selectedGenre.value.equals(existing.name, ignoreCase = true)) {
                        _selectedGenre.value = cleanName
                    }
                    _snackbarMessage.value = if (existing == null) {
                        "Added category \"$cleanName\""
                    } else {
                        "Updated category \"$cleanName\""
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    onError(err.message ?: "Could not save category.")
                }
        }
    }

    fun adminToggleCategoryVisibility(category: CategoryItem) {
        viewModelScope.launch {
            val next = !category.isVisible
            repository.toggleCategoryVisibility(category.id, next)
            if (!next) {
                if (_selectedHomeCategory.value.equals(category.name, ignoreCase = true)) {
                    _selectedHomeCategory.value = "All"
                }
                if (_selectedGenre.value.equals(category.name, ignoreCase = true)) {
                    _selectedGenre.value = "All"
                }
            }
            _snackbarMessage.value = if (next) {
                "\"${category.name}\" is now visible"
            } else {
                "\"${category.name}\" hidden from Home & Discover"
            }
        }
    }

    fun adminMoveCategory(category: CategoryItem, moveUp: Boolean) {
        viewModelScope.launch {
            repository.moveCategoryOrder(category.id, moveUp)
        }
    }

    fun adminDeleteCategory(category: CategoryItem) {
        viewModelScope.launch {
            repository.deleteCategory(category.id)
            if (_selectedHomeCategory.value.equals(category.name, ignoreCase = true)) {
                _selectedHomeCategory.value = "All"
            }
            if (_selectedGenre.value.equals(category.name, ignoreCase = true)) {
                _selectedGenre.value = "All"
            }
            _snackbarMessage.value = "Deleted category \"${category.name}\""
        }
    }

    fun adminRestoreDefaultCategories() {
        viewModelScope.launch {
            repository.restoreDefaultCategories()
            _snackbarMessage.value = "Default categories restored"
        }
    }

    fun selectPlan(tier: MembershipTier, cycle: BillingCycle) {
        viewModelScope.launch {
            repository.updateMembershipTier(tier, cycle)
            _showUpgradeSheet.value = false
            _upgradeHighlightTier.value = null
            _snackbarMessage.value = "Membership updated to ${tier.label}"
        }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
            _snackbarMessage.value = "Profile name updated"
        }
    }

    fun updateOwnAccount(
        displayName: String,
        email: String,
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanName = displayName.trim()
        val cleanEmail = email.trim()
        if (cleanName.length < 2) {
            onError("Display name must be at least 2 characters.")
            return
        }
        if (!isValidEmail(cleanEmail)) {
            onError("Please enter a valid email / Gmail address.")
            return
        }
        if (newPassword.isNotEmpty() && newPassword != confirmPassword) {
            onError("New passwords do not match.")
            return
        }
        viewModelScope.launch {
            repository.updateOwnAccount(
                displayName = cleanName,
                newEmail = cleanEmail,
                currentPassword = currentPassword,
                newPassword = newPassword.ifEmpty { null }
            )
                .onSuccess {
                    _snackbarMessage.value = "Profile updated (${it.email})"
                    onSuccess()
                }
                .onFailure { err ->
                    onError(err.message ?: "Could not update profile.")
                }
        }
    }

    fun switchUserAccount(
        account: UserAccount,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (password.isBlank()) {
            onError("Enter password for ${account.email}.")
            return
        }
        viewModelScope.launch {
            repository.loginUser(account.email, password)
                .onSuccess { switched ->
                    _showAdminPanel.value = false
                    _snackbarMessage.value = "Switched to ${switched.displayName}"
                    onSuccess()
                }
                .onFailure { err ->
                    onError(err.message ?: "Incorrect password.")
                }
        }
    }

    fun setAutoplayNext(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoplayNext(enabled) }
    }

    fun setShowHdBadge(enabled: Boolean) {
        viewModelScope.launch { repository.setShowHdBadge(enabled) }
    }

    fun setShowPreviewCountdown(enabled: Boolean) {
        viewModelScope.launch { repository.setShowPreviewCountdown(enabled) }
    }

    fun setVideoQuality(quality: VideoQuality) {
        viewModelScope.launch {
            repository.setVideoQuality(quality)
            _snackbarMessage.value = "Video quality set to ${quality.fullLabel}"
        }
    }

    fun toggleVideoLike(videoId: String) {
        viewModelScope.launch { repository.toggleVideoLike(videoId) }
    }

    fun toggleVideoDislike(videoId: String) {
        viewModelScope.launch { repository.toggleVideoDislike(videoId) }
    }

    fun addVideoComment(videoId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val account = currentAccount.value
        val author = account?.displayName ?: uiState.value.profile.displayName
        val isAdmin = account?.role == AccountRole.ADMIN
        viewModelScope.launch {
            repository.addComment(videoId, author, isAdmin, clean)
            _snackbarMessage.value = "Comment posted"
        }
    }

    fun likeVideoComment(commentId: Int) {
        viewModelScope.launch { repository.likeComment(commentId) }
    }

    fun deleteVideoComment(commentId: Int) {
        viewModelScope.launch {
            repository.deleteComment(commentId)
            _snackbarMessage.value = "Comment deleted"
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectGenre(genre: String) {
        _selectedGenre.value = genre
    }

    fun updateCuratorPrompt(prompt: String) {
        _curatorPrompt.value = prompt
    }

    fun askCurator(overrideQuery: String? = null) {
        val query = (overrideQuery ?: _curatorPrompt.value).trim()
        if (query.isEmpty()) {
            _curatorState.value = AiCuratorState.Error("Enter a mood or pick a chip so Curator can recommend titles.")
            return
        }
        _curatorPrompt.value = query
        val snapshot = uiState.value
        if (snapshot.videos.isEmpty()) return

        val recentTitles = snapshot.continueWatching.take(3).map { it.first.title }
        val watchlistTitles = snapshot.watchlistVideos.take(4).map { it.title }

        viewModelScope.launch {
            _curatorState.value = AiCuratorState.Loading
            try {
                val result = curatorAiService.curate(
                    userQuery = query,
                    catalog = snapshot.videos,
                    recentTitles = recentTitles,
                    watchlistTitles = watchlistTitles,
                    onStreamingStatus = { status ->
                        _curatorState.value = AiCuratorState.Streaming(status)
                    }
                )
                _curatorState.value = AiCuratorState.Success(
                    query = query,
                    headline = result.headline,
                    recommendations = result.recommendations
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI curation timed out", e)
                _curatorState.value = AiCuratorState.Error("Curator timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI curation failed", e)
                _curatorState.value = AiCuratorState.Error(
                    e.localizedMessage ?: "Could not reach Donghua Curator. Check your connection and retry."
                )
            }
        }
    }

    fun clearCurator() {
        _curatorState.value = AiCuratorState.Idle
        _curatorPrompt.value = ""
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private data class NavState(
        val tab: KinoTab,
        val selectedVideoId: String?,
        val activePlayback: ActivePlaybackSession?,
        val showUpgradeSheet: Boolean,
        val upgradeHighlightTier: MembershipTier?,
        val showAdminPanel: Boolean
    )

    private data class SearchState(
        val query: String,
        val genre: String,
        val homeCategory: String,
        val prompt: String,
        val categories: List<CategoryItem>
    )

    private data class DataSnapshot(
        val videos: List<VideoItem>,
        val watchlistIds: Set<String>,
        val progressMap: Map<String, WatchProgress>,
        val profile: MemberProfile,
        val preferences: PlaybackPreferences
    )

    class Factory(
        private val repository: KinoRepository,
        private val curatorAiService: CuratorAiService
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KinoViewModel(repository, curatorAiService) as T
        }
    }
}
