package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ContentType
import com.example.data.model.MembershipTier
import com.example.data.model.VideoItem
import com.example.ui.components.LanguageCornerButton
import com.example.ui.components.PosterCard
import com.example.ui.components.tierColor
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OffWhite
import com.example.viewmodel.KinoUiState

@Composable
fun HomeScreen(
    uiState: KinoUiState,
    onOpenDetail: (String) -> Unit,
    onPlayVideo: (VideoItem) -> Unit,
    onToggleWatchlist: (VideoItem) -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDiscoverAi: () -> Unit,
    onOpenUpgrade: () -> Unit,
    appLanguage: String = "en",
    onSelectLanguage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (uiState.isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = CinemaAmber)
        }
        return
    }

    val originals = uiState.videos.filter { it.isOriginal }
    val awardWinners = uiState.videos.filter { it.isAwardWinner }
    val docsAndShorts = uiState.videos.filter { it.type == ContentType.DOCUMENTARY || it.type == ContentType.SHORT }
    val premierVault = uiState.videos.filter { it.requiredTier == MembershipTier.PREMIER }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 28.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("home_feed")
    ) {
        // Clean top brand header with search action and active tier chip
        item(key = "home_header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = "Donghua Hindi",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OffWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "डोंगहुआ हिंदी",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaAmber,
                        maxLines = 1
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LanguageCornerButton(
                        selectedLanguageCode = appLanguage,
                        onSelectLanguage = onSelectLanguage,
                        testTag = "home_language_button"
                    )
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(0.75.dp, tierColor(uiState.profile.activeTier).copy(alpha = 0.7f)),
                        modifier = Modifier
                            .clickable(onClick = onOpenUpgrade)
                            .testTag("home_tier_chip")
                    ) {
                        Text(
                            text = stringResource(R.string.home_plan_badge, uiState.profile.activeTier.label.uppercase()),
                            style = MaterialTheme.typography.labelSmall,
                            color = tierColor(uiState.profile.activeTier),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Quick search pill bar right below hero
        item(key = "home_search_bar") {
            Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.75.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp)
                    .clickable(onClick = onOpenSearch)
                    .testTag("home_search_bar")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = CinemaAmber
                    )
                    Text(
                        text = stringResource(R.string.discover_search_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MoonlightSilver,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Dynamic Category Filter Rail
        if (uiState.genres.size > 1) {
            item(key = "home_categories_rail") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .padding(top = 14.dp, bottom = 6.dp)
                        .testTag("home_category_rail")
                ) {
                    items(uiState.genres, key = { "home_cat_$it" }) { categoryName ->
                        val selected = uiState.selectedHomeCategory.equals(categoryName, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(categoryName) },
                            label = {
                                Text(
                                    text = if (categoryName.equals("All", ignoreCase = true)) {
                                        stringResource(R.string.category_all)
                                    } else {
                                        categoryName
                                    },
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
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
                                selectedBorderColor = CinemaAmber.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.testTag("home_category_chip_${categoryName.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }
        }

        val activeCategory = uiState.selectedHomeCategory
        if (activeCategory != "All") {
            val activeCategoryMeta = uiState.categories.firstOrNull {
                it.name.equals(activeCategory, ignoreCase = true)
            }
            val categoryVideos = uiState.videos.filter {
                it.genre.equals(activeCategory, ignoreCase = true)
            }

            item(key = "active_cat_header") {
                Column(
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 12.dp)
                ) {
                    Text(
                        text = activeCategory,
                        style = MaterialTheme.typography.titleLarge,
                        color = OffWhite
                    )
                    if (!activeCategoryMeta?.description.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = activeCategoryMeta?.description.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver
                        )
                    }
                }
            }

            if (categoryVideos.isEmpty()) {
                item(key = "active_cat_empty") {
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.75.dp, CardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Category,
                                contentDescription = null,
                                tint = CinemaAmber
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "No titles in $activeCategory yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = OffWhite,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Assign this category to a video inside the Admin Panel.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MoonlightSilver,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                item(key = "active_cat_rail") {
                    PosterShelf(
                        videos = categoryVideos,
                        uiState = uiState,
                        onOpenDetail = onOpenDetail
                    )
                }
            }
        } else {
            // KINO Originals
            item(key = "originals_header") {
                SectionHeader(title = stringResource(R.string.section_originals))
            }
            item(key = "originals_rail") {
                PosterShelf(
                    videos = originals,
                    uiState = uiState,
                    onOpenDetail = onOpenDetail
                )
            }

            // Award Winners
            item(key = "awards_header") {
                SectionHeader(title = stringResource(R.string.section_award_winners))
            }
            item(key = "awards_rail") {
                PosterShelf(
                    videos = awardWinners,
                    uiState = uiState,
                    onOpenDetail = onOpenDetail
                )
            }

            // Documentaries & Shorts
            item(key = "docs_header") {
                SectionHeader(title = stringResource(R.string.section_docs_shorts))
            }
            item(key = "docs_rail") {
                PosterShelf(
                    videos = docsAndShorts,
                    uiState = uiState,
                    onOpenDetail = onOpenDetail
                )
            }

            // Premier Vault
            item(key = "premier_header") {
                SectionHeader(title = stringResource(R.string.section_premier))
            }
            item(key = "premier_rail") {
                PosterShelf(
                    videos = premierVault,
                    uiState = uiState,
                    onOpenDetail = onOpenDetail
                )
            }

            // Dynamic shelves for visible admin-managed categories that contain videos
            val dynamicShelves = uiState.visibleCategories.mapNotNull { cat ->
                val matches = uiState.videos.filter { it.genre.equals(cat.name, ignoreCase = true) }
                if (matches.isEmpty()) null else cat to matches
            }
            dynamicShelves.forEach { (cat, matches) ->
                item(key = "cat_header_${cat.id}") {
                    Column(
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 12.dp)
                    ) {
                        Text(
                            text = cat.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = OffWhite
                        )
                        if (cat.description.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = cat.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MoonlightSilver
                            )
                        }
                    }
                }
                item(key = "cat_rail_${cat.id}") {
                    PosterShelf(
                        videos = matches,
                        uiState = uiState,
                        onOpenDetail = onOpenDetail
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = OffWhite,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 12.dp)
    )
}

@Composable
private fun PosterShelf(
    videos: List<VideoItem>,
    uiState: KinoUiState,
    onOpenDetail: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(videos, key = { it.id }) { video ->
            PosterCard(
                video = video,
                isUnlocked = uiState.isUnlocked(video),
                showHdBadge = uiState.preferences.showHdBadge,
                onClick = { onOpenDetail(video.id) }
            )
        }
    }
}
