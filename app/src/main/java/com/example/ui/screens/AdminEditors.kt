package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.EpisodeEntity
import com.example.data.local.LocalVideoUploadHelper
import com.example.data.local.VideoEntity
import com.example.data.model.CategoryItem
import com.example.data.model.ContentType
import com.example.data.model.EpisodeItem
import com.example.data.model.MembershipTier
import com.example.data.model.VideoItem
import com.example.ui.components.KinoArtwork
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LockedRose
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OnAmber
import com.example.ui.theme.RaisedGraphite
import kotlinx.coroutines.launch
import java.util.UUID

private data class ArtworkPreset(val label: String, val resId: Int, val accentHex: Long)

private val ARTWORK_PRESETS = listOf(
    ArtworkPreset("Nocturne", R.drawable.img_hero_nocturne_1798640986044, 0xFFF5B041L),
    ArtworkPreset("Desert", R.drawable.img_poster_desert_1798640987231, 0xFFD97736L),
    ArtworkPreset("Ocean", R.drawable.img_poster_ocean_1798640948456, 0xFF58A6FFL),
    ArtworkPreset("Alpine", R.drawable.img_poster_alpine_1798640988741, 0xFF64B5F6L)
)

private val STREAM_PRESETS = listOf(
    "Tears of Steel 720p" to "https://download.blender.org/demo/movies/ToS/tears_of_steel_720p.mov",
    "Sintel 1080p" to "https://download.blender.org/durian/trailer/sintel_trailer-1080p.mp4",
    "Sintel 720p" to "https://download.blender.org/durian/trailer/sintel_trailer-720p.mp4",
    "Big Buck Bunny 1080p" to "https://download.blender.org/peach/trailer/trailer_1080p.mov"
)

