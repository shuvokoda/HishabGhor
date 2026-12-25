package com.example.data

import com.example.data.local.DemoDataSeeder
import com.example.data.local.LedgerDao
import com.example.data.local.PreferencesRepository
import com.example.data.local.UserPreferences
import com.example.data.model.AppLanguage
import com.example.data.model.CashbookEntity
import com.example.data.model.CashbookType
import com.example.data.model.PartyEntity
import com.example.data.model.PartyType
import com.example.data.model.TransactionEntity
import com.example.data.model.TxType
import kotlinx.coroutines.flow.Flow

class LedgerRepository(
    private val dao: LedgerDao,
    private val prefs: PreferencesRepository
) {
    val allParties: Flow<List<PartyEntity>> = dao.observeAllParties()
    val allTransactions: Flow<List<TransactionEntity>> = dao.observeAllTransactions()
    val allCashbook: Flow<List<CashbookEntity>> = dao.observeAllCashbook()
    val preferences: Flow<UserPreferences> = prefs.preferences

    suspend fun ensureSeeded() {
        val current = prefs.getPreferencesOnce()
        if (!current.isSeeded) {
            val existing = dao.getAllPartiesOnce()
            if (existing.isEmpty()) {
                val bundle = DemoDataSeeder.createSeedBundle()
                dao.replaceAllData(bundle.parties, bundle.transactions, bundle.cashbook)
            }
            prefs.markSeeded()
        }
    }

    suspend fun resetToDemoData() {
        val bundle = DemoDataSeeder.createSeedBundle()
        dao.replaceAllData(bundle.parties, bundle.transactions, bundle.cashbook)
        prefs.markSeeded()
    }

    suspend fun addParty(
        name: String,
        phone: String,
        type: PartyType,
        openingBalance: Double,
        openingIsReceivable: Boolean,
        note: String
    ): Long {
        val colorIndex = (name.hashCode().let { if (it < 0) -it else it }) % 8
        val partyId = dao.insertParty(
            PartyEntity(
                name = name.trim(),
                phone = phone.trim(),
                type = type,
                avatarColorIndex = colorIndex,
                createdAt = System.currentTimeMillis()
            )
        )
        if (openingBalance > 0.0) {
            dao.insertTransaction(
                TransactionEntity(
                    partyId = partyId,
                    type = if (openingIsReceivable) TxType.GAVE else TxType.GOT,
                    amount = openingBalance,
                    note = note.trim().ifEmpty { "শুরুর ব্যালেন্স" },
                    timestamp = System.currentTimeMillis()
                )
            )
        }
        return partyId
    }

    suspend fun updateParty(party: PartyEntity) = dao.updateParty(party)

    suspend fun deleteParty(partyId: Long) = dao.deletePartyById(partyId)

    suspend fun addTransaction(
        partyId: Long,
        type: TxType,
        amount: Double,
        note: String,
        timestamp: Long
    ) {
        dao.insertTransaction(
            TransactionEntity(
                partyId = partyId,
                type = type,
                amount = amount,
                note = note.trim(),
                timestamp = timestamp
            )
        )
    }

    suspend fun deleteTransaction(txId: Long) = dao.deleteTransactionById(txId)

    suspend fun addCashbookEntry(
        type: CashbookType,
        amount: Double,
        note: String,
        timestamp: Long = System.currentTimeMillis()
    ) {
        dao.insertCashbook(
            CashbookEntity(
                type = type,
                amount = amount,
                note = note.trim(),
                timestamp = timestamp
            )
        )
    }

    suspend fun deleteCashbookEntry(entryId: Long) = dao.deleteCashbookById(entryId)

    suspend fun setLanguage(language: AppLanguage) = prefs.setLanguage(language)

    suspend fun setUseBanglaDigits(enabled: Boolean) = prefs.setUseBanglaDigits(enabled)

    suspend fun setShopName(name: String) = prefs.setShopName(name)

    suspend fun setProprietorName(name: String) = prefs.setProprietorName(name)

    suspend fun setShopAddress(address: String) = prefs.setShopAddress(address)

    suspend fun setOwnerPhone(phone: String) = prefs.setOwnerPhone(phone)

    suspend fun saveDeletePin(rawPin: String) = prefs.saveDeletePin(rawPin)

    suspend fun setDeletePinEnabled(enabled: Boolean) = prefs.setDeletePinEnabled(enabled)

    suspend fun clearDeletePin() = prefs.clearDeletePin()

    suspend fun setHideBalanceByDefault(hidden: Boolean) = prefs.setHideBalanceByDefault(hidden)

    suspend fun setCurrencySymbol(symbol: String) = prefs.setCurrencySymbol(symbol)

    suspend fun setPartySortMode(mode: com.example.data.local.PartySortMode) =
        prefs.setPartySortMode(mode)

    suspend fun exportJsonBackup(): String {
        val currentPrefs = prefs.getPreferencesOnce()
        val parties = dao.getAllPartiesOnce()
        val transactions = dao.getAllTransactionsOnce()
        val cashbook = dao.getAllCashbookOnce()
        return BackupUtils.buildJsonBackup(
            shopName = currentPrefs.shopName,
            proprietorName = currentPrefs.proprietorName,
            shopAddress = currentPrefs.shopAddress,
            ownerPhone = currentPrefs.ownerPhone,
            parties = parties,
            transactions = transactions,
            cashbook = cashbook
        )
    }

    suspend fun exportCsv(): String {
        val currentPrefs = prefs.getPreferencesOnce()
        val parties = dao.getAllPartiesOnce()
        val transactions = dao.getAllTransactionsOnce()
        val cashbook = dao.getAllCashbookOnce()
        return BackupUtils.buildCsvExport(
            shopName = currentPrefs.shopName,
            proprietorName = currentPrefs.proprietorName,
            shopAddress = currentPrefs.shopAddress,
            ownerPhone = currentPrefs.ownerPhone,
            parties = parties,
            transactions = transactions,
            cashbook = cashbook
        )
    }

    suspend fun importJsonBackup(jsonString: String): BackupUtils.ImportResult {
        val parsed = BackupUtils.parseJsonBackup(jsonString)
            ?: return BackupUtils.ImportResult.Error("Invalid backup file format")
        dao.replaceAllData(parsed.parties, parsed.transactions, parsed.cashbook)
        if (parsed.shopName.isNotBlank()) {
            prefs.setShopName(parsed.shopName)
        }
        if (parsed.proprietorName.isNotBlank()) {
            prefs.setProprietorName(parsed.proprietorName)
        }
        if (parsed.shopAddress.isNotBlank()) {
            prefs.setShopAddress(parsed.shopAddress)
        }
        if (parsed.ownerPhone.isNotBlank()) {
            prefs.setOwnerPhone(parsed.ownerPhone)
        }
        prefs.markSeeded()
        return BackupUtils.ImportResult.Success(
            partyCount = parsed.parties.size,
            txCount = parsed.transactions.size,
            cashbookCount = parsed.cashbook.size
        )
    }
}
