package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BasketDataSnapshot
import com.example.domain.LedgerMath
import com.example.ui.components.BadgeTone
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassListRow
import com.example.ui.components.GlassSubCard
import com.example.ui.components.OneUiBadge
import com.example.ui.components.OneUiHeader
import com.example.ui.components.OneUiPickerOption
import com.example.ui.components.OneUiSelectorBar
import com.example.ui.components.OneUiSubScreenNav
import com.example.ui.theme.BasketThemeTokens
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

private data class StoreExpenseSlice(
    val id: String,
    val name: String,
    val amount: Double,
    val sharePercent: Double,
    val color: Color
)

@Composable
fun AnalysisTabScreen(
    data: BasketDataSnapshot,
    selectedProduct: String,
    onSelectProduct: (String) -> Unit,
    onOpenMonth: (String) -> Unit,
    onOpenProductByName: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    val curYM = remember { LedgerMath.currentMonthKey() }
    val groups = remember(data.purchases) { LedgerMath.groupPurchasesByMonth(data.purchases) }
    val totalSpending = remember(data.purchases) { data.purchases.sumOf { it.amount } }
    val monthlyAvg = if (groups.isNotEmpty()) totalSpending / groups.size else 0.0
    val highestMonth = groups.maxOfOrNull { it.total } ?: 0.0

    val allMonthsChrono = remember(groups) { groups.reversed() }
    val spansMultiYear = remember(allMonthsChrono) {
        allMonthsChrono.map { it.year }.distinct().size > 1
    }
    val maxBar = remember(allMonthsChrono) { max(allMonthsChrono.maxOfOrNull { it.total } ?: 1.0, 1.0) }

    val curGroup = groups.getOrNull(0)
    val prevGroup = groups.getOrNull(1)
    val monthDiff = if (curGroup != null && prevGroup != null) curGroup.total - prevGroup.total else 0.0

    val allProductNames = remember(data.products, data.purchases) {
        (data.products.map { it.name.trim() } + data.purchases.map { it.productName.trim() })
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
    }

    val productsWithHistory = remember(allProductNames, data.purchases) {
        allProductNames.filter { LedgerMath.getProductPurchases(it, data.purchases).isNotEmpty() }
    }

    val effectiveProduct = when {
        selectedProduct.isNotBlank() && productsWithHistory.any { it.equals(selectedProduct, ignoreCase = true) } ->
            productsWithHistory.first { it.equals(selectedProduct, ignoreCase = true) }
        productsWithHistory.isNotEmpty() -> productsWithHistory.first()
        else -> ""
    }

    var barsAppeared by remember { mutableStateOf(false) }
    val barScrollState = rememberScrollState()
    LaunchedEffect(allMonthsChrono.size) {
        barsAppeared = true
        if (barScrollState.maxValue > 0) {
            barScrollState.scrollTo(barScrollState.maxValue)
        }
    }

    var storeDonutPeriod by remember { mutableStateOf("total") }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiHeader(
            title = "Analysis",
            subtitle = "Unit-price inflation & household ledger insights"
        )

        // PANEL 1: Financial Overview
        GlassCard {
            Text(
                text = "TOTAL HOUSEHOLD SPENDING",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = LedgerMath.fmtMoney(totalSpending, sym),
                style = MaterialTheme.typography.displayMedium,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Monthly average", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = LedgerMath.fmtMoney(monthlyAvg.roundToInt().toDouble(), sym),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        color = palette.textPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Highest spending", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = LedgerMath.fmtMoney(highestMonth, sym),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        color = palette.textPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // PANEL 2: Swipe-Scrollable Monthly Spending Bar Graph (6 months visible in frame)
        GlassCard(modifier = Modifier.testTag("analysis_monthly_spending_card")) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Monthly spending",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = if (allMonthsChrono.size > 6) {
                            "Swipe horizontally · ${allMonthsChrono.size} months recorded"
                        } else {
                            "Recorded household expenditure across months"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            if (allMonthsChrono.isEmpty()) {
                Text(
                    text = "Add purchases across months to populate your spending bar chart.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(vertical = 14.dp)
                )
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val gap = 8.dp
                    val visibleSlots = 6
                    val slotWidth = ((maxWidth - gap * (visibleSlots - 1)) / visibleSlots).coerceAtLeast(36.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(178.dp)
                            .horizontalScroll(barScrollState),
                        horizontalArrangement = Arrangement.spacedBy(gap),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        allMonthsChrono.forEach { g ->
                            val targetFraction = (g.total / maxBar).toFloat().coerceIn(0.08f, 1f)
                            val animatedFraction by animateFloatAsState(
                                targetValue = if (barsAppeared) targetFraction else 0.05f,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = 240f),
                                label = "barHeight_${g.monthKey}"
                            )
                            val isCurrent = g.monthKey == curYM
                            Column(
                                modifier = Modifier
                                    .width(slotWidth)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenMonth(g.monthKey) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Text(
                                    text = LedgerMath.fmtMoney(g.total, sym),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = if (isCurrent) palette.accentMint else palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.74f)
                                        .weight(1f),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(animatedFraction)
                                            .clip(
                                                RoundedCornerShape(
                                                    topStart = 11.dp,
                                                    topEnd = 11.dp,
                                                    bottomStart = 5.dp,
                                                    bottomEnd = 5.dp
                                                )
                                            )
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(palette.accentMint, palette.accentMintStrong)
                                                )
                                            )
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (spansMultiYear) {
                                        LedgerMath.formatShortMonthYear(g.monthKey)
                                    } else {
                                        LedgerMath.formatShortMonth(g.monthKey)
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = if (spansMultiYear) 9.5.sp else 11.sp,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isCurrent) palette.textPrimary else palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // PANEL 3: Monthly Comparison
        GlassCard {
            Text(
                text = "Monthly comparison",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (curGroup != null && prevGroup != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassSubCard(modifier = Modifier.weight(1f)) {
                        Text(text = "Previous month", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        Text(
                            text = LedgerMath.formatMonthYear(prevGroup.monthKey),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = LedgerMath.fmtMoney(prevGroup.total, sym),
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                    }
                    GlassSubCard(modifier = Modifier.weight(1f)) {
                        Text(text = "Current month", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        Text(
                            text = LedgerMath.formatMonthYear(curGroup.monthKey),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = LedgerMath.fmtMoney(curGroup.total, sym),
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = LedgerMath.fmtDelta(monthDiff, sym),
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (monthDiff > 0) palette.accentRed else palette.accentMint
                )
                Text(
                    text = "Total spending difference between months",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
            } else {
                Text(
                    text = "Record purchases across at least two months to compare monthly totals.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            Text(
                text = "Analytical rules applied:",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            listOf(
                "• Compares normalized unit prices (including net weight/volume for packets & cartons).",
                "• New products without prior history are never flagged as price increases.",
                "• Separates unit price inflation from quantity or basket size changes."
            ).forEach { rule ->
                Text(
                    text = rule,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // PANEL 4: Product Price History Chart (4th panel per user request)
        GlassCard(modifier = Modifier.testTag("analysis_price_history_card")) {
            Text(text = "Product price history", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Text(
                text = "Normalized unit-price trend over time",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            PriceHistoryChartBlock(
                selectedName = effectiveProduct,
                productNames = productsWithHistory,
                data = data,
                hideSelector = false,
                onSelectProduct = onSelectProduct
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // PANEL 5: Store Expenses Donut Chart (5th panel per user request)
        StoreExpensesDonutPanel(
            data = data,
            selectedPeriod = storeDonutPeriod,
            onSelectPeriod = { storeDonutPeriod = it }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // PANEL 6: Product Price Changes
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Product price changes", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Text(text = "Unit rate delta", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            val recordedComparisons = allProductNames.mapNotNull { name ->
                val c = LedgerMath.getProductUnitComparison(name, data.purchases, data.units)
                if (c.latestPurchase != null) name to c else null
            }
            if (recordedComparisons.isEmpty()) {
                Text(text = "No products recorded yet.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            } else {
                recordedComparisons.forEachIndexed { idx, (name, comp) ->
                    GlassSubCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenProductByName(name) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            if (!comp.hasHistory) {
                                OneUiBadge(text = "Insufficient historical data", tone = BadgeTone.NEUTRAL)
                            } else {
                                val tone = when {
                                    comp.diff > 0.0 -> BadgeTone.RED
                                    comp.diff < 0.0 -> BadgeTone.MINT
                                    else -> BadgeTone.NEUTRAL
                                }
                                val txt = if (abs(comp.diff) < 0.01) "No change" else "${LedgerMath.fmtDelta(comp.diff, sym)}/${comp.baseLabel}"
                                OneUiBadge(text = txt, tone = tone)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        if (!comp.hasHistory) {
                            Text(
                                text = "Latest unit rate: ${LedgerMath.fmtMoney(comp.latest ?: 0.0, sym)}/${comp.baseLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        } else {
                            Text(
                                text = "${LedgerMath.fmtMoney(comp.previous ?: 0.0, sym)}/${comp.baseLabel} → ${LedgerMath.fmtMoney(comp.latest ?: 0.0, sym)}/${comp.baseLabel}",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Normalized unit price comparison",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                    if (idx < recordedComparisons.lastIndex) {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreExpensesDonutPanel(
    data: BasketDataSnapshot,
    selectedPeriod: String,
    onSelectPeriod: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    val curYM = remember { LedgerMath.currentMonthKey() }
    val storeMap = remember(data.stores) { data.stores.associateBy { it.id } }

    val previousMonthKeys = remember(data.purchases, curYM) {
        data.purchases
            .mapNotNull { it.date.takeIf { d -> d.length >= 7 }?.take(7) }
            .filter { it < curYM }
            .distinct()
            .sortedDescending()
    }

    val periodOptions = remember(curYM, previousMonthKeys) {
        buildList {
            add(OneUiPickerOption("total", "Total", "All recorded purchases"))
            add(OneUiPickerOption("this_month", "This month", LedgerMath.formatMonthYear(curYM)))
            add(OneUiPickerOption("previous_months", "Previous months", "All months before ${LedgerMath.formatMonthYear(curYM)}"))
            previousMonthKeys.forEach { ym ->
                add(OneUiPickerOption("month:$ym", LedgerMath.formatMonthYear(ym), "Specific previous month"))
            }
        }
    }

    val selectedPeriodLabel = remember(selectedPeriod, periodOptions) {
        periodOptions.find { it.id == selectedPeriod }?.label ?: "Total"
    }

    val periodPurchases = remember(data.purchases, selectedPeriod, curYM) {
        when {
            selectedPeriod == "total" -> data.purchases
            selectedPeriod == "this_month" -> data.purchases.filter { it.date.startsWith(curYM) }
            selectedPeriod == "previous_months" -> data.purchases.filter { it.date.length >= 7 && it.date.take(7) < curYM }
            selectedPeriod.startsWith("month:") -> {
                val ym = selectedPeriod.removePrefix("month:")
                data.purchases.filter { it.date.startsWith(ym) }
            }
            else -> data.purchases
        }
    }

    val sliceColors = remember(palette) {
        listOf(
            palette.accentMint,
            Color(0xFF3B82F6),
            Color(0xFFF59E0B),
            Color(0xFF8B5CF6),
            Color(0xFFEF4444),
            Color(0xFF14B8A6),
            Color(0xFFEC4899),
            Color(0xFFA3866A)
        )
    }

    val totalAmount = remember(periodPurchases) { periodPurchases.sumOf { it.amount } }
    val slices = remember(periodPurchases, storeMap, sliceColors, totalAmount) {
        if (totalAmount <= 0.0) emptyList()
        else {
            val grouped = periodPurchases.groupBy { it.storeId.ifBlank { LedgerMath.CASH_ONLY_FILTER } }
            grouped.entries
                .map { (id, items) ->
                    val amt = items.sumOf { it.amount }
                    val label = if (id == LedgerMath.CASH_ONLY_FILTER) {
                        "Cash paid (No store)"
                    } else {
                        storeMap[id]?.name ?: "Unknown store"
                    }
                    Triple(id, label, amt)
                }
                .filter { it.third > 0.0 }
                .sortedByDescending { it.third }
                .mapIndexed { idx, (id, label, amt) ->
                    StoreExpenseSlice(
                        id = id,
                        name = label,
                        amount = amt,
                        sharePercent = (amt / totalAmount) * 100.0,
                        color = sliceColors[idx % sliceColors.size]
                    )
                }
        }
    }

    var donutAppeared by remember { mutableStateOf(false) }
    LaunchedEffect(selectedPeriod, slices.size) { donutAppeared = true }
    val sweepProgress by animateFloatAsState(
        targetValue = if (donutAppeared) 1f else 0.05f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 200f),
        label = "storeDonutSweep"
    )

    GlassCard(modifier = Modifier.testTag("analysis_store_donut_card")) {
        Text(
            text = "Store expenses",
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary
        )
        Text(
            text = "Spending distribution across your stores",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        OneUiSelectorBar(
            pickerTitle = "Store expenses period",
            selectedId = selectedPeriod,
            selectedLabel = selectedPeriodLabel,
            options = periodOptions,
            onSelect = onSelectPeriod,
            leadingLabel = "Period:",
            modifier = Modifier.testTag("store_donut_period_selector")
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (slices.isEmpty()) {
            Text(
                text = "No store expenses recorded for $selectedPeriodLabel.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = palette.glassBorder
                Canvas(modifier = Modifier.size(180.dp)) {
                    val strokePx = 28.dp.toPx()
                    val inset = strokePx / 2f
                    val arcSize = Size(size.width - strokePx, size.height - strokePx)
                    val topLeft = Offset(inset, inset)

                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx)
                    )

                    val gapDeg = if (slices.size > 1) 2.5f else 0f
                    var startAngle = -90f
                    slices.forEach { slice ->
                        val rawSweep = ((slice.amount / totalAmount) * 360.0).toFloat() * sweepProgress
                        val sweep = (rawSweep - gapDeg).coerceAtLeast(1.5f)
                        drawArc(
                            color = slice.color,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                        )
                        startAngle += rawSweep
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(114.dp)
                ) {
                    Text(
                        text = selectedPeriodLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = LedgerMath.fmtMoney(totalAmount, sym),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                slices.forEach { slice ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(slice.color)
                            )
                            Text(
                                text = slice.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${slice.sharePercent.roundToInt()}% · ${LedgerMath.fmtMoney(slice.amount, sym)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PriceHistoryChartBlock(
    selectedName: String,
    productNames: List<String>,
    data: BasketDataSnapshot,
    hideSelector: Boolean,
    onSelectProduct: (String) -> Unit = {}
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol

    if (selectedName.isBlank() || productNames.isEmpty()) {
        Text(
            text = "No purchase history available to plot yet.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            modifier = Modifier.padding(vertical = 10.dp)
        )
        return
    }

    val purchases = remember(selectedName, data.purchases) {
        LedgerMath.getProductPurchases(selectedName, data.purchases)
    }
    if (purchases.isEmpty()) {
        Text(
            text = "No purchase records for $selectedName.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            modifier = Modifier.padding(vertical = 10.dp)
        )
        return
    }

    val points = remember(purchases, data.units) {
        purchases.map { p ->
            val norm = LedgerMath.computeNormalizedUnitPrice(p, data.units)
            Triple(p.date, norm.unitPrice, norm.baseLabel)
        }
    }
    val baseLabel = points.last().third
    val minVal = points.minOf { it.second }
    val maxVal = points.maxOf { it.second }
    val latestVal = points.last().second

    val productOptions = remember(productNames) {
        productNames.map { OneUiPickerOption(id = it, label = it) }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (!hideSelector) {
            OneUiSelectorBar(
                pickerTitle = "Select product",
                selectedId = selectedName,
                selectedLabel = selectedName,
                options = productOptions,
                onSelect = onSelectProduct,
                leadingLabel = "Product:",
                modifier = Modifier.testTag("price_history_product_selector")
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        GlassSubCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedName,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Price per $baseLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
                Text(
                    text = "${LedgerMath.fmtMoney(latestVal, sym)}/$baseLabel",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.accentMint
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val mintColor = palette.accentMint
            val borderColor = palette.glassBorder
            val dotStrokeColor = palette.bgTop

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                val w = size.width
                val h = size.height
                val padX = 18.dp.toPx()
                val topY = 14.dp.toPx()
                val bottomY = h - 14.dp.toPx()

                drawLine(
                    color = borderColor,
                    start = Offset(padX, topY),
                    end = Offset(w - padX, topY),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                )
                drawLine(
                    color = borderColor,
                    start = Offset(padX, bottomY),
                    end = Offset(w - padX, bottomY),
                    strokeWidth = 1.dp.toPx()
                )

                val padVal = max((maxVal - minVal) * 0.25, 2.0)
                val yLow = max(0.0, minVal - padVal)
                val yHigh = maxVal + padVal

                val coords = points.mapIndexed { idx, (_, value, _) ->
                    val x = if (points.size == 1) w / 2f else padX + (idx.toFloat() / (points.size - 1)) * (w - padX * 2f)
                    val ratio = if (yHigh == yLow) 0.5f else ((value - yLow) / (yHigh - yLow)).toFloat()
                    val y = bottomY - ratio * (bottomY - topY)
                    Offset(x, y)
                }

                if (coords.size > 1) {
                    val linePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        coords.drop(1).forEach { pt -> lineTo(pt.x, pt.y) }
                    }
                    val areaPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, bottomY)
                        lineTo(coords.first().x, bottomY)
                        close()
                    }
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(mintColor.copy(alpha = 0.28f), Color.Transparent),
                            startY = topY,
                            endY = bottomY
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = mintColor,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                coords.forEach { pt ->
                    drawCircle(
                        color = dotStrokeColor,
                        radius = 6.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = mintColor,
                        radius = 4.2.dp.toPx(),
                        center = pt
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = LedgerMath.formatShortDate(points.first().first),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
                Text(
                    text = LedgerMath.formatShortDate(points.last().first),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Lowest recorded", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    Text(
                        text = "${LedgerMath.fmtMoney(minVal, sym)}/$baseLabel",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Highest recorded", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    Text(
                        text = "${LedgerMath.fmtMoney(maxVal, sym)}/$baseLabel",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun AllPriceChangesScreen(
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onOpenProductByName: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    val rows = remember(data.purchases, data.units) {
        data.purchases
            .map { it.productName.trim() }
            .distinctBy { it.lowercase() }
            .map { name -> name to LedgerMath.getProductUnitComparison(name, data.purchases, data.units) }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(onBack = onBack)
        OneUiHeader(
            title = "Price changes",
            subtitle = "Unit-price shifts across all recorded items"
        )
        GlassCard {
            if (rows.isEmpty()) {
                Text(
                    text = "No purchase history yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                rows.forEachIndexed { idx, (name, comp) ->
                    GlassListRow(
                        showDivider = idx < rows.lastIndex,
                        onClick = { onOpenProductByName(name) }
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = if (!comp.hasHistory) {
                                    "Insufficient historical data"
                                } else {
                                    "${LedgerMath.fmtMoney(comp.previous ?: 0.0, sym)}/${comp.baseLabel} → ${LedgerMath.fmtMoney(comp.latest ?: 0.0, sym)}/${comp.baseLabel}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (!comp.hasHistory) {
                            OneUiBadge(
                                text = "${LedgerMath.fmtMoney(comp.latest ?: 0.0, sym)}/${comp.baseLabel}",
                                tone = BadgeTone.NEUTRAL
                            )
                        } else {
                            val tone = when {
                                comp.diff > 0.0 -> BadgeTone.RED
                                comp.diff < 0.0 -> BadgeTone.MINT
                                else -> BadgeTone.NEUTRAL
                            }
                            val txt = if (abs(comp.diff) < 0.01) "No change" else "${LedgerMath.fmtDelta(comp.diff, sym)}/${comp.baseLabel}"
                            OneUiBadge(text = txt, tone = tone)
                        }
                    }
                }
            }
        }
    }
}
