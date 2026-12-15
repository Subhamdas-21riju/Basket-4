package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.ShoppingCartCheckout
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AccentColor
import com.example.data.model.BasketDataSnapshot
import com.example.data.model.BudgetEntity
import com.example.data.model.NoteEntity
import com.example.data.model.PaymentEntity
import com.example.data.model.ReminderEntity
import com.example.data.model.ShoppingPlanEntity
import com.example.data.model.ThemeMode
import com.example.data.model.UnitEntity
import com.example.domain.LedgerMath
import com.example.ui.components.BadgeTone
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassListRow
import com.example.ui.components.GlassSubCard
import com.example.ui.components.OneUiBadge
import com.example.ui.components.OneUiEmptyState
import com.example.ui.components.OneUiHeader
import com.example.ui.components.OneUiIconButton
import com.example.ui.components.OneUiMotion
import com.example.ui.components.OneUiPrimaryButton
import com.example.ui.components.OneUiRollingText
import com.example.ui.components.OneUiSecondaryButton
import com.example.ui.components.OneUiSectionHeader
import com.example.ui.components.OneUiSubScreenNav
import com.example.ui.theme.BasketThemeTokens
import com.example.ui.theme.accentSwatchColor

@Composable
fun PaymentRecordsScreen(
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onAddStore: () -> Unit,
    onOpenStorePayments: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(onBack = onBack)
        OneUiHeader(
            title = "Payment Records",
            subtitle = "Store-wise paid Khata entries (kept separate from purchases)"
        )

        if (data.stores.isEmpty()) {
            GlassCard {
                OneUiEmptyState(
                    icon = Icons.Rounded.CurrencyRupee,
                    title = "No stores available",
                    subtitle = "Store names come automatically from your Stores section. Add a store first to log Khata payments.",
                    action = { OneUiSecondaryButton(text = "Add store", icon = Icons.Rounded.Add, onClick = onAddStore) }
                )
            }
        } else {
            data.stores.forEach { st ->
                val pays = data.payments.filter { it.storeId == st.id }
                val totalPaid = pays.sumOf { it.amount }
                GlassCard(onClick = { onOpenStorePayments(st.id) }) {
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
                                    .background(palette.accentMintSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = palette.accentMint, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text(st.name, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                Text(
                                    "${pays.size} ${if (pays.size == 1) "payment" else "payments"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(LedgerMath.fmtMoney(totalPaid, sym), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = palette.textSecondary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun StorePaymentsDetailScreen(
    storeId: String,
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onAddPayment: (String) -> Unit,
    onEditPayment: (PaymentEntity) -> Unit,
    onDeletePayment: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    val st = data.stores.find { it.id == storeId }
    if (st == null) {
        GlassCard {
            OneUiEmptyState(
                icon = Icons.Rounded.Storefront,
                title = "Store not found",
                subtitle = "This store may have been removed.",
                action = { OneUiSecondaryButton(text = "Go Back", onClick = onBack) }
            )
        }
        return
    }
    val pays = remember(data.payments, st.id) {
        data.payments.filter { it.storeId == st.id }.sortedByDescending { it.date }
    }
    val totalPaid = remember(pays) { pays.sumOf { it.amount } }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(onBack = onBack)
        OneUiHeader(title = st.name, subtitle = "Payment history · Paid only")

        GlassCard {
            Text("TOTAL PAID", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = palette.textSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(LedgerMath.fmtMoney(totalPaid, sym), style = MaterialTheme.typography.displayMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("${pays.size} payment ${if (pays.size == 1) "record" else "records"}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }

        Spacer(modifier = Modifier.height(14.dp))
        OneUiSectionHeader(title = "All payments")
        GlassCard {
            if (pays.isEmpty()) {
                Text("No payments logged for ${st.name} yet.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            } else {
                pays.forEachIndexed { idx, pay ->
                    GlassListRow(showDivider = idx < pays.lastIndex) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(LedgerMath.formatLongDate(pay.date), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            OneUiBadge(text = "Paid", tone = BadgeTone.MINT)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(LedgerMath.fmtMoney(pay.amount, sym), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            OneUiIconButton(icon = Icons.Rounded.Edit, contentDescription = "Edit", size = 34.dp, onClick = { onEditPayment(pay) })
                            OneUiIconButton(icon = Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = palette.accentRed, size = 34.dp, onClick = { onDeletePayment(pay.id) })
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        OneUiPrimaryButton(text = "Add payment", icon = Icons.Rounded.Add, onClick = { onAddPayment(st.id) })
    }
}

@Composable
fun ShoppingPlanScreen(
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onAddPlan: () -> Unit,
    onStepQuantity: (ShoppingPlanEntity, Double) -> Unit,
    onToggleInCart: (ShoppingPlanEntity) -> Unit,
    onMarkBought: (ShoppingPlanEntity) -> Unit,
    onDeletePlanItem: (String) -> Unit,
    onCheckoutSelected: () -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol

    val totalEst = remember(data.shoppingPlan, data.purchases, data.units) {
        data.shoppingPlan.sumOf {
            LedgerMath.estimatePlanItemCost(it.productName, it.quantity, it.unit, data.purchases, data.units)
        }
    }
    val selectedItems = remember(data.shoppingPlan) { data.shoppingPlan.filter { it.inCart } }
    val selectedEst = remember(selectedItems, data.purchases, data.units) {
        selectedItems.sumOf {
            LedgerMath.estimatePlanItemCost(it.productName, it.quantity, it.unit, data.purchases, data.units)
        }
    }
    val grouped = remember(data.shoppingPlan) {
        data.shoppingPlan.groupBy { it.month.ifBlank { LedgerMath.currentMonthKey() } }.toSortedMap()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(
            onBack = onBack,
            trailing = {
                OneUiBadge(
                    text = if (selectedItems.isNotEmpty()) "${selectedItems.size} selected" else "Upcoming",
                    tone = BadgeTone.MINT
                )
            }
        )
        OneUiHeader(
            title = "Shopping Plan",
            subtitle = "Interactive basket cart & auto-estimated grocery costs"
        )

        GlassCard(modifier = Modifier.testTag("shopping_cart_summary")) {
            Text(
                text = "TOTAL ESTIMATED COST",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OneUiRollingText(
                text = LedgerMath.fmtMoney(totalEst, sym),
                style = MaterialTheme.typography.displayMedium,
                color = palette.textPrimary
            )
            Text(
                text = "Across ${data.shoppingPlan.size} planned ${if (data.shoppingPlan.size == 1) "item" else "items"} · adjust quantities live",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
            if (selectedItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Selected in cart", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        OneUiRollingText(
                            text = LedgerMath.fmtMoney(selectedEst, sym),
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.accentMint
                        )
                    }
                    OneUiSecondaryButton(
                        text = "Checkout (${selectedItems.size})",
                        icon = Icons.Rounded.ShoppingCartCheckout,
                        onClick = onCheckoutSelected,
                        modifier = Modifier.testTag("cart_checkout_button")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (grouped.isEmpty()) {
            GlassCard {
                OneUiEmptyState(
                    icon = Icons.Rounded.ShoppingBasket,
                    title = "No planned items yet",
                    subtitle = "Add future groceries and Basket will auto-estimate costs from your recorded unit prices."
                )
            }
        } else {
            grouped.forEach { (month, items) ->
                val subTotal = items.sumOf {
                    LedgerMath.estimatePlanItemCost(it.productName, it.quantity, it.unit, data.purchases, data.units)
                }
                OneUiSectionHeader(
                    title = LedgerMath.formatMonthYear(month),
                    trailingText = "${items.size} ${if (items.size == 1) "product" else "products"} · ${LedgerMath.fmtMoney(subTotal, sym)}"
                )
                GlassCard {
                    items.forEachIndexed { idx, item ->
                        val est = LedgerMath.estimatePlanItemCost(item.productName, item.quantity, item.unit, data.purchases, data.units)
                        val checkBg by animateColorAsState(
                            targetValue = if (item.inCart) palette.accentMint else Color.Transparent,
                            animationSpec = tween(180),
                            label = "cartCheckBg"
                        )
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    // Cart selection checkbox
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(checkBg)
                                            .border(
                                                width = 1.5.dp,
                                                color = if (item.inCart) palette.accentMint else palette.textMuted,
                                                shape = CircleShape
                                            )
                                            .clickable { onToggleInCart(item) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (item.inCart) {
                                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = palette.onAccent, modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.productName,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = buildString {
                                                append("${LedgerMath.formatQuantity(item.quantity)} ${item.unit}")
                                                if (item.note.isNotBlank()) append(" · ${item.note}")
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary
                                        )
                                        Text(
                                            text = if (est > 0.0) "Auto-estimated from history" else "No prior price recorded",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textMuted
                                        )
                                    }
                                }

                                Text(
                                    text = LedgerMath.fmtMoney(est, sym),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                            }

                            // Interactive Quantity Stepper + Mark Bought + Delete
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(palette.bgInput)
                                        .border(1.dp, palette.glassBorder, CircleShape)
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    OneUiIconButton(
                                        icon = Icons.Rounded.Remove,
                                        contentDescription = "Decrease quantity",
                                        size = 30.dp,
                                        onClick = { onStepQuantity(item, -1.0) }
                                    )
                                    OneUiRollingText(
                                        text = "${LedgerMath.formatQuantity(item.quantity)} ${item.unit}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textPrimary,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                    OneUiIconButton(
                                        icon = Icons.Rounded.Add,
                                        contentDescription = "Increase quantity",
                                        size = 30.dp,
                                        onClick = { onStepQuantity(item, 1.0) }
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OneUiSecondaryButton(
                                        text = "Mark Bought",
                                        onClick = { onMarkBought(item) },
                                        modifier = Modifier.height(36.dp)
                                    )
                                    OneUiIconButton(
                                        icon = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete item",
                                        tint = palette.accentRed,
                                        size = 36.dp,
                                        onClick = { onDeletePlanItem(item.id) }
                                    )
                                }
                            }

                            if (idx < items.lastIndex) {
                                HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OneUiPrimaryButton(
            text = "Add to shopping plan",
            icon = Icons.Rounded.Add,
            onClick = onAddPlan,
            modifier = Modifier.testTag("add_shopping_plan_button")
        )
    }
}

@Composable
fun NotesScreen(
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onAddNote: () -> Unit,
    onEditNote: (NoteEntity) -> Unit
) {
    val palette = BasketThemeTokens.palette
    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(
            onBack = onBack,
            trailing = { OneUiIconButton(icon = Icons.Rounded.Add, contentDescription = "Add note", onClick = onAddNote) }
        )
        OneUiHeader(
            title = "Notes",
            subtitle = "${data.notes.size} ${if (data.notes.size == 1) "note" else "notes"}"
        )
        if (data.notes.isEmpty()) {
            GlassCard {
                OneUiEmptyState(
                    icon = Icons.Rounded.Description,
                    title = "No notes yet",
                    subtitle = "Save shopping reminders, store comparisons, or household lists."
                )
            }
        } else {
            data.notes.forEach { n ->
                GlassCard(onClick = { onEditNote(n) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(n.title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp), color = palette.textPrimary, modifier = Modifier.weight(1f))
                        Text(LedgerMath.formatShortDate(n.updatedAt.ifBlank { n.date }), style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(n.body, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun BudgetsScreen(
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onAddBudget: () -> Unit,
    onEditBudget: (BudgetEntity) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    val curYM = remember { LedgerMath.currentMonthKey() }
    val monthSpent = remember(data.purchases, curYM) {
        data.purchases.filter { it.date.startsWith(curYM) }.sumOf { it.amount }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(
            onBack = onBack,
            trailing = { OneUiIconButton(icon = Icons.Rounded.Add, contentDescription = "Add budget", onClick = onAddBudget) }
        )
        OneUiHeader(
            title = "Budgets",
            subtitle = "Automatic spending tracking from saved purchases"
        )
        if (data.budgets.isEmpty()) {
            GlassCard {
                OneUiEmptyState(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "No budgets configured",
                    subtitle = "Tap + to set a monthly or category spending limit."
                )
            }
        } else {
            data.budgets.forEach { b ->
                val spent = if (b.categoryId.isBlank()) {
                    monthSpent
                } else {
                    val catProdNames = data.products.filter { it.categoryId == b.categoryId }.map { it.name.lowercase() }.toSet()
                    data.purchases.filter {
                        it.date.startsWith(curYM) && (it.categoryId == b.categoryId || catProdNames.contains(it.productName.lowercase()))
                    }.sumOf { it.amount }
                }
                val remaining = b.amount - spent
                val isOver = remaining < 0.0
                val targetProgress = if (b.amount > 0.0) (spent / b.amount).toFloat().coerceIn(0f, 1f) else 0f
                val progress by animateFloatAsState(
                    targetValue = targetProgress,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
                    label = "budgetProgress_${b.id}"
                )

                GlassCard(onClick = { onEditBudget(b) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(b.name, style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp), color = palette.textPrimary)
                        OneUiBadge(text = b.period, tone = BadgeTone.NEUTRAL)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(LedgerMath.fmtMoney(b.amount, sym), style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Spent ${LedgerMath.fmtMoney(spent, sym)}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        Text(
                            text = if (isOver) "Over by ${LedgerMath.fmtMoney(-remaining, sym)}" else "Remaining ${LedgerMath.fmtMoney(remaining, sym)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isOver) palette.accentRed else palette.accentMint
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(palette.bgInput)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress)
                                .clip(CircleShape)
                                .background(if (isOver) palette.accentRed else palette.accentMint)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun PriceWatchScreen(
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onAddWatch: () -> Unit,
    onDeleteWatch: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(
            onBack = onBack,
            trailing = { OneUiIconButton(icon = Icons.Rounded.Add, contentDescription = "Add price watch", onClick = onAddWatch) }
        )
        OneUiHeader(
            title = "Price Watch",
            subtitle = "Track unit prices of products you buy regularly"
        )
        if (data.priceWatch.isEmpty()) {
            GlassCard {
                OneUiEmptyState(
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    title = "Price Watch is empty",
                    subtitle = "Select products you buy regularly to monitor unit price drops and hikes automatically."
                )
            }
        } else {
            data.priceWatch.forEach { w ->
                val prod = data.products.find { it.id == w.productId }
                val name = prod?.name ?: w.productName.ifBlank { "Product" }
                val st = data.stores.find { it.id == w.storeId }
                var list = LedgerMath.getProductPurchases(name, data.purchases)
                if (st != null) list = list.filter { it.storeId == st.id }

                var badgeText = "No purchases yet"
                var badgeTone = BadgeTone.NEUTRAL
                var prevText = "—"
                var latText = "—"

                if (list.size == 1) {
                    val n1 = LedgerMath.computeNormalizedUnitPrice(list[0].amount, list[0].quantity, list[0].unit, data.units)
                    latText = "${LedgerMath.fmtMoney(n1.unitPrice, sym)}/${n1.baseLabel}"
                    badgeText = "Baseline recorded"
                } else if (list.size >= 2) {
                    val nLat = LedgerMath.computeNormalizedUnitPrice(list.last().amount, list.last().quantity, list.last().unit, data.units)
                    val nPrev = LedgerMath.computeNormalizedUnitPrice(list[list.size - 2].amount, list[list.size - 2].quantity, list[list.size - 2].unit, data.units)
                    prevText = "${LedgerMath.fmtMoney(nPrev.unitPrice, sym)}/${nPrev.baseLabel}"
                    latText = "${LedgerMath.fmtMoney(nLat.unitPrice, sym)}/${nLat.baseLabel}"
                    val diff = nLat.unitPrice - nPrev.unitPrice
                    when {
                        diff < -0.005 -> {
                            badgeText = "Price lower"
                            badgeTone = BadgeTone.MINT
                        }
                        diff > 0.005 -> {
                            badgeText = "Price higher"
                            badgeTone = BadgeTone.RED
                        }
                        else -> badgeText = "No change"
                    }
                }

                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(name, style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp), color = palette.textPrimary)
                            if (st != null) {
                                Text(st.name, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OneUiBadge(text = badgeText, tone = badgeTone)
                            OneUiIconButton(icon = Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = palette.accentRed, size = 34.dp, onClick = { onDeleteWatch(w.id) })
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Previous price", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            Text(prevText, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        }
                        Text("→", style = MaterialTheme.typography.titleLarge, color = palette.textSecondary)
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Latest price", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            Text(latText, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun RemindersScreen(
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onAddReminder: () -> Unit,
    onToggleReminder: (ReminderEntity) -> Unit,
    onEditReminder: (ReminderEntity) -> Unit,
    onDeleteReminder: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val upcoming = remember(data.reminders) { data.reminders.filter { !it.completed } }
    val completed = remember(data.reminders) { data.reminders.filter { it.completed } }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(
            onBack = onBack,
            trailing = { OneUiIconButton(icon = Icons.Rounded.Add, contentDescription = "Add reminder", onClick = onAddReminder) }
        )
        OneUiHeader(title = "Reminders", subtitle = "Payment and shopping alerts")

        OneUiSectionHeader(title = "Upcoming reminders (${upcoming.size})")
        if (upcoming.isEmpty()) {
            GlassCard {
                OneUiEmptyState(
                    icon = Icons.Rounded.Notifications,
                    title = "No upcoming reminders",
                    subtitle = "Tap + to create a payment or shopping reminder."
                )
            }
        } else {
            upcoming.forEach { r ->
                ReminderCard(r, onToggleReminder, onEditReminder, onDeleteReminder)
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        if (completed.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            OneUiSectionHeader(title = "Completed (${completed.size})")
            completed.forEach { r ->
                ReminderCard(r, onToggleReminder, onEditReminder, onDeleteReminder)
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun ReminderCard(
    reminder: ReminderEntity,
    onToggle: (ReminderEntity) -> Unit,
    onEdit: (ReminderEntity) -> Unit,
    onDelete: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    GlassCard(onClick = { onToggle(reminder) }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (reminder.completed) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (reminder.completed) palette.textSecondary else palette.textPrimary
                )
                if (reminder.note.isNotBlank()) {
                    Text(reminder.note, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = buildString {
                        append(LedgerMath.formatShortDate(reminder.date))
                        if (reminder.time.isNotBlank()) append(" · ${reminder.time}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OneUiIconButton(
                    icon = Icons.Rounded.Check,
                    contentDescription = "Toggle complete",
                    tint = if (reminder.completed) palette.accentMint else palette.textSecondary,
                    size = 34.dp,
                    onClick = { onToggle(reminder) }
                )
                OneUiIconButton(icon = Icons.Rounded.Edit, contentDescription = "Edit", size = 34.dp, onClick = { onEdit(reminder) })
                OneUiIconButton(icon = Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = palette.accentRed, size = 34.dp, onClick = { onDelete(reminder.id) })
            }
        }
    }
}

@Composable
fun SettingsScreen(
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onSetTheme: (ThemeMode) -> Unit,
    onSetAccentColor: (AccentColor) -> Unit,
    onOpenExport: () -> Unit,
    onTriggerImport: () -> Unit,
    onOpenClearData: () -> Unit,
    onOpenUnits: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenAboutApp: () -> Unit
) {
    val palette = BasketThemeTokens.palette
    val haptic = LocalHapticFeedback.current
    val themeMode = data.settings.themeMode
    val selectedAccent = data.settings.accentColor

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(onBack = onBack)
        OneUiHeader(
            title = "Settings",
            subtitle = "Appearance, accent colors and data management"
        )

        OneUiSectionHeader(title = "Preferences")
        GlassCard {
            Text("Appearance", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
            Text("Follows system theme or locks Dark / Light mode", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            Spacer(modifier = Modifier.height(10.dp))

            // One UI Segmented Theme Control
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(palette.bgInput)
                    .border(1.dp, palette.glassBorder, CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    ThemeMode.SYSTEM to "System",
                    ThemeMode.DARK to "Dark",
                    ThemeMode.LIGHT to "Light"
                ).forEach { (mode, label) ->
                    val active = themeMode == mode
                    val bg by animateColorAsState(
                        targetValue = if (active) palette.accentMint else Color.Transparent,
                        animationSpec = tween(200),
                        label = "segBg_${mode.name}"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_mode_${mode.key}")
                            .clip(CircleShape)
                            .background(bg)
                            .clickable { onSetTheme(mode) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) palette.onAccent else palette.textSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // Accent Color Theme Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Accent color",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Change buttons, highlights, and glass glow",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
                OneUiBadge(text = selectedAccent.label, tone = BadgeTone.MINT)
            }
            Spacer(modifier = Modifier.height(12.dp))

            val colorAccents = listOf(
                AccentColor.MINT,
                AccentColor.RED,
                AccentColor.YELLOW,
                AccentColor.BLUE,
                AccentColor.PURPLE,
                AccentColor.STONE_BEIGE
            )
            colorAccents.chunked(3).forEachIndexed { rowIdx, rowAccents ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowAccents.forEach { accent ->
                        val isSelected = selectedAccent == accent
                        val swatch = accentSwatchColor(accent)
                        val scale by animateFloatAsState(
                            targetValue = if (isSelected) 1.02f else 1f,
                            animationSpec = OneUiMotion.SpringSnappy,
                            label = "accentScale_${accent.key}"
                        )
                        val pillBg by animateColorAsState(
                            targetValue = if (isSelected) swatch.copy(alpha = if (palette.isDark) 0.22f else 0.16f) else palette.bgInput,
                            animationSpec = tween(180),
                            label = "accentBg_${accent.key}"
                        )
                        val pillBorder by animateColorAsState(
                            targetValue = if (isSelected) swatch else palette.glassBorder,
                            animationSpec = tween(180),
                            label = "accentBorder_${accent.key}"
                        )
                        val checkTint = if (accent == AccentColor.YELLOW || accent == AccentColor.STONE_BEIGE) {
                            Color(0xFF1A1610)
                        } else {
                            Color.White
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("accent_color_${accent.key}")
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .clip(RoundedCornerShape(16.dp))
                                .background(pillBg)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = pillBorder,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSetAccentColor(accent)
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = checkTint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = accent.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                color = if (isSelected) palette.textPrimary else palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (rowIdx == 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dedicated sleek Black & White monochrome theme card
            run {
                val isMono = selectedAccent == AccentColor.MONOCHROME
                val monoScale by animateFloatAsState(
                    targetValue = if (isMono) 1.015f else 1f,
                    animationSpec = OneUiMotion.SpringSnappy,
                    label = "accentScale_mono"
                )
                val monoBg by animateColorAsState(
                    targetValue = if (isMono) {
                        if (palette.isDark) Color(0x24FFFFFF) else Color(0x16141414)
                    } else palette.bgInput,
                    animationSpec = tween(180),
                    label = "accentBg_mono"
                )
                val monoBorder by animateColorAsState(
                    targetValue = if (isMono) {
                        if (palette.isDark) Color.White else Color(0xFF141414)
                    } else palette.glassBorder,
                    animationSpec = tween(180),
                    label = "accentBorder_mono"
                )
                val splitBrush = remember {
                    Brush.horizontalGradient(
                        0.0f to Color(0xFF111111),
                        0.49f to Color(0xFF111111),
                        0.51f to Color(0xFFFFFFFF),
                        1.0f to Color(0xFFFFFFFF)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("accent_color_monochrome")
                        .graphicsLayer {
                            scaleX = monoScale
                            scaleY = monoScale
                        }
                        .clip(RoundedCornerShape(16.dp))
                        .background(monoBg)
                        .border(
                            width = if (isMono) 1.5.dp else 1.dp,
                            color = monoBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSetAccentColor(AccentColor.MONOCHROME)
                        }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(splitBrush)
                                .border(
                                    width = 1.5.dp,
                                    color = if (palette.isDark) Color.White.copy(alpha = 0.65f) else Color(0x55141414),
                                    shape = CircleShape
                                )
                        )
                        Column {
                            Text(
                                text = "Black & White",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Pure minimal monochrome glass",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                    if (isMono) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(palette.accentMint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = palette.onAccent,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
            GlassListRow(showDivider = false) {
                Column {
                    Text("Currency & Format", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                    Text("Indian Rupee (INR ${data.settings.currencySymbol})", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
                OneUiBadge(text = "INR ${data.settings.currencySymbol}", tone = BadgeTone.MINT)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        OneUiSectionHeader(title = "Data management")
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassSubCard(modifier = Modifier.weight(1f), onClick = onOpenExport) {
                    Icon(Icons.Rounded.Download, contentDescription = null, tint = palette.accentMint, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Export Data", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                    Text("JSON backup & CSV", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
                GlassSubCard(modifier = Modifier.weight(1f), onClick = onTriggerImport) {
                    Icon(Icons.Rounded.Upload, contentDescription = null, tint = palette.accentMint, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Import File", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                    Text("Restore JSON or CSV", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
            GlassListRow(showDivider = false, onClick = onOpenClearData) {
                Column {
                    Text("Manage Data", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.accentRed)
                    Text("Clear all records and reset Basket", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = palette.accentRed)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        OneUiSectionHeader(title = "Customization")
        GlassCard {
            GlassListRow(onClick = onOpenUnits) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Units & Measurements", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                    Text(
                        data.units.joinToString(", ") { it.symbol },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = palette.textSecondary)
            }
            GlassListRow(showDivider = false, onClick = onOpenCategories) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Product Categories", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                    Text("${data.categories.size} configured categories", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = palette.textSecondary)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        OneUiSectionHeader(title = "About")
        GlassCard(
            modifier = Modifier.testTag("settings_about_app"),
            onClick = onOpenAboutApp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_basket_logo),
                        contentDescription = stringResource(id = R.string.cd_basket_logo),
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("About App", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text("All features, user manual & GitHub", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Open About App",
                    tint = palette.textSecondary
                )
            }
        }
    }
}

@Composable
fun UnitsScreen(
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onAddUnit: () -> Unit,
    onEditUnit: (UnitEntity) -> Unit,
    onDeleteUnit: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(
            onBack = onBack,
            trailing = { OneUiIconButton(icon = Icons.Rounded.Add, contentDescription = "Add unit", onClick = onAddUnit) }
        )
        OneUiHeader(
            title = "Units & Measurements",
            subtitle = "Synced across Add Purchase, Products & Shopping Plan"
        )
        GlassCard {
            data.units.forEachIndexed { idx, u ->
                GlassListRow(showDivider = idx < data.units.lastIndex) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${u.symbol} (${u.name})", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                        Text("Normalized rate: per ${u.baseLabel}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OneUiIconButton(icon = Icons.Rounded.Edit, contentDescription = "Edit", size = 34.dp, onClick = { onEditUnit(u) })
                        OneUiIconButton(icon = Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = palette.accentRed, size = 34.dp, onClick = { onDeleteUnit(u.id) })
                    }
                }
            }
        }
    }
}
