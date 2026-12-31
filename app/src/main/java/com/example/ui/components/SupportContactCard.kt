package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.SupportSettings
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.LockedRose
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.OffWhite
import com.example.ui.theme.RaisedGraphite
import com.example.ui.theme.TierPlusColor

private val TelegramAccent = Color(0xFF38BDF8)
private val YoutubeAccent = Color(0xFFFF4B4B)
private val InstagramAccent = Color(0xFFE1306C)

@Composable
fun SupportHelpCard(
    supportSettings: SupportSettings,
    title: String = "Help & Support",
    containerColor: Color = ElevatedSlate,
    rowColor: Color = RaisedGraphite,
    onNotify: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.75.dp, CardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("support_help_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = CinemaAmber.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SupportAgent,
                        contentDescription = null,
                        tint = CinemaAmber,
                        modifier = Modifier.padding(9.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = OffWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = supportSettings.supportNote.ifBlank {
                            "Need help with membership, payments, or playback? Reach us anytime."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (!supportSettings.isConfigured) {
                Surface(
                    color = rowColor,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.75.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Support email & Telegram have not been configured yet. Admin can add them from Admin Panel → Plans.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (supportSettings.hasEmail) {
                        SupportContactActionRow(
                            icon = Icons.Rounded.Email,
                            accent = TierPlusColor,
                            label = "Email Support",
                            value = supportSettings.supportEmail.trim(),
                            rowColor = rowColor,
                            testTag = "support_email_row",
                            onClick = {
                                val email = supportSettings.supportEmail.trim()
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:$email")
                                    putExtra(Intent.EXTRA_SUBJECT, "Donghua Hindi Support")
                                }
                                val launched = runCatching {
                                    context.startActivity(intent)
                                    true
                                }.getOrDefault(false)
                                if (!launched) {
                                    copyToClipboard(context, "Support Email", email)
                                    onNotify("No email app found. Copied $email")
                                }
                            },
                            onCopy = {
                                val email = supportSettings.supportEmail.trim()
                                copyToClipboard(context, "Support Email", email)
                                onNotify("Copied email: $email")
                            }
                        )
                    }

                    if (supportSettings.hasTelegram) {
                        SupportContactActionRow(
                            icon = Icons.AutoMirrored.Rounded.Send,
                            accent = TelegramAccent,
                            label = "Telegram",
                            value = supportSettings.telegramDisplay,
                            rowColor = rowColor,
                            testTag = "support_telegram_row",
                            onClick = {
                                val url = supportSettings.telegramUrl
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                val launched = runCatching {
                                    context.startActivity(intent)
                                    true
                                }.getOrDefault(false)
                                if (!launched) {
                                    copyToClipboard(context, "Telegram", url)
                                    onNotify("Copied Telegram link: $url")
                                }
                            },
                            onCopy = {
                                val url = supportSettings.telegramUrl
                                copyToClipboard(context, "Telegram", url)
                                onNotify("Copied Telegram: ${supportSettings.telegramDisplay}")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportContactActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    label: String,
    value: String,
    rowColor: Color,
    testTag: String,
    onClick: () -> Unit,
    onCopy: () -> Unit
) {
    Surface(
        color = rowColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.75.dp, accent.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp)
        ) {
            Surface(
                color = accent.copy(alpha = 0.16f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.padding(8.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onCopy,
                modifier = Modifier.testTag("${testTag}_copy")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy $label",
                    tint = MoonlightSilver,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun SocialLinksSection(
    supportSettings: SupportSettings,
    onNotify: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.75.dp, CardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_social_links_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = CinemaAmber.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = CinemaAmber,
                        modifier = Modifier.padding(9.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Follow Us",
                        style = MaterialTheme.typography.titleMedium,
                        color = OffWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Stay updated on YouTube, Instagram & Telegram",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (!supportSettings.hasSocialLinks) {
                Surface(
                    color = RaisedGraphite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.75.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "YouTube, Instagram & Telegram links have not been added yet. Admin can add them from Admin Panel → Plans.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (supportSettings.hasYoutube) {
                        SupportContactActionRow(
                            icon = Icons.Rounded.PlayArrow,
                            accent = YoutubeAccent,
                            label = "YouTube",
                            value = supportSettings.youtubeDisplay,
                            rowColor = RaisedGraphite,
                            testTag = "social_youtube_row",
                            onClick = {
                                openExternalUrl(
                                    context = context,
                                    url = supportSettings.youtubeUrl,
                                    label = "YouTube",
                                    onNotify = onNotify
                                )
                            },
                            onCopy = {
                                val url = supportSettings.youtubeUrl
                                copyToClipboard(context, "YouTube", url)
                                onNotify("Copied YouTube link: ${supportSettings.youtubeDisplay}")
                            }
                        )
                    }

                    if (supportSettings.hasInstagram) {
                        SupportContactActionRow(
                            icon = Icons.Rounded.CameraAlt,
                            accent = InstagramAccent,
                            label = "Instagram",
                            value = supportSettings.instagramDisplay,
                            rowColor = RaisedGraphite,
                            testTag = "social_instagram_row",
                            onClick = {
                                openExternalUrl(
                                    context = context,
                                    url = supportSettings.instagramUrl,
                                    label = "Instagram",
                                    onNotify = onNotify
                                )
                            },
                            onCopy = {
                                val url = supportSettings.instagramUrl
                                copyToClipboard(context, "Instagram", url)
                                onNotify("Copied Instagram: ${supportSettings.instagramDisplay}")
                            }
                        )
                    }

                    if (supportSettings.hasTelegram) {
                        SupportContactActionRow(
                            icon = Icons.AutoMirrored.Rounded.Send,
                            accent = TelegramAccent,
                            label = "Telegram",
                            value = supportSettings.telegramDisplay,
                            rowColor = RaisedGraphite,
                            testTag = "social_telegram_row",
                            onClick = {
                                openExternalUrl(
                                    context = context,
                                    url = supportSettings.telegramUrl,
                                    label = "Telegram",
                                    onNotify = onNotify
                                )
                            },
                            onCopy = {
                                val url = supportSettings.telegramUrl
                                copyToClipboard(context, "Telegram", url)
                                onNotify("Copied Telegram: ${supportSettings.telegramDisplay}")
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun openExternalUrl(
    context: Context,
    url: String,
    label: String,
    onNotify: (String) -> Unit
) {
    if (url.isBlank()) return
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    val launched = runCatching {
        context.startActivity(intent)
        true
    }.getOrDefault(false)
    if (!launched) {
        copyToClipboard(context, label, url)
        onNotify("Copied $label link: $url")
    }
}

@Composable
fun AdminSupportSettingsCard(
    settings: SupportSettings,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val configured = settings.hasAnyConfigured
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.75.dp, if (configured) TelegramAccent.copy(alpha = 0.45f) else CinemaAmber.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_support_settings_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = TelegramAccent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SupportAgent,
                            contentDescription = null,
                            tint = TelegramAccent,
                            modifier = Modifier.padding(9.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Support & Social Links",
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite
                        )
                        Text(
                            text = if (configured) "Visible in Membership & Profile" else "Not configured yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (configured) TelegramAccent else CinemaAmber
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onEdit,
                    border = BorderStroke(1.dp, CinemaAmber.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_edit_support_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = CinemaAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Edit", color = CinemaAmber)
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AdminContactPreviewCell(
                    label = "Support Email",
                    value = if (settings.hasEmail) settings.supportEmail.trim() else "Not set",
                    isSet = settings.hasEmail,
                    modifier = Modifier.weight(1f)
                )
                AdminContactPreviewCell(
                    label = "Telegram",
                    value = if (settings.hasTelegram) settings.telegramDisplay else "Not set",
                    isSet = settings.hasTelegram,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AdminContactPreviewCell(
                    label = "YouTube",
                    value = if (settings.hasYoutube) settings.youtubeDisplay else "Not set",
                    isSet = settings.hasYoutube,
                    modifier = Modifier.weight(1f)
                )
                AdminContactPreviewCell(
                    label = "Instagram",
                    value = if (settings.hasInstagram) settings.instagramDisplay else "Not set",
                    isSet = settings.hasInstagram,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AdminContactPreviewCell(
    label: String,
    value: String,
    isSet: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MoonlightSilver)
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = if (isSet) OffWhite else MoonlightSilver.copy(alpha = 0.7f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SupportSettingsEditorDialog(
    initial: SupportSettings,
    onSave: (SupportSettings) -> Unit,
    onDismiss: () -> Unit
) {
    var email by remember(initial) { mutableStateOf(initial.supportEmail) }
    var telegram by remember(initial) { mutableStateOf(initial.telegramHandle) }
    var youtube by remember(initial) { mutableStateOf(initial.youtubeHandle) }
    var instagram by remember(initial) { mutableStateOf(initial.instagramHandle) }
    var note by remember(initial) { mutableStateOf(initial.supportNote) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSlate,
        title = { Text("Edit Support & Social Links", color = OffWhite) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorText = null
                    },
                    label = { Text("Support Email Address") },
                    placeholder = { Text("support@donghuahindi.com") },
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = TierPlusColor) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_support_email_input")
                )

                OutlinedTextField(
                    value = telegram,
                    onValueChange = {
                        telegram = it
                        errorText = null
                    },
                    label = { Text("Telegram Username or Link") },
                    placeholder = { Text("@donghuahindi or https://t.me/...") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = TelegramAccent) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_support_telegram_input")
                )

                OutlinedTextField(
                    value = youtube,
                    onValueChange = {
                        youtube = it
                        errorText = null
                    },
                    label = { Text("YouTube Channel or Link") },
                    placeholder = { Text("@donghuahindi or https://youtube.com/...") },
                    leadingIcon = { Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = YoutubeAccent) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_support_youtube_input")
                )

                OutlinedTextField(
                    value = instagram,
                    onValueChange = {
                        instagram = it
                        errorText = null
                    },
                    label = { Text("Instagram Username or Link") },
                    placeholder = { Text("@donghuahindi or https://instagram.com/...") },
                    leadingIcon = { Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = InstagramAccent) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_support_instagram_input")
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Help Message") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_support_note_input")
                )

                if (errorText != null) {
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = LockedRose
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cleanEmail = email.trim()
                    val cleanYoutube = youtube.trim()
                    val cleanInstagram = instagram.trim()
                    if (cleanEmail.isNotEmpty() && (!cleanEmail.contains("@") || !cleanEmail.contains("."))) {
                        errorText = "Please enter a valid email address or leave it blank."
                        return@TextButton
                    }
                    if (!SupportSettings.isValidSocialInput(cleanYoutube)) {
                        errorText = "Please enter a valid YouTube handle or https:// link."
                        return@TextButton
                    }
                    if (!SupportSettings.isValidSocialInput(cleanInstagram)) {
                        errorText = "Please enter a valid Instagram handle or https:// link."
                        return@TextButton
                    }
                    onSave(
                        SupportSettings(
                            supportEmail = cleanEmail,
                            telegramHandle = telegram.trim(),
                            youtubeHandle = cleanYoutube,
                            instagramHandle = cleanInstagram,
                            supportNote = note.trim()
                                .ifEmpty { "Need help with membership, payments, or playback? Reach us anytime." }
                        )
                    )
                },
                modifier = Modifier.testTag("admin_support_save_button")
            ) {
                Text("Save", color = CinemaAmber, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MoonlightSilver)
            }
        }
    )
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}
