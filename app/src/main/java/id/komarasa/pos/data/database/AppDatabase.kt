package id.komarasa.pos.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import id.komarasa.pos.data.dao.ProductDao
import id.komarasa.pos.data.dao.TransactionDao
import id.komarasa.pos.data.dao.StoreSettingsDao
import id.komarasa.pos.data.dao.UserDao
import id.komarasa.pos.data.dao.CategoryDao
import id.komarasa.pos.data.dao.AuditLogDao
import id.komarasa.pos.data.model.Product
import id.komarasa.pos.data.model.TransactionEntity
import id.komarasa.pos.data.model.StoreSettings
import id.komarasa.pos.data.model.User
import id.komarasa.pos.data.model.CategoryEntity
import id.komarasa.pos.data.model.AuditLog
import id.komarasa.pos.security.PinHasher

@Database(
    entities = [
        Product::class,
        TransactionEntity::class,
        StoreSettings::class,
        User::class,
        CategoryEntity::class,
        AuditLog::class
    ],
    version = 8,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun transactionDao(): TransactionDao
    abstract fun storeSettingsDao(): StoreSettingsDao
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add salt column to users table
                db.execSQL("ALTER TABLE users ADD COLUMN salt TEXT NOT NULL DEFAULT ''")
                
                // Query existing users to convert their plaintext passwords/PINs to hashes with salt
                val cursor = db.query("SELECT id, username, passwordHash FROM users")
                if (cursor != null) {
                    try {
                        while (cursor.moveToNext()) {
                            val id = cursor.getInt(0)
                            val plainPin = cursor.getString(2) // previously stored as plaintext
                            
                            val salt = PinHasher.generateSalt()
                            val hashedPassword = PinHasher.hashPin(plainPin, salt)
                            
                            db.execSQL(
                                "UPDATE users SET passwordHash = ?, salt = ? WHERE id = ?",
                                arrayOf<Any>(hashedPassword, salt, id)
                            )
                        }
                    } finally {
                        cursor.close()
                    }
                }
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add isActive column to users table (boolean represented as INTEGER NOT NULL DEFAULT 1 in SQLite)
                db.execSQL("ALTER TABLE users ADD COLUMN isActive INTEGER NOT NULL DEFAULT 1")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Migrate products table (price REAL to INTEGER)
                db.execSQL("ALTER TABLE products RENAME TO products_old")
                db.execSQL("CREATE TABLE IF NOT EXISTS `products` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `category` TEXT NOT NULL, `price` INTEGER NOT NULL, `stock` INTEGER NOT NULL, `lowStockThreshold` INTEGER NOT NULL, `isSynced` INTEGER NOT NULL)")
                db.execSQL("INSERT INTO products (id, name, category, price, stock, lowStockThreshold, isSynced) SELECT id, name, category, CAST(price AS INTEGER), stock, lowStockThreshold, isSynced FROM products_old")
                db.execSQL("DROP TABLE products_old")

                // 2. Migrate transactions table (REAL fields to INTEGER)
                db.execSQL("ALTER TABLE transactions RENAME TO transactions_old")
                db.execSQL("CREATE TABLE IF NOT EXISTS `transactions` (`id` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `cashierName` TEXT NOT NULL, `paymentMethod` TEXT NOT NULL, `subtotal` INTEGER NOT NULL, `discount` INTEGER NOT NULL, `tax` INTEGER NOT NULL, `total` INTEGER NOT NULL, `amountPaid` INTEGER NOT NULL, `change` INTEGER NOT NULL, `itemsJson` TEXT NOT NULL, `isSynced` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("INSERT INTO transactions (id, timestamp, cashierName, paymentMethod, subtotal, discount, tax, total, amountPaid, change, itemsJson, isSynced) SELECT id, timestamp, cashierName, paymentMethod, CAST(subtotal AS INTEGER), CAST(discount AS INTEGER), CAST(tax AS INTEGER), CAST(total AS INTEGER), CAST(amountPaid AS INTEGER), CAST(change AS INTEGER), itemsJson, isSynced FROM transactions_old")
                db.execSQL("DROP TABLE transactions_old")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `audit_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `timestamp` INTEGER NOT NULL, `userId` INTEGER, `username` TEXT, `role` TEXT, `eventType` TEXT NOT NULL, `description` TEXT NOT NULL, `dataBefore` TEXT, `dataAfter` TEXT)")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "komarasa_pos_db"
                )
                .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
                .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
                .build()
                INSTANCE = instance
                instance
            }
        }

        fun closeDatabase() {
            synchronized(this) {
                INSTANCE?.close()
                INSTANCE = null
            }
        }

        fun checkpoint(context: Context) {
            val db = getDatabase(context)
            try {
                db.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

