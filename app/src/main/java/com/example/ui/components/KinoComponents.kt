package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.BillingCycle
import com.example.data.model.CatalogSeed
import com.example.data.model.MembershipPlan
import com.example.data.model.MembershipTier
import com.example.data.model.PaymentRequest
import com.example.data.model.PaymentSettings
import com.example.data.model.SupportSettings
import com.example.data.model.VideoItem
import com.example.data.model.WatchProgress
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OnAmber
import com.example.ui.theme.RaisedGraphite
import com.example.ui.theme.TierFreeColor
import com.example.ui.theme.TierPlusColor
import com.example.ui.theme.TierPremierColor

fun tierColor(tier: MembershipTier): Color = when (tier) {
    MembershipTier.FREE -> TierFreeColor
    MembershipTier.PLUS -> TierPlusColor
    MembershipTier.PREMIER -> TierPremierColor
}

@Composable
fun KinoArtwork(
    resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
    tintHex: Long? = null,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val safeResId = remember(context, resId) {
        val isDrawable = runCatching {
            resId != 0 && context.resources.getResourceTypeName(resId) == "drawable"
        }.getOrDefault(false)
        if (isDrawable) resId else CatalogSeed.HERO_NOCTURNE
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(safeResId) else null
    val fallbackPainter = painterResource(safeResId)
    val cleanUrl = imageUrl?.trim()?.takeIf { it.isNotEmpty() }
    val model: Any = cleanUrl ?: safeResId
    Box(modifier = modifier) {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            placeholder = if (cleanUrl != null) fallbackPainter else previewPainter,
            error = fallbackPainter,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize()
        )
        if (tintHex != null && cleanUrl == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(tintHex).copy(alpha = 0.14f))
            )
        }
    }
}

