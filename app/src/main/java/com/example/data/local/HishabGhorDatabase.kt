package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CashbookEntity
import com.example.data.model.CashbookType
import com.example.data.model.PartyEntity
import com.example.data.model.PartyType
import com.example.data.model.TransactionEntity
import com.example.data.model.TrashItemEntity
import com.example.data.model.TrashItemType
import com.example.data.model.TxType

class LedgerTypeConverters {
    @TypeConverter
    fun fromPartyType(value: PartyType): String = value.name

    @TypeConverter
    fun toPartyType(value: String): PartyType =
        runCatching { PartyType.valueOf(value) }.getOrDefault(PartyType.CUSTOMER)

    @TypeConverter
    fun fromTxType(value: TxType): String = value.name

    @TypeConverter
    fun toTxType(value: String): TxType =
        runCatching { TxType.valueOf(value) }.getOrDefault(TxType.GAVE)

    @TypeConverter
    fun fromCashbookType(value: CashbookType): String = value.name

    @TypeConverter
    fun toCashbookType(value: String): CashbookType =
        runCatching { CashbookType.valueOf(value) }.getOrDefault(CashbookType.SALE)

    @TypeConverter
    fun fromTrashItemType(value: TrashItemType): String = value.name

    @TypeConverter
    fun toTrashItemType(value: String): TrashItemType =
        runCatching { TrashItemType.valueOf(value) }.getOrDefault(TrashItemType.CASHBOOK)
}

@Database(
    entities = [
        PartyEntity::class,
        TransactionEntity::class,
        CashbookEntity::class,
        TrashItemEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(LedgerTypeConverters::class)
abstract class HishabGhorDatabase : RoomDatabase() {
    abstract fun ledgerDao(): LedgerDao

    companion object {
        @Volatile
        private var INSTANCE: HishabGhorDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `trash_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `itemType` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `subtitle` TEXT NOT NULL,
                        `amount` REAL NOT NULL,
                        `itemCount` INTEGER NOT NULL,
                        `payloadJson` TEXT NOT NULL,
                        `deletedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `transactions` ADD COLUMN `attachmentPath` TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE `transactions` ADD COLUMN `attachmentName` TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        fun getInstance(context: Context): HishabGhorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HishabGhorDatabase::class.java,
                    "hishabghor_ledger.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
