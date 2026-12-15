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
    val createdAt: Long = System.currentTimeMillis()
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

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentColor: AccentColor = AccentColor.MINT,
    val currencySymbol: String = "₹",
    val lastStoreId: String = "",
    val githubProfile: String = ""
)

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