@Composable
fun TierBadge(
    tier: MembershipTier,
    locked: Boolean = false,
    modifier: Modifier = Modifier
) {
    val color = tierColor(tier)
    Surface(
        color = Obsidian.copy(alpha = 0.84f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(0.75.dp, color.copy(alpha = 0.65f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        ) {
            if (locked) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked",
                    tint = color,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(Modifier.width(3.dp))
            } else if (tier == MembershipTier.PREMIER) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(Modifier.width(3.dp))
            }
            Text(
                text = tier.label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PosterCard(
    video: VideoItem,
    isUnlocked: Boolean,
    showHdBadge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(146.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("poster_card_${video.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(14.dp))
                .border(0.75.dp, CardBorder.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
        ) {
            KinoArtwork(
                resId = video.posterRes,
                imageUrl = video.thumbnailUrl,
                contentDescription = video.title,
                tintHex = video.accentHex,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Obsidian.copy(alpha = 0.2f),
                                Obsidian.copy(alpha = 0.92f)
                            )
                        )
                    )
            )
            TierBadge(
                tier = video.requiredTier,
                locked = !isUnlocked,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            )
            if (video.isOriginal) {
                Surface(
                    color = CinemaAmber.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "DH",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnAmber,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = OffWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = video.genre,
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver,
                        maxLines = 1
                    )
                    if (showHdBadge) {
                        Text(
                            text = if (video.qualityTag.contains("4K")) "4K" else "HD",
                            style = MaterialTheme.typography.labelSmall,
                            color = CinemaAmber
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContinueWatchingCard(
    video: VideoItem,
    progress: WatchProgress,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, CardBorder),
        modifier = modifier
            .width(232.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("continue_card_${video.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                KinoArtwork(
                    resId = video.backdropRes,
                    imageUrl = video.thumbnailUrl,
                    contentDescription = video.title,
                    tintHex = video.accentHex,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Obsidian.copy(alpha = 0.35f))
                )
                Surface(
                    color = CinemaAmber,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.Center)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Resume ${video.title}",
                        tint = OnAmber,
                        modifier = Modifier
                            .padding(8.dp)
                            .fillMaxSize()
                    )
                }
                LinearProgressIndicator(
                    progress = { progress.fraction },
                    color = CinemaAmber,
                    trackColor = OffWhite.copy(alpha = 0.25f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = OffWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = progress.remainingLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${(progress.fraction * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = CinemaAmber
                )
            }
        }
    }
}

@Composable
fun HeroBanner(
    video: VideoItem,
    isUnlocked: Boolean,
    isSaved: Boolean,
    hasProgress: Boolean,
    onPlayClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onDetailsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(410.dp)
            .clickable(onClick = onDetailsClick)
            .testTag("hero_banner")
    ) {
        KinoArtwork(
            resId = video.backdropRes,
            imageUrl = video.thumbnailUrl,
            contentDescription = video.title,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Obsidian.copy(alpha = 0.55f),
                            Obsidian.copy(alpha = 0.15f),
                            Obsidian.copy(alpha = 0.72f),
                            Obsidian
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (video.isOriginal) {
                    Text(
                        text = "DONGHUA ORIGINAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaAmber,
                        fontWeight = FontWeight.Bold
                    )
                }
                TierBadge(tier = video.requiredTier, locked = !isUnlocked)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = CinemaAmber,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = video.rating,
                        style = MaterialTheme.typography.labelMedium,
                        color = OffWhite
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = video.title,
                style = MaterialTheme.typography.displayMedium,
                color = OffWhite,
                maxLines = 2
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${video.releaseYear} · ${video.genre} · ${video.formattedDuration} · ${video.qualityTag}",
                style = MaterialTheme.typography.bodySmall,
                color = MoonlightSilver
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = video.synopsis,
                style = MaterialTheme.typography.bodyMedium,
                color = OffWhite.copy(alpha = 0.85f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(16.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPlayClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaAmber,
                        contentColor = OnAmber
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hero_play_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when {
                            !isUnlocked -> stringResource(R.string.hero_preview)
                            hasProgress -> stringResource(R.string.hero_resume)
                            else -> stringResource(R.string.hero_play)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                OutlinedButton(
                    onClick = onWatchlistClick,
                    border = BorderStroke(1.dp, OffWhite.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hero_watchlist_button")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = null,
                        tint = if (isSaved) CinemaAmber else OffWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(if (isSaved) R.string.hero_watchlist_added else R.string.hero_watchlist_add),
                        style = MaterialTheme.typography.labelLarge,
                        color = OffWhite
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanComparisonSheet(
    currentTier: MembershipTier,
    currentCycle: BillingCycle,
    highlightTier: MembershipTier?,
    plans: List<MembershipPlan>,
    paymentSettings: PaymentSettings,
    supportSettings: SupportSettings = SupportSettings(),
    pendingRequest: PaymentRequest?,
    onSelectPlan: (MembershipTier, BillingCycle) -> Unit,
    onSubmitUpiPayment: (plan: MembershipPlan, cycle: BillingCycle, upiRefId: String, autoApprove: Boolean) -> Unit,
    onSupportNotify: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCycle by remember { mutableStateOf(currentCycle) }
    var pendingCheckoutPlan by remember { mutableStateOf<MembershipPlan?>(null) }
    val resolvedPlans = remember(plans) {
        if (plans.isEmpty()) MembershipTier.entries.map { MembershipPlan.fromDefault(it) } else plans
    }

    pendingCheckoutPlan?.let { checkoutPlan ->
        UpiQrPaymentDialog(
            plan = checkoutPlan,
            cycle = selectedCycle,
            paymentSettings = paymentSettings,
            onSubmitPayment = { utr ->
                pendingCheckoutPlan = null
                onSubmitUpiPayment(
                    checkoutPlan,
                    selectedCycle,
                    utr,
                    !paymentSettings.requireAdminApproval
                )
            },
            onDismiss = { pendingCheckoutPlan = null }
        )
    }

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
                .padding(top = 4.dp, bottom = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.upgrade_sheet_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = OffWhite,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = CinemaAmber.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(0.75.dp, CinemaAmber.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "${paymentSettings.currencySymbol} ${paymentSettings.currencyCode}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaAmber,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (paymentSettings.hasUpiConfigured) {
                    "Scan UPI QR (${paymentSettings.upiId}) to pay in ${paymentSettings.currencyCode}."
                } else {
                    stringResource(R.string.upgrade_sheet_subtitle)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MoonlightSilver
            )
            pendingRequest?.let { pending ->
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = CinemaAmber.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.75.dp, CinemaAmber.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pending_payment_banner")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Verification Pending · ${pending.requestedTier.label} (${pending.amountDisplay})",
                            style = MaterialTheme.typography.labelLarge,
                            color = CinemaAmber
                        )
                        Text(
                            text = "UTR: ${pending.upiRefId} · Awaiting Admin approval.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OffWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BillingCycle.entries.forEach { cycle ->
                    FilterChip(
                        selected = selectedCycle == cycle,
                        onClick = { selectedCycle = cycle },
                        label = { Text(cycle.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CinemaAmber.copy(alpha = 0.2f),
                            selectedLabelColor = CinemaAmber
                        ),
                        modifier = Modifier.testTag("cycle_chip_${cycle.name.lowercase()}")
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            resolvedPlans.forEach { plan ->
                val tier = plan.tier
                val isCurrent = tier == currentTier && selectedCycle == currentCycle
                val isHighlighted = tier == highlightTier || (highlightTier == null && tier == MembershipTier.PREMIER)
                val accent = tierColor(tier)
                val price = if (selectedCycle == BillingCycle.MONTHLY) plan.monthlyPrice else plan.annualPrice
                val suffix = if (tier == MembershipTier.FREE) "" else if (selectedCycle == BillingCycle.MONTHLY) "/mo" else "/yr"

                Surface(
                    color = RaisedGraphite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (isHighlighted) 1.5.dp else 0.75.dp,
                        color = if (isHighlighted) accent else CardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = plan.displayName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = accent
                                    )
                                    Surface(
                                        color = accent.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = plan.qualityLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = plan.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlightSilver
                                )
                            }
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = price,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = OffWhite
                                )
                                Text(
                                    text = suffix,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlightSilver,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        plan.perks.forEach { perk ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isCurrent) EmeraldSuccess else accent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = perk,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OffWhite.copy(alpha = 0.9f)
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (tier != MembershipTier.FREE && paymentSettings.hasUpiConfigured) {
                                    pendingCheckoutPlan = plan
                                } else {
                                    onSelectPlan(tier, selectedCycle)
                                }
                            },
                            enabled = !isCurrent,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isHighlighted) CinemaAmber else accent.copy(alpha = 0.9f),
                                contentColor = OnAmber,
                                disabledContainerColor = EmeraldSuccess.copy(alpha = 0.2f),
                                disabledContentColor = EmeraldSuccess
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("select_plan_${tier.name.lowercase()}")
                        ) {
                            Text(
                                text = when {
                                    isCurrent -> "Active Plan"
                                    tier != MembershipTier.FREE && paymentSettings.hasUpiConfigured -> "Pay $price · ${plan.displayName}"
                                    else -> "Switch to ${plan.displayName}"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            SupportHelpCard(
                supportSettings = supportSettings,
                title = "Need Help with Membership?",
                containerColor = RaisedGraphite,
                rowColor = ElevatedSlate,
                onNotify = onSupportNotify
            )
        }
    }
}
