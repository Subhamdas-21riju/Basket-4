package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "purchases")
data class PurchaseEntity(
    @PrimaryKey val id: String,
    val productName: String,
    val quantity: Double,
    val unit: String,
    val amount: Double,
    val date: String,
    val storeId: String = "",
    val categoryId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val netWeightValue: Double? = null,
    val netWeightUnit: String = "",
    val isPaid: Boolean = false,
    val linkedPaymentId: String = ""
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val preferredUnit: String = "Kg",
    val categoryId: String = "",
    val brand: String = "",
    val createdAt: String = ""
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val note: String = ""
)

@Entity(tableName = "stores")
data class StoreEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String = "Grocery shop",
    val note: String = "",
    val sortOrder: Int = 0
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val id: String,
    val storeId: String,
    val date: String,
    val amount: Double
)

@Entity(tableName = "shopping_plan")
data class ShoppingPlanEntity(
    @PrimaryKey val id: String,
    val productName: String,
    val quantity: Double,
    val unit: String,
    val month: String,
    val note: String = "",
    val inCart: Boolean = false
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val date: String,
    val updatedAt: String
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val amount: Double,
    val period: String = "Monthly",
    val categoryId: String = "",
    val startDate: String = ""
)

@Entity(tableName = "price_watch")
data class PriceWatchEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val productName: String,
    val storeId: String = ""
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: String,
    val title: String,
    val date: String,
    val time: String = "",
    val note: String = "",
    val completed: Boolean = false
)

@Entity(tableName = "units")
data class UnitEntity(
    @PrimaryKey val id: String,
    val symbol: String,
    val name: String,
    val type: String = "count",
    val baseLabel: String,
    val factorToBase: Double = 1.0,
    val sortOrder: Int = 0
)

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    DARK("dark"),
    LIGHT("light");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.find { it.key == key } ?: SYSTEM
    }
}

enum class AccentColor(val key: String, val label: String) {
    MINT("mint", "Mint"),
    RED("red", "Red"),
    YELLOW("yellow", "Yellow"),
    BLUE("blue", "Blue"),
    PURPLE("purple", "Purple"),
    STONE_BEIGE("stone_beige", "Stone Beige"),
    MONOCHROME("monochrome", "Black & White");

    companion object {
        fun fromKey(key: String?): AccentColor = entries.find { it.key == key } ?: MINT
    }
}

enum class PriceIncreaseRange(val key: String, val label: String) {
    ONE_MONTH("1m", "1 Month"),
    THREE_MONTHS("3m", "3 Months");

    companion object {
        fun fromKey(key: String?): PriceIncreaseRange = entries.find { it.key == key } ?: ONE_MONTH
    }
}

enum class HomeSpendingTimeframe(val key: String, val label: String) {
    CURRENT_MONTH("current_month", "Current month"),
    PREVIOUS_MONTH("previous_month", "Previous month"),
    THIS_QUARTER("this_quarter", "This quarter"),
    THIS_YEAR("this_year", "This year");

    companion object {
        fun fromKey(key: String?): HomeSpendingTimeframe = entries.find { it.key == key } ?: CURRENT_MONTH
    }
}

enum class DefaultDateMode(val key: String, val label: String) {
    TODAY("today", "Today as default date"),
    LAST_CHOSEN("last_chosen", "Last chosen date as default date");

    companion object {
        fun fromKey(key: String?): DefaultDateMode = entries.find { it.key == key } ?: TODAY
    }
}

enum class PriorityMenuTile(
    val key: String,
    val label: String,
    val subtitle: String
) {
    PRODUCTS("products", "Products", "Manage products and price history"),
    CATEGORIES("categories", "Categories", "Group items and organize shelves"),
    STORES("stores", "Stores", "Yearly spend & month-wise drill-down"),
    PAYMENT_RECORDS("payment_records", "Payment records", "Store purchases, payments & dues"),
    SHOPPING_PLAN("shopping_plan", "Shopping Plan", "Interactive cart & grocery estimator"),
    NOTES("notes", "Notes", "Save lists, ideas and reminders"),
    BUDGETS("budgets", "Budgets", "Monthly & category spending limits"),
    PRICE_WATCH("price_watch", "Price Watch", "Search & track all product prices"),
    REMINDERS("reminders", "Reminders", "Payment and shopping alerts"),
    SETTINGS("settings", "Settings", "Themes, scale units, dates & backup");

    companion object {
        fun fromKey(key: String?): PriorityMenuTile = entries.find { it.key == key } ?: SHOPPING_PLAN
    }
}

fun defaultScaleUnits(): List<String> = listOf("packet", "carton", "lot")

fun defaultStoreCategories(): List<String> = listOf(
    "Supermarket",
    "Online grocery",
    "E-commerce",
    "Grocery shop",
    "Wholesale",
    "Dairy & Bakery"
)

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentColor: AccentColor = AccentColor.MINT,
    val currencySymbol: String = "₹",
    val lastStoreId: String = "",
    val githubProfile: String = "https://github.com/Subhamdas-21riju",
    val scaleUnits: List<String> = defaultScaleUnits(),
    val customStoreCategories: List<String> = emptyList(),
    val priceIncreaseRange: PriceIncreaseRange = PriceIncreaseRange.ONE_MONTH,
    val homeSpendingTimeframe: HomeSpendingTimeframe = HomeSpendingTimeframe.CURRENT_MONTH,
    val defaultDateMode: DefaultDateMode = DefaultDateMode.TODAY,
    val lastPurchaseDate: String = "",
    val priorityTile: PriorityMenuTile = PriorityMenuTile.SHOPPING_PLAN
) {
    val allStoreCategories: List<String>
        get() = (defaultStoreCategories() + customStoreCategories)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
}

data class BasketDataSnapshot(
    val purchases: List<PurchaseEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val stores: List<StoreEntity> = emptyList(),
    val payments: List<PaymentEntity> = emptyList(),
    val shoppingPlan: List<ShoppingPlanEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val priceWatch: List<PriceWatchEntity> = emptyList(),
    val reminders: List<ReminderEntity> = emptyList(),
    val units: List<UnitEntity> = defaultUnits(),
    val settings: AppSettings = AppSettings()
)

fun defaultUnits(): List<UnitEntity> = listOf(
    UnitEntity("u_kg", "Kg", "Kilogram", "weight", "1 kg", 1.0, 0),
    UnitEntity("u_g", "g", "Gram", "weight", "100 g", 0.01, 1),
    UnitEntity("u_lit", "Lit", "Litre", "volume", "1 L", 1.0, 2),
    UnitEntity("u_ml", "ml", "Millilitre", "volume", "100 ml", 0.01, 3),
    UnitEntity("u_dz", "dz", "Dozen", "count", "1 dz", 1.0, 4),
    UnitEntity("u_sachet", "sachet", "Sachet", "count", "1 sachet", 1.0, 5),
    UnitEntity("u_piece", "piece", "Piece", "count", "1 piece", 1.0, 6),
    UnitEntity("u_pack", "pack", "Pack", "count", "1 pack", 1.0, 7)
)
