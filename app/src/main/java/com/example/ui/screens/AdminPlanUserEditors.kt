package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountRole
import com.example.data.model.BillingCycle
import com.example.data.model.MembershipPlan
import com.example.data.model.MembershipTier
import com.example.data.model.PaymentSettings
import com.example.data.model.UserAccount
import com.example.ui.components.UpiQrCodeCard
import com.example.ui.components.buildUpiPaymentUri
import com.example.ui.components.tierColor
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.LockedRose
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OnAmber
import com.example.ui.theme.RaisedGraphite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembershipPlanEditorSheet(
    plan: MembershipPlan,
    currencySymbol: String = "₹",
    onSave: (MembershipPlan) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var displayName by remember(plan) { mutableStateOf(plan.displayName) }
    var monthlyPrice by remember(plan) { mutableStateOf(plan.monthlyPrice) }
    var annualPrice by remember(plan) { mutableStateOf(plan.annualPrice) }
    var qualityLabel by remember(plan) { mutableStateOf(plan.qualityLabel) }
    var tagline by remember(plan) { mutableStateOf(plan.tagline) }
    var perksText by remember(plan) { mutableStateOf(plan.perks.joinToString("\n")) }
    var validationError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ElevatedSlate,
        contentColor = OffWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Edit ${plan.tier.name.lowercase().replaceFirstChar { it.uppercase() }} Plan",
                style = MaterialTheme.typography.headlineLarge,
                color = tierColor(plan.tier)
            )
            Text(
                text = "Prices default to $currencySymbol (enter digits like 199 or $currencySymbol 199). Updates live across the app.",
                style = MaterialTheme.typography.bodySmall,
                color = MoonlightSilver
            )

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Plan Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plan_editor_name")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = monthlyPrice,
                    onValueChange = { monthlyPrice = it },
                    label = { Text("Monthly ($currencySymbol)") },
                    placeholder = { Text("${currencySymbol}199") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("plan_editor_monthly")
                )
                OutlinedTextField(
                    value = annualPrice,
                    onValueChange = { annualPrice = it },
                    label = { Text("Annual ($currencySymbol)") },
                    placeholder = { Text("${currencySymbol}1,910") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("plan_editor_annual")
                )
            }

            OutlinedTextField(
                value = qualityLabel,
                onValueChange = { qualityLabel = it },
                label = { Text("Quality Badge") },
                placeholder = { Text("4K HDR") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plan_editor_quality")
            )

            OutlinedTextField(
                value = tagline,
                onValueChange = { tagline = it },
                label = { Text("Tagline") },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plan_editor_tagline")
            )

            OutlinedTextField(
                value = perksText,
                onValueChange = { perksText = it },
                label = { Text("Plan Perks (one per line)") },
                minLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plan_editor_perks")
            )

            validationError?.let { err ->
                Text(err, style = MaterialTheme.typography.bodySmall, color = LockedRose)
            }

            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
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
                        val cleanName = displayName.trim()
                        val cleanMonthly = monthlyPrice.trim()
                        val cleanAnnual = annualPrice.trim()
                        val cleanQuality = qualityLabel.trim()
                        val cleanTagline = tagline.trim()
                        val cleanPerks = perksText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                        if (cleanName.isEmpty()) {
                            validationError = "Plan name is required."
                            return@Button
                        }
                        if (cleanMonthly.isEmpty() || cleanAnnual.isEmpty()) {
                            validationError = "Monthly and annual prices are required."
                            return@Button
                        }
                        if (cleanPerks.isEmpty()) {
                            validationError = "Add at least one perk line."
                            return@Button
                        }
                        onSave(
                            plan.copy(
                                displayName = cleanName,
                                monthlyPrice = ensureCurrencyPrefix(cleanMonthly, currencySymbol),
                                annualPrice = ensureCurrencyPrefix(cleanAnnual, currencySymbol),
                                qualityLabel = cleanQuality.ifEmpty { plan.tier.qualityLabel },
                                tagline = cleanTagline.ifEmpty { plan.tier.tagline },
                                perks = cleanPerks
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaAmber,
                        contentColor = OnAmber
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("plan_editor_save")
                ) {
                    Text("Save Plan")
                }
            }
        }
    }
}

