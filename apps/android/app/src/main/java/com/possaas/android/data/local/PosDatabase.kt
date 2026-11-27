package com.possaas.android.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.possaas.android.data.local.dao.CatalogDao
import com.possaas.android.data.local.dao.OrderDao
import com.possaas.android.data.local.dao.StoreSettingsDao
import com.possaas.android.data.local.entities.CategoryEntity
import com.possaas.android.data.local.entities.ModifierGroupEntity
import com.possaas.android.data.local.entities.ModifierOptionEntity
import com.possaas.android.data.local.entities.OrderEntity
import com.possaas.android.data.local.entities.OrderItemEntity
import com.possaas.android.data.local.entities.OrderItemModifierEntity
import com.possaas.android.data.local.entities.ProductEntity
import com.possaas.android.data.local.entities.ProductModifierGroupCrossRef
import com.possaas.android.data.local.entities.ProductVariantEntity
import com.possaas.android.data.local.entities.StoreSettingsEntity

@Database(
    entities = [
        CategoryEntity::class,
        ProductEntity::class,
        ProductVariantEntity::class,
        ModifierGroupEntity::class,
        ModifierOptionEntity::class,
        ProductModifierGroupCrossRef::class,
        OrderEntity::class,
        OrderItemEntity::class,
        OrderItemModifierEntity::class,
        StoreSettingsEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class PosDatabase : RoomDatabase() {

    abstract fun catalogDao(): CatalogDao
    abstract fun orderDao(): OrderDao
    abstract fun storeSettingsDao(): StoreSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: PosDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE store_settings ADD COLUMN printer_name TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE store_settings ADD COLUMN printer_address TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE store_settings ADD COLUMN printer_paper_width_mm INTEGER NOT NULL DEFAULT 58")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE order_item_modifiers ADD COLUMN quantity INTEGER NOT NULL DEFAULT 1")
                db.execSQL("UPDATE modifier_groups SET max_select = 0 WHERE id IN ('mod-food-addon', 'mod-drink-topping')")
            }
        }

        fun getInstance(context: Context): PosDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PosDatabase::class.java,
                    "pos_offline.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