private val QUALITY_OPTIONS = listOf("4K HDR", "1080p HD", "720p HD")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoEditorSheet(
    existing: VideoItem?,
    categories: List<CategoryItem> = emptyList(),
    initialGenre: String? = null,
    episodes: List<EpisodeItem> = emptyList(),
    onSaveEpisode: (EpisodeEntity) -> Unit = {},
    onDeleteEpisode: (EpisodeItem) -> Unit = {},
    onStreamEpisode: (EpisodeItem) -> Unit = {},
    onSave: (VideoEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val defaultGenre = existing?.genre
        ?: initialGenre?.takeIf { it.isNotBlank() && it != "All" }
        ?: categories.firstOrNull()?.name
        ?: "Action"

    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var synopsis by remember(existing) { mutableStateOf(existing?.synopsis.orEmpty()) }
    var genre by remember(existing, initialGenre) { mutableStateOf(defaultGenre) }
    var yearText by remember(existing) { mutableStateOf((existing?.releaseYear ?: 2026).toString()) }
    var minutesText by remember(existing) {
        mutableStateOf((((existing?.durationSeconds ?: 1200) / 60).coerceAtLeast(1)).toString())
    }
    var director by remember(existing) { mutableStateOf(existing?.director ?: "Studio Donghua") }
    var rating by remember(existing) { mutableStateOf(existing?.rating ?: "8.5") }
    var streamUrl by remember(existing) { mutableStateOf(existing?.streamUrl ?: STREAM_PRESETS.first().second) }
    var selectedTier by remember(existing) { mutableStateOf(existing?.requiredTier ?: MembershipTier.FREE) }
    var selectedType by remember(existing) { mutableStateOf(existing?.type ?: ContentType.SERIES) }
    var selectedQuality by remember(existing) { mutableStateOf(existing?.qualityTag ?: "1080p HD") }
    var artworkIndex by remember(existing) {
        val idx = ARTWORK_PRESETS.indexOfFirst { it.resId == existing?.posterRes }
        mutableIntStateOf(if (idx >= 0) idx else 0)
    }
    var isFeatured by remember(existing) { mutableStateOf(existing?.isFeatured ?: false) }
    var isOriginal by remember(existing) { mutableStateOf(existing?.isOriginal ?: true) }
    var isAwardWinner by remember(existing) { mutableStateOf(existing?.isAwardWinner ?: false) }
    var isUploading by remember { mutableStateOf(false) }
    var uploadedLabel by remember(existing) {
        mutableStateOf(
            existing?.streamUrl?.takeIf { LocalVideoUploadHelper.isLocalStream(it) }
                ?.let { LocalVideoUploadHelper.formatLocalFileLabel(it) }
        )
    }
    var thumbnailUrl by remember(existing) { mutableStateOf(existing?.thumbnailUrl.orEmpty()) }
    var isUploadingThumbnail by remember { mutableStateOf(false) }
    var thumbnailLabel by remember(existing) {
        mutableStateOf(
            existing?.thumbnailUrl?.takeIf { it.isNotBlank() && LocalVideoUploadHelper.isCustomThumbnail(it) }
                ?.let { LocalVideoUploadHelper.formatLocalThumbnailLabel(it) }
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }
    var editorSection by remember { mutableIntStateOf(0) } // 0 = Details, 1 = Episodes (1,2,3...)
    var showInlineEpisodeDialog by remember { mutableStateOf(false) }
    var inlineEditingEpisode by remember { mutableStateOf<EpisodeItem?>(null) }
    var stagedEpisodes by remember(existing) { mutableStateOf<List<EpisodeItem>>(emptyList()) }
    var batchImportStatus by remember { mutableStateOf<String?>(null) }
    var isBatchImporting by remember { mutableStateOf(false) }

    val sortedEpisodes = remember(existing, episodes, stagedEpisodes) {
        val source = if (existing != null) episodes else stagedEpisodes
        source.sortedWith(compareBy<EpisodeItem> { it.episodeNumber }.thenBy { it.title })
    }
    val nextEpisodeNumber = (sortedEpisodes.maxOfOrNull { it.episodeNumber } ?: 0) + 1

    val batchEpisodePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 25)
    ) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        isBatchImporting = true
        validationError = null
        scope.launch {
            var nextNum = (sortedEpisodes.maxOfOrNull { it.episodeNumber } ?: 0) + 1
            val createdStaged = mutableListOf<EpisodeItem>()
            uris.forEachIndexed { idx, uri ->
                batchImportStatus = "Uploading episode ${idx + 1} of ${uris.size}…"
                val result = LocalVideoUploadHelper.importVideoFromUri(context, uri)
                result.onSuccess { info ->
                    val epTitle = info.displayName.takeIf { it.isNotBlank() } ?: "Episode $nextNum"
                    val epId = "${existing?.id ?: "staged"}_ep_${UUID.randomUUID().toString().take(6)}"
                    val durationSec = (info.durationMinutes.coerceAtLeast(1)) * 60
                    if (existing != null) {
                        onSaveEpisode(
                            EpisodeEntity(
                                id = epId,
                                seriesId = existing.id,
                                episodeNumber = nextNum,
                                title = epTitle,
                                durationSeconds = durationSec,
                                synopsis = "Episode $nextNum of ${title.ifBlank { existing.title }}.",
                                streamUrl = info.fileUri
                            )
                        )
                    } else {
                        createdStaged.add(
                            EpisodeItem(
                                id = epId,
                                seriesId = "staged",
                                episodeNumber = nextNum,
                                title = epTitle,
                                durationSeconds = durationSec,
                                synopsis = "Episode $nextNum.",
                                streamUrl = info.fileUri
                            )
                        )
                    }
                    nextNum += 1
                }.onFailure { err ->
                    validationError = err.localizedMessage ?: "Failed to import episode ${idx + 1}."
                }
            }
            if (createdStaged.isNotEmpty()) {
                stagedEpisodes = (stagedEpisodes + createdStaged)
                    .sortedWith(compareBy<EpisodeItem> { it.episodeNumber }.thenBy { it.title })
            }
            isBatchImporting = false
            batchImportStatus = null
            editorSection = 1
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isUploading = true
        validationError = null
        scope.launch {
            val result = LocalVideoUploadHelper.importVideoFromUri(context, uri)
            isUploading = false
            result.onSuccess { info ->
                streamUrl = info.fileUri
                uploadedLabel = "Uploaded · ${info.formattedSize} (${info.durationMinutes}m)"
                minutesText = info.durationMinutes.toString()
                if (title.isBlank() && info.displayName.isNotBlank()) {
                    title = info.displayName
                }
            }.onFailure { err ->
                validationError = err.localizedMessage ?: "Failed to import selected video."
            }
        }
    }

    val thumbnailPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isUploadingThumbnail = true
        validationError = null
        scope.launch {
            val result = LocalVideoUploadHelper.importThumbnailFromUri(context, uri)
            isUploadingThumbnail = false
            result.onSuccess { info ->
                thumbnailUrl = info.fileUri
                thumbnailLabel = "Uploaded · ${info.formattedSize}"
            }.onFailure { err ->
                validationError = err.localizedMessage ?: "Failed to import selected thumbnail image."
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ElevatedSlate,
        contentColor = OffWhite
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("video_editor_sheet")
        ) {
            Text(
                text = if (existing == null) "Add New Title" else "Edit Title",
                style = MaterialTheme.typography.headlineLarge,
                color = OffWhite
            )

            // Prominent top switcher so admins immediately see Movie Details vs Episodes 1, 2, 3...
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = editorSection == 0,
                    onClick = { editorSection = 0 },
                    label = { Text("Details & Category", fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = RaisedGraphite,
                        labelColor = MoonlightSilver,
                        selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                        selectedLabelColor = CinemaAmber
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("video_editor_tab_details")
                )
                FilterChip(
                    selected = editorSection == 1,
                    onClick = { editorSection = 1 },
                    label = {
                        Text(
                            text = "Episodes (${sortedEpisodes.size})",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = RaisedGraphite,
                        labelColor = MoonlightSilver,
                        selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                        selectedLabelColor = CinemaAmber
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("video_editor_tab_episodes")
                )
            }

            if (editorSection == 1) {
                Surface(
                    color = RaisedGraphite,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.75.dp, CinemaAmber.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("video_editor_episodes_section")
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "Episodes 1, 2, 3… (Line by Line)",
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (existing == null) {
                                "Upload multiple episode videos now or add one by one. All queued episodes save automatically with this movie."
                            } else {
                                "Upload single or multiple videos in order, edit Episode 1, 2, 3… details, or reorder with arrows."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    batchEpisodePickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                },
                                enabled = !isBatchImporting,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CinemaAmber,
                                    contentColor = OnAmber
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("video_editor_batch_upload_episodes_button")
                            ) {
                                if (isBatchImporting) {
                                    CircularProgressIndicator(
                                        color = OnAmber,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Importing…", maxLines = 1)
                                } else {
                                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Upload Multi", maxLines = 1)
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    inlineEditingEpisode = null
                                    showInlineEpisodeDialog = true
                                },
                                enabled = !isBatchImporting,
                                border = BorderStroke(1.dp, CinemaAmber.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("video_editor_add_episode_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = CinemaAmber, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Ep $nextEpisodeNumber", color = CinemaAmber, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (batchImportStatus != null) {
                            Text(
                                text = batchImportStatus.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = CinemaAmber,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (sortedEpisodes.isEmpty()) {
                            Surface(
                                color = ElevatedSlate,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(0.5.dp, CardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No episodes added yet. Tap \"Upload Multi\" to pick Episode 1, 2, 3 videos from gallery, or tap \"+ Ep 1\" to add one by one.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlightSilver,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        } else {
                            sortedEpisodes.forEachIndexed { index, ep ->
                                val isLocal = LocalVideoUploadHelper.isLocalStream(ep.streamUrl)
                                Surface(
                                    color = ElevatedSlate,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.5.dp, CardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Surface(
                                                color = CinemaAmber.copy(alpha = 0.16f),
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.size(32.dp)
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
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = ep.title,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = OffWhite,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = if (isLocal) "${ep.formattedDuration} · LOCAL" else ep.formattedDuration,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isLocal) EmeraldSuccess else MoonlightSilver,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    if (existing != null) {
                                                        swapEpisodeOrder(sortedEpisodes, index, moveUp = true, onSaveEpisode)
                                                    } else {
                                                        stagedEpisodes = reorderStagedEpisodes(sortedEpisodes, index, moveUp = true)
                                                    }
                                                },
                                                enabled = index > 0
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ArrowUpward,
                                                    contentDescription = "Move episode up",
                                                    tint = if (index > 0) MoonlightSilver else MoonlightSilver.copy(alpha = 0.25f)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    if (existing != null) {
                                                        swapEpisodeOrder(sortedEpisodes, index, moveUp = false, onSaveEpisode)
                                                    } else {
                                                        stagedEpisodes = reorderStagedEpisodes(sortedEpisodes, index, moveUp = false)
                                                    }
                                                },
                                                enabled = index < sortedEpisodes.lastIndex
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ArrowDownward,
                                                    contentDescription = "Move episode down",
                                                    tint = if (index < sortedEpisodes.lastIndex) MoonlightSilver else MoonlightSilver.copy(alpha = 0.25f)
                                                )
                                            }
                                            if (existing != null) {
                                                IconButton(onClick = { onStreamEpisode(ep) }) {
                                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play episode", tint = EmeraldSuccess)
                                                }
                                            }
                                            IconButton(
                                                onClick = {
                                                    inlineEditingEpisode = ep
                                                    showInlineEpisodeDialog = true
                                                }
                                            ) {
                                                Icon(Icons.Rounded.Edit, contentDescription = "Edit episode", tint = OffWhite)
                                            }
                                            IconButton(
                                                onClick = {
                                                    if (existing != null) {
                                                        onDeleteEpisode(ep)
                                                    } else {
                                                        stagedEpisodes = sortedEpisodes
                                                            .filterNot { it.id == ep.id }
                                                            .mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
                                                    }
                                                }
                                            ) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete episode", tint = LockedRose)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    validationError = null
                },
                label = { Text("Title *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_video_title_input")
            )

            OutlinedTextField(
                value = synopsis,
                onValueChange = { synopsis = it },
                label = { Text("Synopsis") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text("Genre") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = director,
                    onValueChange = { director = it },
                    label = { Text("Director") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            if (categories.isNotEmpty()) {
                Text("Category (tap to assign)", style = MaterialTheme.typography.labelLarge, color = MoonlightSilver)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories, key = { it.id }) { cat ->
                        val selected = genre.equals(cat.name, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = { genre = cat.name },
                            label = {
                                Text(
                                    text = if (cat.isVisible) cat.name else "${cat.name} (hidden)",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = RaisedGraphite,
                                labelColor = MoonlightSilver,
                                selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                selectedLabelColor = CinemaAmber
                            ),
                            modifier = Modifier.testTag("admin_video_cat_${cat.id}")
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = yearText,
                    onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Year") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = minutesText,
                    onValueChange = { minutesText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Minutes") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = rating,
                    onValueChange = { rating = it.take(4) },
                    label = { Text("Rating") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Membership Tier", style = MaterialTheme.typography.labelLarge, color = MoonlightSilver)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MembershipTier.entries.forEach { tier ->
                    FilterChip(
                        selected = selectedTier == tier,
                        onClick = { selectedTier = tier },
                        label = { Text(tier.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                            selectedLabelColor = CinemaAmber
                        )
                    )
                }
            }

            Text("Content Type", style = MaterialTheme.typography.labelLarge, color = MoonlightSilver)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ContentType.entries) { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        label = { Text(type.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                            selectedLabelColor = CinemaAmber
                        )
                    )
                }
            }

            Text("Stream Quality", style = MaterialTheme.typography.labelLarge, color = MoonlightSilver)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QUALITY_OPTIONS.forEach { q ->
                    FilterChip(
                        selected = selectedQuality == q,
                        onClick = { selectedQuality = q },
                        label = { Text(q) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                            selectedLabelColor = CinemaAmber
                        )
                    )
                }
            }

            Text("Upload Video or Stream URL", style = MaterialTheme.typography.labelLarge, color = MoonlightSilver)
            OutlinedButton(
                onClick = {
                    videoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                    )
                },
                enabled = !isUploading,
                border = BorderStroke(1.dp, CinemaAmber.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_video_pick_file_button")
            ) {
                if (isUploading) {
                    CircularProgressIndicator(
                        color = CinemaAmber,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Importing video…", color = CinemaAmber)
                } else {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = CinemaAmber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (uploadedLabel != null) "Replace Device Video" else "Upload Video from Device",
                        color = CinemaAmber
                    )
                }
            }
            if (uploadedLabel != null) {
                Surface(
                    color = EmeraldSuccess.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.75.dp, EmeraldSuccess.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = uploadedLabel.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSuccess,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(
                            onClick = {
                                uploadedLabel = null
                                streamUrl = STREAM_PRESETS.first().second
                            }
                        ) {
                            Text("Use URL", color = MoonlightSilver)
                        }
                    }
                }
            }
            OutlinedTextField(
                value = streamUrl,
                onValueChange = {
                    streamUrl = it
                    uploadedLabel = if (LocalVideoUploadHelper.isLocalStream(it)) {
                        LocalVideoUploadHelper.formatLocalFileLabel(it)
                    } else {
                        null
                    }
                    validationError = null
                },
                placeholder = { Text("https://... or uploaded file://...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_video_url_input")
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(STREAM_PRESETS) { (label, url) ->
                    FilterChip(
                        selected = streamUrl == url,
                        onClick = {
                            streamUrl = url
                            uploadedLabel = null
                        },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = RaisedGraphite,
                            labelColor = MoonlightSilver,
                            selectedContainerColor = CinemaAmber.copy(alpha = 0.2f),
                            selectedLabelColor = CinemaAmber
                        )
                    )
                }
            }

            Text("Thumbnail Image (Upload or URL)", style = MaterialTheme.typography.labelLarge, color = MoonlightSilver)
            OutlinedButton(
                onClick = {
                    thumbnailPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !isUploadingThumbnail,
                border = BorderStroke(1.dp, CinemaAmber.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_video_pick_thumbnail_button")
            ) {
                if (isUploadingThumbnail) {
                    CircularProgressIndicator(
                        color = CinemaAmber,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Uploading thumbnail…", color = CinemaAmber)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = null,
                        tint = CinemaAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (thumbnailUrl.isNotBlank()) "Replace Thumbnail Image" else "Upload Thumbnail from Device",
                        color = CinemaAmber
                    )
                }
            }
            if (thumbnailUrl.isNotBlank()) {
                Surface(
                    color = RaisedGraphite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.75.dp, EmeraldSuccess.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        KinoArtwork(
                            resId = ARTWORK_PRESETS[artworkIndex].resId,
                            imageUrl = thumbnailUrl,
                            contentDescription = "Uploaded thumbnail preview",
                            modifier = Modifier
                                .size(width = 88.dp, height = 56.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Custom Thumbnail Active",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSuccess,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = thumbnailLabel ?: "Custom image URL",
                                style = MaterialTheme.typography.bodySmall,
                                color = MoonlightSilver,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(
                            onClick = {
                                thumbnailUrl = ""
                                thumbnailLabel = null
                            },
                            modifier = Modifier.testTag("admin_video_clear_thumbnail_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear custom thumbnail",
                                tint = MoonlightSilver,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text("Clear", color = MoonlightSilver)
                        }
                    }
                }
            }
            OutlinedTextField(
                value = thumbnailUrl,
                onValueChange = {
                    thumbnailUrl = it
                    thumbnailLabel = if (it.isNotBlank() && LocalVideoUploadHelper.isCustomThumbnail(it)) {
                        LocalVideoUploadHelper.formatLocalThumbnailLabel(it)
                    } else {
                        null
                    }
                },
                placeholder = { Text("Optional image URL https://... or uploaded file://...") },
                label = { Text("Thumbnail URL (optional)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_video_thumbnail_url_input")
            )

            Text("Fallback Artwork Preset", style = MaterialTheme.typography.labelLarge, color = MoonlightSilver)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ARTWORK_PRESETS.indices.toList()) { idx ->
                    val preset = ARTWORK_PRESETS[idx]
                    val selected = artworkIndex == idx && thumbnailUrl.isBlank()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(74.dp)
                            .clickable {
                                artworkIndex = idx
                                if (thumbnailUrl.isNotBlank()) {
                                    thumbnailUrl = ""
                                    thumbnailLabel = null
                                }
                            }
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) CinemaAmber else CardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(3f / 4f)
                        ) {
                            KinoArtwork(
                                resId = preset.resId,
                                contentDescription = preset.label,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) CinemaAmber else MoonlightSilver
                        )
                    }
                }
            }

            AdminSwitchRow("Featured on Home Hero", isFeatured) { isFeatured = it }
            AdminSwitchRow("Donghua Original Badge", isOriginal) { isOriginal = it }
            AdminSwitchRow("Award Winner Shelf", isAwardWinner) { isAwardWinner = it }
            } // end Details tab

            if (validationError != null) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = LockedRose
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val cleanTitle = title.trim()
                        val cleanUrl = streamUrl.trim()
                        if (cleanTitle.isEmpty()) {
                            validationError = "Title is required."
                            return@Button
                        }
                        if (!isValidStreamOrLocalUrl(cleanUrl)) {
                            validationError = "Enter a valid HTTP/HTTPS stream URL or upload a local video."
                            return@Button
                        }
                        val preset = ARTWORK_PRESETS[artworkIndex]
                        val id = existing?.id ?: "custom_${UUID.randomUUID().toString().take(8)}"
                        val entity = VideoEntity(
                            id = id,
                            title = cleanTitle,
                            synopsis = synopsis.trim().ifEmpty { "A curated Donghua Hindi premiere." },
                            genre = genre.trim().ifEmpty { "Action" },
                            releaseYear = yearText.toIntOrNull()?.coerceIn(1990, 2030) ?: 2026,
                            durationSeconds = (minutesText.toIntOrNull()?.coerceIn(1, 300) ?: 20) * 60,
                            requiredTier = selectedTier.name,
                            type = selectedType.name,
                            streamUrl = cleanUrl,
                            posterRes = preset.resId,
                            backdropRes = preset.resId,
                            accentHex = preset.accentHex,
                            rating = rating.trim().ifEmpty { "8.5" },
                            director = director.trim().ifEmpty { "Studio Donghua" },
                            castCsv = existing?.cast?.joinToString("|") ?: "Hindi Voice Cast",
                            isFeatured = isFeatured,
                            isOriginal = isOriginal,
                            isAwardWinner = isAwardWinner,
                            qualityTag = selectedQuality,
                            tagsCsv = existing?.tags?.joinToString("|") ?: "${genre.lowercase()}|hindi|donghua",
                            thumbnailUrl = thumbnailUrl.trim()
                        )
                        onSave(entity)
                        if (existing == null && stagedEpisodes.isNotEmpty()) {
                            stagedEpisodes.forEachIndexed { idx, ep ->
                                onSaveEpisode(
                                    EpisodeEntity(
                                        id = "${id}_ep_${UUID.randomUUID().toString().take(6)}",
                                        seriesId = id,
                                        episodeNumber = idx + 1,
                                        title = ep.title,
                                        durationSeconds = ep.durationSeconds,
                                        synopsis = ep.synopsis,
                                        streamUrl = ep.streamUrl
                                    )
                                )
                            }
                        }
                    },
                    enabled = !isBatchImporting && !isUploading,
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaAmber, contentColor = OnAmber),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_video_save_button")
                ) {
                    Text(
                        text = when {
                            existing != null -> "Save Changes"
                            stagedEpisodes.isNotEmpty() -> "Save + ${stagedEpisodes.size} Ep"
                            else -> "Add Title"
                        }
                    )
                }
            }
        }
    }

    if (showInlineEpisodeDialog) {
        val dummyTarget = existing ?: VideoItem(
            id = "staged",
            title = title.ifBlank { "New Movie" },
            synopsis = synopsis,
            genre = genre,
            releaseYear = yearText.toIntOrNull() ?: 2026,
            durationSeconds = (minutesText.toIntOrNull() ?: 20) * 60,
            requiredTier = selectedTier,
            type = selectedType,
            streamUrl = streamUrl,
            posterRes = ARTWORK_PRESETS[artworkIndex].resId,
            backdropRes = ARTWORK_PRESETS[artworkIndex].resId,
            accentHex = ARTWORK_PRESETS[artworkIndex].accentHex,
            rating = rating,
            director = director,
            cast = emptyList(),
            isFeatured = isFeatured,
            isOriginal = isOriginal,
            isAwardWinner = isAwardWinner,
            qualityTag = selectedQuality,
            tags = emptyList(),
            thumbnailUrl = thumbnailUrl
        )
        EpisodeEditorDialog(
            seriesList = listOf(dummyTarget),
            initialSeriesId = dummyTarget.id,
            existing = inlineEditingEpisode,
            defaultEpisodeNumber = nextEpisodeNumber,
            lockSeriesSelection = true,
            onSave = { entity ->
                if (existing != null) {
                    onSaveEpisode(entity)
                } else {
                    val newItem = EpisodeItem(
                        id = inlineEditingEpisode?.id ?: "staged_ep_${UUID.randomUUID().toString().take(6)}",
                        seriesId = "staged",
                        episodeNumber = entity.episodeNumber,
                        title = entity.title,
                        durationSeconds = entity.durationSeconds,
                        synopsis = entity.synopsis,
                        streamUrl = entity.streamUrl
                    )
                    stagedEpisodes = (stagedEpisodes.filterNot { it.id == newItem.id } + newItem)
                        .sortedWith(compareBy<EpisodeItem> { it.episodeNumber }.thenBy { it.title })
                }
                showInlineEpisodeDialog = false
                inlineEditingEpisode = null
            },
            onDismiss = {
                showInlineEpisodeDialog = false
                inlineEditingEpisode = null
            }
        )
    }
}

private fun reorderStagedEpisodes(
    sortedEpisodes: List<EpisodeItem>,
    index: Int,
    moveUp: Boolean
): List<EpisodeItem> {
    val targetIndex = if (moveUp) index - 1 else index + 1
    if (index !in sortedEpisodes.indices || targetIndex !in sortedEpisodes.indices) return sortedEpisodes
    val mutable = sortedEpisodes.toMutableList()
    val moved = mutable[index]
    mutable[index] = mutable[targetIndex]
    mutable[targetIndex] = moved
    return mutable.mapIndexed { idx, ep -> ep.copy(episodeNumber = idx + 1) }
}

fun swapEpisodeOrder(
    sortedEpisodes: List<EpisodeItem>,
    index: Int,
    moveUp: Boolean,
    onSaveEpisode: (EpisodeEntity) -> Unit
) {
    val targetIndex = if (moveUp) index - 1 else index + 1
    if (index !in sortedEpisodes.indices || targetIndex !in sortedEpisodes.indices) return
    val mutable = sortedEpisodes.toMutableList()
    val moved = mutable[index]
    mutable[index] = mutable[targetIndex]
    mutable[targetIndex] = moved
    mutable.forEachIndexed { idx, ep ->
        val desiredNumber = idx + 1
        if (ep.episodeNumber != desiredNumber) {
            onSaveEpisode(
                EpisodeEntity(
                    id = ep.id,
                    seriesId = ep.seriesId,
                    episodeNumber = desiredNumber,
                    title = ep.title,
                    durationSeconds = ep.durationSeconds,
                    synopsis = ep.synopsis,
                    streamUrl = ep.streamUrl
                )
            )
        }
    }
}

@Composable
fun EpisodeEditorDialog(
    seriesList: List<VideoItem>,
    initialSeriesId: String,
    existing: EpisodeItem?,
    defaultEpisodeNumber: Int = 1,
    lockSeriesSelection: Boolean = false,
    onSave: (EpisodeEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedSeriesId by remember(existing, initialSeriesId) {
        mutableStateOf(existing?.seriesId ?: initialSeriesId)
    }
    var episodeNumberText by remember(existing, defaultEpisodeNumber) {
        mutableStateOf((existing?.episodeNumber ?: defaultEpisodeNumber).toString())
    }
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var minutesText by remember(existing) {
        mutableStateOf((((existing?.durationSeconds ?: 600) / 60).coerceAtLeast(1)).toString())
    }
    var synopsis by remember(existing) { mutableStateOf(existing?.synopsis.orEmpty()) }
    var streamUrl by remember(existing) { mutableStateOf(existing?.streamUrl ?: STREAM_PRESETS.first().second) }
    var isUploading by remember { mutableStateOf(false) }
    var uploadedLabel by remember(existing) {
        mutableStateOf(
            existing?.streamUrl?.takeIf { LocalVideoUploadHelper.isLocalStream(it) }
                ?.let { LocalVideoUploadHelper.formatLocalFileLabel(it) }
        )
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isUploading = true
        errorText = null
        scope.launch {
            val result = LocalVideoUploadHelper.importVideoFromUri(context, uri)
            isUploading = false
            result.onSuccess { info ->
                streamUrl = info.fileUri
                uploadedLabel = "Uploaded · ${info.formattedSize} (${info.durationMinutes}m)"
                minutesText = info.durationMinutes.toString()
                if (title.isBlank() && info.displayName.isNotBlank()) {
                    title = info.displayName
                }
            }.onFailure { err ->
                errorText = err.localizedMessage ?: "Failed to import episode video."
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSlate,
        title = {
            Text(
                text = if (existing == null) "Add Episode" else "Edit Episode",
                color = OffWhite
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                if (existing == null && !lockSeriesSelection && seriesList.isNotEmpty()) {
                    Text("Movie / Series", style = MaterialTheme.typography.labelMedium, color = MoonlightSilver)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(seriesList, key = { it.id }) { series ->
                            FilterChip(
                                selected = selectedSeriesId == series.id,
                                onClick = { selectedSeriesId = series.id },
                                label = { Text(series.title, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                    selectedLabelColor = CinemaAmber
                                )
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = episodeNumberText,
                        onValueChange = { episodeNumberText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Ep #") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(80.dp)
                    )
                    OutlinedTextField(
                        value = minutesText,
                        onValueChange = { minutesText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Mins") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorText = null
                    },
                    label = { Text("Episode Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { synopsis = it },
                    label = { Text("Synopsis") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        videoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    enabled = !isUploading,
                    border = BorderStroke(1.dp, CinemaAmber.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_episode_pick_file_button")
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(
                            color = CinemaAmber,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Importing…", color = CinemaAmber)
                    } else {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = CinemaAmber, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (uploadedLabel != null) "Replace Device Video" else "Upload Episode Video",
                            color = CinemaAmber
                        )
                    }
                }
                if (uploadedLabel != null) {
                    Text(
                        text = uploadedLabel.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                OutlinedTextField(
                    value = streamUrl,
                    onValueChange = {
                        streamUrl = it
                        uploadedLabel = if (LocalVideoUploadHelper.isLocalStream(it)) {
                            LocalVideoUploadHelper.formatLocalFileLabel(it)
                        } else {
                            null
                        }
                        errorText = null
                    },
                    label = { Text("Stream URL or Local File *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(STREAM_PRESETS) { (label, url) ->
                        FilterChip(
                            selected = streamUrl == url,
                            onClick = {
                                streamUrl = url
                                uploadedLabel = null
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = RaisedGraphite,
                                labelColor = MoonlightSilver,
                                selectedContainerColor = CinemaAmber.copy(alpha = 0.2f),
                                selectedLabelColor = CinemaAmber
                            )
                        )
                    }
                }
                if (errorText != null) {
                    Text(errorText.orEmpty(), style = MaterialTheme.typography.bodySmall, color = LockedRose)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isUploading,
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanUrl = streamUrl.trim()
                    if (cleanTitle.isEmpty()) {
                        errorText = "Episode title is required."
                        return@TextButton
                    }
                    if (!isValidStreamOrLocalUrl(cleanUrl)) {
                        errorText = "Enter a valid HTTP/HTTPS URL or upload a video file."
                        return@TextButton
                    }
                    val id = existing?.id ?: "${selectedSeriesId}_ep_${UUID.randomUUID().toString().take(6)}"
                    onSave(
                        EpisodeEntity(
                            id = id,
                            seriesId = selectedSeriesId,
                            episodeNumber = episodeNumberText.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                            title = cleanTitle,
                            durationSeconds = (minutesText.toIntOrNull()?.coerceAtLeast(1) ?: 10) * 60,
                            synopsis = synopsis.trim().ifEmpty { "Hindi dubbed episode premiere." },
                            streamUrl = cleanUrl
                        )
                    )
                }
            ) {
                Text("Save", color = CinemaAmber)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MoonlightSilver)
            }
        }
    )
}

private fun isValidStreamOrLocalUrl(url: String): Boolean {
    val clean = url.trim().lowercase()
    return clean.startsWith("http://") ||
        clean.startsWith("https://") ||
        clean.startsWith("file://") ||
        clean.startsWith("content://")
}

@Composable
private fun AdminSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = OffWhite)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnAmber,
                checkedTrackColor = CinemaAmber
            )
        )
    }
}
