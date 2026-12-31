package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CategoryItem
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
fun AdminCategoryRow(
    category: CategoryItem,
    videoCount: Int,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onToggleVisibility: () -> Unit,
    onUploadToCategory: () -> Unit,
    onViewCategoryVideos: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 0.75.dp,
            color = if (category.isVisible) CardBorder else LockedRose.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_category_row_${category.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = if (category.isVisible) CinemaAmber.copy(alpha = 0.16f) else RaisedGraphite,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Category,
                        contentDescription = null,
                        tint = if (category.isVisible) CinemaAmber else MoonlightSilver,
                        modifier = Modifier.padding(9.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (category.isVisible) OffWhite else MoonlightSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            color = if (category.isVisible) EmeraldSuccess.copy(alpha = 0.18f) else LockedRose.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (category.isVisible) "$videoCount titles" else "HIDDEN",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (category.isVisible) EmeraldSuccess else LockedRose,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (category.description.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = category.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Order #${category.sortOrder + 1} · $videoCount linked titles",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onUploadToCategory,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaAmber.copy(alpha = 0.2f),
                        contentColor = CinemaAmber
                    ),
                    border = BorderStroke(0.75.dp, CinemaAmber.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_category_upload_${category.id}")
                ) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Upload Video", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onViewCategoryVideos,
                    border = BorderStroke(0.75.dp, CardBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_category_view_${category.id}")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = OffWhite, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Stream ($videoCount)", color = OffWhite, maxLines = 1)
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onMoveUp,
                        enabled = canMoveUp,
                        modifier = Modifier.testTag("admin_category_up_${category.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = "Move category up",
                            tint = if (canMoveUp) OffWhite else MoonlightSilver.copy(alpha = 0.35f)
                        )
                    }
                    IconButton(
                        onClick = onMoveDown,
                        enabled = canMoveDown,
                        modifier = Modifier.testTag("admin_category_down_${category.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = "Move category down",
                            tint = if (canMoveDown) OffWhite else MoonlightSilver.copy(alpha = 0.35f)
                        )
                    }
                    Text(
                        text = "#${category.sortOrder + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MoonlightSilver
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleVisibility,
                        modifier = Modifier.testTag("admin_category_toggle_${category.id}")
                    ) {
                        Icon(
                            imageVector = if (category.isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = if (category.isVisible) "Hide category" else "Show category",
                            tint = if (category.isVisible) CinemaAmber else MoonlightSilver
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("admin_category_edit_${category.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit category",
                            tint = OffWhite
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("admin_category_delete_${category.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete category",
                            tint = LockedRose
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryEditorDialog(
    existing: CategoryItem?,
    defaultSortOrder: Int,
    onSave: (
        name: String,
        description: String,
        sortOrder: Int,
        isVisible: Boolean,
        onError: (String) -> Unit
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var description by remember(existing) { mutableStateOf(existing?.description.orEmpty()) }
    var orderText by remember(existing, defaultSortOrder) {
        mutableStateOf(((existing?.sortOrder ?: defaultSortOrder) + 1).toString())
    }
    var isVisible by remember(existing) { mutableStateOf(existing?.isVisible ?: true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSlate,
        title = {
            Text(
                text = if (existing == null) "Add Category" else "Edit Category",
                color = OffWhite
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .testTag("category_editor_dialog")
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.take(28)
                        errorText = null
                    },
                    label = { Text("Category Name *") },
                    placeholder = { Text("e.g. Cultivation, Fantasy, Martial Arts") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_category_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(100) },
                    label = { Text("Description (optional)") },
                    placeholder = { Text("Short subtitle shown on Home") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_category_desc_input")
                )
                OutlinedTextField(
                    value = orderText,
                    onValueChange = { orderText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Display Position") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Visible to Users",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OffWhite
                        )
                        Text(
                            text = "Show on Home & Discover filter rails",
                            style = MaterialTheme.typography.labelSmall,
                            color = MoonlightSilver
                        )
                    }
                    Switch(
                        checked = isVisible,
                        onCheckedChange = { isVisible = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnAmber,
                            checkedTrackColor = CinemaAmber
                        ),
                        modifier = Modifier.testTag("admin_category_visible_switch")
                    )
                }
                if (existing != null) {
                    Text(
                        text = "Renaming this category automatically updates linked video genres.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MoonlightSilver
                    )
                }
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
                    val cleanName = name.trim()
                    if (cleanName.isEmpty()) {
                        errorText = "Category name is required."
                        return@TextButton
                    }
                    val sortOrder = ((orderText.toIntOrNull() ?: (defaultSortOrder + 1)) - 1).coerceAtLeast(0)
                    onSave(cleanName, description.trim(), sortOrder, isVisible) { err ->
                        errorText = err
                    }
                },
                modifier = Modifier.testTag("admin_category_save_button")
            ) {
                Text(if (existing == null) "Add" else "Save", color = CinemaAmber)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MoonlightSilver)
            }
        }
    )
}
