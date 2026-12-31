package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import com.example.data.model.DownloadQuality
import com.example.data.model.MembershipTier
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OnAmber
import com.example.ui.theme.RaisedGraphite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadQualitySheet(
    videoTitle: String,
    durationSeconds: Int,
    selectedQuality: DownloadQuality,
    activeTier: MembershipTier = MembershipTier.PREMIER,
    confirmLabel: String = "Download",
    onConfirm: (quality: DownloadQuality, saveAsDefault: Boolean) -> Unit,
    onUpgradeRequired: (MembershipTier) -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pickedQuality by remember(selectedQuality) { mutableStateOf(selectedQuality) }
    var saveAsDefault by remember { mutableStateOf(true) }

    val pickedUnlocked = pickedQuality.isUnlockedFor(activeTier)
    val requiredForPicked = if (!activeTier.canDownloadOffline) {
        MembershipTier.PLUS
    } else {
        pickedQuality.requiredTier
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ElevatedSlate,
        contentColor = OffWhite,
        modifier = Modifier.testTag("download_quality_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = CinemaAmber.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = if (activeTier.canDownloadOffline) Icons.Rounded.Download else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = CinemaAmber,
                        modifier = Modifier.padding(9.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Select Download Quality",
                        style = MaterialTheme.typography.titleLarge,
                        color = OffWhite
                    )
                    Text(
                        text = videoTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Membership download entitlement strip
            Surface(
                color = if (activeTier.canDownloadOffline) {
                    tierColor(activeTier).copy(alpha = 0.12f)
                } else {
                    CinemaAmber.copy(alpha = 0.12f)
                },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    0.75.dp,
                    if (activeTier.canDownloadOffline) {
                        tierColor(activeTier).copy(alpha = 0.45f)
                    } else {
                        CinemaAmber.copy(alpha = 0.5f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = if (activeTier.canDownloadOffline) tierColor(activeTier) else CinemaAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${activeTier.label} Plan · ${activeTier.downloadAccessLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = OffWhite
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DownloadQuality.entries.forEach { quality ->
                    val isSelected = pickedQuality == quality
                    val isLocked = !quality.isUnlockedFor(activeTier)
                    val tierAccent = tierColor(quality.requiredTier)
                    Surface(
                        color = when {
                            isSelected && !isLocked -> CinemaAmber.copy(alpha = 0.12f)
                            isSelected && isLocked -> tierAccent.copy(alpha = 0.12f)
                            else -> RaisedGraphite
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 0.75.dp,
                            color = when {
                                isSelected && !isLocked -> CinemaAmber
                                isSelected && isLocked -> tierAccent
                                else -> CardBorder
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { pickedQuality = quality }
                            .testTag("download_quality_option_${quality.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = when {
                                    isLocked -> Icons.Rounded.Lock
                                    isSelected -> Icons.Rounded.CheckCircle
                                    else -> Icons.Rounded.RadioButtonUnchecked
                                },
                                contentDescription = if (isLocked) "Requires ${quality.requiredTier.label}" else null,
                                tint = when {
                                    isLocked -> tierAccent
                                    isSelected -> CinemaAmber
                                    else -> MoonlightSilver
                                },
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = quality.fullLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = when {
                                            isSelected && !isLocked -> CinemaAmber
                                            isLocked -> OffWhite.copy(alpha = 0.85f)
                                            else -> OffWhite
                                        },
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = if (isLocked) {
                                        "Included with ${quality.requiredTier.label} membership"
                                    } else {
                                        quality.description
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isLocked) tierAccent else MoonlightSilver
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                if (isLocked) {
                                    Surface(
                                        color = tierAccent.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = quality.requiredTier.label.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tierAccent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(3.dp))
                                }
                                Surface(
                                    color = if (isSelected && !isLocked) CinemaAmber.copy(alpha = 0.2f) else ElevatedSlate,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = quality.estimateSizeLabel(durationSeconds),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected && !isLocked) CinemaAmber else OffWhite,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (pickedUnlocked) {
                Spacer(Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { saveAsDefault = !saveAsDefault }
                        .padding(vertical = 4.dp)
                        .testTag("download_quality_save_default_row")
                ) {
                    Checkbox(
                        checked = saveAsDefault,
                        onCheckedChange = { saveAsDefault = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = CinemaAmber,
                            uncheckedColor = MoonlightSilver,
                            checkmarkColor = OnAmber
                        ),
                        modifier = Modifier.testTag("download_quality_save_default_checkbox")
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Save as default download quality",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OffWhite
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, CardBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("download_quality_cancel_button")
                ) {
                    Text("Cancel", color = MoonlightSilver)
                }
                Button(
                    onClick = {
                        if (pickedUnlocked) {
                            onConfirm(pickedQuality, saveAsDefault)
                        } else {
                            onUpgradeRequired(requiredForPicked)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (pickedUnlocked) CinemaAmber else tierColor(requiredForPicked),
                        contentColor = OnAmber
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.6f)
                        .height(50.dp)
                        .testTag("download_quality_confirm_button")
                ) {
                    Icon(
                        imageVector = if (pickedUnlocked) Icons.Rounded.Download else Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (pickedUnlocked) {
                            "$confirmLabel · ${pickedQuality.shortLabel}"
                        } else {
                            "Unlock ${requiredForPicked.label}"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
