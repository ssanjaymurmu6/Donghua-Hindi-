package com.example.ui.components

import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ClosedCaptionDisabled
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.media3.common.TrackGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OnAmber
import com.example.ui.theme.RaisedGraphite

@OptIn(UnstableApi::class)
enum class PlayerResizeMode(
    val shortLabel: String,
    val badgeText: String,
    val mode: Int
) {
    FIT("Fit", "Fit", AspectRatioFrameLayout.RESIZE_MODE_FIT),
    ZOOM("Zoom", "Zoomed", AspectRatioFrameLayout.RESIZE_MODE_ZOOM),
    FILL("Fill", "Zoomed to Fill", AspectRatioFrameLayout.RESIZE_MODE_FILL);

    fun next(): PlayerResizeMode = when (this) {
        FIT -> ZOOM
        ZOOM -> FILL
        FILL -> FIT
    }
}

data class SubtitleTrackOption(
    val id: String,
    val label: String,
    val languageTag: String,
    val trackGroup: TrackGroup,
    val trackIndex: Int,
    val isSelected: Boolean
)

data class CaptionLanguageOption(
    val code: String,
    val label: String,
    val nativeLabel: String
)

val CAPTION_LANGUAGE_OPTIONS: List<CaptionLanguageOption> = listOf(
    CaptionLanguageOption("auto", "Auto", "Stream default"),
    CaptionLanguageOption("hi", "Hindi", "हिन्दी"),
    CaptionLanguageOption("en", "English", "English"),
    CaptionLanguageOption("ja", "Japanese", "日本語"),
    CaptionLanguageOption("zh", "Chinese", "中文"),
    CaptionLanguageOption("ko", "Korean", "한국어"),
    CaptionLanguageOption("es", "Spanish", "Español"),
    CaptionLanguageOption("fr", "French", "Français")
)

fun captionLanguageLabel(code: String): String =
    CAPTION_LANGUAGE_OPTIONS.firstOrNull { it.code.equals(code, ignoreCase = true) }?.label
        ?: code.uppercase()

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaptionsBottomSheet(
    captionsEnabled: Boolean,
    selectedLanguageCode: String,
    availableTracks: List<SubtitleTrackOption>,
    selectedTrackId: String?,
    onSetCaptionsEnabled: (Boolean) -> Unit,
    onSelectLanguage: (CaptionLanguageOption) -> Unit,
    onSelectTrack: (SubtitleTrackOption) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("player_captions_sheet")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (captionsEnabled) Icons.Rounded.ClosedCaption else Icons.Rounded.ClosedCaptionDisabled,
                        contentDescription = null,
                        tint = CinemaAmber,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Captions (CC)",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OffWhite
                    )
                }
                Switch(
                    checked = captionsEnabled,
                    onCheckedChange = onSetCaptionsEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OnAmber,
                        checkedTrackColor = CinemaAmber
                    ),
                    modifier = Modifier.testTag("captions_master_switch")
                )
            }

            // Explicit ON / OFF segmented buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = if (!captionsEnabled) CinemaAmber else RaisedGraphite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (!captionsEnabled) 1.dp else 0.75.dp,
                        color = if (!captionsEnabled) CinemaAmber else CardBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { onSetCaptionsEnabled(false) }
                        .testTag("captions_toggle_off")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ClosedCaptionDisabled,
                            contentDescription = null,
                            tint = if (!captionsEnabled) OnAmber else MoonlightSilver,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "CC Off",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (!captionsEnabled) OnAmber else OffWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    color = if (captionsEnabled) CinemaAmber else RaisedGraphite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (captionsEnabled) 1.dp else 0.75.dp,
                        color = if (captionsEnabled) CinemaAmber else CardBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { onSetCaptionsEnabled(true) }
                        .testTag("captions_toggle_on")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ClosedCaption,
                            contentDescription = null,
                            tint = if (captionsEnabled) OnAmber else MoonlightSilver,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "CC On",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (captionsEnabled) OnAmber else OffWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (availableTracks.isNotEmpty()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Embedded Tracks in This Stream",
                    style = MaterialTheme.typography.titleSmall,
                    color = CinemaAmber
                )
                availableTracks.forEach { track ->
                    val isSelected = captionsEnabled && (
                        selectedTrackId == track.id || (selectedTrackId == null && track.isSelected)
                    )
                    CaptionOptionRow(
                        title = track.label,
                        subtitle = if (track.languageTag.isNotBlank()) "Language: ${track.languageTag.uppercase()}" else "Embedded subtitle track",
                        selected = isSelected,
                        tag = "captions_option_${track.id}",
                        onClick = {
                            onSelectTrack(track)
                            onDismiss()
                        }
                    )
                }
                HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))
            }

            // Multiple language preference selector
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = null,
                    tint = CinemaAmber,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Subtitle Language",
                    style = MaterialTheme.typography.titleSmall,
                    color = OffWhite
                )
            }

            CAPTION_LANGUAGE_OPTIONS.forEach { option ->
                val isSelected = captionsEnabled && selectedTrackId == null &&
                    selectedLanguageCode.equals(option.code, ignoreCase = true)
                CaptionOptionRow(
                    title = option.label,
                    subtitle = option.nativeLabel,
                    selected = isSelected,
                    tag = "captions_lang_${option.code}",
                    onClick = {
                        onSelectLanguage(option)
                        onDismiss()
                    }
                )
            }

            if (availableTracks.isEmpty()) {
                Surface(
                    color = RaisedGraphite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.75.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = CinemaAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "No embedded subtitle track in this stream right now. Your CC ON/OFF and language choice are saved and apply automatically whenever a stream includes captions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CaptionOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) CinemaAmber.copy(alpha = 0.16f) else RaisedGraphite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (selected) 1.dp else 0.75.dp,
            color = if (selected) CinemaAmber else CardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) CinemaAmber else OffWhite,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MoonlightSilver
                )
            }
            if (selected) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected caption option",
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
