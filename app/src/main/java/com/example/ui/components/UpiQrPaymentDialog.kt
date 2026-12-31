package com.example.ui.components

import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.BillingCycle
import com.example.data.model.MembershipPlan
import com.example.data.model.PaymentSettings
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
fun UpiQrPaymentDialog(
    plan: MembershipPlan,
    cycle: BillingCycle,
    paymentSettings: PaymentSettings,
    onSubmitPayment: (upiRefId: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current

    val rawPrice = if (cycle == BillingCycle.MONTHLY) plan.monthlyPrice else plan.annualPrice
    val cycleLabel = if (cycle == BillingCycle.MONTHLY) "Monthly" else "Annual"
    val upiUri = remember(plan, cycle, paymentSettings, rawPrice) {
        buildUpiPaymentUri(
            upiId = paymentSettings.upiId,
            payeeName = paymentSettings.payeeName,
            note = "Donghua Hindi ${plan.displayName} ($cycleLabel)",
            amountRaw = rawPrice,
            currencyCode = paymentSettings.currencyCode
        )
    }

    var utrInput by remember { mutableStateOf("") }
    var utrError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSlate,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.QrCode2,
                    contentDescription = null,
                    tint = CinemaAmber,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Pay $rawPrice · ${plan.displayName}",
                    style = MaterialTheme.typography.titleLarge,
                    color = CinemaAmber
                )
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "$cycleLabel Membership · Scan QR with GPay, PhonePe, Paytm, or BHIM",
                    style = MaterialTheme.typography.bodySmall,
                    color = MoonlightSilver,
                    textAlign = TextAlign.Center
                )

                UpiQrCodeCard(
                    payload = upiUri.toString(),
                    contentDescription = "UPI QR code to pay $rawPrice to ${paymentSettings.payeeName}",
                    size = 188.dp,
                    modifier = Modifier.testTag("upi_qr_image")
                )

                Surface(
                    color = RaisedGraphite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.75.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = paymentSettings.payeeName,
                                style = MaterialTheme.typography.labelMedium,
                                color = OffWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = paymentSettings.upiId,
                                style = MaterialTheme.typography.bodySmall,
                                color = CinemaAmber
                            )
                        }
                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(paymentSettings.upiId))
                                Toast.makeText(context, "UPI ID copied", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("upi_copy_id_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy UPI ID",
                                tint = MoonlightSilver,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, upiUri)
                        runCatching { context.startActivity(intent) }
                            .onFailure {
                                Toast.makeText(
                                    context,
                                    "No UPI app found. Scan the QR or pay to ${paymentSettings.upiId}.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaAmber,
                        contentColor = OnAmber
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("upi_pay_intent_button")
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Open UPI App (${paymentSettings.currencySymbol})")
                }

                OutlinedTextField(
                    value = utrInput,
                    onValueChange = {
                        utrInput = it
                        utrError = null
                    },
                    label = {
                        Text(
                            if (paymentSettings.requireAdminApproval) {
                                "UTR / Transaction Ref ID *"
                            } else {
                                "UTR / Transaction Ref (optional)"
                            }
                        )
                    },
                    placeholder = { Text("e.g. 436210987654") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upi_utr_input")
                )

                if (utrError != null) {
                    Text(
                        text = utrError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = LockedRose,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = if (paymentSettings.requireAdminApproval) {
                        "Admin will verify your UTR in the Payments tab and switch your membership."
                    } else {
                        "Instant switch mode is active. Plan activates immediately after you submit."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MoonlightSilver,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val clean = utrInput.trim()
                    if (paymentSettings.requireAdminApproval && clean.length < 4) {
                        utrError = "Enter your UTR / payment reference number (at least 4 characters)."
                        return@TextButton
                    }
                    onSubmitPayment(clean)
                },
                modifier = Modifier.testTag("upi_submit_payment_button")
            ) {
                Text(
                    text = if (paymentSettings.requireAdminApproval) "Submit Request" else "Activate Plan",
                    color = EmeraldSuccess,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MoonlightSilver)
            }
        }
    )
}
