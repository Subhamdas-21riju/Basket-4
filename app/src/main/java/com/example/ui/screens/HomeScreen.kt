package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BasketDataSnapshot
import com.example.data.model.PurchaseEntity
import com.example.domain.LedgerMath
import com.example.ui.components.BadgeTone
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassListRow
import com.example.ui.components.OneUiBadge
import com.example.ui.components.OneUiEmptyState
import com.example.ui.components.OneUiHeader
import com.example.ui.components.OneUiRollingText
import com.example.ui.components.OneUiSectionHeader
import com.example.ui.theme.BasketThemeTokens
import kotlin.math.abs
import kotlin.math.max

@Composable
fun HomeTabScreen(
    data: BasketDataSnapshot,
    onOpenCurrentMonth: () -> Unit,
    onOpenPriceChanges: () -> Unit,
    onOpenShoppingCart: () -> Unit,
    onOpenMonthsTab: () -> Unit,
    onOpenProductByName: (String) -> Unit,
    onEditPurchase: (PurchaseEntity) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    val curYM = remember { LedgerMath.currentMonthKey() }

    val monthPurchases = remember(data.purchases, curYM) {
        data.purchases.filter { it.date.startsWith(curYM) }
    }
    val totalSpent = remember(monthPurchases) { monthPurchases.sumOf { it.amount } }
    val amountPaid = remember(data.payments, curYM) {
        data.payments.filter { it.date.startsWith(curYM) }.sumOf { it.amount }
    }
    val remainingDue = max(0.0, totalSpent - amountPaid)

    val comparisons = remember(monthPurchases, data.purchases, data.units) {
        monthPurchases
            .map { it.productName.trim() }
            .distinctBy { it.lowercase() }
            .map { name -> name to LedgerMath.getProductUnitComparison(name, data.purchases, data.units) }
            .filter { (_, comp) -> comp.hasHistory && abs(comp.diff) >= 0.01 }
    }
    val priceIncreaseCount = comparisons.count { it.second.diff > 0 }
    val recentPurchases = remember(data.purchases) {
        data.purchases
            .sortedWith(compareByDescending<PurchaseEntity> { it.date }.thenByDescending { it.createdAt })
            .take(5)
    }
    val storeMap = remember(data.stores) { data.stores.associateBy { it.id } }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiHeader(
            title = "Basket",
            subtitle = LedgerMath.formatLongDate(LedgerMath.todayIso()),
            trailing = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick Working Cart Pill
                    Row(
                        modifier = Modifier
                            .testTag("home_cart_button")
                            .clip(CircleShape)
                            .background(palette.glassCard)
                            .border(1.dp, palette.glassSpecular, CircleShape)
                            .clickable(onClick = onOpenShoppingCart)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = "Shopping Cart",
                            tint = palette.accentMint,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (data.shoppingPlan.isNotEmpty()) "${data.shoppingPlan.size}" else "Cart",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textPrimary
                        )
                    }

                    Image(
                        painter = painterResource(id = R.drawable.ic_basket_logo),
                        contentDescription = stringResource(id = R.string.cd_basket_logo),
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .border(1.dp, palette.glassSpecular, RoundedCornerShape(13.dp))
                    )
                }
            }
        )

        // Current Month Spending Card
        GlassCard(modifier = Modifier.testTag("home_spending_card")) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${LedgerMath.formatMonthYear(curYM)} spending",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.textSecondary
                )
                OneUiBadge(text = LedgerMath.formatMonthYear(curYM), tone = BadgeTone.NEUTRAL)
            }
            Spacer(modifier = Modifier.height(8.dp))
            OneUiRollingText(
                text = LedgerMath.fmtMoney(totalSpent, sym, forceDecimals = true),
                style = MaterialTheme.typography.displayLarge,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Total recorded purchases",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Amount paid",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = LedgerMath.fmtMoney(amountPaid, sym),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                        color = palette.accentMint
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Remaining due",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = LedgerMath.fmtMoney(remainingDue, sym),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                        color = if (remainingDue > 0.0) palette.accentRed else palette.textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick Overview 2-Column Glass Cards
        OneUiSectionHeader(title = "Quick overview", trailingText = "This month")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassCard(
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_overview_entries"),
                onClick = onOpenCurrentMonth
            ) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingBasket,
                    contentDescription = null,
                    tint = palette.accentMint,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${monthPurchases.size}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Purchase entries",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }

            GlassCard(
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_overview_increases"),
                onClick = onOpenPriceChanges
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = palette.accentRed,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$priceIncreaseCount",
                    style = MaterialTheme.typography.headlineLarge,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Price increases",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Price Changes Card
        OneUiSectionHeader(title = "Price changes", trailingText = "Unit price delta")
        GlassCard {
            if (comparisons.isEmpty()) {
                Text(
                    text = "No unit price shifts recorded yet. Add repeat purchases across months to track exact rupee changes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            } else {
                val preview = comparisons.take(3)
                preview.forEachIndexed { idx, (name, comp) ->
                    val isUp = comp.diff > 0
                    GlassListRow(
                        showDivider = idx < preview.lastIndex,
                        onClick = { onOpenProductByName(name) }
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = "${LedgerMath.fmtMoney(comp.previous ?: 0.0, sym)}/${comp.baseLabel} → ${LedgerMath.fmtMoney(comp.latest ?: 0.0, sym)}/${comp.baseLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OneUiBadge(
                            text = "${LedgerMath.fmtDelta(comp.diff, sym)}/${comp.baseLabel}",
                            tone = if (isUp) BadgeTone.RED else BadgeTone.MINT
                        )
                    }
                }
                HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "View all price changes →",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.accentMint,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenPriceChanges)
                        .padding(vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Recent Purchases Card
        OneUiSectionHeader(
            title = "Recent purchases",
            trailingText = "View all →",
            onTrailingClick = onOpenMonthsTab
        )
        GlassCard {
            if (recentPurchases.isEmpty()) {
                OneUiEmptyState(
                    icon = Icons.Rounded.ShoppingBasket,
                    title = "Your basket is empty",
                    subtitle = "Tap Add purchase + below to log your first household item."
                )
            } else {
                recentPurchases.forEachIndexed { idx, p ->
                    val storeName = storeMap[p.storeId]?.name
                    val meta = buildString {
                        append("${LedgerMath.formatQuantity(p.quantity)} ${p.unit} · ${LedgerMath.formatShortDate(p.date)}")
                        if (!storeName.isNullOrBlank()) append(" · $storeName")
                    }
                    GlassListRow(
                        showDivider = idx < recentPurchases.lastIndex,
                        onClick = { onEditPurchase(p) }
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = p.productName,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = LedgerMath.fmtMoney(p.amount, sym),
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }
    }
}
