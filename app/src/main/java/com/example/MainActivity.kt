package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DownloadForOffline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.CuratorAiService
import com.example.data.auth.signOutGoogleSession
import com.example.data.local.AccountSessionState
import com.example.data.local.KinoDatabase
import com.example.data.local.KinoRepository
import com.example.data.local.PreferencesStore
import com.example.data.model.AccountRole
import com.example.data.model.AuthMode
import com.example.data.model.DownloadHistoryEntry
import com.example.data.model.DownloadQuality
import com.example.data.model.MembershipPlan
import com.example.data.model.PaymentRequestStatus
import com.example.data.model.UserAccount
import com.example.data.model.VideoDownload
import com.example.data.model.VideoReaction
import com.example.ui.components.PlanComparisonSheet
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.KinoTheme
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OnAmber
import com.example.util.buildLocalizedConfiguration
import com.example.util.wrapWithLocale
import com.example.viewmodel.KinoTab
import com.example.viewmodel.KinoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before Compose UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val db = KinoDatabase.getInstance(applicationContext)
        val prefsStore = PreferencesStore(applicationContext)
        val downloadManager = com.example.data.local.VideoDownloadManager(applicationContext, db.kinoDao())
        val repository = KinoRepository(db.kinoDao(), prefsStore, downloadManager)
        val curatorAiService = CuratorAiService()

        setContent {
            KinoTheme {
                val kinoViewModel: KinoViewModel = viewModel(
                    factory = KinoViewModel.Factory(repository, curatorAiService)
                )
                KinoApp(viewModel = kinoViewModel)
            }
        }
    }
}

