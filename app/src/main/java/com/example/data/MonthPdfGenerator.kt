package com.example.data

import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.model.BasketDataSnapshot
import com.example.data.model.PurchaseEntity
import com.example.domain.LedgerMath
import java.io.ByteArrayOutputStream
import kotlin.math.abs

object MonthPdfGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_H = 36f
    private const val MARGIN_TOP = 38f
    private const val MARGIN_BOTTOM = 44f

    fun generateMonthPdfBytes(
        monthKey: String,
        data: BasketDataSnapshot,
        storeIdFilter: String = ""
    ): ByteArray {
        val sym = data.settings.currencySymbol
        val monthLabel = LedgerMath.formatMonthYear(monthKey)
        val storeMap = data.stores.associateBy { it.id }
        val filterLabel = when (storeIdFilter) {
            "" -> "All stores"
            LedgerMath.CASH_ONLY_FILTER -> "Cash paid (No store)"
            else -> storeMap[storeIdFilter]?.name ?: "All stores"
        }
        val items = data.purchases
            .filter { p ->
                p.date.startsWith(monthKey) && when (storeIdFilter) {
                    "" -> true
                    LedgerMath.CASH_ONLY_FILTER -> p.storeId.isBlank()
                    else -> p.storeId == storeIdFilter
                }
            }
            .sortedWith(compareByDescending<PurchaseEntity> { it.date }.thenByDescending { it.createdAt })
        val balance = LedgerMath.computeMonthlyBalance(
            monthKey = monthKey,
            purchases = data.purchases,
            payments = data.payments,
            storeIdFilter = storeIdFilter.ifBlank { null }
        )

        val doc = PdfDocument()
        try {
            val contentWidth = PAGE_WIDTH - MARGIN_H * 2f

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 20f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#64748B")
                textSize = 10f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#64748B")
                textSize = 8.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val metricPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 14f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val mintMetricPaint = Paint(metricPaint).apply {
                color = Color.parseColor("#0D9658")
            }
            val redMetricPaint = Paint(metricPaint).apply {
                color = Color.parseColor("#DC2626")
            }
            val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F1F5F9")
                style = Paint.Style.FILL
            }
            val summaryBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F8FAFC")
                style = Paint.Style.FILL
            }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CBD5E1")
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
            }
            val zebraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F8FAFC")
                style = Paint.Style.FILL
            }
            val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E2E8F0")
                strokeWidth = 0.7f
            }
            val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#334155")
                textSize = 9f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val thRightPaint = Paint(thPaint).apply { textAlign = Paint.Align.RIGHT }
            val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 9.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val cellBoldPaint = Paint(cellPaint).apply {
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val cellMutedPaint = Paint(cellPaint).apply {
                color = Color.parseColor("#475569")
                textSize = 8.8f
            }
            val cellRightBoldPaint = Paint(cellBoldPaint).apply {
                textAlign = Paint.Align.RIGHT
            }
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#94A3B8")
                textSize = 8.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val footerRightPaint = Paint(footerPaint).apply { textAlign = Paint.Align.RIGHT }

            // Column X coordinates across 523pt content width
            val colDate = MARGIN_H + 6f
            val colProduct = MARGIN_H + 74f
            val colQty = MARGIN_H + 236f
            val colRate = MARGIN_H + 298f
            val colStore = MARGIN_H + 382f
            val colAmountRight = MARGIN_H + contentWidth - 6f

            val rowHeight = 22f
            val tableHeaderHeight = 24f

            // Estimate pages for clean "Page X of Y" footer
            val firstPageTableTop = 190f
            val nextPageTableTop = MARGIN_TOP + 34f
            val maxTableBottom = PAGE_HEIGHT - MARGIN_BOTTOM - 32f
            val rowsFirstPage = ((maxTableBottom - firstPageTableTop - tableHeaderHeight) / rowHeight).toInt().coerceAtLeast(1)
            val rowsPerNextPage = ((maxTableBottom - nextPageTableTop - tableHeaderHeight) / rowHeight).toInt().coerceAtLeast(1)
            val totalPages = if (items.size <= rowsFirstPage) {
                1
            } else {
                1 + ((items.size - rowsFirstPage) + rowsPerNextPage - 1) / rowsPerNextPage
            }

            var pageNum = 1
            var itemIndex = 0

            fun drawTableHeader(canvas: android.graphics.Canvas, topY: Float): Float {
                val rect = RectF(MARGIN_H, topY, MARGIN_H + contentWidth, topY + tableHeaderHeight)
                canvas.drawRoundRect(rect, 5f, 5f, headerBgPaint)
                val baseline = topY + 15.5f
                canvas.drawText("DATE", colDate, baseline, thPaint)
                canvas.drawText("PRODUCT", colProduct, baseline, thPaint)
                canvas.drawText("QTY", colQty, baseline, thPaint)
                canvas.drawText("UNIT RATE", colRate, baseline, thPaint)
                canvas.drawText("STORE", colStore, baseline, thPaint)
                canvas.drawText("AMOUNT", colAmountRight, baseline, thRightPaint)
                return topY + tableHeaderHeight + 2f
            }

            fun drawFooter(canvas: android.graphics.Canvas, currentPage: Int) {
                val lineY = PAGE_HEIGHT - MARGIN_BOTTOM + 8f
                canvas.drawLine(MARGIN_H, lineY, MARGIN_H + contentWidth, lineY, dividerPaint)
                val textY = lineY + 14f
                canvas.drawText("Basket Household Ledger · $monthLabel", MARGIN_H, textY, footerPaint)
                canvas.drawText("Page $currentPage of $totalPages", MARGIN_H + contentWidth, textY, footerRightPaint)
            }

            while (pageNum <= totalPages) {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
                val page = doc.startPage(pageInfo)
                val canvas = page.canvas

                var cursorY = MARGIN_TOP
                if (pageNum == 1) {
                    // Header
                    canvas.drawText("Basket — $monthLabel", MARGIN_H, cursorY + 16f, titlePaint)
                    val dateRightPaint = Paint(subtitlePaint).apply { textAlign = Paint.Align.RIGHT }
                    canvas.drawText(
                        "Exported ${LedgerMath.formatShortDate(LedgerMath.todayIso())}",
                        MARGIN_H + contentWidth,
                        cursorY + 14f,
                        dateRightPaint
                    )
                    canvas.drawText(
                        "Monthly Statement · $filterLabel · ${items.size} ${if (items.size == 1) "entry" else "entries"}",
                        MARGIN_H,
                        cursorY + 32f,
                        subtitlePaint
                    )
                    cursorY += 46f

                    // Summary Box
                    val hasCarry = abs(balance.previousBalance) > 0.005
                    val boxHeight = if (hasCarry) 82f else 66f
                    val boxRect = RectF(MARGIN_H, cursorY, MARGIN_H + contentWidth, cursorY + boxHeight)
                    canvas.drawRoundRect(boxRect, 10f, 10f, summaryBgPaint)
                    canvas.drawRoundRect(boxRect, 10f, 10f, borderPaint)

                    val colW = contentWidth / 3f
                    val c1 = MARGIN_H + 14f
                    val c2 = MARGIN_H + colW + 14f
                    val c3 = MARGIN_H + colW * 2f + 14f

                    canvas.drawText("TOTAL PURCHASES", c1, cursorY + 20f, labelPaint)
                    canvas.drawText(LedgerMath.fmtMoney(balance.monthSpent, sym, forceDecimals = true), c1, cursorY + 42f, metricPaint)

                    canvas.drawText("PAID THIS MONTH", c2, cursorY + 20f, labelPaint)
                    canvas.drawText(LedgerMath.fmtMoney(balance.monthPaid, sym, forceDecimals = true), c2, cursorY + 42f, mintMetricPaint)

                    canvas.drawText("REMAINING DUE", c3, cursorY + 20f, labelPaint)
                    canvas.drawText(
                        LedgerMath.fmtMoney(balance.remainingDue, sym, forceDecimals = true),
                        c3,
                        cursorY + 42f,
                        if (balance.remainingDue > 0.005) redMetricPaint else metricPaint
                    )

                    if (hasCarry) {
                        val carryText = if (balance.previousBalance > 0.005) {
                            "Includes ${LedgerMath.fmtMoney(balance.previousBalance, sym)} unpaid balance carried forward from earlier months"
                        } else {
                            "Includes ${LedgerMath.fmtMoney(-balance.previousBalance, sym)} advance credit from earlier months"
                        }
                        val carryPaint = Paint(subtitlePaint).apply {
                            color = if (balance.previousBalance > 0.005) Color.parseColor("#DC2626") else Color.parseColor("#0D9658")
                            textSize = 8.8f
                        }
                        canvas.drawText(carryText, c1, cursorY + 66f, carryPaint)
                    }

                    cursorY += boxHeight + 18f
                } else {
                    canvas.drawText("Basket — $monthLabel (continued)", MARGIN_H, cursorY + 12f, cellBoldPaint)
                    cursorY += 24f
                }

                cursorY = drawTableHeader(canvas, cursorY)

                if (items.isEmpty()) {
                    canvas.drawText(
                        "No purchases recorded in $monthLabel.",
                        MARGIN_H + 8f,
                        cursorY + 22f,
                        subtitlePaint
                    )
                } else {
                    var rowOnPage = 0
                    while (itemIndex < items.size && cursorY + rowHeight <= maxTableBottom) {
                        val p = items[itemIndex]
                        if (rowOnPage % 2 == 1) {
                            canvas.drawRect(MARGIN_H, cursorY, MARGIN_H + contentWidth, cursorY + rowHeight, zebraPaint)
                        }
                        val norm = LedgerMath.computeNormalizedUnitPrice(p, data.units)
                        val storeName = storeMap[p.storeId]?.name ?: "Cash paid"
                        val baseY = cursorY + 14.5f

                        canvas.drawText(fitText(LedgerMath.formatShortDate(p.date), 64f, cellMutedPaint), colDate, baseY, cellMutedPaint)
                        canvas.drawText(fitText(p.productName, 156f, cellBoldPaint), colProduct, baseY, cellBoldPaint)
                        canvas.drawText(
                            fitText(LedgerMath.formatPurchaseQuantity(p), 58f, cellMutedPaint),
                            colQty,
                            baseY,
                            cellMutedPaint
                        )
                        canvas.drawText(
                            fitText("${LedgerMath.fmtMoney(norm.unitPrice, sym)}/${norm.baseLabel}", 80f, cellMutedPaint),
                            colRate,
                            baseY,
                            cellMutedPaint
                        )
                        canvas.drawText(fitText(storeName, 76f, cellMutedPaint), colStore, baseY, cellMutedPaint)
                        canvas.drawText(LedgerMath.fmtMoney(p.amount, sym), colAmountRight, baseY, cellRightBoldPaint)

                        canvas.drawLine(MARGIN_H, cursorY + rowHeight, MARGIN_H + contentWidth, cursorY + rowHeight, dividerPaint)
                        cursorY += rowHeight
                        itemIndex++
                        rowOnPage++
                    }

                    // Draw total bar on final page after last item
                    if (itemIndex >= items.size) {
                        val totalTop = cursorY + 4f
                        val totalRect = RectF(MARGIN_H, totalTop, MARGIN_H + contentWidth, totalTop + 26f)
                        canvas.drawRoundRect(totalRect, 6f, 6f, headerBgPaint)
                        val totalLabel = if (storeIdFilter.isBlank()) "TOTAL ($monthLabel)" else "TOTAL ($monthLabel · $filterLabel)"
                        canvas.drawText(fitText(totalLabel, 380f, thPaint), colDate, totalTop + 16.5f, thPaint)
                        canvas.drawText(
                            LedgerMath.fmtMoney(balance.monthSpent, sym, forceDecimals = true),
                            colAmountRight,
                            totalTop + 16.5f,
                            cellRightBoldPaint
                        )
                    }
                }

                drawFooter(canvas, pageNum)
                doc.finishPage(page)
                pageNum++
            }

            val out = ByteArrayOutputStream()
            doc.writeTo(out)
            return out.toByteArray()
        } finally {
            doc.close()
        }
    }

    private fun fitText(text: String, maxWidth: Float, paint: Paint): String {
        if (paint.measureText(text) <= maxWidth) return text
        val ellipsis = "…"
        val ellWidth = paint.measureText(ellipsis)
        var end = text.length
        while (end > 0 && paint.measureText(text, 0, end) + ellWidth > maxWidth) {
            end--
        }
        return if (end <= 0) ellipsis else text.substring(0, end) + ellipsis
    }
}
