package com.example.domain

import com.example.data.model.HomeSpendingTimeframe
import com.example.data.model.PaymentEntity
import com.example.data.model.PriceIncreaseRange
import com.example.data.model.PurchaseEntity
import com.example.data.model.UnitEntity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.round
import kotlin.math.roundToInt

data class NormalizedUnitPrice(
    val unitPrice: Double,
    val baseLabel: String
)

data class ProductUnitComparison(
    val hasHistory: Boolean,
    val latest: Double?,
    val previous: Double?,
    val diff: Double,
    val baseLabel: String,
    val latestPurchase: PurchaseEntity? = null
)

data class MonthGroup(
    val monthKey: String,
    val year: String,
    val items: List<PurchaseEntity>,
    val total: Double
)

data class MonthlyBalanceSummary(
    val monthSpent: Double,
    val monthPaid: Double,
    val previousBalance: Double,
    val remainingDue: Double,
    val advanceCredit: Double
)

data class HomeSpendingSummary(
    val title: String,
    val badge: String,
    val spent: Double,
    val paid: Double,
    val remainingDue: Double,
    val previousBalance: Double,
    val advanceCredit: Double,
    val entryCount: Int
)

data class PriceIncreaseSummary(
    val totalHikeAmount: Double,
    val increasedCount: Int,
    val comparedCount: Int
)

object LedgerMath {
    const val CASH_ONLY_FILTER = "__cash_only__"

    private val indianLocale = Locale.Builder().setLanguage("en").setRegion("IN").build()

    fun uid(prefix: String): String =
        "${prefix}_${System.currentTimeMillis().toString(36)}_${UUID.randomUUID().toString().take(6)}"

    fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun currentMonthKey(): String = todayIso().take(7)

    fun currentYearKey(): String = todayIso().take(4)