private data class NavItemSpec(
    val tab: KinoTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NAV_ITEMS = listOf(
    NavItemSpec(KinoTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavItemSpec(KinoTab.DISCOVER, R.string.nav_discover, Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_discover"),
    NavItemSpec(KinoTab.LIBRARY, R.string.nav_library, Icons.Rounded.VideoLibrary, Icons.Outlined.VideoLibrary, "nav_library"),
    NavItemSpec(KinoTab.DOWNLOADS, R.string.nav_downloads, Icons.Rounded.DownloadForOffline, Icons.Outlined.DownloadForOffline, "nav_downloads"),
    NavItemSpec(KinoTab.PROFILE, R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
)

@Composable
private fun KinoApp(viewModel: KinoViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val curatorState by viewModel.curatorState.collectAsStateWithLifecycle()
    val selectedEpisodes by viewModel.selectedEpisodes.collectAsStateWithLifecycle()
    val allEpisodes by viewModel.allEpisodes.collectAsStateWithLifecycle()
    val allAccounts by viewModel.allAccounts.collectAsStateWithLifecycle()
    val membershipPlans by viewModel.membershipPlans.collectAsStateWithLifecycle()
    val paymentSettings by viewModel.paymentSettings.collectAsStateWithLifecycle()
    val supportSettings by viewModel.supportSettings.collectAsStateWithLifecycle()
    val verifiedEmails by viewModel.verifiedEmails.collectAsStateWithLifecycle()
    val paymentRequests by viewModel.paymentRequests.collectAsStateWithLifecycle()
    val videoQuality by viewModel.videoQuality.collectAsStateWithLifecycle()
    val captionsEnabled by viewModel.captionsEnabled.collectAsStateWithLifecycle()
    val captionsLanguage by viewModel.captionsLanguage.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val videoReactions by viewModel.videoReactions.collectAsStateWithLifecycle()
    val activeVideoComments by viewModel.activeVideoComments.collectAsStateWithLifecycle()
    val downloadsMap by viewModel.downloadsMap.collectAsStateWithLifecycle()
    val downloadQuality by viewModel.downloadQuality.collectAsStateWithLifecycle()
    val downloadHistory by viewModel.downloadHistory.collectAsStateWithLifecycle()
    val discoverSearchFocusTrigger by viewModel.discoverSearchFocusTrigger.collectAsStateWithLifecycle()
    val openLibraryHistoryTrigger = remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val currentAccount by viewModel.currentAccount.collectAsStateWithLifecycle()
    val hasAdminAccount by viewModel.hasAdminAccount.collectAsStateWithLifecycle()
    val authMode by viewModel.authMode.collectAsStateWithLifecycle()
    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current
    val localizedContext = remember(baseContext, appLanguage) {
        baseContext.wrapWithLocale(appLanguage)
    }
    val localizedConfig = remember(baseConfig, appLanguage) {
        buildLocalizedConfiguration(baseConfig, appLanguage)
    }
    val appScope = rememberCoroutineScope()
    val performLogout: () -> Unit = {
        signOutGoogleSession(baseContext, appScope) {
            viewModel.logout()
        }
    }

    val currentAuthorName = currentAccount?.displayName ?: uiState.profile.displayName
    val isCurrentAdmin = currentAccount?.role == AccountRole.ADMIN

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfig
    ) {
    when (sessionState) {
        AccountSessionState.Loading -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Obsidian)
            ) {
                CircularProgressIndicator(color = CinemaAmber)
            }
            return@CompositionLocalProvider
        }
        AccountSessionState.SignedOut -> {
            val effectiveAuthMode = authMode ?: AuthMode.USER_LOGIN
            Box(modifier = Modifier.fillMaxSize().background(Obsidian)) {
                AuthScreen(
                    mode = effectiveAuthMode,
                    hasAdminAccount = hasAdminAccount,
                    authBusy = authBusy,
                    authError = authError,
                    allowDismiss = false,
                    onSwitchMode = { viewModel.switchAuthMode(it) },
                    onSubmitUserLogin = { email, password -> viewModel.submitUserLogin(email, password) },
                    onSubmitUserSignUp = { name, email, password, confirm -> viewModel.submitUserSignUp(name, email, password, confirm) },
                    onSubmitAdminLogin = { email, password -> viewModel.submitAdminLogin(email, password) },
                    onSubmitAdminSetup = { name, email, password, confirm -> viewModel.submitAdminSetup(name, email, password, confirm) },
                    onGoogleVerified = { email, displayName -> viewModel.completeGoogleVerification(email, displayName) },
                    onGoogleError = { msg -> viewModel.setAuthError(msg) },
                    appLanguage = appLanguage,
                    onSelectLanguage = { viewModel.setAppLanguage(it) },
                    onBack = {}
                )
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = 16.dp)
                )
            }
            return@CompositionLocalProvider
        }
        is AccountSessionState.SignedIn -> Unit
    }

    // Active full-screen Media3 player overlay
    val playback = uiState.activePlayback
    if (playback != null) {
        val reaction = videoReactions[playback.video.id] ?: VideoReaction(playback.video.id)
        PlayerScreen(
            session = playback,
            showPreviewCountdown = uiState.preferences.showPreviewCountdown,
            selectedQuality = videoQuality,
            captionsEnabled = captionsEnabled,
            captionsLanguage = captionsLanguage,
            reaction = reaction,
            comments = activeVideoComments,
            download = downloadsMap[playback.video.id],
            defaultDownloadQuality = downloadQuality,
            activeTier = uiState.profile.activeTier,
            isSaved = playback.video.id in uiState.watchlistIds,
            currentAuthorName = currentAuthorName,
            isAdmin = isCurrentAdmin,
            onSelectQuality = { viewModel.setVideoQuality(it) },
            onToggleCaptions = { viewModel.setCaptionsEnabled(it) },
            onSelectCaptionLanguage = { viewModel.setCaptionsLanguage(it) },
            onSelectDownloadQuality = { viewModel.setDownloadQuality(it) },
            onToggleLike = { viewModel.toggleVideoLike(playback.video.id) },
            onToggleDislike = { viewModel.toggleVideoDislike(playback.video.id) },
            onToggleWatchlist = { viewModel.toggleWatchlist(playback.video) },
            onDownload = { quality -> viewModel.startDownload(playback.video, quality) },
            onRemoveDownload = { viewModel.removeDownload(playback.video.id, playback.video.title) },
            onAddComment = { text -> viewModel.addVideoComment(playback.video.id, text) },
            onLikeComment = { commentId -> viewModel.likeVideoComment(commentId) },
            onDeleteComment = { commentId -> viewModel.deleteVideoComment(commentId) },
            onSaveProgress = { videoId, posMs, durMs -> viewModel.saveProgress(videoId, posMs, durMs) },
            onRequestUpgrade = { viewModel.openUpgradeSheet(playback.video.requiredTier) },
            onClose = { viewModel.closePlayback() }
        )
        return@CompositionLocalProvider
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
    ) {
        val useRail = maxWidth >= 600.dp

        val selectedVideo = uiState.selectedVideo
        val activeAuthMode = authMode
        if (activeAuthMode != null) {
            AuthScreen(
                mode = activeAuthMode,
                hasAdminAccount = hasAdminAccount,
                authBusy = authBusy,
                authError = authError,
                onSwitchMode = { viewModel.switchAuthMode(it) },
                onSubmitUserLogin = { email, password -> viewModel.submitUserLogin(email, password) },
                onSubmitUserSignUp = { name, email, password, confirm -> viewModel.submitUserSignUp(name, email, password, confirm) },
                onSubmitAdminLogin = { email, password -> viewModel.submitAdminLogin(email, password) },
                onSubmitAdminSetup = { name, email, password, confirm -> viewModel.submitAdminSetup(name, email, password, confirm) },
                onGoogleVerified = { email, displayName -> viewModel.completeGoogleVerification(email, displayName) },
                onGoogleError = { msg -> viewModel.setAuthError(msg) },
                appLanguage = appLanguage,
                onSelectLanguage = { viewModel.setAppLanguage(it) },
                onBack = { viewModel.closeAuthScreen() }
            )
            Box(modifier = Modifier.fillMaxSize()) {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = 16.dp)
                )
            }
        } else if (uiState.showAdminPanel && currentAccount?.role == AccountRole.ADMIN) {
            AdminPanelScreen(
                uiState = uiState,
                allEpisodes = allEpisodes,
                allAccounts = allAccounts,
                membershipPlans = membershipPlans,
                paymentSettings = paymentSettings,
                supportSettings = supportSettings,
                paymentRequests = paymentRequests,
                currentAccountId = currentAccount?.id,
                onBack = { viewModel.closeAdminPanel() },
                onLogout = performLogout,
                onSaveVideo = { viewModel.adminSaveVideo(it) },
                onUpdateVideoTier = { video, tier -> viewModel.adminUpdateVideoTier(video, tier) },
                onDeleteVideo = { viewModel.adminDeleteVideo(it) },
                onSetFeatured = { viewModel.adminSetFeatured(it) },
                onSaveEpisode = { viewModel.adminSaveEpisode(it) },
                onDeleteEpisode = { viewModel.adminDeleteEpisode(it) },
                onStreamVideo = { video, ep -> viewModel.startAdminPreviewStream(video, ep) },
                onSaveCategory = { existing, name, desc, order, visible, onSuccess, onError ->
                    viewModel.adminSaveCategory(existing, name, desc, order, visible, onSuccess, onError)
                },
                onToggleCategoryVisibility = { viewModel.adminToggleCategoryVisibility(it) },
                onMoveCategory = { cat, up -> viewModel.adminMoveCategory(cat, up) },
                onDeleteCategory = { viewModel.adminDeleteCategory(it) },
                onRestoreDefaultCategories = { viewModel.adminRestoreDefaultCategories() },
                onSavePlan = { viewModel.adminSavePlan(it) },
                onResetPlans = { viewModel.adminResetPlans() },
                onSavePaymentSettings = { viewModel.adminSavePaymentSettings(it) },
                onSaveSupportSettings = { viewModel.adminSaveSupportSettings(it) },
                onApprovePayment = { viewModel.adminApprovePayment(it) },
                onRejectPayment = { viewModel.adminRejectPayment(it) },
                onDeletePayment = { viewModel.adminDeletePayment(it) },
                onAddPaymentRecord = { account, name, email, tier, cycle, amount, ref, status, applyMembership ->
                    viewModel.adminAddPaymentRecord(account, name, email, tier, cycle, amount, ref, status, applyMembership)
                },
                onUpdateUserTier = { account, tier -> viewModel.adminUpdateUserTier(account, tier) },
                onUpdateUser = { id, name, email, role, tier, cycle, newPassword, onSuccess, onError ->
                    viewModel.adminUpdateUser(id, name, email, role, tier, cycle, newPassword, onSuccess, onError)
                },
                onDeleteUser = { viewModel.adminDeleteUser(it) },
                onSwitchTier = { tier, cycle -> viewModel.selectPlan(tier, cycle) },
                onClearAllProgress = { viewModel.adminClearAllProgress() },
                onClearAllWatchlist = { viewModel.adminClearAllWatchlist() },
                onRestoreDefaultCatalog = { viewModel.adminRestoreDefaultCatalog() }
            )
            Box(modifier = Modifier.fillMaxSize()) {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = 16.dp)
                )
            }
        } else if (selectedVideo != null) {
            val reaction = videoReactions[selectedVideo.id] ?: VideoReaction(selectedVideo.id)
            DetailScreen(
                video = selectedVideo,
                episodes = selectedEpisodes,
                uiState = uiState,
                reaction = reaction,
                comments = activeVideoComments,
                download = downloadsMap[selectedVideo.id],
                defaultDownloadQuality = downloadQuality,
                currentAuthorName = currentAuthorName,
                isAdmin = isCurrentAdmin,
                onBack = { viewModel.closeDetail() },
                onPlay = { episode -> viewModel.startPlayback(selectedVideo, episode) },
                onToggleWatchlist = { viewModel.toggleWatchlist(selectedVideo) },
                onSelectDownloadQuality = { viewModel.setDownloadQuality(it) },
                onDownload = { quality -> viewModel.startDownload(selectedVideo, quality) },
                onRemoveDownload = { viewModel.removeDownload(selectedVideo.id, selectedVideo.title) },
                onToggleLike = { viewModel.toggleVideoLike(selectedVideo.id) },
                onToggleDislike = { viewModel.toggleVideoDislike(selectedVideo.id) },
                onAddComment = { text -> viewModel.addVideoComment(selectedVideo.id, text) },
                onLikeComment = { commentId -> viewModel.likeVideoComment(commentId) },
                onDeleteComment = { commentId -> viewModel.deleteVideoComment(commentId) },
                onOpenUpgrade = { viewModel.openUpgradeSheet(selectedVideo.requiredTier) },
                onOpenRelated = { relId -> viewModel.openDetail(relId) }
            )
        } else if (useRail) {
            Scaffold(
                containerColor = Obsidian,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0)
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    NavigationRail(
                        containerColor = ElevatedSlate,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = uiState.currentTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = OnAmber,
                                    selectedTextColor = CinemaAmber,
                                    indicatorColor = CinemaAmber,
                                    unselectedIconColor = MoonlightSilver,
                                    unselectedTextColor = MoonlightSilver
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        TabContent(
                            uiState = uiState,
                            curatorState = curatorState,
                            allEpisodes = allEpisodes,
                            discoverSearchFocusTrigger = discoverSearchFocusTrigger,
                            currentAccount = currentAccount,
                            allAccounts = allAccounts,
                            hasAdminAccount = hasAdminAccount,
                            membershipPlans = membershipPlans,
                            downloadsMap = downloadsMap,
                            videoReactions = videoReactions,
                            openLibraryHistoryTrigger = openLibraryHistoryTrigger.intValue,
                            onOpenLibraryHistory = {
                                openLibraryHistoryTrigger.intValue += 1
                                viewModel.selectTab(KinoTab.LIBRARY)
                            },
                            downloadQuality = downloadQuality,
                            downloadHistory = downloadHistory,
                            supportSettings = supportSettings,
                            verifiedEmails = verifiedEmails,
                            appLanguage = appLanguage,
                            onLogout = performLogout,
                            viewModel = viewModel
                        )
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = Obsidian,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    NavigationBar(
                        containerColor = ElevatedSlate,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = uiState.currentTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = OnAmber,
                                    selectedTextColor = CinemaAmber,
                                    indicatorColor = CinemaAmber,
                                    unselectedIconColor = MoonlightSilver,
                                    unselectedTextColor = MoonlightSilver
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding()
                ) {
                    TabContent(
                        uiState = uiState,
                        curatorState = curatorState,
                        allEpisodes = allEpisodes,
                        discoverSearchFocusTrigger = discoverSearchFocusTrigger,
                        currentAccount = currentAccount,
                        allAccounts = allAccounts,
                        hasAdminAccount = hasAdminAccount,
                        membershipPlans = membershipPlans,
                        downloadsMap = downloadsMap,
                        videoReactions = videoReactions,
                        openLibraryHistoryTrigger = openLibraryHistoryTrigger.intValue,
                        onOpenLibraryHistory = {
                            openLibraryHistoryTrigger.intValue += 1
                            viewModel.selectTab(KinoTab.LIBRARY)
                        },
                        downloadQuality = downloadQuality,
                        downloadHistory = downloadHistory,
                        supportSettings = supportSettings,
                        verifiedEmails = verifiedEmails,
                        appLanguage = appLanguage,
                        onLogout = performLogout,
                        viewModel = viewModel
                    )
                }
            }
        }

        if (uiState.showUpgradeSheet) {
            val activePending = paymentRequests.firstOrNull { req ->
                req.status == PaymentRequestStatus.PENDING &&
                    (req.accountId == currentAccount?.id || (currentAccount == null && req.accountId == null))
            }
            PlanComparisonSheet(
                currentTier = uiState.profile.activeTier,
                currentCycle = uiState.profile.billingCycle,
                highlightTier = uiState.upgradeHighlightTier,
                plans = membershipPlans,
                paymentSettings = paymentSettings,
                supportSettings = supportSettings,
                pendingRequest = activePending,
                onSelectPlan = { tier, cycle -> viewModel.selectPlan(tier, cycle) },
                onSubmitUpiPayment = { plan, cycle, utr, autoApprove ->
                    viewModel.submitUpiPayment(plan, cycle, utr, autoApprove)
                },
                onSupportNotify = { msg -> viewModel.showSnackbar(msg) },
                onDismiss = { viewModel.closeUpgradeSheet() }
            )
        }
    }
    }
}

