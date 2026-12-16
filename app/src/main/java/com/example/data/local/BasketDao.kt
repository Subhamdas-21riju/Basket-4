package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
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
import com.example.data.model.UnitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BasketDao {
    // Purchases
    @Query("SELECT * FROM purchases ORDER BY date DESC, createdAt DESC")
    fun observePurchases(): Flow<List<PurchaseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPurchase(purchase: PurchaseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPurchases(purchases: List<PurchaseEntity>)

    @Query("SELECT * FROM purchases WHERE id = :id LIMIT 1")
    suspend fun findPurchaseById(id: String): PurchaseEntity?

    @Query("DELETE FROM purchases WHERE id = :id")
    suspend fun deletePurchase(id: String)

    @Query("UPDATE purchases SET productName = :newName WHERE LOWER(productName) = LOWER(:oldName)")
    suspend fun renamePurchasesProduct(oldName: String, newName: String)

    @Query("DELETE FROM purchases")
    suspend fun clearPurchases()

    // Products
    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE ASC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun findProductByName(name: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(products: List<ProductEntity>)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProduct(id: String)

    @Query("UPDATE products SET categoryId = '' WHERE categoryId = :categoryId")
    suspend fun clearCategoryFromProducts(categoryId: String)

    @Query("DELETE FROM products")
    suspend fun clearProducts()

    // Categories
    @Query("SELECT * FROM categories ORDER BY name COLLATE NOCASE ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategories(categories: List<CategoryEntity>)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteCategory(id: String)

    @Query("DELETE FROM categories")
    suspend fun clearCategories()

    // Stores
    @Query("SELECT * FROM stores ORDER BY sortOrder ASC, name COLLATE NOCASE ASC")
    fun observeStores(): Flow<List<StoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStore(store: StoreEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStores(stores: List<StoreEntity>)

    @Query("DELETE FROM stores WHERE id = :id")
    suspend fun deleteStore(id: String)

    @Query("DELETE FROM stores")
    suspend fun clearStores()

    // Payments
    @Query("SELECT * FROM payments ORDER BY date DESC")
    fun observePayments(): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayment(payment: PaymentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayments(payments: List<PaymentEntity>)

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun deletePayment(id: String)

    @Query("DELETE FROM payments")
    suspend fun clearPayments()

    // Shopping Plan / Cart
    @Query("SELECT * FROM shopping_plan ORDER BY month ASC, productName COLLATE NOCASE ASC")
    fun observeShoppingPlan(): Flow<List<ShoppingPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShoppingPlanItem(item: ShoppingPlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShoppingPlanItems(items: List<ShoppingPlanEntity>)

    @Query("DELETE FROM shopping_plan WHERE id = :id")
    suspend fun deleteShoppingPlanItem(id: String)

    @Query("DELETE FROM shopping_plan")
    suspend fun clearShoppingPlan()

    // Notes
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC, id DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotes(notes: List<NoteEntity>)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: String)

    @Query("DELETE FROM notes")
    suspend fun clearNotes()

    // Budgets
    @Query("SELECT * FROM budgets ORDER BY name COLLATE NOCASE ASC")
    fun observeBudgets(): Flow<List<BudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: BudgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudgets(budgets: List<BudgetEntity>)

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteBudget(id: String)

    @Query("DELETE FROM budgets")
    suspend fun clearBudgets()

    // Price Watch
    @Query("SELECT * FROM price_watch ORDER BY productName COLLATE NOCASE ASC")
    fun observePriceWatch(): Flow<List<PriceWatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPriceWatch(watch: PriceWatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPriceWatches(watches: List<PriceWatchEntity>)

    @Query("DELETE FROM price_watch WHERE id = :id")
    suspend fun deletePriceWatch(id: String)

    @Query("DELETE FROM price_watch WHERE productId = :productId")
    suspend fun deletePriceWatchByProduct(productId: String)

    @Query("DELETE FROM price_watch")
    suspend fun clearPriceWatch()

    // Reminders
    @Query("SELECT * FROM reminders ORDER BY completed ASC, date ASC, time ASC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ReminderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminders(reminders: List<ReminderEntity>)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminder(id: String)

    @Query("DELETE FROM reminders")
    suspend fun clearReminders()

    // Units
    @Query("SELECT * FROM units ORDER BY sortOrder ASC")
    fun observeUnits(): Flow<List<UnitEntity>>

    @Query("SELECT COUNT(*) FROM units")
    suspend fun countUnits(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUnit(unit: UnitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUnits(units: List<UnitEntity>)

    @Query("DELETE FROM units WHERE id = :id")
    suspend fun deleteUnit(id: String)

    @Query("DELETE FROM units")
    suspend fun clearUnits()

    @Transaction
    suspend fun clearAllAndSeedUnits(defaultUnits: List<UnitEntity>) {
        clearPurchases()
        clearProducts()
        clearCategories()
        clearStores()
        clearPayments()
        clearShoppingPlan()
        clearNotes()
        clearBudgets()
        clearPriceWatch()
        clearReminders()
        clearUnits()
        upsertUnits(defaultUnits)
    }

    @Transaction
    suspend fun replaceAllData(
        purchases: List<PurchaseEntity>,
        products: List<ProductEntity>,
        categories: List<CategoryEntity>,
        stores: List<StoreEntity>,
        payments: List<PaymentEntity>,
        shoppingPlan: List<ShoppingPlanEntity>,
        notes: List<NoteEntity>,
        budgets: List<BudgetEntity>,
        priceWatch: List<PriceWatchEntity>,
        reminders: List<ReminderEntity>,
        units: List<UnitEntity>
    ) {
        clearPurchases()
        clearProducts()
        clearCategories()
        clearStores()
        clearPayments()
        clearShoppingPlan()
        clearNotes()
        clearBudgets()
        clearPriceWatch()
        clearReminders()
        clearUnits()
        upsertPurchases(purchases)
        upsertProducts(products)
        upsertCategories(categories)
        upsertStores(stores)
        upsertPayments(payments)
        upsertShoppingPlanItems(shoppingPlan)
        upsertNotes(notes)
        upsertBudgets(budgets)
        upsertPriceWatches(priceWatch)
        upsertReminders(reminders)
        upsertUnits(units)
    }
}
