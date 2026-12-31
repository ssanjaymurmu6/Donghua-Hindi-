package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.EditProfileDialog
import com.example.ui.components.SwitchAccountSheet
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
import com.example.data.model.AccountRole
import com.example.data.model.MembershipPlan
import com.example.data.model.SupportSettings
import com.example.data.model.UserAccount
import com.example.data.model.VideoItem
import com.example.data.model.VideoReaction
import com.example.ui.components.KinoArtwork
import com.example.ui.components.SocialLinksSection
import com.example.ui.components.SupportHelpCard
import com.example.viewmodel.KinoUiState

@Composable
fun ProfileScreen(
    uiState: KinoUiState,
    currentAccount: UserAccount?,
    allAccounts: List<UserAccount>,
    hasAdminAccount: Boolean,
    membershipPlans: List<MembershipPlan>,
    supportSettings: SupportSettings = SupportSettings(),
    verifiedEmails: Set<String> = emptySet(),
    videoReactions: Map<String, VideoReaction> = emptyMap(),
    onEmailVerified: (String) -> Unit = {},
    onSupportNotify: (String) -> Unit = {},
    onPlayVideo: (VideoItem) -> Unit = {},
    onRemoveProgress: (String) -> Unit = {},
    onClearWatchHistory: () -> Unit = {},
    onOpenLibraryHistory: () -> Unit = {},
    onOpenUpgrade: () -> Unit,
    onOpenUserLogin: () -> Unit,
    onOpenUserSignUp: () -> Unit,
    onLogout: () -> Unit,
    onOpenAdmin: () -> Unit,
    onUpdateName: (String) -> Unit,
    onUpdateAccount: (
        displayName: String,
        email: String,
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onSwitchAccount: (
        account: UserAccount,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onToggleAutoplay: (Boolean) -> Unit,
    onToggleHdBadge: (Boolean) -> Unit,
    onToggleCountdown: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showSwitchSheet by remember { mutableStateOf(false) }
    val activeTier = uiState.profile.activeTier
    val activePlan = remember(membershipPlans, activeTier) {
        membershipPlans.firstOrNull { it.tier == activeTier } ?: MembershipPlan.fromDefault(activeTier)
    }
    val accent = tierColor(activeTier)

    if (showEditProfileDialog) {
        EditProfileDialog(
            currentAccount = currentAccount,
            guestName = uiState.profile.displayName,
            onUpdateGuestName = onUpdateName,
            onUpdateAccount = onUpdateAccount,
            onOpenSignUp = onOpenUserSignUp,
            verifiedEmails = verifiedEmails,
            onEmailVerified = onEmailVerified,
            onDismiss = { showEditProfileDialog = false }
        )
    }

    if (showSwitchSheet) {
        SwitchAccountSheet(
            accounts = allAccounts,
            currentAccountId = currentAccount?.id,
            onSwitchAccount = onSwitchAccount,
            onAddAccount = onOpenUserSignUp,
            onDismiss = { showSwitchSheet = false }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen")
    ) {
        item(key = "header") {
            Text(
                text = stringResource(R.string.profile_title),
                style = MaterialTheme.typography.displayMedium,
                color = OffWhite,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        // Local Member Card
        item(key = "member_card") {
            Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(0.75.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(18.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = uiState.profile.initials,
                            style = MaterialTheme.typography.headlineMedium,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = currentAccount?.displayName ?: uiState.profile.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = OffWhite
                            )
                            if (currentAccount != null) {
                                Surface(
                                    color = if (currentAccount.role == AccountRole.ADMIN) CinemaAmber.copy(alpha = 0.2f) else accent.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = currentAccount.role.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (currentAccount.role == AccountRole.ADMIN) CinemaAmber else accent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        if (currentAccount != null) {
                            val isGmailVerified = currentAccount.email.trim().lowercase() in verifiedEmails
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = currentAccount.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlightSilver,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isGmailVerified) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = "Gmail verified with Google",
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                    IconButton(
                        onClick = { showEditProfileDialog = true },
                        modifier = Modifier.testTag("profile_edit_name_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit profile name, email and password",
                            tint = CinemaAmber
                        )
                    }
                }
            }
        }

        // Account Authentication & Switch User Controls
        item(key = "auth_actions") {
            if (currentAccount == null) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onOpenUserLogin,
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaAmber, contentColor = OnAmber),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_login_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("User Login")
                        }
                        OutlinedButton(
                            onClick = onOpenUserSignUp,
                            border = BorderStroke(1.dp, CinemaAmber.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_signup_button")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = CinemaAmber, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sign Up", color = OffWhite)
                        }
                    }
                    if (allAccounts.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { showSwitchSheet = true },
                            border = BorderStroke(1.dp, CardBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_switch_user_button")
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = CinemaAmber, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Switch Saved Account (${allAccounts.size})", color = OffWhite)
                        }
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { showEditProfileDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaAmber, contentColor = OnAmber),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_edit_account_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Profile")
                        }
                        OutlinedButton(
                            onClick = { showSwitchSheet = true },
                            border = BorderStroke(1.dp, CinemaAmber.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_switch_user_button")
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = CinemaAmber, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Switch User", color = OffWhite)
                        }
                    }
                    OutlinedButton(
                        onClick = onLogout,
                        border = BorderStroke(1.dp, CardBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = MoonlightSilver, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Sign Out (${currentAccount.role.label})", color = OffWhite)
                    }
                }
            }
        }

        // Viewing stats strip
        item(key = "stats") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                StatTile(label = "Saved", value = uiState.watchlistIds.size.toString(), modifier = Modifier.weight(1f))
                StatTile(label = "Minutes", value = uiState.totalMinutesWatched.toString(), modifier = Modifier.weight(1f))
                StatTile(label = "Finished", value = uiState.completedCount.toString(), modifier = Modifier.weight(1f))
            }
        }

        // Watch History (YouTube-style horizontal side-by-side carousel)
        item(key = "watch_history") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_watch_history_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = uiState.watchHistory.isNotEmpty()) { onOpenLibraryHistory() }
                            .padding(vertical = 8.dp, horizontal = 2.dp)
                            .testTag("profile_view_all_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = CinemaAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "History",
                            style = MaterialTheme.typography.titleLarge,
                            color = OffWhite,
                            fontWeight = FontWeight.Bold
                        )
                        if (uiState.watchHistory.isNotEmpty()) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "(${uiState.watchHistory.size})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MoonlightSilver
                            )
                            Spacer(Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "View all watch history",
                                tint = OffWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (uiState.watchHistory.isNotEmpty()) {
                        TextButton(
                            onClick = onClearWatchHistory,
                            modifier = Modifier.testTag("profile_clear_history_button")
                        ) {
                            Text("Clear", color = LockedRose)
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                if (uiState.watchHistory.isEmpty()) {
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.75.dp, CardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Text(
                            text = "Videos you play will show up here side by side so you can quickly resume or replay them.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    val previewItems = uiState.watchHistory.take(12)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(previewItems, key = { "profile_hist_${it.first.id}" }) { (video, progress) ->
                            val barColor = if (progress.completed) EmeraldSuccess else CinemaAmber
                            val views = videoReactions[video.id]?.viewCount ?: 0
                            var menuExpanded by remember(video.id) { mutableStateOf(false) }

                            Column(
                                modifier = Modifier
                                    .width(172.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onPlayVideo(video) }
                                    .testTag("profile_history_item_${video.id}")
                            ) {
                                // 16:9 YouTube-style thumbnail with duration badge & bottom-edge progress bar
                                Surface(
                                    color = ElevatedSlate,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(0.75.dp, CardBorder.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        KinoArtwork(
                                            resId = video.backdropRes,
                                            imageUrl = video.thumbnailUrl,
                                            contentDescription = video.title,
                                            tintHex = video.accentHex,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(42.dp)
                                                .align(Alignment.BottomCenter)
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            Color.Transparent,
                                                            Obsidian.copy(alpha = 0.72f)
                                                        )
                                                    )
                                                )
                                        )
                                        Surface(
                                            color = Obsidian.copy(alpha = 0.86f),
                                            shape = RoundedCornerShape(5.dp),
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(end = 6.dp, bottom = 8.dp)
                                        ) {
                                            Text(
                                                text = if (progress.completed) "Watched" else progress.remainingLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (progress.completed) EmeraldSuccess else OffWhite,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { if (progress.completed) 1f else progress.fraction },
                                            color = barColor,
                                            trackColor = RaisedGraphite.copy(alpha = 0.75f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.5.dp)
                                                .align(Alignment.BottomCenter)
                                        )
                                    }
                                }

                                // Title + 3-dot overflow menu directly under thumbnail
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 2.dp)
                                    ) {
                                        Text(
                                            text = video.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = OffWhite,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = if (views > 0) {
                                                "${VideoReaction.formatViewCount(views)} · ${progress.lastWatchedLabel}"
                                            } else {
                                                "${video.genre} · ${progress.lastWatchedLabel}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MoonlightSilver,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Box {
                                        IconButton(
                                            onClick = { menuExpanded = true },
                                            modifier = Modifier.testTag("profile_history_menu_${video.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MoreVert,
                                                contentDescription = "More options for ${video.title}",
                                                tint = MoonlightSilver,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = menuExpanded,
                                            onDismissRequest = { menuExpanded = false },
                                            containerColor = RaisedGraphite
                                        ) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = if (progress.completed) "Watch again" else "Resume",
                                                        color = OffWhite
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Rounded.PlayArrow,
                                                        contentDescription = null,
                                                        tint = barColor
                                                    )
                                                },
                                                onClick = {
                                                    menuExpanded = false
                                                    onPlayVideo(video)
                                                },
                                                modifier = Modifier.testTag("profile_history_play_${video.id}")
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = "Remove from history",
                                                        color = LockedRose
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Rounded.DeleteOutline,
                                                        contentDescription = null,
                                                        tint = LockedRose
                                                    )
                                                },
                                                onClick = {
                                                    menuExpanded = false
                                                    onRemoveProgress(video.id)
                                                },
                                                modifier = Modifier.testTag("profile_history_remove_${video.id}")
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (uiState.watchHistory.size > previewItems.size) {
                            item(key = "profile_hist_view_all") {
                                Surface(
                                    color = ElevatedSlate,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(0.75.dp, CardBorder),
                                    onClick = onOpenLibraryHistory,
                                    modifier = Modifier
                                        .width(116.dp)
                                        .aspectRatio(16f / 9f)
                                        .testTag("profile_history_view_all_card")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = null,
                                            tint = CinemaAmber,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "View all\n(${uiState.watchHistory.size})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = OffWhite,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Membership Card
        item(key = "membership") {
            Surface(
                color = RaisedGraphite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.25.dp, accent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.profile_membership_title),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlightSilver
                                )
                                Text(
                                    text = "Donghua Hindi ${activePlan.displayName}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = accent,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = activePlan.qualityLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = activePlan.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OffWhite.copy(alpha = 0.85f)
                    )
                    if (currentAccount != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Linked to ${currentAccount.email}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MoonlightSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("profile_membership_linked_email")
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    val downloadUnlocked = activeTier.canDownloadOffline
                    Surface(
                        color = RaisedGraphite,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            0.75.dp,
                            if (downloadUnlocked) EmeraldSuccess.copy(alpha = 0.45f) else CinemaAmber.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_download_membership_badge")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = if (downloadUnlocked) Icons.Rounded.DownloadDone else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (downloadUnlocked) EmeraldSuccess else CinemaAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = activeTier.downloadAccessLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (downloadUnlocked) EmeraldSuccess else CinemaAmber
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onOpenUpgrade,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaAmber,
                            contentColor = OnAmber
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_manage_plan_button")
                    ) {
                        Text(stringResource(R.string.profile_manage_plan))
                    }
                }
            }
        }

        // Admin Panel Entry
        item(key = "admin_panel_entry") {
            Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(0.75.dp, CinemaAmber.copy(alpha = 0.45f)),
                onClick = onOpenAdmin,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("profile_admin_panel_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CinemaAmber.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = CinemaAmber,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Panel",
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite
                        )
                        val statusText = when {
                            currentAccount?.role == AccountRole.ADMIN -> "Unlocked · ${uiState.videos.size} titles"
                            hasAdminAccount -> "Admin login required"
                            else -> "Tap to set up local Admin account"
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver
                        )
                    }
                    Icon(
                        imageVector = if (currentAccount?.role == AccountRole.ADMIN) Icons.Rounded.ChevronRight else Icons.Rounded.Lock,
                        contentDescription = "Open Admin Panel",
                        tint = CinemaAmber
                    )
                }
            }
        }

        // Playback Preferences
        item(key = "preferences") {
            Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(0.75.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = stringResource(R.string.profile_preferences),
                        style = MaterialTheme.typography.titleMedium,
                        color = OffWhite,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                    PreferenceSwitchRow(
                        title = stringResource(R.string.profile_pref_autoplay),
                        checked = uiState.preferences.autoplayNext,
                        onCheckedChange = onToggleAutoplay,
                        tag = "pref_autoplay"
                    )
                    HorizontalDivider(color = CardBorder.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                    PreferenceSwitchRow(
                        title = stringResource(R.string.profile_pref_wifi),
                        checked = uiState.preferences.showHdBadge,
                        onCheckedChange = onToggleHdBadge,
                        tag = "pref_hd_badge"
                    )
                    HorizontalDivider(color = CardBorder.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                    PreferenceSwitchRow(
                        title = stringResource(R.string.profile_pref_countdown),
                        checked = uiState.preferences.showPreviewCountdown,
                        onCheckedChange = onToggleCountdown,
                        tag = "pref_preview_countdown"
                    )
                }
            }
        }

        // Help & Support (Email & Telegram)
        item(key = "help_support") {
            SupportHelpCard(
                supportSettings = supportSettings,
                title = "Help & Support",
                onNotify = onSupportNotify,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        // Social Links (YouTube, Instagram, Telegram) at bottom of Profile
        item(key = "social_links") {
            SocialLinksSection(
                supportSettings = supportSettings,
                onNotify = onSupportNotify,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, CardBorder),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp)
        ) {
            Text(text = value, style = MaterialTheme.typography.headlineMedium, color = CinemaAmber)
            Spacer(Modifier.height(2.dp))
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = MoonlightSilver)
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = OffWhite,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnAmber,
                checkedTrackColor = CinemaAmber
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
