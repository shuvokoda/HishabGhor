package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BackupUtils
import com.example.data.LedgerRepository
import com.example.data.UpdateCheckResult
import com.example.data.UpdateChecker
import com.example.data.UpdateInfo
import com.example.data.local.HishabGhorDatabase
import com.example.data.local.PartySortMode
import com.example.data.local.PreferencesRepository
import com.example.data.model.AppLanguage
import com.example.data.model.CashbookSummary
import com.example.data.model.CashbookType
import com.example.data.model.DashboardSummary
import com.example.data.model.HomeFilter
import com.example.data.model.LedgerRow
import com.example.data.model.PartyEntity
import com.example.data.model.PartySummary
import com.example.data.model.PartyType
import com.example.data.model.ReportPeriod
import com.example.data.model.TransactionEntity
import com.example.data.model.TrashItemEntity
import com.example.data.model.TxType
import com.example.ui.strings.AppStrings
import com.example.ui.strings.isSameDay
import com.example.ui.strings.isSameMonth
import com.example.ui.strings.stringsFor
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    HOME,
    PARTIES,
    REPORTS
}

data class HishabUiState(
    val isLoading: Boolean = true,
    val language: AppLanguage = AppLanguage.BN,
    val useBanglaDigits: Boolean = false,
    val shopName: String = "আমার হিসাব স্টোর",
    val proprietorName: String = "",
    val shopAddress: String = "",
    val ownerPhone: String = "",
    val deletePinHash: String = "",
    val deletePinEnabled: Boolean = false,
    val hideBalanceByDefault: Boolean = false,
    val currencySymbol: String = "৳",
    val partySortMode: PartySortMode = PartySortMode.LATEST,
    val activeTab: MainTab = MainTab.HOME,
    val selectedPartyId: Long? = null,
    val searchQuery: String = "",
    val homeFilter: HomeFilter = HomeFilter.ALL,
    val directoryTab: PartyType = PartyType.CUSTOMER,
    val reportPeriod: ReportPeriod = ReportPeriod.TODAY,
    val dashboard: DashboardSummary = DashboardSummary(0.0, 0.0, 0.0),
    val allPartySummaries: List<PartySummary> = emptyList(),
    val filteredHomeParties: List<PartySummary> = emptyList(),
    val directoryParties: List<PartySummary> = emptyList(),
    val selectedPartySummary: PartySummary? = null,
    val selectedPartyLedger: List<LedgerRow> = emptyList(),
    val todayCashbook: CashbookSummary = CashbookSummary(0.0, 0.0, 0.0, emptyList()),
    val monthCashbook: CashbookSummary = CashbookSummary(0.0, 0.0, 0.0, emptyList()),
    val trashItems: List<TrashItemEntity> = emptyList(),
    val showSettings: Boolean = false,
    val showRecycleBin: Boolean = false
) {
    val isDeletePinActive: Boolean get() = deletePinEnabled && deletePinHash.isNotBlank()
}

class HishabViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LedgerRepository(
        dao = HishabGhorDatabase.getInstance(application).ledgerDao(),
        prefs = PreferencesRepository(application)
    )

    private val activeTabFlow = MutableStateFlow(MainTab.HOME)
    private val selectedPartyIdFlow = MutableStateFlow<Long?>(null)
    private val searchQueryFlow = MutableStateFlow("")
    private val homeFilterFlow = MutableStateFlow(HomeFilter.ALL)
    private val directoryTabFlow = MutableStateFlow(PartyType.CUSTOMER)
    private val reportPeriodFlow = MutableStateFlow(ReportPeriod.TODAY)
    private val showSettingsFlow = MutableStateFlow(false)
    private val showRecycleBinFlow = MutableStateFlow(false)

    private val _availableUpdate = MutableStateFlow<UpdateInfo?>(null)
    val availableUpdate: StateFlow<UpdateInfo?> = _availableUpdate.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private data class UiControlState(
        val tab: MainTab,
        val selectedPartyId: Long?,
        val search: String,
        val filter: HomeFilter,
        val directoryTab: PartyType,
        val reportPeriod: ReportPeriod,
        val showSettings: Boolean,
        val showRecycleBin: Boolean
    )

    private val controlStateFlow = combine(
        combine(activeTabFlow, selectedPartyIdFlow, searchQueryFlow) { t, id, q -> Triple(t, id, q) },
        combine(homeFilterFlow, directoryTabFlow, reportPeriodFlow) { f, d, r -> Triple(f, d, r) },
        combine(showSettingsFlow, showRecycleBinFlow) { s, b -> s to b }
    ) { first, second, overlay ->
        UiControlState(
            tab = first.first,
            selectedPartyId = first.second,
            search = first.third,
            filter = second.first,
            directoryTab = second.second,
            reportPeriod = second.third,
            showSettings = overlay.first,
            showRecycleBin = overlay.second
        )
    }

    private data class LedgerBundle(
        val parties: List<PartyEntity>,
        val transactions: List<TransactionEntity>,
        val cashbook: List<com.example.data.model.CashbookEntity>,
        val trash: List<TrashItemEntity>
    )

    private val dataBundleFlow = combine(
        repository.allParties,
        repository.allTransactions,
        repository.allCashbook,
        repository.allTrashItems
    ) { parties, transactions, cashbook, trash ->
        LedgerBundle(parties, transactions, cashbook, trash)
    }

    val uiState: StateFlow<HishabUiState> = combine(
        dataBundleFlow,
        repository.preferences,
        controlStateFlow
    ) { bundle, prefs, controls ->
        val parties = bundle.parties
        val transactions = bundle.transactions
        val cashbook = bundle.cashbook
        val trashItems = bundle.trash
        val now = System.currentTimeMillis()
        val txByParty = transactions.groupBy { it.partyId }

        val rawSummaries = parties.map { party ->
            val pTxs = txByParty[party.id].orEmpty()
            var bal = 0.0
            for (tx in pTxs) {
                bal += if (tx.type == TxType.GAVE) tx.amount else -tx.amount
            }
            val lastTx = pTxs.maxByOrNull { it.timestamp }
            PartySummary(
                party = party,
                netBalance = bal,
                lastTxTimestamp = lastTx?.timestamp ?: party.createdAt,
                lastTxNote = lastTx?.note?.takeIf { it.isNotBlank() },
                transactionCount = pTxs.size
            )
        }

        val summaries = when (prefs.partySortMode) {
            PartySortMode.LATEST -> rawSummaries.sortedByDescending { it.lastTxTimestamp ?: 0L }
            PartySortMode.HIGHEST_DUE -> rawSummaries.sortedByDescending { it.netBalance }
            PartySortMode.NAME_AZ -> rawSummaries.sortedBy { it.party.name.lowercase() }
        }

        val totalReceivable = summaries.filter { it.netBalance > 0.0 }.sumOf { it.netBalance }
        val totalPayable = summaries.filter { it.netBalance < 0.0 }.sumOf { -it.netBalance }

        val todayEntries = cashbook.filter { isSameDay(it.timestamp, now) }
        val todayIn = todayEntries.filter { it.type == CashbookType.SALE }.sumOf { it.amount }
        val todayOut = todayEntries.filter { it.type == CashbookType.EXPENSE }.sumOf { it.amount }

        val monthEntries = cashbook.filter { isSameMonth(it.timestamp, now) }
        val monthIn = monthEntries.filter { it.type == CashbookType.SALE }.sumOf { it.amount }
        val monthOut = monthEntries.filter { it.type == CashbookType.EXPENSE }.sumOf { it.amount }

        val trimmedQuery = controls.search.trim().lowercase()
        val filteredHome = summaries.filter { s ->
            val matchesQuery = trimmedQuery.isEmpty() ||
                s.party.name.lowercase().contains(trimmedQuery) ||
                s.party.phone.filter { it.isDigit() }.contains(trimmedQuery.filter { it.isDigit() }.ifEmpty { "___" }) ||
                s.party.phone.lowercase().contains(trimmedQuery)
            val matchesFilter = when (controls.filter) {
                HomeFilter.ALL -> true
                HomeFilter.RECEIVABLE -> s.netBalance > 0.0
                HomeFilter.PAYABLE -> s.netBalance < 0.0
                HomeFilter.SUPPLIER -> s.party.type == PartyType.SUPPLIER
            }
            matchesQuery && matchesFilter
        }

        val directoryList = summaries.filter { it.party.type == controls.directoryTab }

        val selectedSummary = controls.selectedPartyId?.let { id ->
            summaries.firstOrNull { it.party.id == id }
        }

        val selectedLedger = controls.selectedPartyId?.let { id ->
            var running = 0.0
            txByParty[id].orEmpty()
                .sortedWith(compareBy<TransactionEntity> { it.timestamp }.thenBy { it.id })
                .map { tx ->
                    running += if (tx.type == TxType.GAVE) tx.amount else -tx.amount
                    LedgerRow(transaction = tx, runningBalance = running)
                }
        }.orEmpty()

        HishabUiState(
            isLoading = false,
            language = prefs.language,
            useBanglaDigits = prefs.useBanglaDigits,
            shopName = prefs.shopName,
            proprietorName = prefs.proprietorName,
            shopAddress = prefs.shopAddress,
            ownerPhone = prefs.ownerPhone,
            deletePinHash = prefs.deletePinHash,
            deletePinEnabled = prefs.deletePinEnabled,
            hideBalanceByDefault = prefs.hideBalanceByDefault,
            currencySymbol = prefs.currencySymbol,
            partySortMode = prefs.partySortMode,
            activeTab = controls.tab,
            selectedPartyId = controls.selectedPartyId,
            searchQuery = controls.search,
            homeFilter = controls.filter,
            directoryTab = controls.directoryTab,
            reportPeriod = controls.reportPeriod,
            dashboard = DashboardSummary(
                totalReceivable = totalReceivable,
                totalPayable = totalPayable,
                todayNetCash = todayIn - todayOut
            ),
            allPartySummaries = summaries,
            filteredHomeParties = filteredHome,
            directoryParties = directoryList,
            selectedPartySummary = selectedSummary,
            selectedPartyLedger = selectedLedger,
            todayCashbook = CashbookSummary(todayIn, todayOut, todayIn - todayOut, todayEntries),
            monthCashbook = CashbookSummary(monthIn, monthOut, monthIn - monthOut, monthEntries),
            trashItems = trashItems,
            showSettings = controls.showSettings,
            showRecycleBin = controls.showRecycleBin
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HishabUiState()
    )

    init {
        viewModelScope.launch { repository.ensureSeeded() }
        checkForUpdates(isManual = false)
    }

    fun checkForUpdates(isManual: Boolean) {
        if (_isCheckingUpdate.value) return
        viewModelScope.launch {
            if (isManual) _isCheckingUpdate.value = true
            try {
                when (val result = UpdateChecker.checkLatestRelease()) {
                    is UpdateCheckResult.UpdateAvailable -> {
                        _availableUpdate.value = result.info
                    }
                    is UpdateCheckResult.UpToDate -> {
                        if (isManual) {
                            _toastEvents.tryEmit("আপনার অ্যাপটি একদম আপডেট আছে!")
                        }
                    }
                    is UpdateCheckResult.OfflineOrError -> {
                        if (isManual) {
                            val strings = currentStrings()
                            _toastEvents.tryEmit(
                                if (strings.isBangla) {
                                    "আপডেট চেক করা যায়নি — ইন্টারনেট সংযোগ পরীক্ষা করুন।"
                                } else {
                                    "Could not check for updates — check your internet."
                                }
                            )
                        }
                    }
                }
            } finally {
                if (isManual) _isCheckingUpdate.value = false
            }
        }
    }

    fun dismissUpdateDialog() {
        _availableUpdate.value = null
    }

    private fun currentStrings(): AppStrings = stringsFor(uiState.value.language)

    fun selectTab(tab: MainTab) { activeTabFlow.value = tab }
    fun openPartyLedger(partyId: Long) { selectedPartyIdFlow.value = partyId }
    fun closePartyLedger() { selectedPartyIdFlow.value = null }
    fun updateSearchQuery(query: String) { searchQueryFlow.value = query }
    fun selectHomeFilter(filter: HomeFilter) { homeFilterFlow.value = filter }
    fun selectDirectoryTab(type: PartyType) { directoryTabFlow.value = type }
    fun selectReportPeriod(period: ReportPeriod) { reportPeriodFlow.value = period }
    fun openSettings() { showSettingsFlow.value = true; showRecycleBinFlow.value = false }
    fun closeSettings() { showSettingsFlow.value = false; showRecycleBinFlow.value = false }
    fun openRecycleBin() { showRecycleBinFlow.value = true }
    fun closeRecycleBin() { showRecycleBinFlow.value = false }

    fun toggleLanguage() {
        val next = if (uiState.value.language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
        viewModelScope.launch { repository.setLanguage(next) }
    }

    fun setUseBanglaDigits(enabled: Boolean) {
        viewModelScope.launch { repository.setUseBanglaDigits(enabled) }
    }

    fun setShopProfile(name: String, proprietor: String, address: String, phone: String) {
        val strings = currentStrings()
        viewModelScope.launch {
            repository.setShopName(name)
            repository.setProprietorName(proprietor)
            repository.setShopAddress(address)
            repository.setOwnerPhone(phone)
            _toastEvents.tryEmit(strings.toastSaved)
        }
    }

    fun saveDeletePin(rawPin: String) {
        val strings = currentStrings()
        viewModelScope.launch {
            repository.saveDeletePin(rawPin)
            _toastEvents.tryEmit(strings.pinSavedToast)
        }
    }

    fun removeDeletePin() {
        val strings = currentStrings()
        viewModelScope.launch {
            repository.clearDeletePin()
            _toastEvents.tryEmit(strings.pinRemovedToast)
        }
    }

    fun setHideBalanceByDefault(hidden: Boolean) {
        viewModelScope.launch { repository.setHideBalanceByDefault(hidden) }
    }

    fun setCurrencySymbol(symbol: String) {
        viewModelScope.launch { repository.setCurrencySymbol(symbol) }
    }

    fun setPartySortMode(mode: PartySortMode) {
        viewModelScope.launch { repository.setPartySortMode(mode) }
    }

    fun addParty(
        name: String,
        phone: String,
        type: PartyType,
        openingBalance: Double,
        openingIsReceivable: Boolean,
        note: String
    ) {
        val strings = currentStrings()
        if (name.isBlank()) {
            _toastEvents.tryEmit(strings.toastNameRequired)
            return
        }
        viewModelScope.launch {
            repository.addParty(name, phone, type, openingBalance, openingIsReceivable, note)
            _toastEvents.tryEmit(strings.toastPartyAdded)
        }
    }

    fun updateParty(party: PartyEntity) {
        val strings = currentStrings()
        if (party.name.isBlank()) {
            _toastEvents.tryEmit(strings.toastNameRequired)
            return
        }
        viewModelScope.launch {
            repository.updateParty(party.copy(name = party.name.trim(), phone = party.phone.trim()))
            _toastEvents.tryEmit(strings.toastPartyUpdated)
        }
    }

    fun deleteParty(partyId: Long) {
        val strings = currentStrings()
        viewModelScope.launch {
            repository.deleteParty(partyId)
            if (selectedPartyIdFlow.value == partyId) selectedPartyIdFlow.value = null
            _toastEvents.tryEmit(strings.toastMovedToTrash)
        }
    }

    fun addTransaction(partyId: Long, type: TxType, amount: Double, note: String, timestamp: Long) {
        val strings = currentStrings()
        if (amount <= 0.0) {
            _toastEvents.tryEmit(strings.toastInvalidAmount)
            return
        }
        viewModelScope.launch {
            repository.addTransaction(partyId, type, amount, note, timestamp)
            _toastEvents.tryEmit(strings.toastSaved)
        }
    }

    fun deleteTransaction(txId: Long) {
        val strings = currentStrings()
        viewModelScope.launch {
            repository.deleteTransaction(txId)
            _toastEvents.tryEmit(strings.toastMovedToTrash)
        }
    }

    fun addCashbookEntry(type: CashbookType, amount: Double, note: String) {
        val strings = currentStrings()
        if (amount <= 0.0) {
            _toastEvents.tryEmit(strings.toastInvalidAmount)
            return
        }
        val defaultNote = if (type == CashbookType.SALE) strings.cashSaleTab else strings.dailyExpenseTab
        viewModelScope.launch {
            repository.addCashbookEntry(type = type, amount = amount, note = note.trim().ifEmpty { defaultNote })
            _toastEvents.tryEmit(strings.toastCashbookSaved)
        }
    }

    fun deleteCashbookEntry(entryId: Long) {
        val strings = currentStrings()
        viewModelScope.launch {
            repository.deleteCashbookEntry(entryId)
            _toastEvents.tryEmit(strings.toastMovedToTrash)
        }
    }

    fun restoreTrashItem(item: TrashItemEntity) {
        val strings = currentStrings()
        viewModelScope.launch {
            val ok = repository.restoreTrashItem(item)
            _toastEvents.tryEmit(if (ok) strings.toastRestoredFromTrash else strings.toastRestoreFailed)
        }
    }

    fun permanentlyDeleteTrashItem(trashId: Long) {
        val strings = currentStrings()
        viewModelScope.launch {
            repository.permanentlyDeleteTrashItem(trashId)
            _toastEvents.tryEmit(strings.toastPermanentlyDeleted)
        }
    }

    fun emptyRecycleBin() {
        val strings = currentStrings()
        viewModelScope.launch {
            repository.emptyTrash()
            _toastEvents.tryEmit(strings.toastTrashEmptied)
        }
    }

    fun resetToDemoData() {
        val strings = currentStrings()
        viewModelScope.launch {
            repository.resetToDemoData()
            selectedPartyIdFlow.value = null
            _toastEvents.tryEmit(strings.toastDemoReset)
        }
    }

    suspend fun generateJsonBackup(): String = repository.exportJsonBackup()
    suspend fun generateCsvExport(): String = repository.exportCsv()

    fun restoreJsonBackup(rawJson: String) {
        val strings = currentStrings()
        viewModelScope.launch {
            when (val result = repository.importJsonBackup(rawJson)) {
                is BackupUtils.ImportResult.Success -> {
                    val msg = if (strings.isBangla) {
                        "রিস্টোর সম্পন্ন: ${result.partyCount} পার্টি, ${result.txCount} লেনদেন"
                    } else {
                        "Restored ${result.partyCount} parties & ${result.txCount} entries"
                    }
                    _toastEvents.tryEmit(msg)
                }
                is BackupUtils.ImportResult.Error -> {
                    _toastEvents.tryEmit(
                        if (strings.isBangla) "ফাইলটি সঠিক JSON ব্যাকআপ নয়" else "Invalid backup file format"
                    )
                }
            }
        }
    }

    fun emitMessage(message: String) {
        _toastEvents.tryEmit(message)
    }
}
