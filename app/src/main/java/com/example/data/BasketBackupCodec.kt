package com.example.data

import com.example.data.model.AccentColor
import com.example.data.model.AppSettings
import com.example.data.model.BasketDataSnapshot
import com.example.data.model.BudgetEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.NoteEntity
import com.example.data.model.PaymentEntity
import com.example.data.model.PriceWatchEntity
import com.example.data.model.ProductEntity
import com.example.data.model.PurchaseEntity
import com.example.data.model.ReminderEntity
import com.example.data.model.ShoppingPlanEntity
import com.example.data.model.StoreEntity
import com.example.data.model.ThemeMode
import com.example.data.model.UnitEntity
import com.example.data.model.defaultUnits
import com.example.domain.LedgerMath
import org.json.JSONArray
import org.json.JSONObject

object BasketBackupCodec {

    fun toJson(snapshot: BasketDataSnapshot): String {
        val root = JSONObject()
        root.put("purchases", JSONArray().apply {
            snapshot.purchases.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("productName", p.productName)
                    put("quantity", p.quantity)
                    put("unit", p.unit)
                    put("amount", p.amount)
                    put("date", p.date)
                    put("storeId", p.storeId)
                    put("categoryId", p.categoryId)
                    put("createdAt", p.createdAt)
                    if (p.netWeightValue != null) put("netWeightValue", p.netWeightValue)
                    if (p.netWeightUnit.isNotBlank()) put("netWeightUnit", p.netWeightUnit)
                    put("isPaid", p.isPaid)
                    if (p.linkedPaymentId.isNotBlank()) put("linkedPaymentId", p.linkedPaymentId)
                })
            }
        })
        root.put("products", JSONArray().apply {
            snapshot.products.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("preferredUnit", p.preferredUnit)
                    put("categoryId", p.categoryId)
                    put("brand", p.brand)
                    put("createdAt", p.createdAt)
                })
            }
        })
        root.put("categories", JSONArray().apply {
            snapshot.categories.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("note", c.note)
                })
            }
        })
        root.put("stores", JSONArray().apply {
            snapshot.stores.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("name", s.name)
                    put("category", s.category)
                    put("note", s.note)
                    put("sortOrder", s.sortOrder)
                })
            }
        })
        root.put("payments", JSONArray().apply {
            snapshot.payments.forEach { pay ->
                put(JSONObject().apply {
                    put("id", pay.id)
                    put("storeId", pay.storeId)
                    put("date", pay.date)
                    put("amount", pay.amount)
                })
            }
        })
        root.put("shoppingPlan", JSONArray().apply {
            snapshot.shoppingPlan.forEach { item ->
                put(JSONObject().apply {
                    put("id", item.id)
                    put("productName", item.productName)
                    put("quantity", item.quantity)
                    put("unit", item.unit)
                    put("month", item.month)
                    put("note", item.note)
                    put("inCart", item.inCart)
                })
            }
        })
        root.put("notes", JSONArray().apply {
            snapshot.notes.forEach { n ->
                put(JSONObject().apply {
                    put("id", n.id)
                    put("title", n.title)
                    put("body", n.body)
                    put("date", n.date)
                    put("updatedAt", n.updatedAt)
                })
            }
        })
        root.put("budgets", JSONArray().apply {
            snapshot.budgets.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id)
                    put("name", b.name)
                    put("amount", b.amount)
                    put("period", b.period)
                    put("categoryId", b.categoryId)
                    put("startDate", b.startDate)
                })
            }
        })
        root.put("priceWatch", JSONArray().apply {
            snapshot.priceWatch.forEach { w ->
                put(JSONObject().apply {
                    put("id", w.id)
                    put("productId", w.productId)
                    put("productName", w.productName)
                    put("storeId", w.storeId)
                })
            }
        })
        root.put("reminders", JSONArray().apply {
            snapshot.reminders.forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id)
                    put("title", r.title)
                    put("date", r.date)
                    put("time", r.time)
                    put("note", r.note)
                    put("completed", r.completed)
                })
            }
        })
        root.put("units", JSONArray().apply {
            snapshot.units.forEach { u ->
                put(JSONObject().apply {
                    put("id", u.id)
                    put("symbol", u.symbol)
                    put("name", u.name)
                    put("type", u.type)
                    put("baseLabel", u.baseLabel)
                    put("factorToBase", u.factorToBase)
                    put("sortOrder", u.sortOrder)
                })
            }
        })
        root.put("settings", JSONObject().apply {
            put("theme", snapshot.settings.themeMode.key)
            put("accentColor", snapshot.settings.accentColor.key)
            put("currencySymbol", snapshot.settings.currencySymbol)
            put("githubProfile", snapshot.settings.githubProfile)
            put("scaleUnits", JSONArray(snapshot.settings.scaleUnits))
            put("customStoreCategories", JSONArray(snapshot.settings.customStoreCategories))
            put("priceIncreaseRange", snapshot.settings.priceIncreaseRange.key)
            put("homeSpendingTimeframe", snapshot.settings.homeSpendingTimeframe.key)
            put("defaultDateMode", snapshot.settings.defaultDateMode.key)
            put("lastPurchaseDate", snapshot.settings.lastPurchaseDate)
            put("priorityTile", snapshot.settings.priorityTile.key)
        })
        return root.toString(2)
    }

    fun fromJson(json: String): BasketDataSnapshot {
        val root = JSONObject(json)

        val purchases = buildList {
            val arr = root.optJSONArray("purchases") ?: return@buildList
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val name = o.optString("productName").trim()
                val amount = o.optDouble("amount", 0.0)
                if (name.isBlank() || amount <= 0.0) continue
                val netWeight = if (o.has("netWeightValue") && !o.isNull("netWeightValue")) {
                    o.optDouble("netWeightValue", 0.0).takeIf { it > 0.0 }
                } else null
                add(
                    PurchaseEntity(
                        id = o.optString("id").ifBlank { LedgerMath.uid("pur") },
                        productName = name,
                        quantity = o.optDouble("quantity", 1.0).takeIf { it > 0.0 } ?: 1.0,
                        unit = o.optString("unit").ifBlank { "Kg" },
                        amount = amount,
                        date = o.optString("date").ifBlank { LedgerMath.todayIso() },
                        storeId = o.optString("storeId"),
                        categoryId = o.optString("categoryId"),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis() + i),
                        netWeightValue = netWeight,
                        netWeightUnit = o.optString("netWeightUnit"),
                        isPaid = o.optBoolean("isPaid", false),
                        linkedPaymentId = o.optString("linkedPaymentId")
                    )
                )
            }
        }

        val products = buildList {
            val arr = root.optJSONArray("products") ?: return@buildList
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val name = o.optString("name").trim()
                if (name.isBlank()) continue
                add(
                    ProductEntity(
                        id = o.optString("id").ifBlank { LedgerMath.uid("prod") },
                        name = name,
                        preferredUnit = o.optString("preferredUnit").ifBlank { "Kg" },
                        categoryId = o.optString("categoryId"),
                        brand = o.optString("brand"),
                        createdAt = o.optString("createdAt").ifBlank { LedgerMath.todayIso() }
                    )
                )
            }
        }

        val categories = buildList {
            val arr = root.optJSONArray("categories") ?: return@buildList
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val name = o.optString("name").trim()
                if (name.isBlank()) continue
                add(
                    CategoryEntity(
                        id = o.optString("id").ifBlank { LedgerMath.uid("cat") },
                        name = name,
                        note = o.optString("note")
                    )
                )
            }
        }

        val stores = buildList {
            val arr = root.optJSONArray("stores") ?: return@buildList
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val name = o.optString("name").trim()
                if (name.isBlank()) continue
                add(
                    StoreEntity(
                        id = o.optString("id").ifBlank { LedgerMath.uid("store") },
                        name = name,
                        category = o.optString("category").ifBlank { "Grocery shop" },
                        note = o.optString("note"),
                        sortOrder = o.optInt("sortOrder", i)
                    )
                )
            }
        }

        val payments = buildList {
            val arr = root.optJSONArray("payments") ?: return@buildList
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val storeId = o.optString("storeId")
                val amount = o.optDouble("amount", 0.0)
                if (storeId.isBlank() || amount <= 0.0) continue
                add(
                    PaymentEntity(
                        id = o.optString("id").ifBlank { LedgerMath.uid("pay") },
                        storeId = storeId,
                        date = o.optString("date").ifBlank { LedgerMath.todayIso() },
                        amount = amount
                    )
                )
            }
        }

        val shoppingPlan = buildList {
            val arr = root.optJSONArray("shoppingPlan") ?: return@buildList
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val name = o.optString("productName").trim()
                if (name.isBlank()) continue
                add(
                    ShoppingPlanEntity(
                        id = o.optString("id").ifBlank { LedgerMath.uid("plan") },
                        productName = name,
                        quantity = o.optDouble("quantity", 1.0).takeIf { it > 0.0 } ?: 1.0,
                        unit = o.optString("unit").ifBlank { "Kg" },
                        month = o.optString("month").ifBlank { LedgerMath.currentMonthKey() },
                        note = o.optString("note"),
                        inCart = o.optBoolean("inCart", false)
                    )
                )
            }
        }

        val notes = buildList {
            val arr = root.optJSONArray("notes") ?: return@buildList
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val title = o.optString("title").trim()
                if (title.isBlank()) continue
                add(
                    NoteEntity(
                        id = o.optString("id").ifBlank { LedgerMath.uid("note") },
                        title = title,
                        body = o.optString("body"),
                        date = o.optString("date").ifBlank { LedgerMath.todayIso() },
                        updatedAt = o.optString("updatedAt").ifBlank { LedgerMath.todayIso() }
                    )
                )
            }
        }

        val budgets = buildList {
            val arr = root.optJSONArray("budgets") ?: return@buildList
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val name = o.optString("name").trim()
                val amount = o.optDouble("amount", 0.0)
                if (name.isBlank() || amount <= 0.0) continue
                add(
                    BudgetEntity(
                        id = o.optString("id").ifBlank { LedgerMath.uid("bud") },
                        name = name,
                        amount = amount,
                        period = o.optString("period").ifBlank { "Monthly" },
                        categoryId = o.optString("categoryId"),
                        startDate = o.optString("startDate").ifBlank { LedgerMath.todayIso() }
                    )
                )
            }
        }

        val priceWatch = buildList {
            val arr = root.optJSONArray("priceWatch") ?: return@buildList
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val productId = o.optString("productId")
                val productName = o.optString("productName")
                if (productId.isBlank() && productName.isBlank()) continue
                add(
                    PriceWatchEntity(
                        id = o.optString("id").ifBlank { LedgerMath.uid("watch") },
                        productId = productId,
                        productName = productName,
                        storeId = o.optString("storeId")
                    )
                )
            }
        }

        val reminders = buildList {
            val arr = root.optJSONArray("reminders") ?: return@buildList
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val title = o.optString("title").trim()
                if (title.isBlank()) continue
                add(
                    ReminderEntity(
                        id = o.optString("id").ifBlank { LedgerMath.uid("rem") },
                        title = title,
                        date = o.optString("date").ifBlank { LedgerMath.todayIso() },
                        time = o.optString("time"),
                        note = o.optString("note"),
                        completed = o.optBoolean("completed", false)
                    )
                )
            }
        }

        val units = buildList {
            val arr = root.optJSONArray("units") ?: return@buildList
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val symbol = o.optString("symbol").trim()
                if (symbol.isBlank()) continue
                add(
                    UnitEntity(
                        id = o.optString("id").ifBlank { LedgerMath.uid("u") },
                        symbol = symbol,
                        name = o.optString("name").ifBlank { symbol },
                        type = o.optString("type").ifBlank { "custom" },
                        baseLabel = o.optString("baseLabel").ifBlank { "1 $symbol" },
                        factorToBase = o.optDouble("factorToBase", 1.0).takeIf { it > 0.0 } ?: 1.0,
                        sortOrder = o.optInt("sortOrder", i)
                    )
                )
            }
        }.ifEmpty { defaultUnits() }

        val settingsObj = root.optJSONObject("settings")
        val scaleUnitsList = settingsObj?.optJSONArray("scaleUnits")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotBlank()) add(v)
                }
            }
        }
        val customStoreCats = settingsObj?.optJSONArray("customStoreCategories")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotBlank()) add(v)
                }
            }
        }
        val settings = AppSettings(
            themeMode = ThemeMode.fromKey(settingsObj?.optString("theme")),
            accentColor = AccentColor.fromKey(settingsObj?.optString("accentColor")),
            currencySymbol = settingsObj?.optString("currencySymbol")?.takeIf { it.isNotBlank() } ?: "₹",
            githubProfile = settingsObj?.optString("githubProfile").orEmpty(),
            scaleUnits = scaleUnitsList ?: com.example.data.model.defaultScaleUnits(),
            customStoreCategories = customStoreCats ?: emptyList(),
            priceIncreaseRange = com.example.data.model.PriceIncreaseRange.fromKey(settingsObj?.optString("priceIncreaseRange")),
            homeSpendingTimeframe = com.example.data.model.HomeSpendingTimeframe.fromKey(settingsObj?.optString("homeSpendingTimeframe")),
            defaultDateMode = com.example.data.model.DefaultDateMode.fromKey(settingsObj?.optString("defaultDateMode")),
            lastPurchaseDate = settingsObj?.optString("lastPurchaseDate").orEmpty(),
            priorityTile = com.example.data.model.PriorityMenuTile.fromKey(settingsObj?.optString("priorityTile"))
        )

        return BasketDataSnapshot(
            purchases = purchases,
            products = products,
            categories = categories,
            stores = stores,
            payments = payments,
            shoppingPlan = shoppingPlan,
            notes = notes,
            budgets = budgets,
            priceWatch = priceWatch,
            reminders = reminders,
            units = units,
            settings = settings
        )
    }

    fun purchasesToCsv(
        purchases: List<PurchaseEntity>,
        stores: List<StoreEntity>,
        categories: List<CategoryEntity>,
        units: List<UnitEntity>
    ): String {
        val header = "Date,Product,Quantity,Unit,NetWeight,Amount,UnitPrice,BaseUnit,Store,Category"
        val storeMap = stores.associateBy { it.id }
        val catMap = categories.associateBy { it.id }
        val rows = purchases.map { p ->
            val norm = LedgerMath.computeNormalizedUnitPrice(p, units)
            val netLabel = if (p.netWeightValue != null && p.netWeightValue > 0.0 && p.netWeightUnit.isNotBlank()) {
                "${LedgerMath.formatQuantity(p.netWeightValue)} ${p.netWeightUnit}"
            } else ""
            listOf(
                p.date,
                p.productName,
                p.quantity.toString(),
                p.unit,
                netLabel,
                p.amount.toString(),
                norm.unitPrice.toString(),
                norm.baseLabel,
                storeMap[p.storeId]?.name.orEmpty(),
                catMap[p.categoryId]?.name.orEmpty()
            ).joinToString(",") { cell ->
                "\"${cell.replace("\"", "\"\"")}\""
            }
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun parseCsvPurchases(csvText: String): List<PurchaseEntity> {
        val lines = csvText.lines().filter { it.isNotBlank() }
        if (lines.size < 2) return emptyList()
        val dateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")
        return buildList {
            for (i in 1 until lines.size) {
                val cols = parseCsvLine(lines[i])
                if (cols.size >= 5 && cols[1].isNotBlank()) {
                    val date = if (dateRegex.matches(cols[0])) cols[0] else LedgerMath.todayIso()
                    val productName = cols[1].trim()
                    val quantity = cols[2].toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1.0
                    val unit = cols[3].ifBlank { "Kg" }
                    val amount = cols[4].toDoubleOrNull() ?: 0.0
                    if (amount > 0.0) {
                        add(
                            PurchaseEntity(
                                id = LedgerMath.uid("pur"),
                                productName = productName,
                                quantity = quantity,
                                unit = unit,
                                amount = amount,
                                date = date,
                                createdAt = System.currentTimeMillis() + i
                            )
                        )
                    }
                }
            }
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i++
                }
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    result.add(current.toString().trim())
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        result.add(current.toString().trim())
        return result
    }
}