    fun nextMonthKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, 1)
        return SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
    }

    fun previousMonthKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, -1)
        return SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
    }

    fun recentMonthKeys(count: Int): List<String> {
        val fmt = SimpleDateFormat("yyyy-MM", Locale.US)
        return (count - 1 downTo 0).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.MONTH, -offset)
            fmt.format(cal.time)
        }
    }

    fun defaultDateForMonth(monthKey: String): String {
        if (monthKey.length < 7) return todayIso()
        return if (monthKey.take(7) == currentMonthKey()) todayIso() else "${monthKey.take(7)}-01"
    }

    fun formatLongDate(iso: String): String {
        return try {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso) ?: return iso
            SimpleDateFormat("EEEE, d MMMM yyyy", indianLocale).format(date)
        } catch (_: Exception) {
            iso
        }
    }

    fun formatShortDate(iso: String): String {
        return try {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso) ?: return iso
            SimpleDateFormat("d MMM yyyy", indianLocale).format(date)
        } catch (_: Exception) {
            iso
        }
    }

    fun formatMonthYear(ym: String): String {
        if (ym.length < 7) return ym
        return try {
            val date = SimpleDateFormat("yyyy-MM", Locale.US).parse(ym.take(7)) ?: return ym
            SimpleDateFormat("MMMM yyyy", indianLocale).format(date)
        } catch (_: Exception) {
            ym
        }
    }

    fun formatShortMonth(ym: String): String {
        if (ym.length < 7) return ym
        return try {
            val date = SimpleDateFormat("yyyy-MM", Locale.US).parse(ym.take(7)) ?: return ym
            SimpleDateFormat("MMM", indianLocale).format(date)
        } catch (_: Exception) {
            ym
        }
    }

    fun formatShortMonthYear(ym: String): String {
        if (ym.length < 7) return ym
        return try {
            val date = SimpleDateFormat("yyyy-MM", Locale.US).parse(ym.take(7)) ?: return ym
            SimpleDateFormat("MMM ''yy", indianLocale).format(date)
        } catch (_: Exception) {
            ym
        }
    }

    fun fmtMoney(value: Double, currencySymbol: String = "₹", forceDecimals: Boolean = false): String {
        val safe = if (value.isNaN() || value.isInfinite()) 0.0 else value
        val hasDecimals = forceDecimals || abs(safe % 1.0) > 0.004
        val nf = NumberFormat.getNumberInstance(indianLocale).apply {
            minimumFractionDigits = if (hasDecimals) 2 else 0
            maximumFractionDigits = 2
        }
        return "$currencySymbol${nf.format(safe)}"
    }

    fun fmtDelta(value: Double, currencySymbol: String = "₹"): String {
        if (abs(value) < 0.005) return fmtMoney(0.0, currencySymbol)
        val sign = if (value > 0) "+" else "-"
        return "$sign${fmtMoney(abs(value), currencySymbol)}"
    }

    fun formatQuantity(qty: Double): String {
        return if (abs(qty % 1.0) < 0.0001) {
            qty.roundToInt().toString()
        } else {
            String.format(Locale.US, "%.2f", qty).trimEnd('0').trimEnd('.')
        }
    }

    fun formatPurchaseQuantity(purchase: PurchaseEntity): String {
        val base = "${formatQuantity(purchase.quantity)} ${purchase.unit}"
        val nw = purchase.netWeightValue
        return if (nw != null && nw > 0.0 && purchase.netWeightUnit.isNotBlank()) {
            "$base (${formatQuantity(nw)} ${purchase.netWeightUnit})"
        } else {
            base
        }
    }

    fun getUnitBySymbol(symbol: String, units: List<UnitEntity>): UnitEntity {
        val lower = symbol.trim().lowercase(Locale.US)
        return units.find { it.symbol.lowercase(Locale.US) == lower } ?: UnitEntity(
            id = "u_custom",
            symbol = symbol.ifBlank { "unit" },
            name = symbol.ifBlank { "Unit" },
            type = "count",
            baseLabel = "1 ${symbol.ifBlank { "unit" }}",
            factorToBase = 1.0
        )
    }

    fun computeNormalizedUnitPrice(
        purchase: PurchaseEntity,
        units: List<UnitEntity>
    ): NormalizedUnitPrice = computeNormalizedUnitPrice(
        amount = purchase.amount,
        quantity = purchase.quantity,
        unitSymbol = purchase.unit,
        units = units,
        netWeightValue = purchase.netWeightValue,
        netWeightUnit = purchase.netWeightUnit
    )

    fun computeNormalizedUnitPrice(
        amount: Double,
        quantity: Double,
        unitSymbol: String,
        units: List<UnitEntity>,
        netWeightValue: Double? = null,
        netWeightUnit: String = ""
    ): NormalizedUnitPrice {
        val useNet = netWeightValue != null && netWeightValue > 0.0 && netWeightUnit.isNotBlank()
        val effectiveQty = if (useNet) quantity * netWeightValue!! else quantity
        val effectiveSymbol = if (useNet) netWeightUnit else unitSymbol
        val unit = getUnitBySymbol(effectiveSymbol, units)
        val baseLabel = unit.baseLabel.ifBlank { "1 ${unit.symbol}" }
        if (amount <= 0.0 || effectiveQty <= 0.0) {
            return NormalizedUnitPrice(0.0, baseLabel)
        }
        val factor = if (unit.factorToBase > 0.0) unit.factorToBase else 1.0
        val normalizedQty = effectiveQty * factor
        val raw = if (normalizedQty > 0.0) amount / normalizedQty else 0.0
        val rounded = round(raw * 100.0) / 100.0
        return NormalizedUnitPrice(rounded, baseLabel)
    }

    private fun convertPriceToTargetBase(norm: NormalizedUnitPrice, targetBase: String): Double? {
        if (norm.baseLabel.equals(targetBase, ignoreCase = true)) return norm.unitPrice
        val src = norm.baseLabel.trim().lowercase(Locale.US)
        val dst = targetBase.trim().lowercase(Locale.US)
        return when {
            src == "100 g" && dst == "1 kg" -> round(norm.unitPrice * 10.0 * 100.0) / 100.0
            src == "1 kg" && dst == "100 g" -> round((norm.unitPrice / 10.0) * 100.0) / 100.0
            src == "100 ml" && dst == "1 l" -> round(norm.unitPrice * 10.0 * 100.0) / 100.0
            src == "1 l" && dst == "100 ml" -> round((norm.unitPrice / 10.0) * 100.0) / 100.0
            else -> null
        }
    }

    fun getProductPurchases(productName: String, purchases: List<PurchaseEntity>): List<PurchaseEntity> {
        val key = productName.trim().lowercase(Locale.US)
        return purchases
            .filter { it.productName.trim().lowercase(Locale.US) == key }
            .sortedWith(compareBy<PurchaseEntity> { it.date }.thenBy { it.createdAt })
    }

    fun getProductUnitComparison(
        productName: String,
        purchases: List<PurchaseEntity>,
        units: List<UnitEntity>
    ): ProductUnitComparison {
        val list = getProductPurchases(productName, purchases)
        if (list.isEmpty()) {
            return ProductUnitComparison(false, null, null, 0.0, "")
        }
        val latest = list.last()
        val latestNorm = computeNormalizedUnitPrice(latest, units)
        if (list.size < 2) {
            return ProductUnitComparison(
                hasHistory = false,
                latest = latestNorm.unitPrice,
                previous = null,
                diff = 0.0,
                baseLabel = latestNorm.baseLabel,
                latestPurchase = latest
            )
        }
        var prev: Double? = null
        for (i in list.size - 2 downTo 0) {
            val candNorm = computeNormalizedUnitPrice(list[i], units)
            val converted = convertPriceToTargetBase(candNorm, latestNorm.baseLabel)
            if (converted != null) {
                prev = converted
                break
            }
        }
        if (prev == null) {
            return ProductUnitComparison(
                hasHistory = false,
                latest = latestNorm.unitPrice,
                previous = null,
                diff = 0.0,
                baseLabel = latestNorm.baseLabel,
                latestPurchase = latest
            )
        }
        val diff = round((latestNorm.unitPrice - prev) * 100.0) / 100.0
        return ProductUnitComparison(
            hasHistory = true,
            latest = latestNorm.unitPrice,
            previous = prev,
            diff = diff,
            baseLabel = latestNorm.baseLabel,
            latestPurchase = latest
        )
    }

    fun computePriceIncreaseSummary(
        purchases: List<PurchaseEntity>,
        units: List<UnitEntity>,
        range: PriceIncreaseRange
    ): PriceIncreaseSummary {
        val windowMonths = when (range) {
            PriceIncreaseRange.ONE_MONTH -> recentMonthKeys(1).toSet()
            PriceIncreaseRange.THREE_MONTHS -> recentMonthKeys(3).toSet()
        }
        val windowProductNames = purchases
            .filter { it.date.length >= 7 && it.date.take(7) in windowMonths }
            .map { it.productName.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase(Locale.US) }

        var comparedCount = 0
        var increasedCount = 0
        var totalHike = 0.0
        windowProductNames.forEach { name ->
            val comp = getProductUnitComparison(name, purchases, units)
            if (comp.hasHistory) {
                comparedCount++
                if (comp.diff > 0.005) {
                    increasedCount++
                    totalHike += comp.diff
                }
            }
        }
        return PriceIncreaseSummary(
            totalHikeAmount = round(totalHike * 100.0) / 100.0,
            increasedCount = increasedCount,
            comparedCount = comparedCount
        )
    }

    fun estimatePlanItemCost(
        productName: String,
        quantity: Double,
        unitSymbol: String,
        purchases: List<PurchaseEntity>,
        units: List<UnitEntity>
    ): Double {
        val comp = getProductUnitComparison(productName, purchases, units)
        val unit = getUnitBySymbol(unitSymbol, units)
        if (comp.latestPurchase == null || comp.latest == null || quantity <= 0.0) return 0.0
        val factor = if (unit.factorToBase > 0.0) unit.factorToBase else 1.0
        val normalizedQty = quantity * factor
        return round(comp.latest * normalizedQty * 100.0) / 100.0
    }

    fun groupPurchasesByMonth(purchases: List<PurchaseEntity>): List<MonthGroup> {
        val grouped = purchases.groupBy { it.date.take(7).ifBlank { currentMonthKey() } }
        return grouped.entries
            .sortedByDescending { it.key }
            .map { (ym, items) ->
                MonthGroup(
                    monthKey = ym,
                    year = ym.take(4),
                    items = items.sortedWith(compareByDescending<PurchaseEntity> { it.date }.thenByDescending { it.createdAt }),
                    total = items.sumOf { it.amount }
                )
            }
    }

    /**
     * Computes monthly spending, payments, and carried-forward remaining due.
     * Purchases with no store selected (storeId.isBlank()) are automatically counted as Cash Paid
     * (fully paid with zero remaining due).
     * When [storeIdFilter] is non-null:
     *  - [CASH_ONLY_FILTER]: cash-only purchases (always fully paid)
     *  - any store ID: scoped strictly to that store's purchases and payments
     */
    fun computeMonthlyBalance(
        monthKey: String,
        purchases: List<PurchaseEntity>,
        payments: List<PaymentEntity>,
        storeIdFilter: String? = null
    ): MonthlyBalanceSummary {
        if (storeIdFilter == CASH_ONLY_FILTER) {
            val monthSpent = purchases
                .filter { it.date.startsWith(monthKey) && it.storeId.isBlank() }
                .sumOf { it.amount }
            return MonthlyBalanceSummary(
                monthSpent = monthSpent,
                monthPaid = monthSpent,
                previousBalance = 0.0,
                remainingDue = 0.0,
                advanceCredit = 0.0
            )
        }

        val scopedPurchases = if (!storeIdFilter.isNullOrBlank()) {
            purchases.filter { it.storeId == storeIdFilter }
        } else {
            purchases
        }
        val scopedPayments = if (!storeIdFilter.isNullOrBlank()) {
            payments.filter { it.storeId == storeIdFilter }
        } else {
            payments
        }

        val prevPurchases = scopedPurchases
            .filter { it.date.length >= 7 && it.date.take(7) < monthKey }
            .sumOf { it.amount }
        val prevCashPaid = if (storeIdFilter.isNullOrBlank()) {
            scopedPurchases
                .filter { it.date.length >= 7 && it.date.take(7) < monthKey && it.storeId.isBlank() }
                .sumOf { it.amount }
        } else 0.0
        val prevPayments = scopedPayments
            .filter { it.date.length >= 7 && it.date.take(7) < monthKey }
            .sumOf { it.amount } + prevCashPaid
        val previousBalance = prevPurchases - prevPayments

        val monthSpent = scopedPurchases
            .filter { it.date.startsWith(monthKey) }
            .sumOf { it.amount }
        val monthCashPaid = if (storeIdFilter.isNullOrBlank()) {
            scopedPurchases
                .filter { it.date.startsWith(monthKey) && it.storeId.isBlank() }
                .sumOf { it.amount }
        } else 0.0
        val monthPaid = scopedPayments
            .filter { it.date.startsWith(monthKey) }
            .sumOf { it.amount } + monthCashPaid

        val netDue = previousBalance + monthSpent - monthPaid
        return MonthlyBalanceSummary(
            monthSpent = monthSpent,
            monthPaid = monthPaid,
            previousBalance = previousBalance,
            remainingDue = max(0.0, netDue),
            advanceCredit = max(0.0, -netDue)
        )
    }

    fun computeHomeSpendingSummary(
        timeframe: HomeSpendingTimeframe,
        purchases: List<PurchaseEntity>,
        payments: List<PaymentEntity>
    ): HomeSpendingSummary {
        return when (timeframe) {
            HomeSpendingTimeframe.CURRENT_MONTH -> {
                val ym = currentMonthKey()
                val bal = computeMonthlyBalance(ym, purchases, payments)
                val count = purchases.count { it.date.startsWith(ym) }
                HomeSpendingSummary(
                    title = "${formatMonthYear(ym)} spending",
                    badge = formatMonthYear(ym),
                    spent = bal.monthSpent,
                    paid = bal.monthPaid,
                    remainingDue = bal.remainingDue,
                    previousBalance = bal.previousBalance,
                    advanceCredit = bal.advanceCredit,
                    entryCount = count
                )
            }
            HomeSpendingTimeframe.PREVIOUS_MONTH -> {
                val ym = previousMonthKey()
                val bal = computeMonthlyBalance(ym, purchases, payments)
                val count = purchases.count { it.date.startsWith(ym) }
                HomeSpendingSummary(
                    title = "${formatMonthYear(ym)} spending",
                    badge = "Previous month",
                    spent = bal.monthSpent,
                    paid = bal.monthPaid,
                    remainingDue = bal.remainingDue,
                    previousBalance = bal.previousBalance,
                    advanceCredit = bal.advanceCredit,
                    entryCount = count
                )
            }
            HomeSpendingTimeframe.THIS_QUARTER -> {
                val months = recentMonthKeys(3)
                val monthSet = months.toSet()
                val startYM = months.first()
                val prevPurchases = purchases.filter { it.date.length >= 7 && it.date.take(7) < startYM }.sumOf { it.amount }
                val prevCash = purchases.filter { it.date.length >= 7 && it.date.take(7) < startYM && it.storeId.isBlank() }.sumOf { it.amount }
                val prevPay = payments.filter { it.date.length >= 7 && it.date.take(7) < startYM }.sumOf { it.amount } + prevCash
                val previousBalance = prevPurchases - prevPay

                val periodPurchases = purchases.filter { it.date.length >= 7 && it.date.take(7) in monthSet }
                val spent = periodPurchases.sumOf { it.amount }
                val cashPaid = periodPurchases.filter { it.storeId.isBlank() }.sumOf { it.amount }
                val paid = payments.filter { it.date.length >= 7 && it.date.take(7) in monthSet }.sumOf { it.amount } + cashPaid
                val netDue = previousBalance + spent - paid

                HomeSpendingSummary(
                    title = "This quarter spending",
                    badge = "Last 3 months",
                    spent = spent,
                    paid = paid,
                    remainingDue = max(0.0, netDue),
                    previousBalance = previousBalance,
                    advanceCredit = max(0.0, -netDue),
                    entryCount = periodPurchases.size
                )
            }
            HomeSpendingTimeframe.THIS_YEAR -> {
                val year = currentYearKey()
                val startYM = "$year-01"
                val prevPurchases = purchases.filter { it.date.length >= 7 && it.date.take(7) < startYM }.sumOf { it.amount }
                val prevCash = purchases.filter { it.date.length >= 7 && it.date.take(7) < startYM && it.storeId.isBlank() }.sumOf { it.amount }
                val prevPay = payments.filter { it.date.length >= 7 && it.date.take(7) < startYM }.sumOf { it.amount } + prevCash
                val previousBalance = prevPurchases - prevPay

                val yearPurchases = purchases.filter { it.date.startsWith(year) }
                val spent = yearPurchases.sumOf { it.amount }
                val cashPaid = yearPurchases.filter { it.storeId.isBlank() }.sumOf { it.amount }
                val paid = payments.filter { it.date.startsWith(year) }.sumOf { it.amount } + cashPaid
                val netDue = previousBalance + spent - paid

                HomeSpendingSummary(
                    title = "$year spending",
                    badge = "This year",
                    spent = spent,
                    paid = paid,
                    remainingDue = max(0.0, netDue),
                    previousBalance = previousBalance,
                    advanceCredit = max(0.0, -netDue),
                    entryCount = yearPurchases.size
                )
            }
        }
    }
}
