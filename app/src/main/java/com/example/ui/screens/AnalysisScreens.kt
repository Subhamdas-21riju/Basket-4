package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.components.OneUiSubScreenNav
import com.example.ui.theme.BasketThemeTokens
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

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
    val groups = remember(data.purchases) { LedgerMath.groupPurchasesByMonth(data.purchases) }
    val totalSpending = remember(data.purchases) { data.purchases.sumOf { it.amount } }
    val monthlyAvg = if (groups.isNotEmpty()) totalSpending / groups.size else 0.0
    val highestMonth = groups.maxOfOrNull { it.total } ?: 0.0

    val lastSix = remember(groups) { groups.take(6).reversed() }
    val maxBar = remember(lastSix) { max(lastSix.maxOfOrNull { it.total } ?: 1.0, 1.0) }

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
    LaunchedEffect(lastSix) { barsAppeared = true }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiHeader(
            title = "Analysis",
            subtitle = "Unit-price inflation & household ledger insights"
        )

        // Financial Overview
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

        // Monthly Spending Animated Bar Chart
        GlassCard {
            Text(
                text = "Monthly spending",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
            Text(
                text = "Recorded household expenditure across months",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))
            if (lastSix.isEmpty()) {
                Text(
                    text = "Add purchases across months to populate your spending bar chart.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(vertical = 14.dp)
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    lastSix.forEach { g ->
                        val targetFraction = (g.total / maxBar).toFloat().coerceIn(0.08f, 1f)
                        val animatedFraction by animateFloatAsState(
                            targetValue = if (barsAppeared) targetFraction else 0.05f,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 240f),
                            label = "barHeight_${g.monthKey}"
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenMonth(g.monthKey) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                text = LedgerMath.fmtMoney(g.total, sym),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .weight(1f),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(animatedFraction)
                                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(palette.accentMint, palette.accentMintStrong)
                                            )
                                        )
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = LedgerMath.formatShortMonth(g.monthKey),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Monthly Comparison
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
                "• Compares normalized unit prices (per kg, 100g, L, or piece) rather than raw packet totals.",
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

        // Product Price Changes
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

        Spacer(modifier = Modifier.height(14.dp))

        // Product Price History Chart
        GlassCard {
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
            val norm = LedgerMath.computeNormalizedUnitPrice(p.amount, p.quantity, p.unit, data.units)
            Triple(p.date, norm.unitPrice, norm.baseLabel)
        }
    }
    val baseLabel = points.last().third
    val minVal = points.minOf { it.second }
    val maxVal = points.maxOf { it.second }
    val latestVal = points.last().second

    var menuExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (!hideSelector) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.bgInput)
                        .border(1.dp, palette.glassBorder, RoundedCornerShape(18.dp))
                        .clickable { menuExpanded = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedName,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.textPrimary
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Select product",
                        tint = palette.textSecondary
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    productNames.forEach { name ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                onSelectProduct(name)
                                menuExpanded = false
                            }
                        )
                    }
                }
            }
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

                // Dashed guide lines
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
