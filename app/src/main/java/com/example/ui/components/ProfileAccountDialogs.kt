package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.auth.launchGoogleGmailVerification
import com.example.data.model.AccountRole
import com.example.data.model.UserAccount
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ErrorContainerDark
import com.example.ui.theme.LockedRose
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OnAmber
import com.example.ui.theme.RaisedGraphite

@Composable
fun EditProfileDialog(
    currentAccount: UserAccount?,
    guestName: String,
    onUpdateGuestName: (String) -> Unit,
    onUpdateAccount: (
        displayName: String,
        email: String,
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onOpenSignUp: () -> Unit,
    verifiedEmails: Set<String> = emptySet(),
    onEmailVerified: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var displayName by remember(currentAccount, guestName) {
        mutableStateOf(currentAccount?.displayName ?: guestName)
    }
    var email by remember(currentAccount) {
        mutableStateOf(currentAccount?.email.orEmpty())
    }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPasswords by remember { mutableStateOf(false) }
    var verifyingGmail by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val isEmailVerified = email.trim().lowercase() in verifiedEmails
    val emailChanged = currentAccount != null && !email.trim().equals(currentAccount.email, ignoreCase = true)
    val needsCurrentPassword = currentAccount != null && (emailChanged || newPassword.isNotEmpty())

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSlate,
        title = {
            Text(
                text = "Edit Profile",
                color = OffWhite
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .testTag("edit_profile_dialog")
            ) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = {
                        displayName = it.take(32)
                        errorText = null
                    },
                    label = { Text("Display Name") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = MoonlightSilver) },
                    singleLine = true,
                    colors = dialogFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_name_input")
                )

                if (currentAccount != null) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            errorText = null
                        },
                        label = { Text("Email / Gmail Address") },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = MoonlightSilver) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        colors = dialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_profile_email_input")
                    )

                    if (isEmailVerified) {
                        Surface(
                            color = EmeraldSuccess.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.75.dp, EmeraldSuccess.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_profile_gmail_verified_badge")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Gmail verified with Google",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                verifyingGmail = true
                                errorText = null
                                launchGoogleGmailVerification(
                                    context = context,
                                    scope = scope,
                                    onVerified = { identity ->
                                        verifyingGmail = false
                                        email = identity.email
                                        onEmailVerified(identity.email)
                                    },
                                    onError = { msg ->
                                        verifyingGmail = false
                                        errorText = msg
                                    },
                                    onCancelled = {
                                        verifyingGmail = false
                                    }
                                )
                            },
                            enabled = !verifyingGmail,
                            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("edit_profile_verify_gmail_button")
                        ) {
                            if (verifyingGmail) {
                                CircularProgressIndicator(
                                    color = EmeraldSuccess,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Verifying Gmail…", color = OffWhite)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Verify Gmail with Google", color = OffWhite)
                            }
                        }
                    }

                    HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))

                    Text(
                        text = if (needsCurrentPassword) {
                            "Enter current password to confirm email or password change"
                        } else {
                            "Change Password (optional)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (needsCurrentPassword) CinemaAmber else MoonlightSilver
                    )

                    OutlinedTextField(
                        value = currentPassword,
                        onValueChange = {
                            currentPassword = it
                            errorText = null
                        },
                        label = { Text("Current Password") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = MoonlightSilver) },
                        trailingIcon = {
                            IconButton(onClick = { showPasswords = !showPasswords }) {
                                Icon(
                                    imageVector = if (showPasswords) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showPasswords) "Hide passwords" else "Show passwords",
                                    tint = MoonlightSilver
                                )
                            }
                        },
                        visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        colors = dialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_profile_current_password_input")
                    )

                    val minLen = if (currentAccount.role == AccountRole.ADMIN) 8 else 6
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            errorText = null
                        },
                        label = { Text("New Password (min $minLen chars)") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = MoonlightSilver) },
                        visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        colors = dialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_profile_new_password_input")
                    )

                    if (newPassword.isNotEmpty()) {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                errorText = null
                            },
                            label = { Text("Confirm New Password") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = MoonlightSilver) },
                            visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            colors = dialogFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_profile_confirm_password_input")
                        )
                    }
                } else {
                    Surface(
                        color = RaisedGraphite,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.75.dp, CinemaAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "Add your Gmail / Email & Password",
                                style = MaterialTheme.typography.titleSmall,
                                color = CinemaAmber
                            )
                            Text(
                                text = "Create or sign in to a member account to manage email, password, and easily switch users on this device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MoonlightSilver
                            )
                            TextButton(
                                onClick = {
                                    onDismiss()
                                    onOpenSignUp()
                                },
                                modifier = Modifier.testTag("edit_profile_guest_signup_button")
                            ) {
                                Text("Create Account with Gmail →", color = CinemaAmber)
                            }
                        }
                    }
                }

                if (errorText != null) {
                    Surface(
                        color = ErrorContainerDark,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorText.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = LockedRose,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (currentAccount == null) {
                        if (displayName.trim().length < 2) {
                            errorText = "Display name must be at least 2 characters."
                            return@TextButton
                        }
                        onUpdateGuestName(displayName)
                        onDismiss()
                    } else {
                        onUpdateAccount(
                            displayName,
                            email,
                            currentPassword,
                            newPassword,
                            confirmPassword,
                            onDismiss
                        ) { err -> errorText = err }
                    }
                },
                modifier = Modifier.testTag("edit_profile_save_button")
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwitchAccountSheet(
    accounts: List<UserAccount>,
    currentAccountId: Int?,
    onSwitchAccount: (
        account: UserAccount,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onAddAccount: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTarget by remember { mutableStateOf<UserAccount?>(null) }
    var targetPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var switchError by remember { mutableStateOf<String?>(null) }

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
                .testTag("switch_account_sheet")
        ) {
            Text(
                text = "Switch User Account",
                style = MaterialTheme.typography.headlineMedium,
                color = OffWhite
            )
            Text(
                text = "Choose a saved account and enter its password to switch securely.",
                style = MaterialTheme.typography.bodySmall,
                color = MoonlightSilver
            )

            accounts.forEach { account ->
                val isActive = account.id == currentAccountId
                val isSelectedTarget = selectedTarget?.id == account.id
                val accent = tierColor(account.activeTier)
                Surface(
                    color = if (isActive || isSelectedTarget) CinemaAmber.copy(alpha = 0.12f) else RaisedGraphite,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = if (isActive || isSelectedTarget) 1.dp else 0.75.dp,
                        color = if (isActive) EmeraldSuccess else if (isSelectedTarget) CinemaAmber else CardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isActive) {
                            selectedTarget = account
                            targetPassword = ""
                            switchError = null
                        }
                        .testTag("switch_account_row_${account.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.2f))
                            ) {
                                Text(
                                    text = account.initials,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = account.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = OffWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        color = if (account.role == AccountRole.ADMIN) CinemaAmber.copy(alpha = 0.2f) else accent.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = if (account.role == AccountRole.ADMIN) "ADMIN" else account.activeTier.label.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (account.role == AccountRole.ADMIN) CinemaAmber else accent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = account.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlightSilver,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isActive) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Active account",
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        if (isSelectedTarget) {
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = targetPassword,
                                onValueChange = {
                                    targetPassword = it
                                    switchError = null
                                },
                                label = { Text("Password for ${account.displayName}") },
                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = MoonlightSilver) },
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                            tint = MoonlightSilver
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                colors = dialogFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("switch_account_password_input")
                            )
                            if (switchError != null) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = switchError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LockedRose
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    onSwitchAccount(
                                        account,
                                        targetPassword,
                                        onDismiss
                                    ) { err -> switchError = err }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CinemaAmber, contentColor = OnAmber),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("switch_account_confirm_button")
                            ) {
                                Text("Switch to ${account.displayName}")
                            }
                        }
                    }
                }
            }

            if (accounts.isEmpty()) {
                Surface(
                    color = RaisedGraphite,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No saved accounts on this device yet. Create one using your Gmail / email address.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    onDismiss()
                    onAddAccount()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CinemaAmber, contentColor = OnAmber),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("switch_add_account_button")
            ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Add / Sign Up New Account")
            }
        }
    }
}

@Composable
private fun dialogFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = RaisedGraphite,
    unfocusedContainerColor = RaisedGraphite,
    focusedBorderColor = CinemaAmber,
    unfocusedBorderColor = CardBorder,
    focusedTextColor = OffWhite,
    unfocusedTextColor = OffWhite
)
