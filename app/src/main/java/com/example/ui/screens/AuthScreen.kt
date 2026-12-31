package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.auth.launchGoogleGmailVerification
import com.example.data.model.AuthMode
import com.example.ui.components.LanguageCornerButton
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ErrorContainerDark
import com.example.ui.theme.LockedRose
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OnAmber
import com.example.ui.theme.RaisedGraphite

@Composable
fun AuthScreen(
    mode: AuthMode,
    hasAdminAccount: Boolean,
    authBusy: Boolean,
    authError: String?,
    onSwitchMode: (AuthMode) -> Unit,
    onSubmitUserLogin: (email: String, password: String) -> Unit,
    onSubmitUserSignUp: (name: String, email: String, password: String, confirm: String) -> Unit,
    onSubmitAdminLogin: (email: String, password: String) -> Unit,
    onSubmitAdminSetup: (name: String, email: String, password: String, confirm: String) -> Unit,
    onGoogleVerified: (email: String, displayName: String) -> Unit = { _, _ -> },
    onGoogleError: (String) -> Unit = {},
    appLanguage: String = "en",
    onSelectLanguage: (String) -> Unit = {},
    allowDismiss: Boolean = true,
    onBack: () -> Unit
) {
    if (allowDismiss) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember(mode) { mutableStateOf("") }
    var email by remember(mode) { mutableStateOf("") }
    var password by remember(mode) { mutableStateOf("") }
    var confirmPassword by remember(mode) { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var googleBusy by remember { mutableStateOf(false) }

    val isAdmin = mode == AuthMode.ADMIN_LOGIN || mode == AuthMode.ADMIN_SETUP
    val isRegistration = mode == AuthMode.USER_SIGNUP || mode == AuthMode.ADMIN_SETUP

    val heading = when (mode) {
        AuthMode.USER_LOGIN -> stringResource(R.string.auth_welcome_back)
        AuthMode.USER_SIGNUP -> stringResource(R.string.auth_create_account_title)
        AuthMode.ADMIN_LOGIN -> stringResource(R.string.auth_admin_login_title)
        AuthMode.ADMIN_SETUP -> stringResource(R.string.auth_admin_setup_title)
    }
    val subheading = when (mode) {
        AuthMode.USER_LOGIN -> stringResource(R.string.auth_login_subtitle)
        AuthMode.USER_SIGNUP -> stringResource(R.string.auth_signup_subtitle)
        AuthMode.ADMIN_LOGIN -> stringResource(R.string.auth_admin_login_subtitle)
        AuthMode.ADMIN_SETUP -> stringResource(R.string.auth_admin_setup_subtitle)
    }
    val ctaLabel = when (mode) {
        AuthMode.USER_LOGIN -> stringResource(R.string.auth_cta_login)
        AuthMode.USER_SIGNUP -> stringResource(R.string.auth_cta_signup)
        AuthMode.ADMIN_LOGIN -> stringResource(R.string.auth_cta_admin_login)
        AuthMode.ADMIN_SETUP -> stringResource(R.string.auth_cta_admin_setup)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(RaisedGraphite.copy(alpha = 0.65f), Obsidian, Obsidian)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("auth_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (allowDismiss) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("auth_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.btn_back),
                            tint = OffWhite
                        )
                    }
                } else {
                    Column {
                        Text(
                            text = "Donghua Hindi",
                            style = MaterialTheme.typography.titleLarge,
                            color = OffWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "डोंगहुआ हिंदी",
                            style = MaterialTheme.typography.labelSmall,
                            color = CinemaAmber
                        )
                    }
                }
                LanguageCornerButton(
                    selectedLanguageCode = appLanguage,
                    onSelectLanguage = onSelectLanguage,
                    testTag = "auth_language_button"
                )
            }

            Spacer(Modifier.height(12.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(CinemaAmber.copy(alpha = 0.16f))
                ) {
                    Icon(
                        imageVector = if (isAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Person,
                        contentDescription = null,
                        tint = CinemaAmber,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = heading,
                    style = MaterialTheme.typography.displayMedium,
                    color = OffWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subheading,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MoonlightSilver,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(22.dp))

            // Mode switcher chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = mode == AuthMode.USER_LOGIN,
                    onClick = { onSwitchMode(AuthMode.USER_LOGIN) },
                    label = { Text(stringResource(R.string.auth_tab_login)) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = ElevatedSlate,
                        labelColor = MoonlightSilver,
                        selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                        selectedLabelColor = CinemaAmber
                    ),
                    modifier = Modifier.testTag("auth_tab_user_login")
                )
                FilterChip(
                    selected = mode == AuthMode.USER_SIGNUP,
                    onClick = { onSwitchMode(AuthMode.USER_SIGNUP) },
                    label = { Text(stringResource(R.string.auth_tab_signup)) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = ElevatedSlate,
                        labelColor = MoonlightSilver,
                        selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                        selectedLabelColor = CinemaAmber
                    ),
                    modifier = Modifier.testTag("auth_tab_user_signup")
                )
                FilterChip(
                    selected = isAdmin,
                    onClick = {
                        onSwitchMode(if (hasAdminAccount) AuthMode.ADMIN_LOGIN else AuthMode.ADMIN_SETUP)
                    },
                    label = { Text(stringResource(R.string.auth_tab_admin)) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = ElevatedSlate,
                        labelColor = MoonlightSilver,
                        selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                        selectedLabelColor = CinemaAmber
                    ),
                    modifier = Modifier.testTag("auth_tab_admin")
                )
            }

            Spacer(Modifier.height(18.dp))

            Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, if (isAdmin) CinemaAmber.copy(alpha = 0.55f) else CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    if (!isAdmin) {
                        OutlinedButton(
                            onClick = {
                                googleBusy = true
                                launchGoogleGmailVerification(
                                    context = context,
                                    scope = scope,
                                    onVerified = { identity ->
                                        googleBusy = false
                                        onGoogleVerified(identity.email, identity.displayName)
                                    },
                                    onError = { msg ->
                                        googleBusy = false
                                        onGoogleError(msg)
                                    },
                                    onCancelled = {
                                        googleBusy = false
                                    }
                                )
                            },
                            enabled = !authBusy && !googleBusy,
                            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("auth_google_verify_button")
                        ) {
                            if (googleBusy) {
                                CircularProgressIndicator(
                                    color = EmeraldSuccess,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.auth_verifying_gmail), color = OffWhite)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (mode == AuthMode.USER_SIGNUP) {
                                        stringResource(R.string.auth_verify_google)
                                    } else {
                                        stringResource(R.string.auth_continue_google)
                                    },
                                    color = OffWhite,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            HorizontalDivider(
                                color = CardBorder.copy(alpha = 0.6f),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = stringResource(R.string.auth_or),
                                style = MaterialTheme.typography.labelSmall,
                                color = MoonlightSilver,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            HorizontalDivider(
                                color = CardBorder.copy(alpha = 0.6f),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (isRegistration) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(stringResource(if (isAdmin) R.string.auth_label_admin_name else R.string.auth_label_full_name)) },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = MoonlightSilver) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = authFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_name_input")
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(stringResource(if (isAdmin) R.string.auth_label_admin_email else R.string.auth_label_email)) },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = MoonlightSilver) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = authFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(stringResource(if (isAdmin && isRegistration) R.string.auth_label_admin_password else R.string.auth_label_password)) },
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
                        shape = RoundedCornerShape(12.dp),
                        colors = authFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )

                    if (isRegistration) {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text(stringResource(R.string.auth_label_confirm_password)) },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = MoonlightSilver) },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = authFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_confirm_password_input")
                        )
                    }

                    if (authError != null) {
                        Surface(
                            color = ErrorContainerDark,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = authError,
                                style = MaterialTheme.typography.bodySmall,
                                color = LockedRose,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = {
                            when (mode) {
                                AuthMode.USER_LOGIN -> onSubmitUserLogin(email, password)
                                AuthMode.USER_SIGNUP -> onSubmitUserSignUp(name, email, password, confirmPassword)
                                AuthMode.ADMIN_LOGIN -> onSubmitAdminLogin(email, password)
                                AuthMode.ADMIN_SETUP -> onSubmitAdminSetup(name, email, password, confirmPassword)
                            }
                        },
                        enabled = !authBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaAmber,
                            contentColor = OnAmber
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("auth_submit_button")
                    ) {
                        if (authBusy) {
                            CircularProgressIndicator(
                                color = OnAmber,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            text = ctaLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (mode == AuthMode.USER_LOGIN) {
                TextButton(
                    onClick = { onSwitchMode(AuthMode.USER_SIGNUP) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(stringResource(R.string.auth_switch_to_signup), color = CinemaAmber)
                }
            } else if (mode == AuthMode.USER_SIGNUP) {
                TextButton(
                    onClick = { onSwitchMode(AuthMode.USER_LOGIN) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(stringResource(R.string.auth_switch_to_login), color = CinemaAmber)
                }
            }

            Text(
                text = stringResource(if (!isAdmin) R.string.auth_footer_user else R.string.auth_footer_admin),
                style = MaterialTheme.typography.bodySmall,
                color = MoonlightSilver.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 24.dp)
            )
        }
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = RaisedGraphite,
    unfocusedContainerColor = RaisedGraphite,
    focusedBorderColor = CinemaAmber,
    unfocusedBorderColor = CardBorder,
    focusedTextColor = OffWhite,
    unfocusedTextColor = OffWhite
)
