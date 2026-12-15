package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BasketDataSnapshot
import com.example.data.model.PurchaseEntity
import com.example.domain.LedgerMath
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassListRow
import com.example.ui.components.OneUiEmptyState
import com.example.ui.components.OneUiHeader
import com.example.ui.components.OneUiPickerOption
import com.example.ui.components.OneUiSecondaryButton
import com.example.ui.components.OneUiSectionHeader
import com.example.ui.components.OneUiSelectorBar
import com.example.ui.components.OneUiSubScreenNav
import com.example.ui.components.OneUiTextField
import com.example.ui.theme.BasketThemeTokens

@Composable
fun MonthsTabScreen(
    data: BasketDataSnapshot,
    onOpenMonth: (String) -> Unit,
    onOpenAnalysis: () -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    val groups = remember(data.purchases) { LedgerMath.groupPurchasesByMonth(data.purchases) }
    val curYear = remember { LedgerMath.todayIso().take(4) }
    val curYM = remember { LedgerMath.currentMonthKey() }
    val yearGroups = remember(groups, curYear) { groups.filter { it.year == curYear } }
    val yearTotal = remember(yearGroups) { yearGroups.sumOf { it.total } }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiHeader(
            title = "Months",
            subtitle = "Your household purchase history"
        )

        GlassCard {
            Text(
                text = "TOTAL EXPENDITURE · $curYear",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = LedgerMath.fmtMoney(yearTotal, sym),
                style = MaterialTheme.typography.displayMedium,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${yearGroups.size} ${if (yearGroups.size == 1) "month" else "months"} recorded",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                Text(
                    text = "View annual analysis →",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.accentMint,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenAnalysis)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (groups.isEmpty()) {
            GlassCard {
                OneUiEmptyState(
                    icon = Icons.Rounded.ShoppingBasket,
                    title = "No monthly records yet",
                    subtitle = "Recorded purchases automatically group by month and year here."
                )
            }
        } else {
            var lastYear = ""
            groups.forEach { group ->
                if (group.year != lastYear) {
                    lastYear = group.year
                    OneUiSectionHeader(title = group.year)
                }
                val tag = if (group.monthKey == curYM) "Current month" else LedgerMath.formatMonthYear(group.monthKey)
                GlassCard(onClick = { onOpenMonth(group.monthKey) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = LedgerMath.formatMonthYear(group.monthKey),
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${group.items.size} ${if (group.items.size == 1) "purchase" else "purchases"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Text(
                            text = LedgerMath.fmtMoney(group.total, sym),
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.textPrimary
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
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Open month",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.accentMint
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = palette.accentMint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun MonthDetailScreen(
    monthKey: String,
    data: BasketDataSnapshot,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedStoreFilter: String,
    onStoreFilterChange: (String) -> Unit,
    onBack: () -> Unit,
    onExportMonthPdf: (String, String) -> Unit,
    onEditPurchase: (PurchaseEntity) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    val storeMap = remember(data.stores) { data.stores.associateBy { it.id } }

    val monthItems = remember(data.purchases, monthKey) {
        data.purchases
            .filter { it.date.startsWith(monthKey) }
            .sortedWith(compareByDescending<PurchaseEntity> { it.date }.thenByDescending { it.createdAt })
    }
    val hasCashItems = remember(monthItems) { monthItems.any { it.storeId.isBlank() } }

    val storeOptions = remember(data.stores, monthItems, hasCashItems) {
        buildList {
            add(OneUiPickerOption(id = "", label = "All stores", subtitle = "${monthItems.size} entries"))
            data.stores.forEach { st ->
                val count = monthItems.count { it.storeId == st.id }
                add(
                    OneUiPickerOption(
                        id = st.id,
                        label = st.name,
                        subtitle = "$count ${if (count == 1) "entry" else "entries"} · ${st.category}"
                    )
                )
            }
            if (hasCashItems) {
                val cashCount = monthItems.count { it.storeId.isBlank() }
                add(
                    OneUiPickerOption(
                        id = LedgerMath.CASH_ONLY_FILTER,
                        label = "Cash paid (No store)",
                        subtitle = "$cashCount ${if (cashCount == 1) "entry" else "entries"}"
                    )
                )
            }
        }
    }

    val selectedStoreLabel = remember(selectedStoreFilter, storeMap) {
        when (selectedStoreFilter) {
            "" -> "All stores"
            LedgerMath.CASH_ONLY_FILTER -> "Cash paid (No store)"
            else -> storeMap[selectedStoreFilter]?.name ?: "All stores"
        }
    }

    val storeFilteredItems = remember(monthItems, selectedStoreFilter) {
        when (selectedStoreFilter) {
            "" -> monthItems
            LedgerMath.CASH_ONLY_FILTER -> monthItems.filter { it.storeId.isBlank() }
            else -> monthItems.filter { it.storeId == selectedStoreFilter }
        }
    }

    val balance = remember(data.purchases, data.payments, monthKey, selectedStoreFilter) {
        LedgerMath.computeMonthlyBalance(
            monthKey = monthKey,
            purchases = data.purchases,
            payments = data.payments,
            storeIdFilter = selectedStoreFilter.ifBlank { null }
        )
    }
    val total = balance.monthSpent
    val paid = balance.monthPaid
    val remaining = balance.remainingDue

    val filtered = remember(storeFilteredItems, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) storeFilteredItems else storeFilteredItems.filter { it.productName.lowercase().contains(q) }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(
            onBack = onBack,
            trailing = {
                OneUiSecondaryButton(
                    text = "Download PDF",
                    icon = Icons.Rounded.Download,
                    onClick = { onExportMonthPdf(monthKey, selectedStoreFilter) }
                )
            }
        )

        OneUiHeader(
            title = LedgerMath.formatMonthYear(monthKey),
            subtitle = if (selectedStoreFilter.isBlank()) "Monthly purchase register" else "$selectedStoreLabel · Monthly register"
        )

        OneUiSelectorBar(
            pickerTitle = "Filter by store",
            selectedId = selectedStoreFilter,
            selectedLabel = selectedStoreLabel,
            options = storeOptions,
            onSelect = onStoreFilterChange,
            leadingLabel = "Store:"
        )

        Spacer(modifier = Modifier.height(12.dp))

        GlassCard {
            Text(
                text = if (selectedStoreFilter.isBlank()) "TOTAL PURCHASES" else "STORE PURCHASES · ${selectedStoreLabel.uppercase()}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = LedgerMath.fmtMoney(total, sym),
                style = MaterialTheme.typography.displayMedium,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Paid", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    Text(
                        text = LedgerMath.fmtMoney(paid, sym),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        color = palette.accentMint
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Remaining", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    Text(
                        text = LedgerMath.fmtMoney(remaining, sym),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        color = if (remaining > 0.0) palette.accentRed else palette.textSecondary
                    )
                }
            }
            if (balance.previousBalance > 0.005) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Includes ${LedgerMath.fmtMoney(balance.previousBalance, sym)} carried forward from earlier months",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.accentRed
                )
            } else if (balance.previousBalance < -0.005) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Includes ${LedgerMath.fmtMoney(-balance.previousBalance, sym)} advance from earlier months",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.accentMint
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OneUiTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = "Search products in ${LedgerMath.formatMonthYear(monthKey)}...",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = palette.textSecondary
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OneUiSectionHeader(title = "Purchases (${filtered.size})")
        GlassCard {
            if (filtered.isEmpty()) {
                Text(
                    text = "No matching purchases for this selection.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                filtered.forEachIndexed { idx, p ->
                    val norm = LedgerMath.computeNormalizedUnitPrice(p, data.units)
                    val storeName = storeMap[p.storeId]?.name
                    val meta = buildString {
                        append("${LedgerMath.formatPurchaseQuantity(p)} · ${LedgerMath.fmtMoney(norm.unitPrice, sym)}/${norm.baseLabel} · ${LedgerMath.formatShortDate(p.date)}")
                        if (selectedStoreFilter.isBlank()) {
                            append(if (!storeName.isNullOrBlank()) " · $storeName" else " · Cash")
                        }
                    }
                    GlassListRow(
                        showDivider = idx < filtered.lastIndex,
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
