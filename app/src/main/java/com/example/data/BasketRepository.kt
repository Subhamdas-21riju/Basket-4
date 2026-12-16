package com.example.data

import com.example.data.local.BasketDao
import com.example.data.local.SettingsDataStore
import com.example.data.model.AccentColor
import com.example.data.model.BasketDataSnapshot
import com.example.data.model.BudgetEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.DefaultDateMode
import com.example.data.model.HomeSpendingTimeframe
import com.example.data.model.NoteEntity
import com.example.data.model.PaymentEntity
import com.example.data.model.PriceIncreaseRange
import com.example.data.model.PriceWatchEntity
import com.example.data.model.PriorityMenuTile
import com.example.data.model.ProductEntity
import com.example.data.model.PurchaseEntity
import com.example.data.model.ReminderEntity
import com.example.data.model.ShoppingPlanEntity
import com.example.data.model.StoreEntity
import com.example.data.model.ThemeMode
import com.example.data.model.UnitEntity
import com.example.data.model.defaultScaleUnits
import com.example.data.model.defaultUnits
import com.example.domain.LedgerMath
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class BasketRepository(
    private val dao: BasketDao,
    private val settingsStore: SettingsDataStore
) {
    private val firstBatchFlow = combine(
        dao.observePurchases(),
        dao.observeProducts(),
        dao.observeCategories(),
        dao.observeStores(),
        dao.observePayments()
    ) { purchases, products, categories, stores, payments ->
        FirstBatch(purchases, products, categories, stores, payments)
    }

    private val secondBatchFlow = combine(
        dao.observeShoppingPlan(),
        dao.observeNotes(),
        dao.observeBudgets(),
        dao.observePriceWatch(),
        dao.observeReminders()
    ) { plan, notes, budgets, watch, reminders ->
        SecondBatch(plan, notes, budgets, watch, reminders)
    }

    val snapshotFlow: Flow<BasketDataSnapshot> = combine(
        firstBatchFlow,
        secondBatchFlow,
        dao.observeUnits(),
        settingsStore.settingsFlow
    ) { b1, b2, units, settings ->
        BasketDataSnapshot(
            purchases = b1.purchases,
            products = b1.products,
            categories = b1.categories,
            stores = b1.stores,
            payments = b1.payments,
            shoppingPlan = b2.plan,
            notes = b2.notes,
            budgets = b2.budgets,
            priceWatch = b2.watch,
            reminders = b2.reminders,
            units = units.ifEmpty { defaultUnits() },
            settings = settings
        )
    }

    suspend fun ensureDefaultUnitsSeeded() {
        if (dao.countUnits() == 0) {
            dao.upsertUnits(defaultUnits())
        }
    }

    suspend fun ensureProductRegistered(
        name: String,
        preferredUnit: String,
        categoryId: String
    ): ProductEntity? {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return null
        val existing = dao.findProductByName(trimmed)
        if (existing != null) {
            if (categoryId.isNotBlank() && existing.categoryId.isBlank()) {
                val updated = existing.copy(categoryId = categoryId)
                dao.upsertProduct(updated)
                return updated
            }
            return existing
        }
        val created = ProductEntity(
            id = LedgerMath.uid("prod"),
            name = trimmed,
            preferredUnit = preferredUnit.ifBlank { "Kg" },
            categoryId = categoryId,
            brand = "",
            createdAt = LedgerMath.todayIso()
        )
        dao.upsertProduct(created)
        return created
    }

    // Purchases
    suspend fun savePurchase(purchase: PurchaseEntity) {
        ensureProductRegistered(purchase.productName, purchase.unit, purchase.categoryId)
        val previous = dao.findPurchaseById(purchase.id)
        val previousLinkedPayId = purchase.linkedPaymentId.ifBlank { previous?.linkedPaymentId.orEmpty() }

        val finalPurchase = if (purchase.storeId.isBlank()) {
            if (previousLinkedPayId.isNotBlank()) {
                dao.deletePayment(previousLinkedPayId)
            }
            purchase.copy(isPaid = true, linkedPaymentId = "")
        } else if (purchase.isPaid) {
            val payId = previousLinkedPayId.ifBlank { LedgerMath.uid("pay") }
            dao.upsertPayment(
                PaymentEntity(
                    id = payId,
                    storeId = purchase.storeId,
                    date = purchase.date,
                    amount = purchase.amount
                )
            )
            purchase.copy(isPaid = true, linkedPaymentId = payId)
        } else {
            if (previousLinkedPayId.isNotBlank()) {
                dao.deletePayment(previousLinkedPayId)
            }
            purchase.copy(isPaid = false, linkedPaymentId = "")
        }

        dao.upsertPurchase(finalPurchase)
        if (finalPurchase.storeId.isNotBlank()) {
            settingsStore.setLastStoreId(finalPurchase.storeId)
        }
        if (finalPurchase.date.isNotBlank()) {
            settingsStore.setLastPurchaseDate(finalPurchase.date)
        }
    }

    suspend fun deletePurchase(id: String) {
        val existing = dao.findPurchaseById(id)
        if (existing != null && existing.linkedPaymentId.isNotBlank()) {
            dao.deletePayment(existing.linkedPaymentId)
        }
        dao.deletePurchase(id)
    }

    // Products
    suspend fun saveProduct(product: ProductEntity, previousName: String? = null) {
        dao.upsertProduct(product)
        if (!previousName.isNullOrBlank() && !previousName.equals(product.name, ignoreCase = true)) {
            dao.renamePurchasesProduct(previousName, product.name)
        }
    }

    suspend fun deleteProduct(id: String) {
        dao.deleteProduct(id)
        dao.deletePriceWatchByProduct(id)
    }

    suspend fun updateProductCategory(product: ProductEntity, categoryId: String) {
        dao.upsertProduct(product.copy(categoryId = categoryId))
    }

    // Categories
    suspend fun saveCategory(category: CategoryEntity) = dao.upsertCategory(category)

    suspend fun deleteCategory(id: String) {
        dao.deleteCategory(id)
        dao.clearCategoryFromProducts(id)
    }

    // Stores
    suspend fun saveStore(store: StoreEntity) = dao.upsertStore(store)

    suspend fun reorderStores(stores: List<StoreEntity>) {
        val reindexed = stores.mapIndexed { idx, s -> s.copy(sortOrder = idx) }
        dao.upsertStores(reindexed)
    }

    suspend fun deleteStore(id: String) = dao.deleteStore(id)

    // Payments
    suspend fun savePayment(payment: PaymentEntity) = dao.upsertPayment(payment)

    suspend fun deletePayment(id: String) = dao.deletePayment(id)

    // Shopping Plan / Cart
    suspend fun saveShoppingPlanItem(item: ShoppingPlanEntity) = dao.upsertShoppingPlanItem(item)

    suspend fun deleteShoppingPlanItem(id: String) = dao.deleteShoppingPlanItem(id)

    // Notes
    suspend fun saveNote(note: NoteEntity) = dao.upsertNote(note)

    suspend fun deleteNote(id: String) = dao.deleteNote(id)

    // Budgets
    suspend fun saveBudget(budget: BudgetEntity) = dao.upsertBudget(budget)

    suspend fun deleteBudget(id: String) = dao.deleteBudget(id)

    // Price Watch
    suspend fun savePriceWatch(watch: PriceWatchEntity) = dao.upsertPriceWatch(watch)

    suspend fun deletePriceWatch(id: String) = dao.deletePriceWatch(id)

    // Reminders
    suspend fun saveReminder(reminder: ReminderEntity) = dao.upsertReminder(reminder)

    suspend fun deleteReminder(id: String) = dao.deleteReminder(id)

    // Units
    suspend fun saveUnit(unit: UnitEntity) = dao.upsertUnit(unit)

    suspend fun deleteUnit(id: String) = dao.deleteUnit(id)

    // Settings
    suspend fun setThemeMode(mode: ThemeMode) = settingsStore.setThemeMode(mode)

    suspend fun setAccentColor(accent: AccentColor) = settingsStore.setAccentColor(accent)

    suspend fun setGithubProfile(profile: String) = settingsStore.setGithubProfile(profile)

    suspend fun setScaleUnits(units: List<String>) = settingsStore.setScaleUnits(units)

    suspend fun setCustomStoreCategories(categories: List<String>) =
        settingsStore.setCustomStoreCategories(categories)

    suspend fun setPriceIncreaseRange(range: PriceIncreaseRange) =
        settingsStore.setPriceIncreaseRange(range)

    suspend fun setHomeSpendingTimeframe(timeframe: HomeSpendingTimeframe) =
        settingsStore.setHomeSpendingTimeframe(timeframe)

    suspend fun setDefaultDateMode(mode: DefaultDateMode) =
        settingsStore.setDefaultDateMode(mode)

    suspend fun setPriorityTile(tile: PriorityMenuTile) =
        settingsStore.setPriorityTile(tile)

    // Clear & Import
    suspend fun clearAllData() {
        dao.clearAllAndSeedUnits(defaultUnits())
        settingsStore.setThemeMode(ThemeMode.SYSTEM)
        settingsStore.setAccentColor(AccentColor.MINT)
        settingsStore.setCurrencySymbol("₹")
        settingsStore.setLastStoreId("")
        settingsStore.setScaleUnits(defaultScaleUnits())
        settingsStore.setCustomStoreCategories(emptyList())
        settingsStore.setPriceIncreaseRange(PriceIncreaseRange.ONE_MONTH)
        settingsStore.setHomeSpendingTimeframe(HomeSpendingTimeframe.CURRENT_MONTH)
        settingsStore.setDefaultDateMode(DefaultDateMode.TODAY)
        settingsStore.setLastPurchaseDate("")
        settingsStore.setPriorityTile(PriorityMenuTile.SHOPPING_PLAN)
    }

    suspend fun restoreSnapshot(snapshot: BasketDataSnapshot) {
        dao.replaceAllData(
            purchases = snapshot.purchases,
            products = snapshot.products,
            categories = snapshot.categories,
            stores = snapshot.stores,
            payments = snapshot.payments,
            shoppingPlan = snapshot.shoppingPlan,
            notes = snapshot.notes,
            budgets = snapshot.budgets,
            priceWatch = snapshot.priceWatch,
            reminders = snapshot.reminders,
            units = snapshot.units.ifEmpty { defaultUnits() }
        )
        settingsStore.setThemeMode(snapshot.settings.themeMode)
        settingsStore.setAccentColor(snapshot.settings.accentColor)
        settingsStore.setCurrencySymbol(snapshot.settings.currencySymbol)
        settingsStore.setScaleUnits(snapshot.settings.scaleUnits)
        settingsStore.setCustomStoreCategories(snapshot.settings.customStoreCategories)
        settingsStore.setPriceIncreaseRange(snapshot.settings.priceIncreaseRange)
        settingsStore.setHomeSpendingTimeframe(snapshot.settings.homeSpendingTimeframe)
        settingsStore.setDefaultDateMode(snapshot.settings.defaultDateMode)
        settingsStore.setPriorityTile(snapshot.settings.priorityTile)
        if (snapshot.settings.lastPurchaseDate.isNotBlank()) {
            settingsStore.setLastPurchaseDate(snapshot.settings.lastPurchaseDate)
        }
        if (snapshot.settings.githubProfile.isNotBlank()) {
            settingsStore.setGithubProfile(snapshot.settings.githubProfile)
        }
    }

    suspend fun importCsvPurchases(purchases: List<PurchaseEntity>) {
        purchases.forEach { p ->
            ensureProductRegistered(p.productName, p.unit, p.categoryId)
        }
        dao.upsertPurchases(purchases)
    }

    private data class FirstBatch(
        val purchases: List<PurchaseEntity>,
        val products: List<ProductEntity>,
        val categories: List<CategoryEntity>,
        val stores: List<StoreEntity>,
        val payments: List<PaymentEntity>
    )

    private data class SecondBatch(
        val plan: List<ShoppingPlanEntity>,
        val notes: List<NoteEntity>,
        val budgets: List<BudgetEntity>,
        val watch: List<PriceWatchEntity>,
        val reminders: List<ReminderEntity>
    )
}
