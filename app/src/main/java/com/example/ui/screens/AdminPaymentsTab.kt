package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BillingCycle
import com.example.data.model.MembershipPlan
import com.example.data.model.MembershipTier
import com.example.data.model.PaymentRequest
import com.example.data.model.PaymentRequestStatus
import com.example.data.model.PaymentSettings
import com.example.data.model.UserAccount
import com.example.ui.components.tierColor
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LockedRose
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OnAmber
import com.example.ui.theme.RaisedGraphite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AdminPaymentFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected")
}

fun parsePaymentAmount(display: String): Double {
    val cleaned = display.replace(Regex("[^0-9.]"), "")
    return cleaned.toDoubleOrNull() ?: 0.0
}

fun formatCurrencyTotal(amount: Double, symbol: String): String {
    val rounded = amount.toLong()
    val formatted = "%,d".format(Locale.US, rounded)
    return "$symbol$formatted"
}

@Composable
fun AdminPaymentHistorySummaryCard(
    requests: List<PaymentRequest>,
    currencySymbol: String,
    onAddPayment: () -> Unit,
    modifier: Modifier = Modifier
) {
    val approved = remember(requests) { requests.filter { it.status == PaymentRequestStatus.APPROVED } }
    val pending = remember(requests) { requests.count { it.status == PaymentRequestStatus.PENDING } }
    val rejected = remember(requests) { requests.count { it.status == PaymentRequestStatus.REJECTED } }
    val totalCollected = remember(approved) { approved.sumOf { parsePaymentAmount(it.amountDisplay) } }

    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.75.dp, CardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_payments_summary_card")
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
                        color = EmeraldSuccess.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Collected Revenue",
                            style = MaterialTheme.typography.labelSmall,
                            color = MoonlightSilver
                        )
                        Text(
                            text = formatCurrencyTotal(totalCollected, currencySymbol),
                            style = MaterialTheme.typography.headlineMedium,
                            color = OffWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Button(
                    onClick = onAddPayment,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaAmber,
                        contentColor = OnAmber
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_add_payment_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Record", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PaymentStatPill("Approved", approved.size.toString(), EmeraldSuccess, Modifier.weight(1f))
                PaymentStatPill("Pending", pending.toString(), CinemaAmber, Modifier.weight(1f))
                PaymentStatPill("Rejected", rejected.toString(), LockedRose, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PaymentStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = RaisedGraphite,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.5.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MoonlightSilver
            )
        }
    }
}

@Composable
fun AdminPaymentSearchAndFilters(
    query: String,
    selectedFilter: AdminPaymentFilter,
    allCount: Int,
    pendingCount: Int,
    approvedCount: Int,
    rejectedCount: Int,
    onQueryChange: (String) -> Unit,
    onSelectFilter: (AdminPaymentFilter) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search member, email, UTR, plan…") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MoonlightSilver) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = MoonlightSilver)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CinemaAmber,
                unfocusedBorderColor = CardBorder,
                focusedContainerColor = ElevatedSlate,
                unfocusedContainerColor = ElevatedSlate
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_payments_search_input")
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AdminPaymentFilter.entries, key = { it.name }) { filter ->
                val count = when (filter) {
                    AdminPaymentFilter.ALL -> allCount
                    AdminPaymentFilter.PENDING -> pendingCount
                    AdminPaymentFilter.APPROVED -> approvedCount
                    AdminPaymentFilter.REJECTED -> rejectedCount
                }
                val selected = selectedFilter == filter
                FilterChip(
                    selected = selected,
                    onClick = { onSelectFilter(filter) },
                    label = { Text("${filter.label} ($count)") },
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
                        selectedBorderColor = CinemaAmber.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.testTag("admin_payment_filter_${filter.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
fun AdminPaymentRequestRow(
    request: PaymentRequest,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = when (request.status) {
        PaymentRequestStatus.PENDING -> CinemaAmber
        PaymentRequestStatus.APPROVED -> EmeraldSuccess
        PaymentRequestStatus.REJECTED -> LockedRose
    }
    val cycleLabel = if (request.billingCycle == BillingCycle.MONTHLY) "Monthly" else "Annual"
    val dateLabel = remember(request.createdAt) {
        SimpleDateFormat("dd MMM yyyy · h:mm a", Locale.getDefault()).format(Date(request.createdAt))
    }
    val initials = remember(request.userName) {
        val parts = request.userName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        when {
            parts.isEmpty() -> "MB"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts[0].first()}${parts[1].first()}".uppercase()
        }
    }

    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (request.status == PaymentRequestStatus.PENDING) 1.dp else 0.75.dp,
            color = if (request.status == PaymentRequestStatus.PENDING) CinemaAmber.copy(alpha = 0.7f) else CardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_payment_row_${request.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.16f))
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelLarge,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = request.userName,
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            color = statusColor.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = request.status.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = request.userEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("admin_payment_delete_${request.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete payment record",
                        tint = MoonlightSilver
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Surface(
                color = RaisedGraphite,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${request.requestedTier.label} ($cycleLabel)",
                            style = MaterialTheme.typography.labelLarge,
                            color = tierColor(request.requestedTier)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = null,
                                tint = MoonlightSilver,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Ref: ${request.upiRefId}",
                                style = MaterialTheme.typography.bodySmall,
                                color = OffWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = MoonlightSilver,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MoonlightSilver
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = request.amountDisplay,
                        style = MaterialTheme.typography.titleLarge,
                        color = OffWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (request.status == PaymentRequestStatus.PENDING) {
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onReject,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_payment_reject_${request.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = LockedRose,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Reject", color = LockedRose)
                    }
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldSuccess,
                            contentColor = OnAmber
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("admin_payment_approve_${request.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Approve & Switch")
                    }
                }
            }
        }
    }
}

