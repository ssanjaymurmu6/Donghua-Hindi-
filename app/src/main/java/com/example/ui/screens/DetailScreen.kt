package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DownloadQuality
import com.example.data.model.DownloadStatus
import com.example.data.model.EpisodeItem
import com.example.data.model.VideoComment
import com.example.data.model.VideoDownload
import com.example.data.model.VideoItem
import com.example.data.model.VideoReaction
import com.example.ui.components.DownloadQualitySheet
import com.example.ui.components.KinoArtwork
import com.example.ui.components.PosterCard
import com.example.ui.components.TierBadge
import com.example.ui.components.VideoCommentComposer
import com.example.ui.components.VideoCommentRow
import com.example.ui.components.VideoCommentsEmptyState
import com.example.ui.components.VideoReactionBar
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

@Composable
fun DetailScreen(
    video: VideoItem,
    episodes: List<EpisodeItem>,
    uiState: KinoUiState,
    reaction: VideoReaction,
    comments: List<VideoComment>,
    download: VideoDownload?,
    defaultDownloadQuality: DownloadQuality,
    currentAuthorName: String,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onPlay: (EpisodeItem?) -> Unit,
    onToggleWatchlist: () -> Unit,
    onSelectDownloadQuality: (DownloadQuality) -> Unit,
    onDownload: (DownloadQuality) -> Unit,
    onRemoveDownload: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleDislike: () -> Unit,
    onAddComment: (String) -> Unit,
    onLikeComment: (Int) -> Unit,
    onDeleteComment: (Int) -> Unit,
    onOpenUpgrade: () -> Unit,
    onOpenRelated: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var showRemoveDownloadDialog by remember { mutableStateOf(false) }
    var showDownloadQualitySheet by remember { mutableStateOf(false) }

    val isUnlocked = uiState.isUnlocked(video)
    val isSaved = video.id in uiState.watchlistIds
    val progress = uiState.progressMap[video.id]
    val related = uiState.videos.filter { it.id != video.id && (it.genre == video.genre || it.type == video.type) }.take(6)

    if (showRemoveDownloadDialog && download != null) {
        AlertDialog(
            onDismissRequest = { showRemoveDownloadDialog = false },
            containerColor = ElevatedSlate,
            title = { Text("Remove offline download?", color = OffWhite) },
            text = {
                Text(
                    text = "\"${video.title}\" (${download.formattedSize}) will be deleted from offline storage on this device.",
                    color = MoonlightSilver
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRemoveDownloadDialog = false
                        onRemoveDownload()
                    },
                    modifier = Modifier.testTag("detail_confirm_remove_download")
                ) {
                    Text("Remove", color = LockedRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveDownloadDialog = false }) {
                    Text("Keep", color = MoonlightSilver)
                }
            }
        )
    }

    if (showDownloadQualitySheet) {
        DownloadQualitySheet(
            videoTitle = video.title,
            durationSeconds = video.durationSeconds,
            selectedQuality = defaultDownloadQuality,
            activeTier = uiState.profile.activeTier,
            confirmLabel = if (download?.status == DownloadStatus.FAILED) "Retry" else "Download",
            onConfirm = { quality, saveAsDefault ->
                showDownloadQualitySheet = false
                if (saveAsDefault) {
                    onSelectDownloadQuality(quality)
                }
                onDownload(quality)
            },
            onUpgradeRequired = {
                showDownloadQualitySheet = false
                onOpenUpgrade()
            },
            onDismiss = { showDownloadQualitySheet = false }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .testTag("detail_screen")
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 36.dp),
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            item(key = "backdrop") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(330.dp)
                ) {
                    KinoArtwork(
                        resId = video.backdropRes,
                        imageUrl = video.thumbnailUrl,
                        contentDescription = video.title,
                        tintHex = video.accentHex,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Obsidian.copy(alpha = 0.65f),
                                        Color.Transparent,
                                        Obsidian
                                    )
                                )
                            )
                    )
                    Surface(
                        color = Obsidian.copy(alpha = 0.65f),
                        shape = CircleShape,
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(start = 16.dp, top = 8.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = OffWhite
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TierBadge(tier = video.requiredTier, locked = !isUnlocked)
                            Surface(
                                color = RaisedGraphite.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = video.qualityTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OffWhite,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = CinemaAmber, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(video.rating, style = MaterialTheme.typography.labelMedium, color = OffWhite)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.testTag("detail_views_badge")
                            ) {
                                Icon(Icons.Rounded.Visibility, contentDescription = "Video views", tint = MoonlightSilver, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(reaction.formattedViews(), style = MaterialTheme.typography.labelMedium, color = MoonlightSilver)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = video.title,
                            style = MaterialTheme.typography.displayMedium,
                            color = OffWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${video.releaseYear} · ${video.type.label} · ${video.genre} · ${video.formattedDuration}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver
                        )
                    }
                }
            }

            item(key = "actions") {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    if (progress != null && !progress.completed && progress.positionMs > 1500L && isUnlocked) {
                        LinearProgressIndicator(
                            progress = { progress.fraction },
                            color = CinemaAmber,
                            trackColor = RaisedGraphite,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${progress.remainingLabel} · ${(progress.fraction * 100).toInt()}% watched",
                            style = MaterialTheme.typography.bodySmall,
                            color = CinemaAmber
                        )
                        Spacer(Modifier.height(12.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { onPlay(null) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CinemaAmber,
                                contentColor = OnAmber
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("detail_play_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when {
                                    !isUnlocked -> stringResource(R.string.hero_preview)
                                    progress != null && !progress.completed && progress.positionMs > 1500L -> stringResource(R.string.hero_resume)
                                    else -> stringResource(R.string.hero_play)
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        OutlinedButton(
                            onClick = onToggleWatchlist,
                            border = BorderStroke(1.dp, if (isSaved) CinemaAmber else CardBorder),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("detail_watchlist_button")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Watchlist",
                                tint = if (isSaved) CinemaAmber else OffWhite
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                when (download?.status) {
                                    DownloadStatus.DOWNLOADING -> onRemoveDownload()
                                    DownloadStatus.COMPLETED -> showRemoveDownloadDialog = true
                                    DownloadStatus.FAILED, null -> {
                                        if (!isUnlocked || !uiState.profile.activeTier.canDownloadOffline) {
                                            showDownloadQualitySheet = true
                                        } else {
                                            showDownloadQualitySheet = true
                                        }
                                    }
                                }
                            },
                            border = BorderStroke(
                                1.dp,
                                when (download?.status) {
                                    DownloadStatus.COMPLETED -> EmeraldSuccess
                                    DownloadStatus.DOWNLOADING -> CinemaAmber
                                    DownloadStatus.FAILED -> LockedRose
                                    null -> CardBorder
                                }
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("detail_download_button")
                        ) {
                            when (download?.status) {
                                DownloadStatus.DOWNLOADING -> {
                                    CircularProgressIndicator(
                                        progress = { download.progressFraction },
                                        color = CinemaAmber,
                                        trackColor = RaisedGraphite,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "${download.percent}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CinemaAmber
                                    )
                                }
                                DownloadStatus.COMPLETED -> {
                                    Icon(
                                        imageVector = Icons.Rounded.DownloadDone,
                                        contentDescription = "Downloaded offline. Tap to manage.",
                                        tint = EmeraldSuccess
                                    )
                                }
                                DownloadStatus.FAILED -> {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Retry offline download",
                                        tint = LockedRose
                                    )
                                }
                                null -> {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = "Download for offline viewing",
                                        tint = OffWhite
                                    )
                                }
                            }
                        }
                    }

                    if (download != null) {
                        Spacer(Modifier.height(10.dp))
                        when (download.status) {
                            DownloadStatus.DOWNLOADING -> {
                                Surface(
                                    color = ElevatedSlate,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(0.75.dp, CinemaAmber.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Downloading ${download.qualityLabel} · ${download.percent}%",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = CinemaAmber
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = download.formattedSize,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MoonlightSilver
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                IconButton(
                                                    onClick = onRemoveDownload,
                                                    modifier = Modifier.testTag("detail_cancel_download_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = "Cancel download",
                                                        tint = MoonlightSilver,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                        LinearProgressIndicator(
                                            progress = { download.progressFraction },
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
                            DownloadStatus.COMPLETED -> {
                                Surface(
                                    color = ElevatedSlate,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(0.75.dp, EmeraldSuccess.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.DownloadDone,
                                                contentDescription = null,
                                                tint = EmeraldSuccess,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "Offline · ${download.qualityLabel} · ${download.formattedSize}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = EmeraldSuccess
                                            )
                                        }
                                        TextButton(
                                            onClick = { showRemoveDownloadDialog = true },
                                            modifier = Modifier.testTag("detail_remove_download_text_button")
                                        ) {
                                            Text("Remove", color = MoonlightSilver)
                                        }
                                    }
                                }
                            }
                            DownloadStatus.FAILED -> {
                                Surface(
                                    color = ElevatedSlate,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(0.75.dp, LockedRose.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = download.errorMessage.ifBlank { "Download failed. Tap to retry." },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = LockedRose,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(
                                            onClick = { showDownloadQualitySheet = true },
                                            modifier = Modifier.testTag("detail_retry_download_button")
                                        ) {
                                            Text("Retry", color = CinemaAmber)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    VideoReactionBar(
                        reaction = reaction,
                        commentCount = comments.size,
                        onToggleLike = onToggleLike,
                        onToggleDislike = onToggleDislike
                    )

                    if (!isUnlocked) {
                        Spacer(Modifier.height(14.dp))
                        val accent = tierColor(video.requiredTier)
                        Surface(
                            color = RaisedGraphite,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Included with Donghua Hindi ${video.requiredTier.label}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = OffWhite
                                        )
                                        Text(
                                            text = "Watch a 15-second preview or upgrade now.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MoonlightSilver
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = onOpenUpgrade,
                                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = OnAmber),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("detail_upgrade_button")
                                ) {
                                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Unlock")
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = video.synopsis,
                        style = MaterialTheme.typography.bodyLarge,
                        color = OffWhite.copy(alpha = 0.9f)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Director: ${video.director}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MoonlightSilver
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Cast: ${video.cast.joinToString(" · ")}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MoonlightSilver
                    )
                }
            }

            if (episodes.isNotEmpty()) {
                item(key = "episodes_header") {
                    Text(
                        text = "Episodes",
                        style = MaterialTheme.typography.titleLarge,
                        color = OffWhite,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 10.dp)
                    )
                }
                items(episodes, key = { it.id }) { ep ->
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.75.dp, CardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 5.dp)
                            .clickable { onPlay(ep) }
                            .testTag("episode_item_${ep.episodeNumber}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Surface(
                                color = RaisedGraphite,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = ep.episodeNumber.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CinemaAmber,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = ep.title, style = MaterialTheme.typography.titleMedium, color = OffWhite)
                                Text(text = ep.synopsis, style = MaterialTheme.typography.bodySmall, color = MoonlightSilver, maxLines = 2)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(text = ep.formattedDuration, style = MaterialTheme.typography.labelSmall, color = MoonlightSilver)
                        }
                    }
                }
            }

            if (related.isNotEmpty()) {
                item(key = "related_header") {
                    Text(
                        text = "More Like This",
                        style = MaterialTheme.typography.titleLarge,
                        color = OffWhite,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 12.dp)
                    )
                }
                item(key = "related_rail") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(related, key = { it.id }) { rel ->
                            PosterCard(
                                video = rel,
                                isUnlocked = uiState.isUnlocked(rel),
                                showHdBadge = uiState.preferences.showHdBadge,
                                onClick = { onOpenRelated(rel.id) }
                            )
                        }
                    }
                }
            }

            item(key = "detail_comments_divider") {
                HorizontalDivider(
                    color = CardBorder.copy(alpha = 0.6f),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)
                )
            }

            item(key = "detail_comments_header") {
                Text(
                    text = "Comments (${comments.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = OffWhite,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            item(key = "detail_comment_composer") {
                VideoCommentComposer(
                    authorName = currentAuthorName,
                    onPostComment = onAddComment,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }

            if (comments.isEmpty()) {
                item(key = "detail_comments_empty") {
                    VideoCommentsEmptyState(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                }
            } else {
                items(comments, key = { "detail_comment_${it.id}" }) { comment ->
                    val canDelete = isAdmin || comment.authorName.equals(currentAuthorName, ignoreCase = true)
                    VideoCommentRow(
                        comment = comment,
                        canDelete = canDelete,
                        onLike = { onLikeComment(comment.id) },
                        onDelete = { onDeleteComment(comment.id) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
