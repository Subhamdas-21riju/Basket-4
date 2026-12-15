package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import com.example.data.model.BasketDataSnapshot
import com.example.data.model.StoreEntity
import com.example.domain.LedgerMath
import com.example.ui.components.BadgeTone
import com.example.ui.components.GlassCard
import com.example.ui.components.OneUiBadge
import com.example.ui.components.OneUiEmptyState
import com.example.ui.components.OneUiHeader
import com.example.ui.components.OneUiRollingText
import com.example.ui.components.OneUiSecondaryButton
import com.example.ui.components.OneUiSectionHeader
import com.example.ui.components.OneUiSubScreenNav
import com.example.ui.theme.BasketThemeTokens
import kotlin.math.max

private enum class DuesFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    SETTLED("Settled")
}

private data class StoreDueRow(
    val store: StoreEntity,
    val totalPurchased: Double,
    val totalPaid: Double,
    val dueAmount: Double,
    val advanceAmount: Double,
    val purchaseCount: Int
)

@Composable
fun DuesScreen(
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onAddStore: () -> Unit,
    onOpenStorePayments: (String) -> Unit,
    onPayStoreDue: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    var filter by remember { mutableStateOf(DuesFilter.ALL) }

    val storeRows = remember(data.stores, data.purchases, data.payments) {
        data.stores.map { store ->
            val storePurchases = data.purchases.filter { it.storeId == store.id }
            val purchased = storePurchases.sumOf { it.amount }
            val paid = data.payments.filter { it.storeId == store.id }.sumOf { it.amount }
            val net = purchased - paid
            StoreDueRow(
                store = store,
                totalPurchased = purchased,
                totalPaid = paid,
                dueAmount = max(0.0, net),
                advanceAmount = max(0.0, -net),
                purchaseCount = storePurchases.size
            )
        }.sortedWith(
            compareByDescending<StoreDueRow> { it.dueAmount }
                .thenByDescending { it.totalPurchased }
                .thenBy { it.store.sortOrder }
        )
    }

    val totalPendingDue = remember(storeRows) { storeRows.sumOf { it.dueAmount } }
    val totalBilled = remember(storeRows) { storeRows.sumOf { it.totalPurchased } }
    val totalPaid = remember(storeRows) { storeRows.sumOf { it.totalPaid } }
    val totalAdvance = remember(storeRows) { storeRows.sumOf { it.advanceAmount } }
    val pendingStoreCount = remember(storeRows) { storeRows.count { it.dueAmount > 0.005 } }

    val unassignedTotal = remember(data.purchases) {
        data.purchases.filter { it.storeId.isBlank() }.sumOf { it.amount }
    }

    val visibleRows = remember(storeRows, filter) {
        when (filter) {
            DuesFilter.ALL -> storeRows
            DuesFilter.PENDING -> storeRows.filter { it.dueAmount > 0.005 }
            DuesFilter.SETTLED -> storeRows.filter { it.dueAmount <= 0.005 }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(onBack = onBack)
        OneUiHeader(
            title = "Dues",
            subtitle = "Store-wise remaining balances and Khata dues"
        )

        // Hero Summary Glass Card
        GlassCard(modifier = Modifier.testTag("dues_summary_card")) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TOTAL STORE DUES",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.textSecondary
                )
                OneUiBadge(
                    text = if (pendingStoreCount > 0) {
                        "$pendingStoreCount ${if (pendingStoreCount == 1) "store" else "stores"} due"
                    } else {
                        "All clear"
                    },
                    tone = if (pendingStoreCount > 0) BadgeTone.RED else BadgeTone.MINT
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            OneUiRollingText(
                text = LedgerMath.fmtMoney(totalPendingDue, sym, forceDecimals = true),
                style = MaterialTheme.typography.displayMedium,
                color = if (totalPendingDue > 0.005) palette.accentRed else palette.accentMint
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (totalPendingDue > 0.005) {
                    "Pending across your tracked shops"
                } else {
                    "Every store balance is completely settled"
                },
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Store purchases", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = LedgerMath.fmtMoney(totalBilled, sym),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        color = palette.textPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Total paid", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = LedgerMath.fmtMoney(totalPaid, sym),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        color = palette.accentMint
                    )
                }
            }
            if (totalAdvance > 0.005) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Advance credit held at stores: ${LedgerMath.fmtMoney(totalAdvance, sym)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.accentMint
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (data.stores.isEmpty()) {
            GlassCard {
                OneUiEmptyState(
                    icon = Icons.Rounded.AccountBalance,
                    title = "No stores added yet",
                    subtitle = "Add your local shops and assign them when logging purchases to automatically track each store's dues here.",
                    action = {
                        OneUiSecondaryButton(
                            text = "Add store",
                            icon = Icons.Rounded.Add,
                            onClick = onAddStore
                        )
                    }
                )
            }
        } else {
            // Segmented Filter Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(palette.bgInput)
                    .border(1.dp, palette.glassBorder, CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DuesFilter.entries.forEach { option ->
                    val active = filter == option
                    val bg by animateColorAsState(
                        targetValue = if (active) palette.accentMint else Color.Transparent,
                        animationSpec = tween(180),
                        label = "duesFilter_${option.name}"
                    )
                    val count = when (option) {
                        DuesFilter.ALL -> storeRows.size
                        DuesFilter.PENDING -> pendingStoreCount
                        DuesFilter.SETTLED -> storeRows.size - pendingStoreCount
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dues_filter_${option.name.lowercase()}")
                            .clip(CircleShape)
                            .background(bg)
                            .clickable { filter = option }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${option.label} ($count)",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) palette.onAccent else palette.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            OneUiSectionHeader(
                title = "Stores",
                trailingText = "Tap store for history"
            )

            if (visibleRows.isEmpty()) {
                GlassCard {
                    OneUiEmptyState(
                        icon = Icons.Rounded.CheckCircle,
                        title = if (filter == DuesFilter.PENDING) "No pending store dues" else "No settled stores yet",
                        subtitle = if (filter == DuesFilter.PENDING) {
                            "Great job! All your store accounts are paid up."
                        } else {
                            "Stores will appear here once their balance reaches zero."
                        }
                    )
                }
            } else {
                visibleRows.forEach { row ->
                    val hasDue = row.dueAmount > 0.005
                    val hasAdvance = row.advanceAmount > 0.005
                    GlassCard(
                        modifier = Modifier.testTag("dues_store_card_${row.store.id}"),
                        onClick = { onOpenStorePayments(row.store.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (hasDue) palette.accentRedSoft else palette.accentMintSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Storefront,
                                        contentDescription = null,
                                        tint = if (hasDue) palette.accentRed else palette.accentMint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = row.store.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${row.store.category} · ${row.purchaseCount} ${if (row.purchaseCount == 1) "entry" else "entries"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            OneUiBadge(
                                text = when {
                                    hasDue -> "${LedgerMath.fmtMoney(row.dueAmount, sym)} due"
                                    hasAdvance -> "${LedgerMath.fmtMoney(row.advanceAmount, sym)} adv"
                                    else -> "Settled"
                                },
                                tone = if (hasDue) BadgeTone.RED else BadgeTone.MINT
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Billed", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                                Text(
                                    text = LedgerMath.fmtMoney(row.totalPurchased, sym),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary
                                )
                            }
                            Column {
                                Text("Paid", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                                Text(
                                    text = LedgerMath.fmtMoney(row.totalPaid, sym),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.accentMint
                                )
                            }
                            if (hasDue) {
                                OneUiSecondaryButton(
                                    text = "Pay due",
                                    icon = Icons.Rounded.CurrencyRupee,
                                    onClick = { onPayStoreDue(row.store.id) },
                                    modifier = Modifier
                                        .height(38.dp)
                                        .testTag("dues_pay_button_${row.store.id}")
                                )
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "History",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.accentMint
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = palette.accentMint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            if (unassignedTotal > 0.005) {
                Spacer(modifier = Modifier.height(4.dp))
                GlassCard {
                    Text(
                        text = "Unassigned store purchases",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${LedgerMath.fmtMoney(unassignedTotal, sym)} in purchases don't have a store selected. Edit any purchase to assign a store if you want it counted under store dues.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }
        }
    }
}
