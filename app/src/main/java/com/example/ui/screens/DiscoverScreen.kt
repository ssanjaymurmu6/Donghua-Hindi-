package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AiCuratorState
import com.example.data.model.CuratorRecommendation
import com.example.data.model.EpisodeItem
import com.example.data.model.VideoItem
import com.example.ui.components.KinoArtwork
import com.example.ui.components.TierBadge
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.ErrorContainerDark
import com.example.ui.theme.LockedRose
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OnAmber
import com.example.ui.theme.RaisedGraphite
import com.example.viewmodel.KinoUiState

private val MOOD_CHIPS = listOf(
    "Mind-bending sci-fi",
    "Slow-burn noir",
    "Cozy coastal drama",
    "Alpine documentary",
    "Quick short under 10m"
)

@Composable
fun DiscoverScreen(
    uiState: KinoUiState,
    curatorState: AiCuratorState,
    allEpisodes: List<EpisodeItem> = emptyList(),
    focusSearchTrigger: Int = 0,
    onSearchChange: (String) -> Unit,
    onSelectGenre: (String) -> Unit,
    onCuratorPromptChange: (String) -> Unit,
    onAskCurator: (String?) -> Unit,
    onClearCurator: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onPlayEpisode: (VideoItem, EpisodeItem) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val searchFocusRequester = remember { FocusRequester() }
    LaunchedEffect(focusSearchTrigger) {
        if (focusSearchTrigger > 0) {
            runCatching { searchFocusRequester.requestFocus() }
        }
    }

    val matchingEpisodes = remember(uiState.searchQuery, uiState.selectedGenre, allEpisodes, uiState.videos) {
        val q = uiState.searchQuery.trim()
        if (q.isEmpty()) {
            emptyList()
        } else {
            val videoById = uiState.videos.associateBy { it.id }
            allEpisodes.mapNotNull { ep ->
                val parent = videoById[ep.seriesId] ?: return@mapNotNull null
                val genreOk = uiState.selectedGenre == "All" || parent.genre.equals(uiState.selectedGenre, ignoreCase = true)
                val matches = ep.title.contains(q, ignoreCase = true) ||
                    ep.synopsis.contains(q, ignoreCase = true) ||
                    parent.title.contains(q, ignoreCase = true)
                if (genreOk && matches) parent to ep else null
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("discover_screen")
    ) {
        item(key = "header") {
            Text(
                text = stringResource(R.string.discover_title),
                style = MaterialTheme.typography.displayMedium,
                color = OffWhite
            )
        }

        // Search input
        item(key = "search_bar") {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.discover_search_hint),
                        color = MoonlightSilver
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = MoonlightSilver)
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = MoonlightSilver)
                        }
                    }
                },
                singleLine = true,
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
                    .fillMaxWidth()
                    .focusRequester(searchFocusRequester)
                    .testTag("discover_search_input")
            )
        }

        // Smart AI Curator card
        item(key = "curator_panel") {
            Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CinemaAmber.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = CinemaAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.curator_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = OffWhite
                                )
                                Text(
                                    text = stringResource(R.string.curator_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlightSilver
                                )
                            }
                        }
                        if (curatorState !is AiCuratorState.Idle) {
                            TextButton(onClick = onClearCurator) {
                                Text("Reset", color = MoonlightSilver)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MOOD_CHIPS) { mood ->
                            FilterChip(
                                selected = uiState.curatorPrompt.equals(mood, ignoreCase = true),
                                onClick = { onAskCurator(mood) },
                                label = { Text(mood, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = RaisedGraphite,
                                    labelColor = OffWhite,
                                    selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                    selectedLabelColor = CinemaAmber
                                ),
                                modifier = Modifier.testTag("mood_chip_${mood.take(8).lowercase().replace(" ", "_")}")
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.curatorPrompt,
                            onValueChange = onCuratorPromptChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.curator_prompt_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlightSilver
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = RaisedGraphite,
                                unfocusedContainerColor = RaisedGraphite,
                                focusedBorderColor = CinemaAmber,
                                unfocusedBorderColor = CardBorder,
                                focusedTextColor = OffWhite,
                                unfocusedTextColor = OffWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("curator_prompt_input")
                        )
                        Button(
                            onClick = { onAskCurator(null) },
                            enabled = curatorState !is AiCuratorState.Loading && curatorState !is AiCuratorState.Streaming,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CinemaAmber,
                                contentColor = OnAmber
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("curator_submit_button")
                        ) {
                            Text(stringResource(R.string.curator_button))
                        }
                    }

                    AnimatedVisibility(visible = curatorState !is AiCuratorState.Idle) {
                        Column(modifier = Modifier.padding(top = 14.dp)) {
                            when (curatorState) {
                                is AiCuratorState.Idle -> Unit
                                is AiCuratorState.Loading -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = CinemaAmber,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = "Reading the screening vault…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MoonlightSilver
                                        )
                                    }
                                }
                                is AiCuratorState.Streaming -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = CinemaAmber,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = curatorState.statusText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CinemaAmber
                                        )
                                    }
                                }
                                is AiCuratorState.Error -> {
                                    Surface(
                                        color = ErrorContainerDark,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Text(
                                                text = curatorState.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = LockedRose,
                                                modifier = Modifier.weight(1f)
                                            )
                                            TextButton(onClick = { onAskCurator(null) }) {
                                                Text(stringResource(R.string.btn_retry), color = CinemaAmber)
                                            }
                                        }
                                    }
                                }
                                is AiCuratorState.Success -> {
                                    Text(
                                        text = curatorState.headline,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = CinemaAmber
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        curatorState.recommendations.forEach { rec ->
                                            CuratorPickCard(
                                                recommendation = rec,
                                                isUnlocked = uiState.isUnlocked(rec.video),
                                                onClick = { onOpenDetail(rec.video.id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Genre filter chips
        item(key = "genres") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(uiState.genres) { genre ->
                    FilterChip(
                        selected = uiState.selectedGenre == genre,
                        onClick = { onSelectGenre(genre) },
                        label = { Text(genre) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ElevatedSlate,
                            labelColor = MoonlightSilver,
                            selectedContainerColor = CinemaAmber.copy(alpha = 0.2f),
                            selectedLabelColor = CinemaAmber
                        ),
                        modifier = Modifier.testTag("genre_chip_${genre.lowercase()}")
                    )
                }
            }
        }

        // Browse results header
        item(key = "browse_title") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (uiState.selectedGenre == "All") {
                        "All Titles (${uiState.filteredDiscoverVideos.size})"
                    } else {
                        "${uiState.selectedGenre} (${uiState.filteredDiscoverVideos.size})"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = OffWhite
                )
                if (uiState.searchQuery.isNotBlank() || uiState.selectedGenre != "All") {
                    TextButton(
                        onClick = {
                            onSearchChange("")
                            onSelectGenre("All")
                        },
                        modifier = Modifier.testTag("discover_clear_filters")
                    ) {
                        Text("Clear filters", color = CinemaAmber)
                    }
                }
            }
        }

        if (matchingEpisodes.isNotEmpty()) {
            item(key = "matching_episodes_header") {
                Text(
                    text = "Matching Episodes (${matchingEpisodes.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = CinemaAmber
                )
            }
            items(matchingEpisodes, key = { "ep_match_${it.second.id}" }) { (parent, ep) ->
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.75.dp, CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlayEpisode(parent, ep) }
                        .testTag("discover_episode_${ep.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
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
                            Text(
                                text = ep.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = OffWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${parent.title} · ${parent.genre} · ${ep.formattedDuration}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MoonlightSilver,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onPlayEpisode(parent, ep) },
                            modifier = Modifier.testTag("discover_episode_play_${ep.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Stream ${ep.title}",
                                tint = CinemaAmber
                            )
                        }
                    }
                }
            }
        }

        if (uiState.filteredDiscoverVideos.isEmpty() && matchingEpisodes.isEmpty()) {
            item(key = "empty_search") {
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text("No matching titles", style = MaterialTheme.typography.titleMedium, color = OffWhite)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Try clearing your search or choosing another category.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver
                        )
                    }
                }
            }
        } else {
            items(uiState.filteredDiscoverVideos, key = { it.id }) { video ->
                CatalogRowCard(
                    video = video,
                    isUnlocked = uiState.isUnlocked(video),
                    onClick = { onOpenDetail(video.id) }
                )
            }
        }
    }
}