@Composable
private fun TabContent(
    uiState: com.example.viewmodel.KinoUiState,
    curatorState: com.example.data.model.AiCuratorState,
    allEpisodes: List<com.example.data.model.EpisodeItem>,
    discoverSearchFocusTrigger: Int,
    currentAccount: UserAccount?,
    allAccounts: List<UserAccount>,
    hasAdminAccount: Boolean,
    membershipPlans: List<MembershipPlan>,
    downloadsMap: Map<String, VideoDownload>,
    videoReactions: Map<String, VideoReaction>,
    openLibraryHistoryTrigger: Int,
    onOpenLibraryHistory: () -> Unit,
    downloadQuality: DownloadQuality,
    downloadHistory: List<DownloadHistoryEntry>,
    supportSettings: com.example.data.model.SupportSettings,
    verifiedEmails: Set<String>,
    appLanguage: String,
    onLogout: () -> Unit,
    viewModel: KinoViewModel
) {
    AnimatedContent(
        targetState = uiState.currentTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "tab_switch"
    ) { tab ->
        when (tab) {
            KinoTab.HOME -> HomeScreen(
                uiState = uiState,
                onOpenDetail = { viewModel.openDetail(it) },
                onPlayVideo = { viewModel.startPlayback(it) },
                onToggleWatchlist = { viewModel.toggleWatchlist(it) },
                onSelectCategory = { viewModel.selectHomeCategory(it) },
                onOpenSearch = { viewModel.openDiscoverWithSearch() },
                onOpenDiscoverAi = { viewModel.selectTab(KinoTab.DISCOVER) },
                onOpenUpgrade = { viewModel.openUpgradeSheet() },
                appLanguage = appLanguage,
                onSelectLanguage = { viewModel.setAppLanguage(it) }
            )
            KinoTab.DISCOVER -> DiscoverScreen(
                uiState = uiState,
                curatorState = curatorState,
                allEpisodes = allEpisodes,
                focusSearchTrigger = discoverSearchFocusTrigger,
                onSearchChange = { viewModel.updateSearchQuery(it) },
                onSelectGenre = { viewModel.selectGenre(it) },
                onCuratorPromptChange = { viewModel.updateCuratorPrompt(it) },
                onAskCurator = { viewModel.askCurator(it) },
                onClearCurator = { viewModel.clearCurator() },
                onOpenDetail = { viewModel.openDetail(it) },
                onPlayEpisode = { parent, ep -> viewModel.startPlayback(parent, ep) }
            )
            KinoTab.LIBRARY -> LibraryScreen(
                uiState = uiState,
                downloadsMap = downloadsMap,
                videoReactions = videoReactions,
                openHistoryTrigger = openLibraryHistoryTrigger,
                onOpenDetail = { viewModel.openDetail(it) },
                onPlayVideo = { viewModel.startPlayback(it) },
                onRemoveWatchlist = { viewModel.toggleWatchlist(it) },
                onRemoveProgress = { viewModel.removeProgress(it) },
                onClearWatchHistory = { viewModel.clearWatchHistory() },
                onStartDownload = { viewModel.startDownload(it) },
                onRemoveDownload = { id, title -> viewModel.removeDownload(id, title) }
            )
            KinoTab.DOWNLOADS -> DownloadsScreen(
                videos = uiState.videos,
                downloadsMap = downloadsMap,
                downloadHistory = downloadHistory,
                defaultQuality = downloadQuality,
                activeTier = uiState.profile.activeTier,
                onOpenUpgrade = { tier -> viewModel.openUpgradeSheet(tier) },
                onSelectDefaultQuality = { viewModel.setDownloadQuality(it) },
                onPlayOffline = { viewModel.startPlayback(it) },
                onOpenDetail = { viewModel.openDetail(it) },
                onStartDownload = { video, quality -> viewModel.startDownload(video, quality) },
                onRemoveDownload = { id, title -> viewModel.removeDownload(id, title) },
                onDeleteHistoryEntry = { viewModel.deleteDownloadHistoryEntry(it) },
                onClearHistory = { viewModel.clearDownloadHistory() }
            )
            KinoTab.PROFILE -> ProfileScreen(
                uiState = uiState,
                currentAccount = currentAccount,
                allAccounts = allAccounts,
                hasAdminAccount = hasAdminAccount,
                membershipPlans = membershipPlans,
                supportSettings = supportSettings,
                verifiedEmails = verifiedEmails,
                videoReactions = videoReactions,
                onEmailVerified = { viewModel.markEmailVerified(it) },
                onSupportNotify = { msg -> viewModel.showSnackbar(msg) },
                onPlayVideo = { viewModel.startPlayback(it) },
                onRemoveProgress = { viewModel.removeProgress(it) },
                onClearWatchHistory = { viewModel.clearWatchHistory() },
                onOpenLibraryHistory = onOpenLibraryHistory,
                onOpenUpgrade = { viewModel.openUpgradeSheet() },
                onOpenUserLogin = { viewModel.openUserLogin() },
                onOpenUserSignUp = { viewModel.openUserSignUp() },
                onLogout = onLogout,
                onOpenAdmin = { viewModel.openAdminPanel() },
                onUpdateName = { viewModel.updateDisplayName(it) },
                onUpdateAccount = { name, email, currentPw, newPw, confirmPw, onSuccess, onError ->
                    viewModel.updateOwnAccount(name, email, currentPw, newPw, confirmPw, onSuccess, onError)
                },
                onSwitchAccount = { account, pw, onSuccess, onError ->
                    viewModel.switchUserAccount(account, pw, onSuccess, onError)
                },
                onToggleAutoplay = { viewModel.setAutoplayNext(it) },
                onToggleHdBadge = { viewModel.setShowHdBadge(it) },
                onToggleCountdown = { viewModel.setShowPreviewCountdown(it) }
            )
        }
    }
}
