package com.example.escangasto.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.escangasto.data.model.CategoryEntity
import com.example.escangasto.data.model.ExpenseEntity
import com.example.escangasto.data.model.IncomeEntity

/**
 * Base de datos principal de la aplicación.
 */
@Database(
    entities = [ExpenseEntity::class, IncomeEntity::class, CategoryEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun expenseDao(): ExpenseDao

    abstract fun incomeDao(): IncomeDao

    abstract fun categoryDao(): CategoryDao

    companion object {
        /**
         * Migración de v1 a v2: crea las tablas de ingresos y categorías,
         * y siembra las categorías por defecto.
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `incomes` (" +
                        "`id` INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT, " +
                        "`concept` TEXT NOT NULL, " +
                        "`amount` REAL NOT NULL, " +
                        "`date` TEXT NOT NULL, " +
                        "`time` TEXT NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `categories` (" +
                        "`id` INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT, " +
                        "`name` TEXT NOT NULL)"
                )
                val defaults = listOf("Comida", "Transporte", "Ocio", "Otros", "Salud", "Viajes")
                defaults.forEach { name ->
                    db.execSQL("INSERT INTO categories (name) VALUES (?)", arrayOf(name))
                }
            }
        }

        /** Conserva los ingresos existentes como ingresos ordinarios. */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE incomes ADD COLUMN isPeriodBoundary INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Obtiene la instancia única de la base de datos (Singleton).
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "escan_gasto_database"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
