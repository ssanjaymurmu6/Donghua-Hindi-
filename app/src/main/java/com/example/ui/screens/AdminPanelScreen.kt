package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.EpisodeEntity
import com.example.data.local.LocalVideoUploadHelper
import com.example.data.local.VideoEntity
import com.example.data.model.AccountRole
import com.example.data.model.BillingCycle
import com.example.data.model.CategoryItem
import com.example.data.model.ContentType
import com.example.data.model.EpisodeItem
import com.example.data.model.MembershipPlan
import com.example.data.model.MembershipTier
import com.example.data.model.PaymentRequest
import com.example.data.model.PaymentRequestStatus
import com.example.data.model.PaymentSettings
import com.example.data.model.SupportSettings
import com.example.data.model.UserAccount
import com.example.data.model.VideoItem
import com.example.ui.components.AdminSupportSettingsCard
import com.example.ui.components.KinoArtwork
import com.example.ui.components.SupportSettingsEditorDialog
import com.example.ui.components.TierBadge
import com.example.ui.components.tierColor
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LockedRose
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OnAmber
import com.example.ui.theme.RaisedGraphite
import com.example.viewmodel.KinoUiState

private enum class ConfirmActionType {
    DELETE_VIDEO,
    DELETE_EPISODE,
    DELETE_CATEGORY,
    DELETE_USER,
    CLEAR_PROGRESS,
    CLEAR_WATCHLIST,
    RESTORE_CATALOG,
    RESET_PLANS,
    RESTORE_CATEGORIES
}

