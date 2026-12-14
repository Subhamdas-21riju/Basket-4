package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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

@Database(
    entities = [
        PurchaseEntity::class,
        ProductEntity::class,
        CategoryEntity::class,
        StoreEntity::class,
        PaymentEntity::class,
        ShoppingPlanEntity::class,
        NoteEntity::class,
        BudgetEntity::class,
        PriceWatchEntity::class,
        ReminderEntity::class,
        UnitEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BasketDatabase : RoomDatabase() {
    abstract fun basketDao(): BasketDao

    companion object {
        @Volatile
        private var INSTANCE: BasketDatabase? = null

        fun getInstance(context: Context): BasketDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BasketDatabase::class.java,
                    "basket_ledger.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