@Composable
fun UserEditorDialog(
    account: UserAccount,
    isSoleAdmin: Boolean,
    plans: List<MembershipPlan>,
    onSave: (
        displayName: String,
        email: String,
        role: AccountRole,
        tier: MembershipTier,
        cycle: BillingCycle,
        newPassword: String?,
        onError: (String) -> Unit
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var displayName by remember(account) { mutableStateOf(account.displayName) }
    var email by remember(account) { mutableStateOf(account.email) }
    var selectedRole by remember(account) { mutableStateOf(account.role) }
    var selectedTier by remember(account) { mutableStateOf(account.activeTier) }
    var selectedCycle by remember(account) { mutableStateOf(account.billingCycle) }
    var newPassword by remember(account) { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val planLabelMap = remember(plans) { plans.associate { it.tier to it.displayName } }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSlate,
        title = {
            Text(
                text = "Edit User Account",
                color = OffWhite,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_editor_name")
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_editor_email")
                )

                Text("Account Role", style = MaterialTheme.typography.labelMedium, color = MoonlightSilver)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccountRole.entries.forEach { role ->
                        val enabled = !(isSoleAdmin && role != AccountRole.ADMIN)
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { if (enabled) selectedRole = role },
                            enabled = enabled,
                            label = { Text(role.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = RaisedGraphite,
                                labelColor = MoonlightSilver,
                                selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                selectedLabelColor = CinemaAmber
                            ),
                            modifier = Modifier.testTag("user_editor_role_${role.name.lowercase()}")
                        )
                    }
                }
                if (isSoleAdmin) {
                    Text(
                        text = "Sole Admin cannot be demoted.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver
                    )
                }

                Text("Membership Plan", style = MaterialTheme.typography.labelMedium, color = MoonlightSilver)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MembershipTier.entries.forEach { tier ->
                        val label = planLabelMap[tier] ?: tier.label
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = tier },
                            label = { Text(label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = RaisedGraphite,
                                labelColor = MoonlightSilver,
                                selectedContainerColor = tierColor(tier).copy(alpha = 0.22f),
                                selectedLabelColor = tierColor(tier)
                            ),
                            modifier = Modifier.testTag("user_editor_tier_${tier.name.lowercase()}")
                        )
                    }
                }

                Text("Billing Cycle", style = MaterialTheme.typography.labelMedium, color = MoonlightSilver)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BillingCycle.entries.forEach { cycle ->
                        FilterChip(
                            selected = selectedCycle == cycle,
                            onClick = { selectedCycle = cycle },
                            label = { Text(if (cycle == BillingCycle.MONTHLY) "Monthly" else "Annual", maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = RaisedGraphite,
                                labelColor = MoonlightSilver,
                                selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                selectedLabelColor = CinemaAmber
                            ),
                            modifier = Modifier.testTag("user_editor_cycle_${cycle.name.lowercase()}")
                        )
                    }
                }

                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Reset Password (optional)") },
                    placeholder = { Text("Leave blank to keep current") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password",
                                tint = MoonlightSilver
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_editor_password")
                )

                errorText?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = LockedRose)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    errorText = null
                    onSave(
                        displayName.trim(),
                        email.trim(),
                        selectedRole,
                        selectedTier,
                        selectedCycle,
                        newPassword.takeIf { it.isNotEmpty() }
                    ) { msg ->
                        errorText = msg
                    }
                },
                modifier = Modifier.testTag("user_editor_save")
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