@Composable
fun AddManualPaymentDialog(
    accounts: List<UserAccount>,
    plans: List<MembershipPlan>,
    paymentSettings: PaymentSettings,
    onSave: (
        account: UserAccount?,
        userName: String,
        userEmail: String,
        tier: MembershipTier,
        cycle: BillingCycle,
        amountDisplay: String,
        referenceId: String,
        status: PaymentRequestStatus,
        applyMembership: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedAccount by remember { mutableStateOf(accounts.firstOrNull()) }
    var userName by remember { mutableStateOf(selectedAccount?.displayName.orEmpty()) }
    var userEmail by remember { mutableStateOf(selectedAccount?.email.orEmpty()) }
    var selectedTier by remember { mutableStateOf(MembershipTier.PLUS) }
    var selectedCycle by remember { mutableStateOf(BillingCycle.MONTHLY) }
    var selectedStatus by remember { mutableStateOf(PaymentRequestStatus.APPROVED) }
    var applyMembership by remember { mutableStateOf(true) }

    val resolvedPlans = remember(plans) {
        if (plans.isEmpty()) MembershipTier.entries.map { MembershipPlan.fromDefault(it) } else plans
    }

    fun defaultPriceFor(tier: MembershipTier, cycle: BillingCycle): String {
        val plan = resolvedPlans.firstOrNull { it.tier == tier } ?: MembershipPlan.fromDefault(tier)
        return if (cycle == BillingCycle.MONTHLY) plan.monthlyPrice else plan.annualPrice
    }

    var amountText by remember { mutableStateOf(defaultPriceFor(selectedTier, selectedCycle)) }
    var refText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSlate,
        title = { Text("Record Membership Payment", color = OffWhite) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                if (accounts.isNotEmpty()) {
                    Text("Pick Member Account", style = MaterialTheme.typography.labelMedium, color = MoonlightSilver)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(accounts, key = { it.id }) { account ->
                            val selected = selectedAccount?.id == account.id
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedAccount = account
                                    userName = account.displayName
                                    userEmail = account.email
                                    errorText = null
                                },
                                label = { Text(account.displayName, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = RaisedGraphite,
                                    labelColor = MoonlightSilver,
                                    selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                    selectedLabelColor = CinemaAmber
                                )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = userName,
                    onValueChange = {
                        userName = it
                        errorText = null
                    },
                    label = { Text("Member Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_manual_payment_name")
                )

                OutlinedTextField(
                    value = userEmail,
                    onValueChange = { userEmail = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Membership Plan", style = MaterialTheme.typography.labelMedium, color = MoonlightSilver)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(MembershipTier.PLUS, MembershipTier.PREMIER).forEach { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = {
                                selectedTier = tier
                                amountText = defaultPriceFor(tier, selectedCycle)
                            },
                            label = { Text(tier.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = tierColor(tier).copy(alpha = 0.22f),
                                selectedLabelColor = tierColor(tier)
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BillingCycle.entries.forEach { cycle ->
                        FilterChip(
                            selected = selectedCycle == cycle,
                            onClick = {
                                selectedCycle = cycle
                                amountText = defaultPriceFor(selectedTier, cycle)
                            },
                            label = { Text(if (cycle == BillingCycle.MONTHLY) "Monthly" else "Annual") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                selectedLabelColor = CinemaAmber
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (${paymentSettings.currencyCode})") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_manual_payment_amount")
                )

                OutlinedTextField(
                    value = refText,
                    onValueChange = { refText = it },
                    label = { Text("UTR / Reference / Cash Note") },
                    placeholder = { Text("e.g. UPI 431298471234 or Cash") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_manual_payment_ref")
                )

                Text("Payment Status", style = MaterialTheme.typography.labelMedium, color = MoonlightSilver)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PaymentRequestStatus.entries, key = { it.name }) { st ->
                        val color = when (st) {
                            PaymentRequestStatus.APPROVED -> EmeraldSuccess
                            PaymentRequestStatus.PENDING -> CinemaAmber
                            PaymentRequestStatus.REJECTED -> LockedRose
                        }
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = color.copy(alpha = 0.22f),
                                selectedLabelColor = color
                            )
                        )
                    }
                }

                if (selectedStatus == PaymentRequestStatus.APPROVED) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Activate ${selectedTier.label} for member",
                            style = MaterialTheme.typography.bodySmall,
                            color = OffWhite,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = applyMembership,
                            onCheckedChange = { applyMembership = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = OnAmber,
                                checkedTrackColor = CinemaAmber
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
                onClick = {
                    val cleanName = userName.trim()
                    if (cleanName.isEmpty()) {
                        errorText = "Member name is required."
                        return@TextButton
                    }
                    val cleanAmount = amountText.trim().ifEmpty { defaultPriceFor(selectedTier, selectedCycle) }
                    val matchedAccount = selectedAccount?.takeIf {
                        it.email.equals(userEmail.trim(), ignoreCase = true) ||
                            it.displayName.equals(cleanName, ignoreCase = true)
                    }
                    onSave(
                        matchedAccount,
                        cleanName,
                        userEmail.trim(),
                        selectedTier,
                        selectedCycle,
                        cleanAmount,
                        refText.trim(),
                        selectedStatus,
                        applyMembership
                    )
                },
                modifier = Modifier.testTag("admin_manual_payment_save")
            ) {
                Text("Save Payment", color = CinemaAmber, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MoonlightSilver)
            }
        }
    )
}
