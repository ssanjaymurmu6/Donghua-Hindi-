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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DownloadHistoryEntry
import com.example.data.model.DownloadHistoryStatus
import com.example.data.model.DownloadQuality
import com.example.data.model.DownloadStatus
import com.example.data.model.MembershipTier
import com.example.data.model.VideoDownload
import com.example.data.model.VideoItem
import com.example.ui.components.KinoArtwork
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class HistoryFilter(val label: String) {
    ALL("All"),
    SAVED("Saved"),
    FAILED("Failed"),
    CANCELLED("Cancelled"),
    REMOVED("Removed")
}

@Composable
fun DownloadsScreen(
    videos: List<VideoItem>,
    downloadsMap: Map<String, VideoDownload>,
    downloadHistory: List<DownloadHistoryEntry>,
    defaultQuality: DownloadQuality,
    activeTier: MembershipTier,
    onOpenUpgrade: (MembershipTier) -> Unit,
    onSelectDefaultQuality: (DownloadQuality) -> Unit,
    onPlayOffline: (VideoItem) -> Unit,
    onOpenDetail: (String) -> Unit,
    onStartDownload: (VideoItem, DownloadQuality) -> Unit,
    onRemoveDownload: (videoId: String, videoTitle: String?) -> Unit,
    onDeleteHistoryEntry: (Int) -> Unit,
    onClearHistory: () -> Unit
) {
    val videoById = remember(videos) { videos.associateBy { it.id } }

    val activeDownloads = remember(downloadsMap) {
        downloadsMap.values
            .filter { it.status == DownloadStatus.DOWNLOADING }
            .sortedByDescending { it.createdAt }
    }
    val completedDownloads = remember(downloadsMap) {
        downloadsMap.values
            .filter { it.status == DownloadStatus.COMPLETED }
            .sortedByDescending { it.createdAt }
    }
    val failedDownloads = remember(downloadsMap) {
        downloadsMap.values
            .filter { it.status == DownloadStatus.FAILED }
            .sortedByDescending { it.createdAt }
    }

    val totalSavedBytes = remember(completedDownloads) {
        completedDownloads.sumOf { d ->
            if (d.totalBytes > 0L) d.totalBytes else d.downloadedBytes
        }
    }

    var historyFilter by remember { mutableStateOf(HistoryFilter.ALL) }
    var pendingDeleteDownload by remember { mutableStateOf<Pair<VideoDownload, String>?>(null) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }

    val filteredHistory = remember(downloadHistory, historyFilter) {
        when (historyFilter) {
            HistoryFilter.ALL -> downloadHistory
            HistoryFilter.SAVED -> downloadHistory.filter { it.status == DownloadHistoryStatus.COMPLETED }
            HistoryFilter.FAILED -> downloadHistory.filter { it.status == DownloadHistoryStatus.FAILED }
            HistoryFilter.CANCELLED -> downloadHistory.filter { it.status == DownloadHistoryStatus.CANCELLED }
            HistoryFilter.REMOVED -> downloadHistory.filter { it.status == DownloadHistoryStatus.REMOVED }
        }
    }

    pendingDeleteDownload?.let { (download, title) ->
        AlertDialog(
            onDismissRequest = { pendingDeleteDownload = null },
            containerColor = ElevatedSlate,
            title = { Text("Delete offline video?", color = OffWhite) },
            text = {
                Text(
                    text = "\"$title\" (${download.qualityLabel} · ${download.formattedSize}) will be removed from offline storage on this device.",
                    color = MoonlightSilver
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteDownload = null
                        onRemoveDownload(download.videoId, title)
                    },
                    modifier = Modifier.testTag("downloads_confirm_delete_button")
                ) {
                    Text("Delete", color = LockedRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteDownload = null }) {
                    Text("Keep", color = MoonlightSilver)
                }
            }
        )
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            containerColor = ElevatedSlate,
            title = { Text("Clear download history?", color = OffWhite) },
            text = {
                Text(
                    text = "This removes all ${downloadHistory.size} history log entries. Your saved offline videos will stay on this device.",
                    color = MoonlightSilver
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearHistoryDialog = false
                        onClearHistory()
                    },
                    modifier = Modifier.testTag("downloads_confirm_clear_history_button")
                ) {
                    Text("Clear All", color = LockedRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("Cancel", color = MoonlightSilver)
                }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .testTag("downloads_screen")
    ) {
        item(key = "header") {
            Column {
                Text(
                    text = stringResource(R.string.downloads_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = OffWhite
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Offline videos & download history",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MoonlightSilver
                )
            }
        }

        // Download Membership Access Card
        item(key = "membership_download_card") {
            val accent = tierColor(activeTier)
            val targetTier = if (activeTier == MembershipTier.FREE) MembershipTier.PLUS else MembershipTier.PREMIER
            Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (activeTier == MembershipTier.FREE) 1.dp else 0.75.dp,
                    color = if (activeTier == MembershipTier.FREE) CinemaAmber.copy(alpha = 0.65f) else accent.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("downloads_membership_card")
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
                        Surface(
                            color = (if (activeTier.canDownloadOffline) accent else CinemaAmber).copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = if (activeTier.canDownloadOffline) {
                                    Icons.Rounded.WorkspacePremium
                                } else {
                                    Icons.Rounded.Lock
                                },
                                contentDescription = null,
                                tint = if (activeTier.canDownloadOffline) accent else CinemaAmber,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Download Membership · ${activeTier.label}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (activeTier.canDownloadOffline) accent else OffWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = activeTier.downloadAccessLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MoonlightSilver
                            )
                        }
                    }
                    if (activeTier != MembershipTier.PREMIER) {
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onOpenUpgrade(targetTier) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeTier == MembershipTier.FREE) CinemaAmber else tierColor(MembershipTier.PREMIER),
                                contentColor = OnAmber
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("downloads_upgrade_membership_button")
                        ) {
                            Text(
                                text = if (activeTier == MembershipTier.FREE) "Unlock" else "Go 1080p",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Storage Summary + Download Quality Preferences Card
        item(key = "quality_storage_card") {
            Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.75.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("downloads_quality_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = EmeraldSuccess.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storage,
                                    contentDescription = null,
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.padding(9.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${completedDownloads.size} saved offline",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OffWhite
                                )
                                Text(
                                    text = if (totalSavedBytes > 0L) {
                                        "${VideoDownload.formatBytes(totalSavedBytes)} used on device"
                                    } else {
                                        "No storage used yet"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlightSilver
                                )
                            }
                        }

                        Surface(
                            color = CinemaAmber.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(0.75.dp, CinemaAmber.copy(alpha = 0.5f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HighQuality,
                                    contentDescription = null,
                                    tint = CinemaAmber,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = defaultQuality.shortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CinemaAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = CardBorder.copy(alpha = 0.55f))
                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "Download Quality",
                        style = MaterialTheme.typography.labelLarge,
                        color = OffWhite
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DownloadQuality.entries, key = { it.name }) { q ->
                            val selected = q == defaultQuality
                            val locked = !q.isUnlockedFor(activeTier)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    if (locked) {
                                        onOpenUpgrade(q.requiredTier)
                                    } else {
                                        onSelectDefaultQuality(q)
                                    }
                                },
                                leadingIcon = if (locked) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "Requires ${q.requiredTier.label}",
                                            tint = tierColor(q.requiredTier),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                } else null,
                                label = {
                                    Text(
                                        text = if (locked) "${q.shortLabel} (${q.requiredTier.label})" else q.shortLabel,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = RaisedGraphite,
                                    labelColor = if (locked) MoonlightSilver.copy(alpha = 0.8f) else MoonlightSilver,
                                    selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                    selectedLabelColor = CinemaAmber
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = if (locked) tierColor(q.requiredTier).copy(alpha = 0.4f) else CardBorder,
                                    selectedBorderColor = CinemaAmber.copy(alpha = 0.65f)
                                ),
                                modifier = Modifier.testTag("downloads_pref_quality_${q.name.lowercase()}")
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${defaultQuality.fullLabel} · ${defaultQuality.description} (~${defaultQuality.mbPerMinute.toInt()} MB/min)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver
                    )
                }
            }
        }

        // Active Downloads
        if (activeDownloads.isNotEmpty()) {
            item(key = "active_header") {
                SectionHeading(
                    icon = Icons.Rounded.Download,
                    title = "Active Downloads (${activeDownloads.size})",
                    accent = CinemaAmber
                )
            }
            items(activeDownloads, key = { "active_${it.videoId}" }) { dl ->
                val video = videoById[dl.videoId]
                val title = video?.title ?: dl.videoId
                ActiveDownloadRow(
                    download = dl,
                    video = video,
                    title = title,
                    onOpenDetail = { video?.let { onOpenDetail(it.id) } },
                    onCancel = { onRemoveDownload(dl.videoId, title) }
                )
            }
        }

        // Failed Downloads
        if (failedDownloads.isNotEmpty()) {
            item(key = "failed_header") {
                SectionHeading(
                    icon = Icons.Rounded.ErrorOutline,
                    title = "Failed Downloads (${failedDownloads.size})",
                    accent = LockedRose
                )
            }
            items(failedDownloads, key = { "failed_${it.videoId}" }) { dl ->
                val video = videoById[dl.videoId]
                val title = video?.title ?: dl.videoId
                FailedDownloadRow(
                    download = dl,
                    video = video,
                    title = title,
                    defaultQuality = defaultQuality,
                    onRetry = {
                        if (video != null) {
                            onStartDownload(video, defaultQuality)
                        }
                    },
                    onRemove = { onRemoveDownload(dl.videoId, title) }
                )
            }
        }

        // Saved Offline Videos
        item(key = "saved_header") {
            SectionHeading(
                icon = Icons.Rounded.DownloadDone,
                title = "Saved Offline (${completedDownloads.size})",
                accent = EmeraldSuccess
            )
        }
        if (completedDownloads.isEmpty()) {
            item(key = "saved_empty") {
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.75.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Surface(
                            color = RaisedGraphite,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DownloadForOffline,
                                contentDescription = null,
                                tint = MoonlightSilver,
                                modifier = Modifier.padding(11.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "No offline videos saved yet",
                                style = MaterialTheme.typography.titleSmall,
                                color = OffWhite
                            )
                            Text(
                                text = "Tap Download on any film or episode to watch anytime without internet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MoonlightSilver
                            )
                        }
                    }
                }
            }
        } else {
            items(completedDownloads, key = { "saved_${it.videoId}" }) { dl ->
                val video = videoById[dl.videoId]
                val title = video?.title ?: dl.videoId
                SavedOfflineRow(
                    download = dl,
                    video = video,
                    title = title,
                    onPlay = { video?.let(onPlayOffline) },
                    onOpenDetail = { video?.let { onOpenDetail(it.id) } },
                    onDelete = { pendingDeleteDownload = dl to title }
                )
            }
        }

        // Download History Section
        item(key = "history_header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            ) {
                SectionHeading(
                    icon = Icons.Rounded.History,
                    title = "Download History (${downloadHistory.size})",
                    accent = CinemaAmber
                )
                if (downloadHistory.isNotEmpty()) {
                    TextButton(
                        onClick = { showClearHistoryDialog = true },
                        modifier = Modifier.testTag("downloads_clear_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = null,
                            tint = LockedRose,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Clear", color = LockedRose)
                    }
                }
            }
        }

        if (downloadHistory.isNotEmpty()) {
            item(key = "history_filters") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HistoryFilter.entries, key = { it.name }) { filter ->
                        val selected = filter == historyFilter
                        FilterChip(
                            selected = selected,
                            onClick = { historyFilter = filter },
                            label = { Text(filter.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ElevatedSlate,
                                labelColor = MoonlightSilver,
                                selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                selectedLabelColor = CinemaAmber
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = CardBorder,
                                selectedBorderColor = CinemaAmber.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier.testTag("downloads_history_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (filteredHistory.isEmpty()) {
            item(key = "history_empty") {
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.75.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp, horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = MoonlightSilver,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (downloadHistory.isEmpty()) {
                                "No download history yet"
                            } else {
                                "No ${historyFilter.label.lowercase()} entries"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = OffWhite
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (downloadHistory.isEmpty()) {
                                "Completed, cancelled, failed, and removed downloads will appear here."
                            } else {
                                "Try selecting a different filter above."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver
                        )
                    }
                }
            }
        } else {
            items(filteredHistory, key = { "history_${it.id}" }) { entry ->
                val video = videoById[entry.videoId]
                val currentStatus = downloadsMap[entry.videoId]?.status
                val canRedownload = video != null &&
                    currentStatus != DownloadStatus.DOWNLOADING &&
                    currentStatus != DownloadStatus.COMPLETED
                DownloadHistoryRow(
                    entry = entry,
                    canRedownload = canRedownload,
                    onOpenDetail = { if (video != null) onOpenDetail(video.id) },
                    onRedownload = {
                        if (video != null) {
                            val quality = DownloadQuality.entries.firstOrNull {
                                it.shortLabel.equals(entry.qualityLabel, ignoreCase = true)
                            } ?: defaultQuality
                            onStartDownload(video, quality)
                        }
                    },
                    onDeleteEntry = { onDeleteHistoryEntry(entry.id) }
                )
            }
        }
    }
}

@Composable
private fun SectionHeading(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    accent: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = OffWhite,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ActiveDownloadRow(
    download: VideoDownload,
    video: VideoItem?,
    title: String,
    onOpenDetail: () -> Unit,
    onCancel: () -> Unit
) {
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, CinemaAmber.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("downloads_active_${download.videoId}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (video != null) {
                    KinoArtwork(
                        resId = video.posterRes,
                        imageUrl = video.thumbnailUrl,
                        contentDescription = title,
                        tintHex = video.accentHex,
                        modifier = Modifier
                            .size(width = 76.dp, height = 52.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = OffWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SmallBadge(text = download.qualityLabel, color = CinemaAmber)
                        Text(
                            text = "${download.percent}% · ${download.formattedSize}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MoonlightSilver
                        )
                    }
                }
                IconButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("downloads_cancel_${download.videoId}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cancel download",
                        tint = MoonlightSilver
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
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

@Composable
private fun FailedDownloadRow(
    download: VideoDownload,
    video: VideoItem?,
    title: String,
    defaultQuality: DownloadQuality,
    onRetry: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, LockedRose.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("downloads_failed_${download.videoId}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            if (video != null) {
                KinoArtwork(
                    resId = video.posterRes,
                    imageUrl = video.thumbnailUrl,
                    contentDescription = title,
                    tintHex = video.accentHex,
                    modifier = Modifier
                        .size(width = 76.dp, height = 52.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = OffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SmallBadge(text = download.qualityLabel, color = LockedRose)
                    Text(
                        text = download.errorMessage.ifBlank { "Download failed" },
                        style = MaterialTheme.typography.labelSmall,
                        color = LockedRose,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (video != null) {
                OutlinedButton(
                    onClick = onRetry,
                    border = BorderStroke(1.dp, CinemaAmber.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("downloads_retry_${download.videoId}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Retry at ${defaultQuality.shortLabel}",
                        tint = CinemaAmber,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.testTag("downloads_remove_failed_${download.videoId}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Remove failed download",
                    tint = MoonlightSilver
                )
            }
        }
    }
}

@Composable
private fun SavedOfflineRow(
    download: VideoDownload,
    video: VideoItem?,
    title: String,
    onPlay: () -> Unit,
    onOpenDetail: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, EmeraldSuccess.copy(alpha = 0.38f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("downloads_saved_${download.videoId}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            if (video != null) {
                KinoArtwork(
                    resId = video.posterRes,
                    imageUrl = video.thumbnailUrl,
                    contentDescription = title,
                    tintHex = video.accentHex,
                    modifier = Modifier
                        .size(width = 84.dp, height = 56.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = OffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SmallBadge(text = "OFFLINE", color = EmeraldSuccess)
                    SmallBadge(text = download.qualityLabel, color = CinemaAmber)
                    Text(
                        text = download.formattedSize,
                        style = MaterialTheme.typography.labelSmall,
                        color = MoonlightSilver
                    )
                }
                if (video != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${video.genre} · ${video.formattedDuration}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (video != null) {
                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaAmber,
                        contentColor = OnAmber
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("downloads_play_${download.videoId}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play $title offline",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("downloads_delete_${download.videoId}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete offline video",
                    tint = MoonlightSilver
                )
            }
        }
    }
}

@Composable
private fun DownloadHistoryRow(
    entry: DownloadHistoryEntry,
    canRedownload: Boolean,
    onOpenDetail: () -> Unit,
    onRedownload: () -> Unit,
    onDeleteEntry: () -> Unit
) {
    val (statusColor, statusIcon) = when (entry.status) {
        DownloadHistoryStatus.COMPLETED -> EmeraldSuccess to Icons.Rounded.CheckCircle
        DownloadHistoryStatus.FAILED -> LockedRose to Icons.Rounded.ErrorOutline
        DownloadHistoryStatus.CANCELLED -> CinemaAmber to Icons.Rounded.Cancel
        DownloadHistoryStatus.REMOVED -> MoonlightSilver to Icons.Rounded.DeleteOutline
    }

    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("history_entry_${entry.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Surface(
                color = statusColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = entry.status.label,
                    tint = statusColor,
                    modifier = Modifier.padding(9.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.videoTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = OffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SmallBadge(text = entry.status.label.uppercase(), color = statusColor)
                    SmallBadge(text = entry.qualityLabel, color = CinemaAmber)
                    if (entry.sizeBytes > 0L) {
                        Text(
                            text = entry.formattedSize,
                            style = MaterialTheme.typography.labelSmall,
                            color = MoonlightSilver
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                val metaParts = buildList {
                    add(formatHistoryTimestamp(entry.timestamp))
                    if (entry.genre.isNotBlank()) add(entry.genre)
                }.joinToString(" · ")
                Text(
                    text = if (entry.message.isNotBlank()) "$metaParts · ${entry.message}" else metaParts,
                    style = MaterialTheme.typography.bodySmall,
                    color = MoonlightSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (canRedownload) {
                IconButton(
                    onClick = onRedownload,
                    modifier = Modifier.testTag("history_redownload_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = "Re-download ${entry.videoTitle}",
                        tint = CinemaAmber
                    )
                }
            }
            IconButton(
                onClick = onDeleteEntry,
                modifier = Modifier.testTag("history_delete_${entry.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove history entry",
                    tint = MoonlightSilver
                )
            }
        }
    }
}

@Composable
private fun SmallBadge(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(5.dp),
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}

private fun formatHistoryTimestamp(timestamp: Long): String {
    if (timestamp <= 0L) return "Unknown time"
    val diffMs = (System.currentTimeMillis() - timestamp).coerceAtLeast(0L)
    val diffMin = diffMs / 60_000L
    return when {
        diffMin < 1L -> "Just now"
        diffMin < 60L -> "${diffMin}m ago"
        diffMin < 24L * 60L -> "${diffMin / 60L}h ago"
        else -> {
            val fmt = SimpleDateFormat("dd MMM, h:mm a", Locale.getDefault())
            fmt.format(Date(timestamp))
        }
    }
}
