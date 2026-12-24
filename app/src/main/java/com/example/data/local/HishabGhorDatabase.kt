package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.data.model.CashbookEntity
import com.example.data.model.CashbookType
import com.example.data.model.PartyEntity
import com.example.data.model.PartyType
import com.example.data.model.TransactionEntity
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
}

@Database(
    entities = [PartyEntity::class, TransactionEntity::class, CashbookEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(LedgerTypeConverters::class)
abstract class HishabGhorDatabase : RoomDatabase() {
    abstract fun ledgerDao(): LedgerDao

    companion object {
        @Volatile
        private var INSTANCE: HishabGhorDatabase? = null

        fun getInstance(context: Context): HishabGhorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HishabGhorDatabase::class.java,
                    "hishabghor_ledger.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
