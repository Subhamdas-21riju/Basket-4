package com.example.domain

import com.example.data.model.PaymentEntity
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

object LedgerMath {
    private val indianLocale = Locale.Builder().setLanguage("en").setRegion("IN").build()

    fun uid(prefix: String): String =
        "${prefix}_${System.currentTimeMillis().toString(36)}_${UUID.randomUUID().toString().take(6)}"

    fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun currentMonthKey(): String = todayIso().take(7)

    fun nextMonthKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, 1)
        return SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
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
        amount: Double,
        quantity: Double,
        unitSymbol: String,
        units: List<UnitEntity>
    ): NormalizedUnitPrice {
        val unit = getUnitBySymbol(unitSymbol, units)
        val baseLabel = unit.baseLabel.ifBlank { "1 ${unit.symbol}" }
        if (amount <= 0.0 || quantity <= 0.0) {
            return NormalizedUnitPrice(0.0, baseLabel)
        }
        val factor = if (unit.factorToBase > 0.0) unit.factorToBase else 1.0
        val normalizedQty = quantity * factor
        val raw = if (normalizedQty > 0.0) amount / normalizedQty else 0.0
        val rounded = kotlin.math.round(raw * 100.0) / 100.0
        return NormalizedUnitPrice(rounded, baseLabel)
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
        val latestNorm = computeNormalizedUnitPrice(latest.amount, latest.quantity, latest.unit, units)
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
            val candNorm = computeNormalizedUnitPrice(list[i].amount, list[i].quantity, list[i].unit, units)
            if (candNorm.baseLabel == latestNorm.baseLabel) {
                prev = candNorm.unitPrice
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
        val diff = kotlin.math.round((latestNorm.unitPrice - prev) * 100.0) / 100.0
        return ProductUnitComparison(
            hasHistory = true,
            latest = latestNorm.unitPrice,
            previous = prev,
            diff = diff,
            baseLabel = latestNorm.baseLabel,
            latestPurchase = latest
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
        return kotlin.math.round(comp.latest * normalizedQty * 100.0) / 100.0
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
     * Unpaid balance from all months prior to [monthKey] is carried forward into [monthKey]
     * so remaining dues never disappear when a new month starts.
     */
    fun computeMonthlyBalance(
        monthKey: String,
        purchases: List<PurchaseEntity>,
        payments: List<PaymentEntity>
    ): MonthlyBalanceSummary {
        val prevPurchases = purchases
            .filter { it.date.length >= 7 && it.date.take(7) < monthKey }
            .sumOf { it.amount }
        val prevPayments = payments
            .filter { it.date.length >= 7 && it.date.take(7) < monthKey }
            .sumOf { it.amount }
        val previousBalance = prevPurchases - prevPayments

        val monthSpent = purchases
            .filter { it.date.startsWith(monthKey) }
            .sumOf { it.amount }
        val monthPaid = payments
            .filter { it.date.startsWith(monthKey) }
            .sumOf { it.amount }

        val netDue = previousBalance + monthSpent - monthPaid
        return MonthlyBalanceSummary(
            monthSpent = monthSpent,
            monthPaid = monthPaid,
            previousBalance = previousBalance,
            remainingDue = max(0.0, netDue),
            advanceCredit = max(0.0, -netDue)
        )
    }
}
