package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.VideoComment
import com.example.data.model.VideoQuality
import com.example.data.model.VideoReaction
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LockedRose
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OnAmber
import com.example.ui.theme.RaisedGraphite

@Composable
fun VideoReactionBar(
    reaction: VideoReaction,
    commentCount: Int,
    onToggleLike: () -> Unit,
    onToggleDislike: () -> Unit,
    modifier: Modifier = Modifier,
    selectedQuality: VideoQuality? = null,
    onOpenQuality: (() -> Unit)? = null,
    isSaved: Boolean? = null,
    onToggleWatchlist: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // Like pill
        Surface(
            color = if (reaction.isLiked) CinemaAmber.copy(alpha = 0.2f) else ElevatedSlate,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(
                width = 0.75.dp,
                color = if (reaction.isLiked) CinemaAmber else CardBorder
            ),
            modifier = Modifier
                .height(48.dp)
                .clickable(onClick = onToggleLike)
                .testTag("video_like_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                Icon(
                    imageVector = if (reaction.isLiked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                    contentDescription = if (reaction.isLiked) "Remove like" else "Like video",
                    tint = if (reaction.isLiked) CinemaAmber else OffWhite,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (reaction.likeCount > 0) "${reaction.likeCount}" else "Like",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (reaction.isLiked) CinemaAmber else OffWhite
                )
            }
        }

        // Dislike pill
        Surface(
            color = if (reaction.isDisliked) LockedRose.copy(alpha = 0.18f) else ElevatedSlate,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(
                width = 0.75.dp,
                color = if (reaction.isDisliked) LockedRose else CardBorder
            ),
            modifier = Modifier
                .height(48.dp)
                .clickable(onClick = onToggleDislike)
                .testTag("video_dislike_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                Icon(
                    imageVector = if (reaction.isDisliked) Icons.Rounded.ThumbDown else Icons.Outlined.ThumbDown,
                    contentDescription = if (reaction.isDisliked) "Remove dislike" else "Dislike video",
                    tint = if (reaction.isDisliked) LockedRose else OffWhite,
                    modifier = Modifier.size(18.dp)
                )
                if (reaction.dislikeCount > 0) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${reaction.dislikeCount}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (reaction.isDisliked) LockedRose else OffWhite
                    )
                }
            }
        }

        if (selectedQuality != null && onOpenQuality != null) {
            Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(0.75.dp, CinemaAmber.copy(alpha = 0.55f)),
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = onOpenQuality)
                    .testTag("video_quality_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HighQuality,
                        contentDescription = "Change video quality",
                        tint = CinemaAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = selectedQuality.shortLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = CinemaAmber,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (isSaved != null && onToggleWatchlist != null) {
            Surface(
                color = if (isSaved) CinemaAmber.copy(alpha = 0.16f) else ElevatedSlate,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(0.75.dp, if (isSaved) CinemaAmber else CardBorder),
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = onToggleWatchlist)
                    .testTag("video_save_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isSaved) "Remove from My List" else "Save to My List",
                        tint = if (isSaved) CinemaAmber else OffWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(end = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ChatBubbleOutline,
                contentDescription = null,
                tint = MoonlightSilver,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "$commentCount",
                style = MaterialTheme.typography.labelMedium,
                color = MoonlightSilver
            )
        }
    }
}

