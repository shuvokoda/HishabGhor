package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.CashbookEntity
import com.example.data.model.PartyEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TrashItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LedgerDao {

    // Parties
    @Query("SELECT * FROM parties ORDER BY name COLLATE NOCASE ASC")
    fun observeAllParties(): Flow<List<PartyEntity>>

    @Query("SELECT * FROM parties")
    suspend fun getAllPartiesOnce(): List<PartyEntity>

    @Query("SELECT * FROM parties WHERE id = :partyId")
    fun observePartyById(partyId: Long): Flow<PartyEntity?>

    @Query("SELECT * FROM parties WHERE id = :partyId LIMIT 1")
    suspend fun getPartyByIdOnce(partyId: Long): PartyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParty(party: PartyEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParties(parties: List<PartyEntity>)

    @Update
    suspend fun updateParty(party: PartyEntity)

    @Delete
    suspend fun deleteParty(party: PartyEntity)

    @Query("DELETE FROM parties WHERE id = :partyId")
    suspend fun deletePartyById(partyId: Long)

    // Transactions
    @Query("SELECT * FROM transactions ORDER BY timestamp ASC, id ASC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions")
    suspend fun getAllTransactionsOnce(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE partyId = :partyId ORDER BY timestamp ASC, id ASC")
    fun observeTransactionsForParty(partyId: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE partyId = :partyId ORDER BY timestamp ASC, id ASC")
    suspend fun getTransactionsForPartyOnce(partyId: Long): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE id = :txId LIMIT 1")
    suspend fun getTransactionByIdOnce(txId: Long): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(txs: List<TransactionEntity>)

    @Update
    suspend fun updateTransaction(tx: TransactionEntity)

    @Query("UPDATE transactions SET attachmentPath = :attachmentPath, attachmentName = :attachmentName WHERE id = :txId")
    suspend fun updateTransactionAttachment(txId: Long, attachmentPath: String, attachmentName: String)

    @Query("DELETE FROM transactions WHERE id = :txId")
    suspend fun deleteTransactionById(txId: Long)

    // Cashbook
    @Query("SELECT * FROM cashbook ORDER BY timestamp DESC, id DESC")
    fun observeAllCashbook(): Flow<List<CashbookEntity>>

    @Query("SELECT * FROM cashbook")
    suspend fun getAllCashbookOnce(): List<CashbookEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashbook(entry: CashbookEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashbookEntries(entries: List<CashbookEntity>)

    @Query("SELECT * FROM cashbook WHERE id = :entryId LIMIT 1")
    suspend fun getCashbookByIdOnce(entryId: Long): CashbookEntity?

    @Query("DELETE FROM cashbook WHERE id = :entryId")
    suspend fun deleteCashbookById(entryId: Long)

    // Recycle Bin / Trash
    @Query("SELECT * FROM trash_items ORDER BY deletedAt DESC, id DESC")
    fun observeAllTrashItems(): Flow<List<TrashItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrashItem(item: TrashItemEntity): Long

    @Query("DELETE FROM trash_items WHERE id = :trashId")
    suspend fun deleteTrashItemById(trashId: Long)

    @Query("DELETE FROM trash_items")
    suspend fun clearTrashItems()

    // Bulk reset / restore
    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM parties")
    suspend fun clearParties()

    @Query("DELETE FROM cashbook")
    suspend fun clearCashbook()

    @Transaction
    suspend fun replaceAllData(
        parties: List<PartyEntity>,
        transactions: List<TransactionEntity>,
        cashbookEntries: List<CashbookEntity>
    ) {
        clearTransactions()
        clearParties()
        clearCashbook()
        if (parties.isNotEmpty()) insertParties(parties)
        if (transactions.isNotEmpty()) insertTransactions(transactions)
        if (cashbookEntries.isNotEmpty()) insertCashbookEntries(cashbookEntries)
    }
}
