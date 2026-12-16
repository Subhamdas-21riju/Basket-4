package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 3,
    exportSchema = false
)
abstract class BasketDatabase : RoomDatabase() {
    abstract fun basketDao(): BasketDao

    companion object {
        @Volatile
        private var INSTANCE: BasketDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE purchases ADD COLUMN netWeightValue REAL DEFAULT NULL")
                db.execSQL("ALTER TABLE purchases ADD COLUMN netWeightUnit TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE purchases ADD COLUMN isPaid INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE purchases ADD COLUMN linkedPaymentId TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): BasketDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BasketDatabase::class.java,
                    "basket_ledger.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
