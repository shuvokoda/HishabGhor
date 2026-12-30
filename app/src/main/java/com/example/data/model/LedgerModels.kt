package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class PartyType {
    CUSTOMER,
    SUPPLIER
}

enum class TxType {
    /** দিলাম (বাকি) / Gave - increases amount customer owes you (or decreases what you owe supplier) */
    GAVE,
    /** পেলাম (জমা) / Got - decreases amount customer owes you (or increases what you owe supplier) */
    GOT
}

enum class CashbookType {
    /** নগদ বিক্রি / Cash Sale */
    SALE,
    /** দৈনিক খরচ / Daily Expense */
    EXPENSE
}

enum class AppLanguage(val code: String, val label: String) {
    BN("bn", "বাংলা"),
    EN("en", "EN")
}

enum class HomeFilter {
    ALL,
    RECEIVABLE,
    PAYABLE,
    SUPPLIER
}

enum class ReportPeriod {
    TODAY,
    MONTH
}

@Entity(tableName = "parties")
data class PartyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val type: PartyType,
    val avatarColorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = PartyEntity::class,
            parentColumns = ["id"],
            childColumns = ["partyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["partyId"])]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val partyId: Long,
    val type: TxType,
    val amount: Double,
    val note: String,
    val timestamp: Long = System.currentTimeMillis(),
    val attachmentPath: String = "",
    val attachmentName: String = ""
)

@Entity(tableName = "cashbook")
data class CashbookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: CashbookType,
    val amount: Double,
    val note: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class TrashItemType {
    PARTY,
    TRANSACTION,
    CASHBOOK
}

@Entity(tableName = "trash_items")
data class TrashItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemType: TrashItemType,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val itemCount: Int = 1,
    val payloadJson: String,
    val deletedAt: Long = System.currentTimeMillis()
)

/**
 * Computed balance convention:
 * Positive (> 0) => পাবো (Customer/Party owes us / Receivable)
 * Negative (< 0) => দিবো (We owe Supplier/Party / Payable)
 */
data class PartySummary(
    val party: PartyEntity,
    val netBalance: Double,
    val lastTxTimestamp: Long?,
    val lastTxNote: String?,
    val transactionCount: Int
)

data class LedgerRow(
    val transaction: TransactionEntity,
    val runningBalance: Double
)

data class DashboardSummary(
    val totalReceivable: Double,
    val totalPayable: Double,
    val todayNetCash: Double
)

data class CashbookSummary(
    val cashIn: Double,
    val cashOut: Double,
    val net: Double,
    val entries: List<CashbookEntity>
)