private fun ensureCurrencyPrefix(raw: String, symbol: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return "${symbol}0"
    return if (trimmed.first().isDigit()) "$symbol$trimmed" else trimmed
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentSettingsEditorSheet(
    settings: PaymentSettings,
    onSave: (PaymentSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var currencyCode by remember(settings) { mutableStateOf(settings.currencyCode) }
    var currencySymbol by remember(settings) { mutableStateOf(settings.currencySymbol) }
    var upiId by remember(settings) { mutableStateOf(settings.upiId) }
    var payeeName by remember(settings) { mutableStateOf(settings.payeeName) }
    var paymentNote by remember(settings) { mutableStateOf(settings.paymentNote) }
    var showUpiCheckout by remember(settings) { mutableStateOf(settings.showUpiCheckout) }
    var requireAdminApproval by remember(settings) { mutableStateOf(settings.requireAdminApproval) }
    var validationError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ElevatedSlate,
        contentColor = OffWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "INR Payment Settings",
                style = MaterialTheme.typography.headlineLarge,
                color = CinemaAmber
            )
            Text(
                text = "Configure currency and your UPI ID for membership upgrades. Leave UPI ID blank for instant local switching.",
                style = MaterialTheme.typography.bodySmall,
                color = MoonlightSilver
            )

            Text("Currency", style = MaterialTheme.typography.labelMedium, color = MoonlightSilver)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("INR" to "₹", "USD" to "$").forEach { (code, sym) ->
                    FilterChip(
                        selected = currencyCode.equals(code, ignoreCase = true),
                        onClick = {
                            currencyCode = code
                            currencySymbol = sym
                        },
                        label = { Text("$sym $code") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = RaisedGraphite,
                            labelColor = MoonlightSilver,
                            selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                            selectedLabelColor = CinemaAmber
                        ),
                        modifier = Modifier.testTag("payment_currency_${code.lowercase()}")
                    )
                }
            }

            OutlinedTextField(
                value = payeeName,
                onValueChange = { payeeName = it },
                label = { Text("Payee / Brand Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("payment_editor_payee")
            )

            OutlinedTextField(
                value = upiId,
                onValueChange = { upiId = it },
                label = { Text("UPI ID (optional)") },
                placeholder = { Text("yourname@upi") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("payment_editor_upi")
            )

            OutlinedTextField(
                value = paymentNote,
                onValueChange = { paymentNote = it },
                label = { Text("Checkout Note") },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("payment_editor_note")
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Show UPI QR checkout for paid plans",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OffWhite,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = showUpiCheckout,
                    onCheckedChange = { showUpiCheckout = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OnAmber,
                        checkedTrackColor = CinemaAmber
                    ),
                    modifier = Modifier.testTag("payment_editor_upi_toggle")
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Require Admin approval before switching user plan",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OffWhite,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = requireAdminApproval,
                    onCheckedChange = { requireAdminApproval = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OnAmber,
                        checkedTrackColor = CinemaAmber
                    ),
                    modifier = Modifier.testTag("payment_editor_approval_toggle")
                )
            }

            val previewUpi = upiId.trim()
            if (showUpiCheckout && previewUpi.contains("@") && previewUpi.length > 3) {
                val previewUri = remember(previewUpi, payeeName, currencyCode) {
                    buildUpiPaymentUri(
                        upiId = previewUpi,
                        payeeName = payeeName.ifBlank { "Donghua Hindi" },
                        note = "Donghua Hindi Membership",
                        amountRaw = "",
                        currencyCode = currencyCode
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Live UPI QR Preview",
                        style = MaterialTheme.typography.labelMedium,
                        color = CinemaAmber
                    )
                    Spacer(Modifier.height(6.dp))
                    UpiQrCodeCard(
                        payload = previewUri.toString(),
                        contentDescription = "Preview of admin UPI QR code",
                        size = 148.dp,
                        modifier = Modifier.testTag("payment_editor_qr_preview")
                    )
                }
            }

            validationError?.let { err ->
                Text(err, style = MaterialTheme.typography.bodySmall, color = LockedRose)
            }

            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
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
                        val cleanUpi = upiId.trim()
                        if (cleanUpi.isNotEmpty() && !cleanUpi.contains("@")) {
                            validationError = "Enter a valid UPI ID (e.g., name@bank) or leave blank."
                            return@Button
                        }
                        onSave(
                            PaymentSettings(
                                currencyCode = currencyCode.trim().uppercase().ifEmpty { "INR" },
                                currencySymbol = currencySymbol.trim().ifEmpty { "₹" },
                                upiId = cleanUpi,
                                payeeName = payeeName.trim().ifEmpty { "Donghua Hindi" },
                                paymentNote = paymentNote.trim(),
                                showUpiCheckout = showUpiCheckout,
                                requireAdminApproval = requireAdminApproval
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaAmber,
                        contentColor = OnAmber
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("payment_editor_save")
                ) {
                    Text("Save Settings")
                }
            }
        }
    }
}