@Composable
private fun CuratorPickCard(
    recommendation: CuratorRecommendation,
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = RaisedGraphite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("curator_pick_${recommendation.video.id}")
    ) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                KinoArtwork(
                    resId = recommendation.video.posterRes,
                    imageUrl = recommendation.video.thumbnailUrl,
                    contentDescription = recommendation.video.title,
                    tintHex = recommendation.video.accentHex,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${recommendation.matchScore}% match",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = recommendation.moodTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MoonlightSilver
                    )
                    TierBadge(tier = recommendation.video.requiredTier, locked = !isUnlocked)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = recommendation.video.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = OffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = recommendation.curatorReason,
                    style = MaterialTheme.typography.bodySmall,
                    color = OffWhite.copy(alpha = 0.8f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CatalogRowCard(
    video: VideoItem,
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("discover_row_${video.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                KinoArtwork(
                    resId = video.backdropRes,
                    imageUrl = video.thumbnailUrl,
                    contentDescription = video.title,
                    tintHex = video.accentHex,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = OffWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    TierBadge(tier = video.requiredTier, locked = !isUnlocked)
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${video.releaseYear} · ${video.genre} · ${video.formattedDuration} · ${video.director}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MoonlightSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = video.synopsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = OffWhite.copy(alpha = 0.75f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