@Composable
fun VideoCommentComposer(
    authorName: String,
    onPostComment: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember { mutableStateOf("") }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            color = CinemaAmber.copy(alpha = 0.2f),
            shape = CircleShape,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = authorName.trim().take(1).uppercase().ifEmpty { "V" },
                    style = MaterialTheme.typography.labelLarge,
                    color = CinemaAmber,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it.take(400) },
            placeholder = {
                Text(
                    text = "Add a comment…",
                    color = MoonlightSilver,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            singleLine = false,
            maxLines = 3,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ElevatedSlate,
                unfocusedContainerColor = ElevatedSlate,
                focusedBorderColor = CinemaAmber,
                unfocusedBorderColor = CardBorder,
                focusedTextColor = OffWhite,
                unfocusedTextColor = OffWhite
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("comment_input")
        )
        Surface(
            color = if (draft.isNotBlank()) CinemaAmber else RaisedGraphite,
            shape = CircleShape,
            modifier = Modifier.size(48.dp)
        ) {
            IconButton(
                onClick = {
                    val clean = draft.trim()
                    if (clean.isNotEmpty()) {
                        onPostComment(clean)
                        draft = ""
                    }
                },
                enabled = draft.isNotBlank(),
                modifier = Modifier.testTag("comment_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Post comment",
                    tint = if (draft.isNotBlank()) OnAmber else MoonlightSilver.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun VideoCommentRow(
    comment: VideoComment,
    canDelete: Boolean,
    onLike: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, CardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("comment_row_${comment.id}")
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(12.dp)
        ) {
            Surface(
                color = if (comment.isAdmin) CinemaAmber.copy(alpha = 0.25f) else RaisedGraphite,
                shape = CircleShape,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = comment.authorName.trim().take(1).uppercase().ifEmpty { "V" },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (comment.isAdmin) CinemaAmber else OffWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = comment.authorName,
                        style = MaterialTheme.typography.labelLarge,
                        color = OffWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (comment.isAdmin) {
                        Surface(
                            color = CinemaAmber.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "ADMIN",
                                style = MaterialTheme.typography.labelSmall,
                                color = CinemaAmber,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = formatRelativeTime(comment.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MoonlightSilver
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = comment.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OffWhite.copy(alpha = 0.92f)
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onLike,
                        modifier = Modifier.testTag("comment_like_${comment.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ThumbUp,
                            contentDescription = "Like comment",
                            tint = if (comment.likes > 0) CinemaAmber else MoonlightSilver,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (comment.likes > 0) {
                        Text(
                            text = "${comment.likes}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CinemaAmber
                        )
                    }
                    if (canDelete) {
                        Spacer(Modifier.weight(1f))
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("comment_delete_${comment.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete comment",
                                tint = MoonlightSilver,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VideoCommentsEmptyState(modifier: Modifier = Modifier) {
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, CardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ChatBubbleOutline,
                contentDescription = null,
                tint = CinemaAmber,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "No comments yet",
                    style = MaterialTheme.typography.titleSmall,
                    color = OffWhite
                )
                Text(
                    text = "Be the first to share what you think about this video.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MoonlightSilver
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoQualitySheet(
    currentQuality: VideoQuality,
    actualResolutionLabel: String?,
    onSelectQuality: (VideoQuality) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val orderedSteps = listOf(
        VideoQuality.LOW_360P,
        VideoQuality.SD_480P,
        VideoQuality.HD_720P,
        VideoQuality.FHD_1080P
    )
    val currentStepIdx = orderedSteps.indexOf(currentQuality)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ElevatedSlate,
        contentColor = OffWhite
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("video_quality_sheet")
        ) {
            Text(
                text = "Video Quality",
                style = MaterialTheme.typography.headlineMedium,
                color = OffWhite
            )
            Text(
                text = if (!actualResolutionLabel.isNullOrBlank()) {
                    "Current stream: $actualResolutionLabel · Selected: ${currentQuality.fullLabel}"
                } else {
                    "Choose higher quality for sharper video or lower to save data."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MoonlightSilver
            )

            // Quick Low / High step controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val nextIdx = if (currentStepIdx == -1) 1 else (currentStepIdx - 1).coerceAtLeast(0)
                        onSelectQuality(orderedSteps[nextIdx])
                    },
                    enabled = currentStepIdx != 0,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("quality_lower_button")
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Lower")
                }
                OutlinedButton(
                    onClick = {
                        val nextIdx = if (currentStepIdx == -1) orderedSteps.lastIndex else (currentStepIdx + 1).coerceAtMost(orderedSteps.lastIndex)
                        onSelectQuality(orderedSteps[nextIdx])
                    },
                    enabled = currentStepIdx != orderedSteps.lastIndex,
                    border = BorderStroke(1.dp, CinemaAmber),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("quality_higher_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = CinemaAmber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Higher", color = CinemaAmber)
                }
            }

            VideoQuality.entries.forEach { quality ->
                val selected = currentQuality == quality
                Surface(
                    color = if (selected) CinemaAmber.copy(alpha = 0.16f) else RaisedGraphite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (selected) 1.dp else 0.75.dp,
                        color = if (selected) CinemaAmber else CardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSelectQuality(quality)
                            onDismiss()
                        }
                        .testTag("quality_option_${quality.name.lowercase()}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Column {
                            Text(
                                text = quality.fullLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) CinemaAmber else OffWhite,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                            Text(
                                text = when (quality) {
                                    VideoQuality.LOW_360P -> "Lowest data usage · fastest buffering"
                                    VideoQuality.SD_480P -> "Balanced for mobile networks"
                                    VideoQuality.HD_720P -> "Crisp HD playback"
                                    VideoQuality.FHD_1080P -> "Sharpest full HD detail"
                                    VideoQuality.AUTO -> "Adapts automatically to your connection"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MoonlightSilver
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected quality",
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatRelativeTime(timestampMs: Long): String {
    val diffSec = ((System.currentTimeMillis() - timestampMs) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60L -> "Just now"
        diffSec < 3600L -> "${diffSec / 60L}m ago"
        diffSec < 86_400L -> "${diffSec / 3600L}h ago"
        else -> "${diffSec / 86_400L}d ago"
    }
}
