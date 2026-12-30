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
import com.example.data.model.TrashItemEntity
import com.example.data.model.TrashItemType
import com.example.data.model.TxType
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class LedgerRepository(
    private val dao: LedgerDao,
    private val prefs: PreferencesRepository
) {
    val allParties: Flow<List<PartyEntity>> = dao.observeAllParties()
    val allTransactions: Flow<List<TransactionEntity>> = dao.observeAllTransactions()
    val allCashbook: Flow<List<CashbookEntity>> = dao.observeAllCashbook()
    val allTrashItems: Flow<List<TrashItemEntity>> = dao.observeAllTrashItems()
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
        dao.clearTrashItems()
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

    suspend fun deleteParty(partyId: Long) {
        val party = dao.getPartyByIdOnce(partyId) ?: return
        val txs = dao.getTransactionsForPartyOnce(partyId)
        val netBalance = txs.sumOf { if (it.type == TxType.GAVE) it.amount else -it.amount }
        val payload = JSONObject().apply {
            put("party", party.toJson())
            put("transactions", JSONArray().apply {
                txs.forEach { put(it.toJson()) }
            })
        }.toString()
        dao.insertTrashItem(
            TrashItemEntity(
                itemType = TrashItemType.PARTY,
                title = party.name,
                subtitle = party.phone.ifBlank { if (party.type == PartyType.CUSTOMER) "কাস্টমার" else "সাপ্লায়ার" },
                amount = netBalance,
                itemCount = txs.size,
                payloadJson = payload
            )
        )
        dao.deletePartyById(partyId)
    }

    suspend fun addTransaction(
        partyId: Long,
        type: TxType,
        amount: Double,
        note: String,
        timestamp: Long,
        attachmentPath: String = "",
        attachmentName: String = ""
    ) {
        dao.insertTransaction(
            TransactionEntity(
                partyId = partyId,
                type = type,
                amount = amount,
                note = note.trim(),
                timestamp = timestamp,
                attachmentPath = attachmentPath,
                attachmentName = attachmentName
            )
        )
    }

    suspend fun updateTransactionAttachment(
        txId: Long,
        attachmentPath: String,
        attachmentName: String
    ) {
        dao.updateTransactionAttachment(txId, attachmentPath, attachmentName)
    }

    suspend fun deleteTransaction(txId: Long) {
        val tx = dao.getTransactionByIdOnce(txId) ?: return
        val parentParty = dao.getPartyByIdOnce(tx.partyId)
        val payload = JSONObject().apply {
            put("transaction", tx.toJson())
            if (parentParty != null) {
                put("party", parentParty.toJson())
            }
        }.toString()
        val isSupplier = parentParty?.type == PartyType.SUPPLIER
        val fallbackTitle = if (isSupplier) {
            if (tx.type == TxType.GOT) "মাল নিলাম (বাকি)" else "টাকা দিলাম (পরিশোধ)"
        } else {
            if (tx.type == TxType.GAVE) "দিলাম (বাকি)" else "পেলাম (জমা)"
        }
        dao.insertTrashItem(
            TrashItemEntity(
                itemType = TrashItemType.TRANSACTION,
                title = tx.note.ifBlank { fallbackTitle },
                subtitle = parentParty?.name ?: "",
                amount = if (tx.type == TxType.GAVE) tx.amount else -tx.amount,
                itemCount = 1,
                payloadJson = payload
            )
        )
        dao.deleteTransactionById(txId)
    }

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

    suspend fun deleteCashbookEntry(entryId: Long) {
        val entry = dao.getCashbookByIdOnce(entryId) ?: return
        val payload = JSONObject().apply {
            put("cashbook", entry.toJson())
        }.toString()
        dao.insertTrashItem(
            TrashItemEntity(
                itemType = TrashItemType.CASHBOOK,
                title = entry.note.ifBlank { if (entry.type == CashbookType.SALE) "নগদ বিক্রি" else "দৈনিক খরচ" },
                subtitle = if (entry.type == CashbookType.SALE) "ক্যাশ আয়" else "দৈনিক খরচ",
                amount = if (entry.type == CashbookType.SALE) entry.amount else -entry.amount,
                itemCount = 1,
                payloadJson = payload
            )
        )
        dao.deleteCashbookById(entryId)
    }

    suspend fun restoreTrashItem(item: TrashItemEntity): Boolean {
        return runCatching {
            val root = JSONObject(item.payloadJson)
            when (item.itemType) {
                TrashItemType.PARTY -> {
                    val party = root.getJSONObject("party").toPartyEntity()
                    dao.insertParty(party)
                    val txArr = root.optJSONArray("transactions") ?: JSONArray()
                    val txs = buildList {
                        for (i in 0 until txArr.length()) {
                            add(txArr.getJSONObject(i).toTransactionEntity())
                        }
                    }
                    if (txs.isNotEmpty()) {
                        dao.insertTransactions(txs)
                    }
                }
                TrashItemType.TRANSACTION -> {
                    val tx = root.getJSONObject("transaction").toTransactionEntity()
                    // Re-create parent party cleanly if it had also been deleted earlier
                    if (dao.getPartyByIdOnce(tx.partyId) == null && root.has("party")) {
                        dao.insertParty(root.getJSONObject("party").toPartyEntity())
                    }
                    dao.insertTransaction(tx)
                }
                TrashItemType.CASHBOOK -> {
                    val entry = root.getJSONObject("cashbook").toCashbookEntity()
                    dao.insertCashbook(entry)
                }
            }
            dao.deleteTrashItemById(item.id)
            true
        }.getOrDefault(false)
    }

    suspend fun permanentlyDeleteTrashItem(trashId: Long) = dao.deleteTrashItemById(trashId)

    suspend fun emptyTrash() = dao.clearTrashItems()

    private fun PartyEntity.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("phone", phone)
        put("type", type.name)
        put("avatarColorIndex", avatarColorIndex)
        put("createdAt", createdAt)
    }

    private fun JSONObject.toPartyEntity(): PartyEntity = PartyEntity(
        id = getLong("id"),
        name = getString("name"),
        phone = optString("phone", ""),
        type = runCatching { PartyType.valueOf(getString("type")) }.getOrDefault(PartyType.CUSTOMER),
        avatarColorIndex = optInt("avatarColorIndex", 0),
        createdAt = optLong("createdAt", System.currentTimeMillis())
    )

    private fun TransactionEntity.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("partyId", partyId)
        put("type", type.name)
        put("amount", amount)
        put("note", note)
        put("timestamp", timestamp)
        put("attachmentPath", attachmentPath)
        put("attachmentName", attachmentName)
    }

    private fun JSONObject.toTransactionEntity(): TransactionEntity = TransactionEntity(
        id = getLong("id"),
        partyId = getLong("partyId"),
        type = runCatching { TxType.valueOf(getString("type")) }.getOrDefault(TxType.GAVE),
        amount = getDouble("amount"),
        note = optString("note", ""),
        timestamp = optLong("timestamp", System.currentTimeMillis()),
        attachmentPath = optString("attachmentPath", ""),
        attachmentName = optString("attachmentName", "")
    )

    private fun CashbookEntity.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("type", type.name)
        put("amount", amount)
        put("note", note)
        put("timestamp", timestamp)
    }

    private fun JSONObject.toCashbookEntity(): CashbookEntity = CashbookEntity(
        id = getLong("id"),
        type = runCatching { CashbookType.valueOf(getString("type")) }.getOrDefault(CashbookType.SALE),
        amount = getDouble("amount"),
        note = optString("note", ""),
        timestamp = optLong("timestamp", System.currentTimeMillis())
    )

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

    suspend fun setAutoBackupFolderUri(uri: String) = prefs.setAutoBackupFolderUri(uri)

    suspend fun getAutoBackupPayload(): Triple<String, Int, Int> {
        val currentPrefs = prefs.getPreferencesOnce()
        val parties = dao.getAllPartiesOnce()
        val transactions = dao.getAllTransactionsOnce()
        val cashbook = dao.getAllCashbookOnce()
        val json = BackupUtils.buildJsonBackup(
            shopName = currentPrefs.shopName,
            proprietorName = currentPrefs.proprietorName,
            shopAddress = currentPrefs.shopAddress,
            ownerPhone = currentPrefs.ownerPhone,
            parties = parties,
            transactions = transactions,
            cashbook = cashbook
        )
        return Triple(json, parties.size, transactions.size)
    }

    suspend fun recordAutoBackupMeta(timestamp: Long, partyCount: Int, txCount: Int) =
        prefs.recordAutoBackupMeta(timestamp, partyCount, txCount)

    suspend fun getStoredAutoBackupFolderUri(): String =
        prefs.getPreferencesOnce().autoBackupFolderUri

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
