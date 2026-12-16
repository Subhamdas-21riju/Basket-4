package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BasketBackupCodec
import com.example.data.BasketRepository
import com.example.data.local.BasketDatabase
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
import com.example.domain.LedgerMath
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max

enum class BasketTab(val label: String) {
    HOME("Home"),
    MONTHS("Months"),
    ANALYSIS("Analysis"),
    MENU("Menu")
}

sealed interface BasketSubScreen {
    data class MonthDetail(val monthKey: String) : BasketSubScreen
    data object PriceChangesAll : BasketSubScreen
    data object Products : BasketSubScreen
    data class ProductDetail(val productId: String) : BasketSubScreen
    data object Categories : BasketSubScreen
    data class CategoryDetail(val categoryId: String) : BasketSubScreen
    data object Stores : BasketSubScreen
    data class StoreDetail(val storeId: String) : BasketSubScreen
    data class StoreMonthPurchases(val storeId: String, val monthKey: String) : BasketSubScreen
    data object PaymentRecords : BasketSubScreen
    data object Dues : BasketSubScreen
    data class StorePayments(val storeId: String) : BasketSubScreen
    data object ShoppingPlan : BasketSubScreen
    data object Notes : BasketSubScreen
    data object Budgets : BasketSubScreen
    data object PriceWatch : BasketSubScreen
    data object Reminders : BasketSubScreen
    data object Settings : BasketSubScreen
    data object AboutApp : BasketSubScreen
    data object Units : BasketSubScreen
}

sealed interface BasketSheet {
    data class PurchaseForm(
        val existing: PurchaseEntity? = null,
        val presetStoreId: String = "",
        val presetDate: String = "",
        val presetProductName: String = "",
        val presetQuantity: Double = 1.0,
        val presetUnit: String = "",
        val presetAmount: Double? = null
    ) : BasketSheet

    data class ProductForm(val existing: ProductEntity? = null) : BasketSheet
    data class ProductHoldActions(val productId: String, val categoryId: String? = null) : BasketSheet
    data class CategoryForm(val existing: CategoryEntity? = null) : BasketSheet
    data class CategoryHoldActions(val categoryId: String) : BasketSheet
    data class CategoryAddProducts(val categoryId: String) : BasketSheet
    data class StoreForm(val existing: StoreEntity? = null, val returnToPurchase: Boolean = false) : BasketSheet
    data class StoreHoldActions(val storeId: String) : BasketSheet
    data class PaymentForm(val storeId: String, val existing: PaymentEntity? = null) : BasketSheet
    data object ShoppingPlanForm : BasketSheet
    data class NoteForm(val existing: NoteEntity? = null) : BasketSheet
    data class BudgetForm(val existing: BudgetEntity? = null) : BasketSheet
    data object PriceWatchForm : BasketSheet
    data class ReminderForm(val existing: ReminderEntity? = null) : BasketSheet
    data class UnitForm(val existing: UnitEntity? = null, val returnToPurchase: Boolean = false) : BasketSheet
    data object ExportOptions : BasketSheet
    data object ClearDataConfirm : BasketSheet
}

data class BasketUiState(
    val data: BasketDataSnapshot = BasketDataSnapshot(),
    val activeTab: BasketTab = BasketTab.HOME,
    val backStack: List<BasketSubScreen> = emptyList(),
    val searchQuery: String = "",
    val selectedAnalysisProduct: String = "",
    val activeSheet: BasketSheet? = null,
    val toastMessage: String? = null
) {
    val currentSubScreen: BasketSubScreen? get() = backStack.lastOrNull()
    val cartCount: Int get() = data.shoppingPlan.size
}

class BasketViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BasketRepository = BasketRepository(
        dao = BasketDatabase.getInstance(application).basketDao(),
        settingsStore = SettingsDataStore(application)
    )

    private val navState = MutableStateFlow(NavTransientState())
    private var toastJob: Job? = null

    val uiState: StateFlow<BasketUiState> = combine(
        repository.snapshotFlow,
        navState
    ) { snapshot, nav ->
        BasketUiState(
            data = snapshot,
            activeTab = nav.activeTab,
            backStack = nav.backStack,
            searchQuery = nav.searchQuery,
            selectedAnalysisProduct = nav.selectedAnalysisProduct,
            activeSheet = nav.activeSheet,
            toastMessage = nav.toastMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BasketUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultUnitsSeeded()
        }
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        navState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2300)
            navState.update { it.copy(toastMessage = null) }
        }
    }

    // Navigation
    fun selectTab(tab: BasketTab) {
        navState.update {
            it.copy(activeTab = tab, backStack = emptyList(), searchQuery = "")
        }
    }

    fun pushScreen(screen: BasketSubScreen) {
        navState.update {
            it.copy(backStack = it.backStack + screen, searchQuery = "")
        }
    }

    fun popScreen(): Boolean {
        val current = navState.value
        if (current.activeSheet != null) {
            closeSheet()
            return true
        }
        if (current.backStack.isNotEmpty()) {
            navState.update {
                it.copy(backStack = it.backStack.dropLast(1), searchQuery = "")
            }
            return true
        }
        if (current.activeTab != BasketTab.HOME) {
            selectTab(BasketTab.HOME)
            return true
        }
        return false
    }

    fun openProductByName(name: String) {
        val match = uiState.value.data.products.find { it.name.equals(name.trim(), ignoreCase = true) }
        if (match != null) {
            pushScreen(BasketSubScreen.ProductDetail(match.id))
        }
    }

    fun updateSearchQuery(query: String) {
        navState.update { it.copy(searchQuery = query) }
    }

    fun selectAnalysisProduct(name: String) {
        navState.update { it.copy(selectedAnalysisProduct = name) }
    }

    fun openSheet(sheet: BasketSheet) {
        navState.update { it.copy(activeSheet = sheet) }
    }

    fun closeSheet() {
        navState.update { it.copy(activeSheet = null) }
    }

    // Purchases
    fun savePurchase(
        id: String?,
        productName: String,
        quantity: Double,
        unit: String,
        amount: Double,
        date: String,
        storeId: String,
        categoryId: String,
        netWeightValue: Double? = null,
        netWeightUnit: String = "",
        isPaid: Boolean = false
    ) {
        val cleanName = productName.trim()
        if (cleanName.isBlank() || amount <= 0.0 || quantity <= 0.0) return
        val existing = id?.let { target -> uiState.value.data.purchases.find { it.id == target } }
        val cleanNetVal = netWeightValue?.takeIf { it > 0.0 }
        val cleanNetUnit = if (cleanNetVal != null) netWeightUnit.trim() else ""
        val entity = PurchaseEntity(
            id = existing?.id ?: LedgerMath.uid("pur"),
            productName = cleanName,
            quantity = quantity,
            unit = unit.ifBlank { "Kg" },
            amount = amount,
            date = date.ifBlank { LedgerMath.todayIso() },
            storeId = storeId,
            categoryId = categoryId,
            createdAt = existing?.createdAt ?: System.currentTimeMillis(),
            netWeightValue = cleanNetVal,
            netWeightUnit = cleanNetUnit,
            isPaid = if (storeId.isBlank()) true else isPaid,
            linkedPaymentId = existing?.linkedPaymentId.orEmpty()
        )
        viewModelScope.launch {
            repository.savePurchase(entity)
            closeSheet()
            showToast(if (existing != null) "Purchase updated" else "Purchase saved")
        }
    }

    fun deletePurchase(id: String) {
        viewModelScope.launch {
            repository.deletePurchase(id)
            closeSheet()
            showToast("Purchase deleted")
        }
    }

    // Products
    fun saveProduct(
        id: String?,
        name: String,
        preferredUnit: String,
        categoryId: String,
        brand: String
    ) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val existing = id?.let { target -> uiState.value.data.products.find { it.id == target } }
        viewModelScope.launch {
            if (existing != null) {
                repository.saveProduct(
                    product = existing.copy(
                        name = cleanName,
                        preferredUnit = preferredUnit.ifBlank { "Kg" },
                        categoryId = categoryId,
                        brand = brand.trim()
                    ),
                    previousName = existing.name
                )
                showToast("Product updated")
            } else {
                val created = repository.ensureProductRegistered(cleanName, preferredUnit, categoryId)
                if (created != null) {
                    repository.saveProduct(
                        created.copy(
                            preferredUnit = preferredUnit.ifBlank { "Kg" },
                            categoryId = categoryId,
                            brand = brand.trim()
                        )
                    )
                }
                showToast("Product added")
            }
            closeSheet()
        }
    }

    fun deleteProduct(id: String) {
        viewModelScope.launch {
            repository.deleteProduct(id)
            closeSheet()
            if (navState.value.backStack.lastOrNull() is BasketSubScreen.ProductDetail) {
                navState.update { it.copy(backStack = it.backStack.dropLast(1)) }
            }
            showToast("Product deleted")
        }
    }

    fun toggleProductInCategory(product: ProductEntity, categoryId: String, assign: Boolean) {
        viewModelScope.launch {
            repository.updateProductCategory(product, if (assign) categoryId else "")
        }
    }

    fun quickCreateProductInCategory(name: String, unit: String, categoryId: String) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        viewModelScope.launch {
            val prod = repository.ensureProductRegistered(cleanName, unit, categoryId)
            if (prod != null && prod.categoryId != categoryId) {
                repository.updateProductCategory(prod, categoryId)
            }
            showToast("Added $cleanName")
        }
    }

    // Categories
    fun saveCategory(id: String?, name: String, note: String) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val existing = id?.let { target -> uiState.value.data.categories.find { it.id == target } }
        val entity = CategoryEntity(
            id = existing?.id ?: LedgerMath.uid("cat"),
            name = cleanName,
            note = note.trim()
        )
        viewModelScope.launch {
            repository.saveCategory(entity)
            closeSheet()
            showToast(if (existing != null) "Category updated" else "Category created")
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            repository.deleteCategory(id)
            closeSheet()
            if (navState.value.backStack.lastOrNull() is BasketSubScreen.CategoryDetail) {
                navState.update { it.copy(backStack = it.backStack.dropLast(1)) }
            }
            showToast("Category deleted")
        }
    }

    // Stores
    fun saveStore(id: String?, name: String, category: String, note: String, returnToPurchase: Boolean = false) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val stores = uiState.value.data.stores
        val existing = id?.let { target -> stores.find { it.id == target } }
        val entity = StoreEntity(
            id = existing?.id ?: LedgerMath.uid("store"),
            name = cleanName,
            category = category.ifBlank { "Grocery shop" },
            note = note.trim(),
            sortOrder = existing?.sortOrder ?: stores.size
        )
        viewModelScope.launch {
            repository.saveStore(entity)
            if (returnToPurchase) {
                openSheet(BasketSheet.PurchaseForm(presetStoreId = entity.id))
            } else {
                closeSheet()
            }
            showToast(if (existing != null) "Store updated" else "Store added")
        }
    }

    fun moveStoreUp(index: Int) {
        val list = uiState.value.data.stores.toMutableList()
        if (list.size <= 1 || index !in list.indices) return
        val target = if (index == 0) list.lastIndex else index - 1
        val tmp = list[index]
        list[index] = list[target]
        list[target] = tmp
        viewModelScope.launch {
            repository.reorderStores(list)
        }
    }

    fun deleteStore(id: String) {
        viewModelScope.launch {
            repository.deleteStore(id)
            closeSheet()
            if (navState.value.backStack.lastOrNull() is BasketSubScreen.StoreDetail) {
                navState.update { it.copy(backStack = it.backStack.dropLast(1)) }
            }
            showToast("Store deleted")
        }
    }

    // Payments (Separate Khata Ledger)
    fun savePayment(id: String?, storeId: String, date: String, amount: Double) {
        if (storeId.isBlank() || amount <= 0.0) return
        val existing = id?.let { target -> uiState.value.data.payments.find { it.id == target } }
        val entity = PaymentEntity(
            id = existing?.id ?: LedgerMath.uid("pay"),
            storeId = storeId,
            date = date.ifBlank { LedgerMath.todayIso() },
            amount = amount
        )
        viewModelScope.launch {
            repository.savePayment(entity)
            closeSheet()
            showToast(if (existing != null) "Payment updated" else "Paid record saved")
        }
    }

    fun deletePayment(id: String) {
        viewModelScope.launch {
            repository.deletePayment(id)
            showToast("Payment deleted")
        }
    }

    // Shopping Plan / Working Interactive Cart
    fun addShoppingPlanItem(productName: String, quantity: Double, unit: String, month: String, note: String) {
        val cleanName = productName.trim()
        if (cleanName.isBlank() || quantity <= 0.0) return
        val entity = ShoppingPlanEntity(
            id = LedgerMath.uid("plan"),
            productName = cleanName,
            quantity = quantity,
            unit = unit.ifBlank { "Kg" },
            month = month.ifBlank { LedgerMath.currentMonthKey() },
            note = note.trim(),
            inCart = false
        )
        viewModelScope.launch {
            repository.saveShoppingPlanItem(entity)
            closeSheet()
            showToast("Added to shopping plan")
        }
    }

    fun stepShoppingPlanQuantity(item: ShoppingPlanEntity, delta: Double) {
        val step = when (item.unit.lowercase()) {
            "g", "ml" -> delta * 100.0
            else -> delta
        }
        val nextQty = max(if (item.unit.lowercase() in setOf("g", "ml")) 50.0 else 0.5, item.quantity + step)
        viewModelScope.launch {
            repository.saveShoppingPlanItem(item.copy(quantity = nextQty))
        }
    }

    fun togglePlanItemInCart(item: ShoppingPlanEntity) {
        viewModelScope.launch {
            repository.saveShoppingPlanItem(item.copy(inCart = !item.inCart))
        }
    }

    fun deleteShoppingPlanItem(id: String) {
        viewModelScope.launch {
            repository.deleteShoppingPlanItem(id)
            showToast("Removed from plan")
        }
    }

    fun markPlanItemBought(item: ShoppingPlanEntity) {
        val snapshot = uiState.value.data
        val est = LedgerMath.estimatePlanItemCost(
            item.productName,
            item.quantity,
            item.unit,
            snapshot.purchases,
            snapshot.units
        )
        viewModelScope.launch {
            repository.deleteShoppingPlanItem(item.id)
            openSheet(
                BasketSheet.PurchaseForm(
                    presetProductName = item.productName,
                    presetQuantity = item.quantity,
                    presetUnit = item.unit,
                    presetAmount = if (est > 0.0) est else null
                )
            )
        }
    }

    fun checkoutSelectedCartItems() {
        val snapshot = uiState.value.data
        val selected = snapshot.shoppingPlan.filter { it.inCart }
        if (selected.isEmpty()) {
            showToast("Tap items to select for checkout")
            return
        }
        viewModelScope.launch {
            var loggedCount = 0
            selected.forEach { item ->
                val est = LedgerMath.estimatePlanItemCost(
                    item.productName,
                    item.quantity,
                    item.unit,
                    snapshot.purchases,
                    snapshot.units
                )
                if (est > 0.0) {
                    repository.savePurchase(
                        PurchaseEntity(
                            id = LedgerMath.uid("pur"),
                            productName = item.productName,
                            quantity = item.quantity,
                            unit = item.unit,
                            amount = est,
                            date = LedgerMath.todayIso(),
                            createdAt = System.currentTimeMillis() + loggedCount
                        )
                    )
                    repository.deleteShoppingPlanItem(item.id)
                    loggedCount++
                }
            }
            if (loggedCount > 0) {
                showToast("Checked out $loggedCount ${if (loggedCount == 1) "item" else "items"} to ledger")
            } else {
                // First selected item has no prior price -> open prefilled purchase form
                markPlanItemBought(selected.first())
            }
        }
    }

    // Notes
    fun saveNote(id: String?, title: String, body: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return
        val existing = id?.let { target -> uiState.value.data.notes.find { it.id == target } }
        val today = LedgerMath.todayIso()
        val entity = NoteEntity(
            id = existing?.id ?: LedgerMath.uid("note"),
            title = cleanTitle,
            body = body.trim(),
            date = existing?.date ?: today,
            updatedAt = today
        )
        viewModelScope.launch {
            repository.saveNote(entity)
            closeSheet()
            showToast(if (existing != null) "Note updated" else "Note saved")
        }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch {
            repository.deleteNote(id)
            closeSheet()
            showToast("Note deleted")
        }
    }

    // Budgets
    fun saveBudget(id: String?, name: String, amount: Double, period: String, categoryId: String) {
        val cleanName = name.trim()
        if (cleanName.isBlank() || amount <= 0.0) return
        val existing = id?.let { target -> uiState.value.data.budgets.find { it.id == target } }
        val entity = BudgetEntity(
            id = existing?.id ?: LedgerMath.uid("bud"),
            name = cleanName,
            amount = amount,
            period = period.ifBlank { "Monthly" },
            categoryId = categoryId,
            startDate = existing?.startDate ?: LedgerMath.todayIso()
        )
        viewModelScope.launch {
            repository.saveBudget(entity)
            closeSheet()
            showToast(if (existing != null) "Budget updated" else "Budget saved")
        }
    }

    fun deleteBudget(id: String) {
        viewModelScope.launch {
            repository.deleteBudget(id)
            closeSheet()
            showToast("Budget deleted")
        }
    }

    // Price Watch
    fun addPriceWatch(productId: String, storeId: String) {
        val prod = uiState.value.data.products.find { it.id == productId } ?: return
        val entity = PriceWatchEntity(
            id = LedgerMath.uid("watch"),
            productId = prod.id,
            productName = prod.name,
            storeId = storeId
        )
        viewModelScope.launch {
            repository.savePriceWatch(entity)
            closeSheet()
            showToast("Added to Price Watch")
        }
    }

    fun deletePriceWatch(id: String) {
        viewModelScope.launch {
            repository.deletePriceWatch(id)
            showToast("Removed from Price Watch")
        }
    }

    // Reminders
    fun saveReminder(id: String?, title: String, date: String, time: String, note: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return
        val existing = id?.let { target -> uiState.value.data.reminders.find { it.id == target } }
        val entity = ReminderEntity(
            id = existing?.id ?: LedgerMath.uid("rem"),
            title = cleanTitle,
            date = date.ifBlank { LedgerMath.todayIso() },
            time = time,
            note = note.trim(),
            completed = existing?.completed ?: false
        )
        viewModelScope.launch {
            repository.saveReminder(entity)
            closeSheet()
            showToast(if (existing != null) "Reminder updated" else "Reminder saved")
        }
    }

    fun toggleReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.saveReminder(reminder.copy(completed = !reminder.completed))
            showToast(if (!reminder.completed) "Marked completed" else "Marked upcoming")
        }
    }

    fun deleteReminder(id: String) {
        viewModelScope.launch {
            repository.deleteReminder(id)
            showToast("Reminder deleted")
        }
    }

    // Units
    fun saveUnit(
        id: String?,
        symbol: String,
        name: String,
        baseLabel: String,
        factorToBase: Double,
        returnToPurchase: Boolean
    ) {
        val cleanSym = symbol.trim()
        val cleanName = name.trim()
        if (cleanSym.isBlank() || cleanName.isBlank()) return
        val units = uiState.value.data.units
        val existing = id?.let { target -> units.find { it.id == target } }
        val entity = UnitEntity(
            id = existing?.id ?: LedgerMath.uid("u"),
            symbol = cleanSym,
            name = cleanName,
            type = existing?.type ?: "custom",
            baseLabel = baseLabel.trim().ifBlank { "1 $cleanSym" },
            factorToBase = if (factorToBase > 0.0) factorToBase else 1.0,
            sortOrder = existing?.sortOrder ?: units.size
        )
        viewModelScope.launch {
            repository.saveUnit(entity)
            if (returnToPurchase) {
                openSheet(BasketSheet.PurchaseForm(presetUnit = entity.symbol))
            } else {
                closeSheet()
            }
            showToast(if (existing != null) "Unit updated" else "Unit added")
        }
    }

    fun deleteUnit(id: String) {
        if (uiState.value.data.units.size <= 1) {
            showToast("Keep at least one unit")
            return
        }
        viewModelScope.launch {
            repository.deleteUnit(id)
            showToast("Unit removed")
        }
    }

    // Theme & Data Management
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun setAccentColor(accent: AccentColor) {
        viewModelScope.launch {
            repository.setAccentColor(accent)
        }
    }

    fun setGithubProfile(profile: String) {
        viewModelScope.launch {
            repository.setGithubProfile(profile)
            showToast("GitHub profile saved")
        }
    }

    fun addScaleUnit(rawUnit: String) {
        val clean = rawUnit.trim()
        if (clean.isBlank()) return
        val current = uiState.value.data.settings.scaleUnits
        if (current.any { it.equals(clean, ignoreCase = true) }) {
            showToast("$clean already exists")
            return
        }
        viewModelScope.launch {
            repository.setScaleUnits(current + clean)
            showToast("Added scale unit $clean")
        }
    }

    fun removeScaleUnit(unit: String) {
        val current = uiState.value.data.settings.scaleUnits
        if (current.size <= 1) {
            showToast("Keep at least one scale unit")
            return
        }
        viewModelScope.launch {
            repository.setScaleUnits(current.filterNot { it.equals(unit, ignoreCase = true) })
            showToast("Removed $unit")
        }
    }

    fun addStoreCategory(rawCategory: String) {
        val clean = rawCategory.trim()
        if (clean.isBlank()) return
        val all = uiState.value.data.settings.allStoreCategories
        if (all.any { it.equals(clean, ignoreCase = true) }) return
        val currentCustom = uiState.value.data.settings.customStoreCategories
        viewModelScope.launch {
            repository.setCustomStoreCategories(currentCustom + clean)
            showToast("Added store category $clean")
        }
    }

    fun setPriceIncreaseRange(range: PriceIncreaseRange) {
        viewModelScope.launch {
            repository.setPriceIncreaseRange(range)
        }
    }

    fun setHomeSpendingTimeframe(timeframe: HomeSpendingTimeframe) {
        viewModelScope.launch {
            repository.setHomeSpendingTimeframe(timeframe)
        }
    }

    fun setDefaultDateMode(mode: DefaultDateMode) {
        viewModelScope.launch {
            repository.setDefaultDateMode(mode)
        }
    }

    fun setPriorityTile(tile: PriorityMenuTile) {
        viewModelScope.launch {
            repository.setPriorityTile(tile)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            navState.update { NavTransientState(toastMessage = "All data cleared") }
            delay(2300)
            navState.update { it.copy(toastMessage = null) }
        }
    }

    fun buildJsonBackup(): String = BasketBackupCodec.toJson(uiState.value.data)

    fun buildAllPurchasesCsv(): String {
        val d = uiState.value.data
        return BasketBackupCodec.purchasesToCsv(d.purchases, d.stores, d.categories, d.units)
    }

    fun buildMonthCsv(monthKey: String): String {
        val d = uiState.value.data
        val filtered = d.purchases.filter { it.date.startsWith(monthKey) }
        return BasketBackupCodec.purchasesToCsv(filtered, d.stores, d.categories, d.units)
    }

    fun importFileContent(fileName: String?, rawText: String) {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) {
            showToast("Selected file is empty")
            return
        }
        viewModelScope.launch {
            try {
                if (fileName?.endsWith(".json", ignoreCase = true) == true || trimmed.startsWith("{")) {
                    val snapshot = BasketBackupCodec.fromJson(trimmed)
                    repository.restoreSnapshot(snapshot)
                    showToast("JSON backup restored")
                } else {
                    val parsed = BasketBackupCodec.parseCsvPurchases(trimmed)
                    if (parsed.isEmpty()) {
                        showToast("No valid purchase rows found")
                    } else {
                        repository.importCsvPurchases(parsed)
                        showToast("Imported ${parsed.size} purchases")
                    }
                }
            } catch (_: Exception) {
                showToast("Invalid import file")
            }
        }
    }

    private data class NavTransientState(
        val activeTab: BasketTab = BasketTab.HOME,
        val backStack: List<BasketSubScreen> = emptyList(),
        val searchQuery: String = "",
        val selectedAnalysisProduct: String = "",
        val activeSheet: BasketSheet? = null,
        val toastMessage: String? = null
    )
}