@Composable
fun AdminPanelScreen(
    uiState: KinoUiState,
    allEpisodes: List<EpisodeItem>,
    allAccounts: List<UserAccount>,
    membershipPlans: List<MembershipPlan>,
    paymentSettings: PaymentSettings,
    supportSettings: SupportSettings = SupportSettings(),
    paymentRequests: List<PaymentRequest>,
    currentAccountId: Int?,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onSaveVideo: (VideoEntity) -> Unit,
    onUpdateVideoTier: (VideoItem, MembershipTier) -> Unit,
    onDeleteVideo: (VideoItem) -> Unit,
    onSetFeatured: (VideoItem) -> Unit,
    onSaveEpisode: (EpisodeEntity) -> Unit,
    onDeleteEpisode: (EpisodeItem) -> Unit,
    onStreamVideo: (VideoItem, EpisodeItem?) -> Unit = { _, _ -> },
    onSaveCategory: (
        existing: CategoryItem?,
        name: String,
        description: String,
        sortOrder: Int,
        isVisible: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onToggleCategoryVisibility: (CategoryItem) -> Unit,
    onMoveCategory: (CategoryItem, Boolean) -> Unit,
    onDeleteCategory: (CategoryItem) -> Unit,
    onRestoreDefaultCategories: () -> Unit,
    onSavePlan: (MembershipPlan) -> Unit,
    onResetPlans: () -> Unit,
    onSavePaymentSettings: (PaymentSettings) -> Unit,
    onSaveSupportSettings: (SupportSettings) -> Unit = {},
    onApprovePayment: (PaymentRequest) -> Unit,
    onRejectPayment: (PaymentRequest) -> Unit,
    onDeletePayment: (PaymentRequest) -> Unit,
    onAddPaymentRecord: (
        account: UserAccount?,
        userName: String,
        userEmail: String,
        tier: MembershipTier,
        cycle: BillingCycle,
        amountDisplay: String,
        referenceId: String,
        status: PaymentRequestStatus,
        applyMembership: Boolean
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onUpdateUserTier: (UserAccount, MembershipTier) -> Unit,
    onUpdateUser: (
        accountId: Int,
        displayName: String,
        email: String,
        role: AccountRole,
        tier: MembershipTier,
        cycle: BillingCycle,
        newPassword: String?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onDeleteUser: (UserAccount) -> Unit,
    onSwitchTier: (MembershipTier, BillingCycle) -> Unit,
    onClearAllProgress: () -> Unit,
    onClearAllWatchlist: () -> Unit,
    onRestoreDefaultCatalog: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var episodeSearchQuery by remember { mutableStateOf("") }
    var categorySearchQuery by remember { mutableStateOf("") }
    var selectedVideoCategoryFilter by remember { mutableStateOf("All") }
    var presetUploadGenre by remember { mutableStateOf<String?>(null) }
    var showVideoEditor by remember { mutableStateOf(false) }
    var editingVideo by remember { mutableStateOf<VideoItem?>(null) }
    var showEpisodeEditor by remember { mutableStateOf(false) }
    var editingEpisode by remember { mutableStateOf<EpisodeItem?>(null) }
    var episodeTargetSeriesId by remember { mutableStateOf<String?>(null) }
    var episodeLockSeries by remember { mutableStateOf(false) }
    var expandedVideoIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showCategoryEditor by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryItem?>(null) }
    var editingPlan by remember { mutableStateOf<MembershipPlan?>(null) }
    var showPaymentEditor by remember { mutableStateOf(false) }
    var showSupportEditor by remember { mutableStateOf(false) }
    var showAddManualPayment by remember { mutableStateOf(false) }
    var paymentSearchQuery by remember { mutableStateOf("") }
    var paymentStatusFilter by remember { mutableStateOf(AdminPaymentFilter.ALL) }
    var editingUser by remember { mutableStateOf<UserAccount?>(null) }
    var pendingDeleteVideo by remember { mutableStateOf<VideoItem?>(null) }
    var pendingDeleteEpisode by remember { mutableStateOf<EpisodeItem?>(null) }
    var pendingDeleteCategory by remember { mutableStateOf<CategoryItem?>(null) }
    var pendingDeleteUser by remember { mutableStateOf<UserAccount?>(null) }
    var confirmAction by remember { mutableStateOf<ConfirmActionType?>(null) }

    val episodesByVideoId = remember(allEpisodes) {
        allEpisodes.groupBy { it.seriesId }.mapValues { (_, list) ->
            list.sortedWith(compareBy<EpisodeItem> { it.episodeNumber }.thenBy { it.title })
        }
    }
    val allTitlesForEpisodes = remember(uiState.videos, episodesByVideoId) {
        uiState.videos.sortedWith(
            compareByDescending<VideoItem> { episodesByVideoId[it.id]?.size ?: 0 }
                .thenBy { it.type != ContentType.SERIES }
                .thenBy { it.title }
        )
    }
    var selectedSeriesFilter by remember { mutableStateOf<String?>(null) }

    val adminCategoryNames = remember(uiState.categories, uiState.videos) {
        val fromCats = uiState.categories.map { it.name }
        val extra = uiState.videos.map { it.genre }.distinct().filter { g ->
            fromCats.none { it.equals(g, ignoreCase = true) }
        }.sorted()
        listOf("All") + fromCats + extra
    }

    val filteredVideos = remember(uiState.videos, searchQuery, selectedVideoCategoryFilter) {
        val q = searchQuery.trim()
        uiState.videos.filter { video ->
            val catOk = selectedVideoCategoryFilter == "All" ||
                video.genre.equals(selectedVideoCategoryFilter, ignoreCase = true)
            val queryOk = q.isEmpty() ||
                video.title.contains(q, ignoreCase = true) ||
                video.genre.contains(q, ignoreCase = true) ||
                video.director.contains(q, ignoreCase = true) ||
                video.synopsis.contains(q, ignoreCase = true) ||
                video.requiredTier.label.contains(q, ignoreCase = true)
            catOk && queryOk
        }
    }

    val filteredEpisodes = remember(allEpisodes, selectedSeriesFilter, episodeSearchQuery, uiState.videos) {
        val q = episodeSearchQuery.trim()
        val videoById = uiState.videos.associateBy { it.id }
        allEpisodes.filter { ep ->
            val seriesOk = selectedSeriesFilter == null || ep.seriesId == selectedSeriesFilter
            val parentTitle = videoById[ep.seriesId]?.title.orEmpty()
            val queryOk = q.isEmpty() ||
                ep.title.contains(q, ignoreCase = true) ||
                ep.synopsis.contains(q, ignoreCase = true) ||
                parentTitle.contains(q, ignoreCase = true)
            seriesOk && queryOk
        }
    }

    val filteredCategories = remember(uiState.categories, categorySearchQuery) {
        val q = categorySearchQuery.trim()
        if (q.isEmpty()) uiState.categories else uiState.categories.filter {
            it.name.contains(q, ignoreCase = true) || it.description.contains(q, ignoreCase = true)
        }
    }

    val freeCount = uiState.videos.count { it.requiredTier == MembershipTier.FREE }
    val plusCount = uiState.videos.count { it.requiredTier == MembershipTier.PLUS }
    val premierCount = uiState.videos.count { it.requiredTier == MembershipTier.PREMIER }
    val adminCount = remember(allAccounts) { allAccounts.count { it.role == AccountRole.ADMIN } }
    val pendingPaymentsCount = remember(paymentRequests) {
        paymentRequests.count { it.status == PaymentRequestStatus.PENDING }
    }
    val approvedPaymentsCount = remember(paymentRequests) {
        paymentRequests.count { it.status == PaymentRequestStatus.APPROVED }
    }
    val rejectedPaymentsCount = remember(paymentRequests) {
        paymentRequests.count { it.status == PaymentRequestStatus.REJECTED }
    }
    val filteredPaymentRequests = remember(paymentRequests, paymentSearchQuery, paymentStatusFilter) {
        val q = paymentSearchQuery.trim()
        paymentRequests.filter { req ->
            val statusOk = when (paymentStatusFilter) {
                AdminPaymentFilter.ALL -> true
                AdminPaymentFilter.PENDING -> req.status == PaymentRequestStatus.PENDING
                AdminPaymentFilter.APPROVED -> req.status == PaymentRequestStatus.APPROVED
                AdminPaymentFilter.REJECTED -> req.status == PaymentRequestStatus.REJECTED
            }
            val queryOk = q.isEmpty() ||
                req.userName.contains(q, ignoreCase = true) ||
                req.userEmail.contains(q, ignoreCase = true) ||
                req.upiRefId.contains(q, ignoreCase = true) ||
                req.requestedTier.label.contains(q, ignoreCase = true) ||
                req.amountDisplay.contains(q, ignoreCase = true)
            statusOk && queryOk
        }
    }

    if (showVideoEditor) {
        val currentEditEpisodes = editingVideo?.let { episodesByVideoId[it.id].orEmpty() }.orEmpty()
        VideoEditorSheet(
            existing = editingVideo,
            categories = uiState.categories,
            initialGenre = presetUploadGenre ?: selectedVideoCategoryFilter.takeIf { it != "All" },
            episodes = currentEditEpisodes,
            onSaveEpisode = onSaveEpisode,
            onDeleteEpisode = { ep ->
                pendingDeleteEpisode = ep
                confirmAction = ConfirmActionType.DELETE_EPISODE
            },
            onStreamEpisode = { ep ->
                editingVideo?.let { onStreamVideo(it, ep) }
            },
            onSave = { entity ->
                onSaveVideo(entity)
                showVideoEditor = false
                editingVideo = null
                presetUploadGenre = null
            },
            onDismiss = {
                showVideoEditor = false
                editingVideo = null
                presetUploadGenre = null
            }
        )
    }

    if (showEpisodeEditor && allTitlesForEpisodes.isNotEmpty()) {
        val targetId = editingEpisode?.seriesId
            ?: episodeTargetSeriesId
            ?: selectedSeriesFilter
            ?: allTitlesForEpisodes.first().id
        val nextEpNum = ((episodesByVideoId[targetId]?.maxOfOrNull { it.episodeNumber }) ?: 0) + 1
        EpisodeEditorDialog(
            seriesList = allTitlesForEpisodes,
            initialSeriesId = targetId,
            existing = editingEpisode,
            defaultEpisodeNumber = nextEpNum,
            lockSeriesSelection = episodeLockSeries,
            onSave = { ep ->
                onSaveEpisode(ep)
                showEpisodeEditor = false
                editingEpisode = null
                episodeTargetSeriesId = null
                episodeLockSeries = false
            },
            onDismiss = {
                showEpisodeEditor = false
                editingEpisode = null
                episodeTargetSeriesId = null
                episodeLockSeries = false
            }
        )
    }

    if (showCategoryEditor) {
        CategoryEditorDialog(
            existing = editingCategory,
            defaultSortOrder = uiState.categories.size,
            onSave = { name, description, sortOrder, isVisible, onError ->
                onSaveCategory(
                    editingCategory,
                    name,
                    description,
                    sortOrder,
                    isVisible,
                    {
                        showCategoryEditor = false
                        editingCategory = null
                    },
                    onError
                )
            },
            onDismiss = {
                showCategoryEditor = false
                editingCategory = null
            }
        )
    }

    editingPlan?.let { plan ->
        MembershipPlanEditorSheet(
            plan = plan,
            currencySymbol = paymentSettings.currencySymbol,
            onSave = { updated ->
                onSavePlan(updated)
                editingPlan = null
            },
            onDismiss = { editingPlan = null }
        )
    }

    if (showPaymentEditor) {
        PaymentSettingsEditorSheet(
            settings = paymentSettings,
            onSave = { updated ->
                onSavePaymentSettings(updated)
                showPaymentEditor = false
            },
            onDismiss = { showPaymentEditor = false }
        )
    }

    if (showSupportEditor) {
        SupportSettingsEditorDialog(
            initial = supportSettings,
            onSave = { updated ->
                showSupportEditor = false
                onSaveSupportSettings(updated)
            },
            onDismiss = { showSupportEditor = false }
        )
    }

    if (showAddManualPayment) {
        AddManualPaymentDialog(
            accounts = allAccounts,
            plans = membershipPlans,
            paymentSettings = paymentSettings,
            onSave = { account, name, email, tier, cycle, amount, ref, status, applyMembership ->
                showAddManualPayment = false
                onAddPaymentRecord(account, name, email, tier, cycle, amount, ref, status, applyMembership)
            },
            onDismiss = { showAddManualPayment = false }
        )
    }

    editingUser?.let { account ->
        val isSoleAdmin = account.role == AccountRole.ADMIN && adminCount <= 1
        UserEditorDialog(
            account = account,
            isSoleAdmin = isSoleAdmin,
            plans = membershipPlans,
            onSave = { name, email, role, tier, cycle, newPassword, onError ->
                onUpdateUser(
                    account.id,
                    name,
                    email,
                    role,
                    tier,
                    cycle,
                    newPassword,
                    { editingUser = null },
                    onError
                )
            },
            onDismiss = { editingUser = null }
        )
    }

    confirmAction?.let { action ->
        val (title, body, confirmLabel) = when (action) {
            ConfirmActionType.DELETE_VIDEO -> Triple(
                "Delete Title?",
                "Remove \"${pendingDeleteVideo?.title.orEmpty()}\" and its episodes, watchlist entry, and progress?",
                "Delete"
            )
            ConfirmActionType.DELETE_EPISODE -> Triple(
                "Delete Episode?",
                "Remove \"${pendingDeleteEpisode?.title.orEmpty()}\" permanently?",
                "Delete"
            )
            ConfirmActionType.DELETE_CATEGORY -> Triple(
                "Delete Category?",
                "Remove \"${pendingDeleteCategory?.name.orEmpty()}\"? Linked videos keep their genre text.",
                "Delete"
            )
            ConfirmActionType.DELETE_USER -> Triple(
                "Remove Account?",
                "Delete local account \"${pendingDeleteUser?.email.orEmpty()}\" permanently?",
                "Delete"
            )
            ConfirmActionType.CLEAR_PROGRESS -> Triple(
                "Clear Watch Progress?",
                "Reset continue-watching timestamps for all titles on this device?",
                "Clear All"
            )
            ConfirmActionType.CLEAR_WATCHLIST -> Triple(
                "Clear Watchlist?",
                "Remove every saved item from My List?",
                "Clear"
            )
            ConfirmActionType.RESTORE_CATALOG -> Triple(
                "Restore Default Catalog?",
                "Re-insert the default Donghua Hindi titles and episodes with verified stream links.",
                "Restore"
            )
            ConfirmActionType.RESET_PLANS -> Triple(
                "Reset Membership Plans?",
                "Restore Free, Plus, and Premier plan names, pricing, taglines, and perks to defaults.",
                "Reset"
            )
            ConfirmActionType.RESTORE_CATEGORIES -> Triple(
                "Restore Default Categories?",
                "Re-insert the default genre categories (Neo-Noir, Sci-Fi, Action, Drama, Thriller, Adventure, Documentary).",
                "Restore"
            )
        }
        AlertDialog(
            onDismissRequest = { confirmAction = null },
            containerColor = ElevatedSlate,
            title = { Text(title, color = OffWhite) },
            text = { Text(body, color = MoonlightSilver) },
            confirmButton = {
                TextButton(
                    onClick = {
                        when (action) {
                            ConfirmActionType.DELETE_VIDEO -> pendingDeleteVideo?.let(onDeleteVideo)
                            ConfirmActionType.DELETE_EPISODE -> pendingDeleteEpisode?.let(onDeleteEpisode)
                            ConfirmActionType.DELETE_CATEGORY -> pendingDeleteCategory?.let(onDeleteCategory)
                            ConfirmActionType.DELETE_USER -> pendingDeleteUser?.let(onDeleteUser)
                            ConfirmActionType.CLEAR_PROGRESS -> onClearAllProgress()
                            ConfirmActionType.CLEAR_WATCHLIST -> onClearAllWatchlist()
                            ConfirmActionType.RESTORE_CATALOG -> onRestoreDefaultCatalog()
                            ConfirmActionType.RESET_PLANS -> onResetPlans()
                            ConfirmActionType.RESTORE_CATEGORIES -> onRestoreDefaultCategories()
                        }
                        pendingDeleteVideo = null
                        pendingDeleteEpisode = null
                        pendingDeleteCategory = null
                        pendingDeleteUser = null
                        confirmAction = null
                    }
                ) {
                    Text(
                        text = confirmLabel,
                        color = if (
                            action == ConfirmActionType.RESTORE_CATALOG ||
                            action == ConfirmActionType.RESET_PLANS ||
                            action == ConfirmActionType.RESTORE_CATEGORIES
                        ) {
                            CinemaAmber
                        } else {
                            LockedRose
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmAction = null }) {
                    Text("Cancel", color = MoonlightSilver)
                }
            }
        )
    }

    Scaffold(
        containerColor = Obsidian,
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1 || selectedTab == 2 || selectedTab == 4) {
                FloatingActionButton(
                    onClick = {
                        when (selectedTab) {
                            0 -> {
                                editingVideo = null
                                presetUploadGenre = selectedVideoCategoryFilter.takeIf { it != "All" }
                                showVideoEditor = true
                            }
                            1 -> {
                                editingEpisode = null
                                episodeTargetSeriesId = selectedSeriesFilter
                                episodeLockSeries = false
                                showEpisodeEditor = true
                            }
                            4 -> {
                                showAddManualPayment = true
                            }
                            else -> {
                                editingCategory = null
                                showCategoryEditor = true
                            }
                        }
                    },
                    containerColor = CinemaAmber,
                    contentColor = OnAmber,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .testTag("admin_fab_add")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = when (selectedTab) {
                            0 -> "Add title"
                            1 -> "Add episode"
                            4 -> "Record payment"
                            else -> "Add category"
                        }
                    )
                }
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .testTag("admin_panel_screen")
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            item(key = "topbar") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = OffWhite)
                    }
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = CinemaAmber,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Panel",
                            style = MaterialTheme.typography.headlineLarge,
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Donghua Hindi · Local Catalog Studio",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("admin_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Sign out admin",
                            tint = LockedRose
                        )
                    }
                }
            }

            // KPI Summary
            item(key = "kpis") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AdminKpiCard("Titles", uiState.videos.size.toString(), CinemaAmber, Modifier.weight(1f))
                    AdminKpiCard("Users", allAccounts.size.toString(), tierColor(MembershipTier.PREMIER), Modifier.weight(1f))
                    AdminKpiCard(
                        "Pending",
                        pendingPaymentsCount.toString(),
                        if (pendingPaymentsCount > 0) CinemaAmber else MoonlightSilver,
                        Modifier.weight(1f)
                    )
                    AdminKpiCard("F/+/★", "$freeCount/$plusCount/$premierCount", tierColor(MembershipTier.PLUS), Modifier.weight(1.2f))
                }
            }

            // Section Tabs
            item(key = "tabs") {
                val paymentsLabel = if (pendingPaymentsCount > 0) "Payments ($pendingPaymentsCount)" else "Payments"
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(
                        listOf("Videos", "Episodes", "Categories", "Plans", paymentsLabel, "Users", "System").withIndex().toList(),
                        key = { it.index }
                    ) { (idx, label) ->
                        val testKey = when (idx) {
                            4 -> "payments"
                            else -> label.lowercase()
                        }
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ElevatedSlate,
                                labelColor = MoonlightSilver,
                                selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                selectedLabelColor = CinemaAmber
                            ),
                            modifier = Modifier.testTag("admin_tab_$testKey")
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item(key = "video_search") {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search titles by name, genre, director…", color = MoonlightSilver) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MoonlightSilver) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = MoonlightSilver)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = ElevatedSlate,
                                unfocusedContainerColor = ElevatedSlate,
                                focusedBorderColor = CinemaAmber,
                                unfocusedBorderColor = CardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_video_search_input")
                        )
                    }

                    item(key = "video_category_chips") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(adminCategoryNames, key = { "admin_vcat_$it" }) { catName ->
                                val count = if (catName == "All") {
                                    uiState.videos.size
                                } else {
                                    uiState.videos.count { it.genre.equals(catName, ignoreCase = true) }
                                }
                                val selected = selectedVideoCategoryFilter.equals(catName, ignoreCase = true)
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedVideoCategoryFilter = catName },
                                    label = { Text("$catName ($count)", maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = ElevatedSlate,
                                        labelColor = MoonlightSilver,
                                        selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                        selectedLabelColor = CinemaAmber
                                    ),
                                    modifier = Modifier.testTag("admin_video_cat_filter_${catName.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }

                    if (selectedVideoCategoryFilter != "All") {
                        item(key = "video_cat_upload_banner") {
                            Surface(
                                color = ElevatedSlate,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.75.dp, CinemaAmber.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Category: $selectedVideoCategoryFilter",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = CinemaAmber
                                        )
                                        Text(
                                            text = "${filteredVideos.size} matching video(s) ready to stream",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MoonlightSilver
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            editingVideo = null
                                            presetUploadGenre = selectedVideoCategoryFilter
                                            showVideoEditor = true
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CinemaAmber,
                                            contentColor = OnAmber
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("admin_upload_in_selected_category")
                                    ) {
                                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Upload")
                                    }
                                }
                            }
                        }
                    }

                    if (filteredVideos.isEmpty()) {
                        item(key = "no_filtered_videos") {
                            Surface(
                                color = ElevatedSlate,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No videos in this filter yet. Tap Upload or + to add a video.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MoonlightSilver,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    } else {
                        items(filteredVideos, key = { it.id }) { video ->
                            val videoEpisodes = episodesByVideoId[video.id].orEmpty()
                            AdminVideoRow(
                                video = video,
                                categories = uiState.categories,
                                episodes = videoEpisodes,
                                isExpanded = video.id in expandedVideoIds,
                                onToggleExpand = {
                                    expandedVideoIds = if (video.id in expandedVideoIds) {
                                        expandedVideoIds - video.id
                                    } else {
                                        expandedVideoIds + video.id
                                    }
                                },
                                plans = membershipPlans,
                                onStream = { onStreamVideo(video, null) },
                                onToggleFeatured = { onSetFeatured(video) },
                                onSelectTier = { tier -> onUpdateVideoTier(video, tier) },
                                onSelectCategory = { newCategory ->
                                    onSaveVideo(
                                        VideoEntity(
                                            id = video.id,
                                            title = video.title,
                                            synopsis = video.synopsis,
                                            genre = newCategory,
                                            releaseYear = video.releaseYear,
                                            durationSeconds = video.durationSeconds,
                                            requiredTier = video.requiredTier.name,
                                            type = video.type.name,
                                            streamUrl = video.streamUrl,
                                            posterRes = video.posterRes,
                                            backdropRes = video.backdropRes,
                                            accentHex = video.accentHex,
                                            rating = video.rating,
                                            director = video.director,
                                            castCsv = video.cast.joinToString("|"),
                                            isFeatured = video.isFeatured,
                                            isOriginal = video.isOriginal,
                                            isAwardWinner = video.isAwardWinner,
                                            qualityTag = video.qualityTag,
                                            tagsCsv = video.tags.joinToString("|"),
                                            thumbnailUrl = video.thumbnailUrl
                                        )
                                    )
                                },
                                onAddEpisode = {
                                    editingEpisode = null
                                    episodeTargetSeriesId = video.id
                                    episodeLockSeries = true
                                    showEpisodeEditor = true
                                },
                                onEditEpisode = { ep ->
                                    editingEpisode = ep
                                    episodeTargetSeriesId = video.id
                                    episodeLockSeries = true
                                    showEpisodeEditor = true
                                },
                                onStreamEpisode = { ep -> onStreamVideo(video, ep) },
                                onDeleteEpisode = { ep ->
                                    pendingDeleteEpisode = ep
                                    confirmAction = ConfirmActionType.DELETE_EPISODE
                                },
                                onMoveEpisode = { idx, moveUp ->
                                    swapEpisodeOrder(videoEpisodes, idx, moveUp, onSaveEpisode)
                                },
                                onEdit = {
                                    editingVideo = video
                                    presetUploadGenre = null
                                    showVideoEditor = true
                                },
                                onDelete = {
                                    pendingDeleteVideo = video
                                    confirmAction = ConfirmActionType.DELETE_VIDEO
                                }
                            )
                        }
                    }
                }

                1 -> {
                    item(key = "episode_search") {
                        OutlinedTextField(
                            value = episodeSearchQuery,
                            onValueChange = { episodeSearchQuery = it },
                            placeholder = { Text("Search episodes or series…", color = MoonlightSilver) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MoonlightSilver) },
                            trailingIcon = {
                                if (episodeSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { episodeSearchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear episode search", tint = MoonlightSilver)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = ElevatedSlate,
                                unfocusedContainerColor = ElevatedSlate,
                                focusedBorderColor = CinemaAmber,
                                unfocusedBorderColor = CardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_episode_search_input")
                        )
                    }

                    item(key = "series_filter") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedSeriesFilter == null,
                                    onClick = { selectedSeriesFilter = null },
                                    label = { Text("All (${allEpisodes.size})") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                        selectedLabelColor = CinemaAmber
                                    )
                                )
                            }
                            items(allTitlesForEpisodes, key = { it.id }) { titleItem ->
                                val epCount = episodesByVideoId[titleItem.id]?.size ?: 0
                                FilterChip(
                                    selected = selectedSeriesFilter == titleItem.id,
                                    onClick = { selectedSeriesFilter = titleItem.id },
                                    label = {
                                        Text(
                                            text = if (epCount > 0) "${titleItem.title} ($epCount)" else titleItem.title,
                                            maxLines = 1
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                        selectedLabelColor = CinemaAmber
                                    )
                                )
                            }
                        }
                    }

                    val groupedByMovie = filteredEpisodes
                        .groupBy { it.seriesId }
                        .entries
                        .sortedByDescending { it.value.size }

                    if (groupedByMovie.isEmpty()) {
                        val selectedTitle = selectedSeriesFilter?.let { id ->
                            uiState.videos.firstOrNull { it.id == id }
                        }
                        item(key = "no_eps") {
                            Surface(
                                color = ElevatedSlate,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.75.dp, CardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Text(
                                        text = if (selectedTitle != null) {
                                            "No episodes in \"${selectedTitle.title}\" yet."
                                        } else {
                                            "No matching episodes. Tap + to upload or add one."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MoonlightSilver
                                    )
                                    if (selectedTitle != null) {
                                        Button(
                                            onClick = {
                                                editingEpisode = null
                                                episodeTargetSeriesId = selectedTitle.id
                                                episodeLockSeries = true
                                                showEpisodeEditor = true
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = CinemaAmber,
                                                contentColor = OnAmber
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Add Episode 1")
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        groupedByMovie.forEach { (movieId, rawEps) ->
                            val parentVideo = uiState.videos.firstOrNull { it.id == movieId }
                            val orderedEps = rawEps.sortedWith(compareBy<EpisodeItem> { it.episodeNumber }.thenBy { it.title })
                            val fullMovieEpisodes = episodesByVideoId[movieId].orEmpty()
                            val nextEpNum = (fullMovieEpisodes.maxOfOrNull { it.episodeNumber } ?: 0) + 1
                            item(key = "group_header_$movieId") {
                                Surface(
                                    color = RaisedGraphite,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(0.75.dp, CinemaAmber.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        if (parentVideo != null) {
                                            Box(
                                                modifier = Modifier
                                                    .width(36.dp)
                                                    .aspectRatio(3f / 4f)
                                                    .clip(RoundedCornerShape(6.dp))
                                            ) {
                                                KinoArtwork(
                                                    resId = parentVideo.posterRes,
                                                    imageUrl = parentVideo.thumbnailUrl,
                                                    contentDescription = parentVideo.title,
                                                    tintHex = parentVideo.accentHex,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            Spacer(Modifier.width(10.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = parentVideo?.title ?: movieId,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = OffWhite,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (parentVideo != null) {
                                                    "${parentVideo.genre} · ${orderedEps.size} ep(s)"
                                                } else {
                                                    "${orderedEps.size} ep(s)"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CinemaAmber,
                                                maxLines = 1
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                editingEpisode = null
                                                episodeTargetSeriesId = movieId
                                                episodeLockSeries = true
                                                showEpisodeEditor = true
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = CinemaAmber,
                                                contentColor = OnAmber
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Ep $nextEpNum")
                                        }
                                    }
                                }
                            }
                            items(orderedEps, key = { it.id }) { ep ->
                                val idxInFull = fullMovieEpisodes.indexOfFirst { it.id == ep.id }
                                val parentTitle = parentVideo?.title ?: ep.seriesId
                                AdminEpisodeRow(
                                    episode = ep,
                                    seriesTitle = parentTitle,
                                    canMoveUp = idxInFull > 0,
                                    canMoveDown = idxInFull >= 0 && idxInFull < fullMovieEpisodes.lastIndex,
                                    onMoveUp = {
                                        if (idxInFull > 0) {
                                            swapEpisodeOrder(fullMovieEpisodes, idxInFull, moveUp = true, onSaveEpisode)
                                        }
                                    },
                                    onMoveDown = {
                                        if (idxInFull >= 0 && idxInFull < fullMovieEpisodes.lastIndex) {
                                            swapEpisodeOrder(fullMovieEpisodes, idxInFull, moveUp = false, onSaveEpisode)
                                        }
                                    },
                                    onStream = { if (parentVideo != null) onStreamVideo(parentVideo, ep) },
                                    onEdit = {
                                        editingEpisode = ep
                                        episodeTargetSeriesId = movieId
                                        episodeLockSeries = true
                                        showEpisodeEditor = true
                                    },
                                    onDelete = {
                                        pendingDeleteEpisode = ep
                                        confirmAction = ConfirmActionType.DELETE_EPISODE
                                    }
                                )
                            }
                        }
                    }
                }

                2 -> {
                    item(key = "category_search") {
                        OutlinedTextField(
                            value = categorySearchQuery,
                            onValueChange = { categorySearchQuery = it },
                            placeholder = { Text("Search categories…", color = MoonlightSilver) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MoonlightSilver) },
                            trailingIcon = {
                                if (categorySearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { categorySearchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear category search", tint = MoonlightSilver)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = ElevatedSlate,
                                unfocusedContainerColor = ElevatedSlate,
                                focusedBorderColor = CinemaAmber,
                                unfocusedBorderColor = CardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_category_search_input")
                        )
                    }

                    item(key = "categories_header") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val visibleCount = uiState.categories.count { it.isVisible }
                            Text(
                                text = "Categories ($visibleCount visible / ${uiState.categories.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = OffWhite
                            )
                            TextButton(
                                onClick = { confirmAction = ConfirmActionType.RESTORE_CATEGORIES },
                                modifier = Modifier.testTag("admin_restore_categories_button")
                            ) {
                                Text("Restore Defaults", color = CinemaAmber)
                            }
                        }
                    }

                    if (filteredCategories.isEmpty()) {
                        item(key = "no_categories") {
                            Surface(
                                color = ElevatedSlate,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (categorySearchQuery.isBlank()) {
                                        "No categories configured yet. Tap + to add your first category or restore defaults."
                                    } else {
                                        "No categories match \"$categorySearchQuery\"."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MoonlightSilver,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    } else {
                        items(
                            filteredCategories.withIndex().toList(),
                            key = { "cat_${it.value.id}" }
                        ) { (idx, category) ->
                            val videoCount = uiState.videos.count {
                                it.genre.equals(category.name, ignoreCase = true)
                            }
                            AdminCategoryRow(
                                category = category,
                                videoCount = videoCount,
                                canMoveUp = categorySearchQuery.isBlank() && idx > 0,
                                canMoveDown = categorySearchQuery.isBlank() && idx < filteredCategories.lastIndex,
                                onMoveUp = { onMoveCategory(category, true) },
                                onMoveDown = { onMoveCategory(category, false) },
                                onToggleVisibility = { onToggleCategoryVisibility(category) },
                                onUploadToCategory = {
                                    editingVideo = null
                                    presetUploadGenre = category.name
                                    showVideoEditor = true
                                },
                                onViewCategoryVideos = {
                                    selectedVideoCategoryFilter = category.name
                                    selectedTab = 0
                                },
                                onEdit = {
                                    editingCategory = category
                                    showCategoryEditor = true
                                },
                                onDelete = {
                                    pendingDeleteCategory = category
                                    confirmAction = ConfirmActionType.DELETE_CATEGORY
                                }
                            )
                        }
                    }
                }

                3 -> {
                    item(key = "payment_settings_card") {
                        AdminPaymentSettingsCard(
                            settings = paymentSettings,
                            onEdit = { showPaymentEditor = true }
                        )
                    }

                    item(key = "support_settings_card") {
                        AdminSupportSettingsCard(
                            settings = supportSettings,
                            onEdit = { showSupportEditor = true }
                        )
                    }

                    item(key = "plans_header") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Editable Plans (${paymentSettings.currencyCode})",
                                style = MaterialTheme.typography.titleMedium,
                                color = OffWhite
                            )
                            TextButton(
                                onClick = { confirmAction = ConfirmActionType.RESET_PLANS },
                                modifier = Modifier.testTag("admin_reset_plans_button")
                            ) {
                                Text("Reset Defaults", color = CinemaAmber)
                            }
                        }
                    }

                    items(membershipPlans, key = { "plan_${it.tier.name}" }) { plan ->
                        val unlockedTitleCount = uiState.videos.count { it.requiredTier == plan.tier }
                        AdminPlanCard(
                            plan = plan,
                            titleCount = unlockedTitleCount,
                            onEdit = { editingPlan = plan }
                        )
                    }
                }

                4 -> {
                    item(key = "payment_summary") {
                        AdminPaymentHistorySummaryCard(
                            requests = paymentRequests,
                            currencySymbol = paymentSettings.currencySymbol,
                            onAddPayment = { showAddManualPayment = true }
                        )
                    }

                    item(key = "payment_filters") {
                        AdminPaymentSearchAndFilters(
                            query = paymentSearchQuery,
                            selectedFilter = paymentStatusFilter,
                            allCount = paymentRequests.size,
                            pendingCount = pendingPaymentsCount,
                            approvedCount = approvedPaymentsCount,
                            rejectedCount = rejectedPaymentsCount,
                            onQueryChange = { paymentSearchQuery = it },
                            onSelectFilter = { paymentStatusFilter = it }
                        )
                    }

                    if (filteredPaymentRequests.isEmpty()) {
                        item(key = "no_payments") {
                            Surface(
                                color = ElevatedSlate,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.75.dp, CardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Text(
                                        text = if (paymentRequests.isEmpty()) {
                                            "No membership payments recorded yet"
                                        } else {
                                            "No matching payment records"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OffWhite
                                    )
                                    Text(
                                        text = if (paymentRequests.isEmpty()) {
                                            "Configure your UPI ID in Plans so members can pay via QR code, or record a manual membership payment right here."
                                        } else {
                                            "Try clearing your search or choosing another status filter."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MoonlightSilver
                                    )
                                    if (paymentRequests.isEmpty()) {
                                        Button(
                                            onClick = { showAddManualPayment = true },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = CinemaAmber,
                                                contentColor = OnAmber
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("admin_empty_add_payment_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Record First Payment")
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(filteredPaymentRequests, key = { "pay_${it.id}" }) { req ->
                            AdminPaymentRequestRow(
                                request = req,
                                onApprove = { onApprovePayment(req) },
                                onReject = { onRejectPayment(req) },
                                onDelete = { onDeletePayment(req) }
                            )
                        }
                    }
                }

                5 -> {
                    if (allAccounts.isEmpty()) {
                        item(key = "no_users") {
                            Surface(
                                color = ElevatedSlate,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No registered local accounts yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MoonlightSilver,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    } else {
                        items(allAccounts, key = { "account_${it.id}" }) { account ->
                            val isSoleAdmin = account.role == AccountRole.ADMIN && adminCount <= 1
                            AdminUserRow(
                                account = account,
                                plans = membershipPlans,
                                isCurrent = account.id == currentAccountId,
                                canDelete = !isSoleAdmin,
                                onEdit = { editingUser = account },
                                onSelectTier = { tier -> onUpdateUserTier(account, tier) },
                                onDelete = {
                                    pendingDeleteUser = account
                                    confirmAction = ConfirmActionType.DELETE_USER
                                }
                            )
                        }
                    }
                }

                6 -> {
                    item(key = "tier_tester") {
                        Surface(
                            color = ElevatedSlate,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(0.75.dp, CardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Quick Tier Switch (Preview Testing)", style = MaterialTheme.typography.titleMedium, color = OffWhite)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Switch active membership instantly to verify locked 15s previews vs full playback.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlightSilver
                                )
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    MembershipTier.entries.forEach { tier ->
                                        val isActive = uiState.profile.activeTier == tier
                                        Button(
                                            onClick = { onSwitchTier(tier, uiState.profile.billingCycle) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isActive) CinemaAmber else RaisedGraphite,
                                                contentColor = if (isActive) OnAmber else OffWhite
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Text(tier.label, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "db_actions") {
                        Surface(
                            color = ElevatedSlate,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(0.75.dp, CardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Local Database Controls", style = MaterialTheme.typography.titleMedium, color = OffWhite)
                                Text(
                                    "Saved watchlist: ${uiState.watchlistIds.size} · Watch progress rows: ${uiState.progressMap.size}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlightSilver
                                )
                                HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))
                                AdminActionRow(
                                    icon = Icons.Rounded.History,
                                    title = "Clear All Watch Progress",
                                    tint = LockedRose,
                                    onClick = { confirmAction = ConfirmActionType.CLEAR_PROGRESS }
                                )
                                AdminActionRow(
                                    icon = Icons.Rounded.BookmarkRemove,
                                    title = "Clear Watchlist",
                                    tint = LockedRose,
                                    onClick = { confirmAction = ConfirmActionType.CLEAR_WATCHLIST }
                                )
                                AdminActionRow(
                                    icon = Icons.Rounded.Restore,
                                    title = "Restore Default Catalog",
                                    tint = CinemaAmber,
                                    onClick = { confirmAction = ConfirmActionType.RESTORE_CATALOG }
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
private fun AdminKpiCard(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, CardBorder),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = valueColor, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MoonlightSilver)
        }
    }
}

@Composable
private fun AdminVideoRow(
    video: VideoItem,
    categories: List<CategoryItem>,
    episodes: List<EpisodeItem>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    plans: List<MembershipPlan>,
    onStream: () -> Unit,
    onToggleFeatured: () -> Unit,
    onSelectTier: (MembershipTier) -> Unit,
    onSelectCategory: (String) -> Unit,
    onAddEpisode: () -> Unit,
    onEditEpisode: (EpisodeItem) -> Unit,
    onStreamEpisode: (EpisodeItem) -> Unit,
    onDeleteEpisode: (EpisodeItem) -> Unit,
    onMoveEpisode: (index: Int, moveUp: Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val planLabelMap = remember(plans) { plans.associate { it.tier to it.displayName } }
    val isLocalFile = LocalVideoUploadHelper.isLocalStream(video.streamUrl)
    val nextEpNum = (episodes.maxOfOrNull { it.episodeNumber } ?: 0) + 1
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            0.75.dp,
            if (isExpanded || video.isFeatured) CinemaAmber.copy(alpha = 0.7f) else CardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_video_row_${video.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(56.dp)
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    KinoArtwork(
                        resId = video.posterRes,
                        imageUrl = video.thumbnailUrl,
                        contentDescription = video.title,
                        tintHex = video.accentHex,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = OffWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${video.type.label} · ${video.genre} · ${video.formattedDuration}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        TierBadge(tier = video.requiredTier)
                        if (isLocalFile) {
                            Surface(
                                color = EmeraldSuccess.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "LOCAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (video.isFeatured) {
                            Text("HERO", style = MaterialTheme.typography.labelSmall, color = CinemaAmber, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                IconButton(
                    onClick = onStream,
                    modifier = Modifier.testTag("admin_stream_${video.id}")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Stream ${video.title}", tint = EmeraldSuccess)
                }
                IconButton(
                    onClick = onToggleFeatured,
                    modifier = Modifier.testTag("admin_feature_${video.id}")
                ) {
                    Icon(
                        imageVector = if (video.isFeatured) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Set featured hero",
                        tint = if (video.isFeatured) CinemaAmber else MoonlightSilver
                    )
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("admin_edit_${video.id}")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit title", tint = OffWhite)
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("admin_delete_${video.id}")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete title", tint = LockedRose)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Access:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MoonlightSilver
                )
                MembershipTier.entries.forEach { tier ->
                    val selected = video.requiredTier == tier
                    FilterChip(
                        selected = selected,
                        onClick = { if (!selected) onSelectTier(tier) },
                        label = { Text(planLabelMap[tier] ?: tier.label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = RaisedGraphite,
                            labelColor = MoonlightSilver,
                            selectedContainerColor = tierColor(tier).copy(alpha = 0.22f),
                            selectedLabelColor = tierColor(tier)
                        ),
                        modifier = Modifier.testTag("admin_video_${video.id}_tier_${tier.name.lowercase()}")
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = isExpanded,
                    onClick = onToggleExpand,
                    label = {
                        Text(
                            text = "Category & Episodes (${episodes.size})",
                            maxLines = 1,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse episodes" else "Expand episodes",
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = RaisedGraphite,
                        labelColor = CinemaAmber,
                        selectedContainerColor = CinemaAmber.copy(alpha = 0.2f),
                        selectedLabelColor = CinemaAmber,
                        iconColor = CinemaAmber,
                        selectedLeadingIconColor = CinemaAmber
                    ),
                    modifier = Modifier.testTag("admin_video_episodes_toggle_${video.id}")
                )
                TextButton(
                    onClick = onAddEpisode,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_video_quick_add_ep_${video.id}")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = CinemaAmber, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ep $nextEpNum", color = CinemaAmber, fontWeight = FontWeight.Bold)
                }
            }

            if (isExpanded) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = RaisedGraphite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.5.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(10.dp)
                    ) {
                        if (categories.isNotEmpty()) {
                            Text(
                                text = "Category (tap to change)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MoonlightSilver
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(categories, key = { "${video.id}_cat_${it.id}" }) { cat ->
                                    val selected = video.genre.equals(cat.name, ignoreCase = true)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { if (!selected) onSelectCategory(cat.name) },
                                        label = {
                                            Text(
                                                text = cat.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = ElevatedSlate,
                                            labelColor = MoonlightSilver,
                                            selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                            selectedLabelColor = CinemaAmber
                                        )
                                    )
                                }
                            }
                            HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))
                        }

                        Text(
                            text = "Episodes inside ${video.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = OffWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (episodes.isEmpty()) {
                            Text(
                                text = "No episodes yet. Tap + Ep 1 above to add line-by-line episodes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MoonlightSilver
                            )
                        } else {
                            episodes.forEachIndexed { idx, ep ->
                                val epLocal = LocalVideoUploadHelper.isLocalStream(ep.streamUrl)
                                Surface(
                                    color = ElevatedSlate,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.5.dp, CardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                color = CinemaAmber.copy(alpha = 0.16f),
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = ep.episodeNumber.toString(),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = CinemaAmber,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = ep.title,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = OffWhite,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = if (epLocal) "${ep.formattedDuration} · LOCAL" else ep.formattedDuration,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (epLocal) EmeraldSuccess else MoonlightSilver
                                                )
                                            }
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            IconButton(
                                                onClick = { onMoveEpisode(idx, true) },
                                                enabled = idx > 0
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ArrowUpward,
                                                    contentDescription = "Move up",
                                                    tint = if (idx > 0) MoonlightSilver else MoonlightSilver.copy(alpha = 0.25f)
                                                )
                                            }
                                            IconButton(
                                                onClick = { onMoveEpisode(idx, false) },
                                                enabled = idx < episodes.lastIndex
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ArrowDownward,
                                                    contentDescription = "Move down",
                                                    tint = if (idx < episodes.lastIndex) MoonlightSilver else MoonlightSilver.copy(alpha = 0.25f)
                                                )
                                            }
                                            IconButton(onClick = { onStreamEpisode(ep) }) {
                                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Stream episode", tint = EmeraldSuccess)
                                            }
                                            IconButton(onClick = { onEditEpisode(ep) }) {
                                                Icon(Icons.Rounded.Edit, contentDescription = "Edit episode", tint = OffWhite)
                                            }
                                            IconButton(onClick = { onDeleteEpisode(ep) }) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete episode", tint = LockedRose)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminEpisodeRow(
    episode: EpisodeItem,
    seriesTitle: String,
    canMoveUp: Boolean = false,
    canMoveDown: Boolean = false,
    onMoveUp: () -> Unit = {},
    onMoveDown: () -> Unit = {},
    onStream: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isLocalFile = LocalVideoUploadHelper.isLocalStream(episode.streamUrl)
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = RaisedGraphite,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = episode.episodeNumber.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = CinemaAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        episode.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = OffWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isLocalFile) "$seriesTitle · ${episode.formattedDuration} · LOCAL" else "$seriesTitle · ${episode.formattedDuration}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isLocalFile) EmeraldSuccess else MoonlightSilver,
                        maxLines = 1
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = "Move episode up",
                        tint = if (canMoveUp) MoonlightSilver else MoonlightSilver.copy(alpha = 0.25f)
                    )
                }
                IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = "Move episode down",
                        tint = if (canMoveDown) MoonlightSilver else MoonlightSilver.copy(alpha = 0.25f)
                    )
                }
                IconButton(
                    onClick = onStream,
                    modifier = Modifier.testTag("admin_stream_ep_${episode.id}")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Stream episode", tint = EmeraldSuccess)
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit episode", tint = OffWhite)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete episode", tint = LockedRose)
                }
            }
        }
    }
}

@Composable
private fun AdminActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Surface(
        color = RaisedGraphite,
        shape = RoundedCornerShape(12.dp),
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = OffWhite)
        }
    }
}

@Composable
private fun AdminPaymentSettingsCard(
    settings: PaymentSettings,
    onEdit: () -> Unit
) {
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CinemaAmber.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_payment_settings_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Payment · ${settings.currencySymbol} ${settings.currencyCode}",
                    style = MaterialTheme.typography.titleMedium,
                    color = CinemaAmber,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (settings.upiId.isNotBlank()) {
                        "UPI: ${settings.upiId} (${settings.payeeName})"
                    } else {
                        "No UPI ID set · Tap edit to configure INR/UPI checkout"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = OffWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (settings.paymentNote.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = settings.paymentNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MoonlightSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("admin_edit_payment_settings")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit INR payment settings",
                    tint = CinemaAmber
                )
            }
        }
    }
}

@Composable
private fun AdminPlanCard(
    plan: MembershipPlan,
    titleCount: Int,
    onEdit: () -> Unit
) {
    val accent = tierColor(plan.tier)
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_plan_card_${plan.tier.name.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = plan.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = plan.qualityLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${plan.monthlyPrice}/mo · ${plan.annualPrice}/yr · $titleCount titles",
                        style = MaterialTheme.typography.bodySmall,
                        color = OffWhite
                    )
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("admin_edit_plan_${plan.tier.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit ${plan.displayName} plan",
                        tint = CinemaAmber
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = plan.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = MoonlightSilver
            )
            if (plan.perks.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = plan.perks.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = OffWhite.copy(alpha = 0.8f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AdminUserRow(
    account: UserAccount,
    plans: List<MembershipPlan>,
    isCurrent: Boolean,
    canDelete: Boolean,
    onEdit: () -> Unit,
    onSelectTier: (MembershipTier) -> Unit,
    onDelete: () -> Unit
) {
    val isAdmin = account.role == AccountRole.ADMIN
    val roleColor = if (isAdmin) CinemaAmber else tierColor(MembershipTier.PLUS)
    val planLabelMap = remember(plans) { plans.associate { it.tier to it.displayName } }
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, if (isCurrent) CinemaAmber.copy(alpha = 0.7f) else CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_user_row_${account.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(roleColor.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = account.initials,
                        style = MaterialTheme.typography.titleMedium,
                        color = roleColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isCurrent) "${account.displayName} (You)" else account.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            color = roleColor.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = account.role.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = roleColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${account.email} · ${if (account.billingCycle == BillingCycle.MONTHLY) "Monthly" else "Annual"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("admin_edit_user_${account.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit account",
                        tint = OffWhite
                    )
                }
                IconButton(
                    onClick = onDelete,
                    enabled = canDelete,
                    modifier = Modifier.testTag("admin_delete_user_${account.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = if (canDelete) "Delete account" else "Sole admin cannot be deleted",
                        tint = if (canDelete) LockedRose else MoonlightSilver.copy(alpha = 0.35f)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Plan:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MoonlightSilver
                )
                MembershipTier.entries.forEach { tier ->
                    val selected = account.activeTier == tier
                    FilterChip(
                        selected = selected,
                        onClick = { if (!selected) onSelectTier(tier) },
                        label = { Text(planLabelMap[tier] ?: tier.label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = RaisedGraphite,
                            labelColor = MoonlightSilver,
                            selectedContainerColor = tierColor(tier).copy(alpha = 0.22f),
                            selectedLabelColor = tierColor(tier)
                        ),
                        modifier = Modifier.testTag("admin_user_${account.id}_tier_${tier.name.lowercase()}")
                    )
                }
            }
        }
    }
}
