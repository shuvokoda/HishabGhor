package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BackupUtils
import com.example.data.ShareUtils
import com.example.data.UpdateChecker
import com.example.data.model.CashbookType
import com.example.data.model.PartyEntity
import com.example.data.model.ReportPeriod
import com.example.data.model.TxType
import com.example.ui.components.AddEditPartyBottomSheet
import com.example.ui.components.AuroraGlassBackground
import com.example.ui.components.FloatingBottomNavBar
import com.example.ui.components.QuickEntryBottomSheet
import com.example.ui.components.TransactionBottomSheet
import com.example.ui.components.UpdateDialog
import com.example.ui.screens.CustomerLedgerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PartyDirectoryScreen
import com.example.ui.screens.RecycleBinScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.strings.stringsFor
import com.example.ui.theme.HishabTheme
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.HishabViewModel
import com.example.ui.viewmodel.MainTab
import kotlinx.coroutines.launch

private enum class RootDestination {
    MAIN_TABS,
    LEDGER,
    SETTINGS,
    RECYCLE_BIN
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            MyApplicationTheme {
                AmarHisabApp()
            }
        }
    }
}

@Composable
fun AmarHisabApp(viewModel: HishabViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
    val isCheckingUpdate by viewModel.isCheckingUpdate.collectAsStateWithLifecycle()
    val strings = stringsFor(state.language)
    val colors = HishabTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Session balance visibility respects the saved privacy preference
    var balancesHidden by remember(state.hideBalanceByDefault) {
        mutableStateOf(state.hideBalanceByDefault)
    }

    // Bottom Sheet states
    var showAddPartySheet by remember { mutableStateOf(false) }
    var editingParty by remember { mutableStateOf<PartyEntity?>(null) }
    var quickEntryInitialType by remember { mutableStateOf<CashbookType?>(null) }
    var txSheetType by remember { mutableStateOf<TxType?>(null) }
    var txSheetInitialNote by remember { mutableStateOf("") }

    // SAF Launchers (Zero storage permissions required!)
    val csvCreateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val csv = viewModel.generateCsvExport()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csv.toByteArray(Charsets.UTF_8))
                    }
                    viewModel.emitMessage(strings.toastCsvSaved)
                }
            }
        }
    }

    val jsonBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = viewModel.generateJsonBackup()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    viewModel.emitMessage(strings.toastBackupSaved)
                }
            }
        }
    }

    val jsonRestoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val content = context.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: ""
                    viewModel.restoreJsonBackup(content)
                }
            }
        }
    }

    val autoBackupFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, flags)
            }
            viewModel.setAutoBackupFolder(uri.toString())
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    AuroraGlassBackground {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp),
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = 92.dp)
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            shape = RoundedCornerShape(18.dp),
                            containerColor = colors.heroStart,
                            contentColor = colors.onTeal
                        )
                    }
                }
            ) { _ ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    val selectedParty = state.selectedPartySummary
                    val rootDestination = when {
                        state.showRecycleBin -> RootDestination.RECYCLE_BIN
                        state.showSettings -> RootDestination.SETTINGS
                        selectedParty != null -> RootDestination.LEDGER
                        else -> RootDestination.MAIN_TABS
                    }

                    AnimatedContent(
                        targetState = rootDestination,
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(160))
                        },
                        label = "rootTransition"
                    ) { destination ->
                        when (destination) {
                            RootDestination.RECYCLE_BIN -> RecycleBinScreen(
                                trashItems = state.trashItems,
                                strings = strings,
                                useBanglaDigits = state.useBanglaDigits,
                                currencySymbol = state.currencySymbol,
                                isPinProtected = state.isDeletePinActive,
                                savedPinHash = state.deletePinHash,
                                onBack = viewModel::closeRecycleBin,
                                onRestore = viewModel::restoreTrashItem,
                                onDeleteForever = viewModel::permanentlyDeleteTrashItem,
                                onEmptyTrash = viewModel::emptyRecycleBin
                            )

                            RootDestination.SETTINGS -> SettingsScreen(
                                strings = strings,
                                language = state.language,
                                useBanglaDigits = state.useBanglaDigits,
                                currencySymbol = state.currencySymbol,
                                shopName = state.shopName,
                                proprietorName = state.proprietorName,
                                shopAddress = state.shopAddress,
                                ownerPhone = state.ownerPhone,
                                hideBalanceByDefault = state.hideBalanceByDefault,
                                partySortMode = state.partySortMode,
                                isPinProtected = state.isDeletePinActive,
                                savedPinHash = state.deletePinHash,
                                trashCount = state.trashItems.size,
                                reportPeriod = state.reportPeriod,
                                dashboard = state.dashboard,
                                todayCashbook = state.todayCashbook,
                                monthCashbook = state.monthCashbook,
                                allPartySummaries = state.allPartySummaries,
                                onBack = viewModel::closeSettings,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onOpenRecycleBin = viewModel::openRecycleBin,
                                onToggleBanglaDigits = viewModel::setUseBanglaDigits,
                                onToggleHideBalanceByDefault = viewModel::setHideBalanceByDefault,
                                onSelectCurrencySymbol = viewModel::setCurrencySymbol,
                                onSelectSortMode = viewModel::setPartySortMode,
                                onSaveShopProfile = viewModel::setShopProfile,
                                onSaveDeletePin = viewModel::saveDeletePin,
                                onRemoveDeletePin = viewModel::removeDeletePin,
                                onExportCsv = {
                                    csvCreateLauncher.launch("AmarHisab_Ledger_${System.currentTimeMillis()}.csv")
                                },
                                onShareToGoogleSheets = {
                                    scope.launch {
                                        val csv = viewModel.generateCsvExport()
                                        ShareUtils.shareCsvFile(
                                            context = context,
                                            fileName = "AmarHisab_Full_Ledger_${System.currentTimeMillis()}.csv",
                                            csvContent = csv,
                                            chooserTitle = if (strings.isBangla) "Google Sheets / Drive নির্বাচন করুন" else "Choose Google Sheets / Drive"
                                        )
                                    }
                                },
                                onShareToGoogleDocs = {
                                    val cb = if (state.reportPeriod == ReportPeriod.TODAY) {
                                        state.todayCashbook
                                    } else {
                                        state.monthCashbook
                                    }
                                    val text = ShareUtils.buildFullShopStatementText(
                                        shopName = state.shopName,
                                        proprietorName = state.proprietorName,
                                        shopAddress = state.shopAddress,
                                        ownerPhone = state.ownerPhone,
                                        dashboard = state.dashboard,
                                        cashbook = cb,
                                        summaries = state.allPartySummaries,
                                        currencySymbol = state.currencySymbol,
                                        useBanglaDigits = state.useBanglaDigits
                                    )
                                    ShareUtils.shareToGoogleDocs(
                                        context = context,
                                        title = "AmarHisab_Full_Report",
                                        contentText = text,
                                        chooserTitle = if (strings.isBangla) "Google Docs / Drive নির্বাচন করুন" else "Choose Google Docs / Drive"
                                    )
                                },
                                onShareSummaryWhatsApp = {
                                    val cb = if (state.reportPeriod == ReportPeriod.TODAY) {
                                        state.todayCashbook
                                    } else {
                                        state.monthCashbook
                                    }
                                    val text = ShareUtils.buildFullShopStatementText(
                                        shopName = state.shopName,
                                        proprietorName = state.proprietorName,
                                        shopAddress = state.shopAddress,
                                        ownerPhone = state.ownerPhone,
                                        dashboard = state.dashboard,
                                        cashbook = cb,
                                        summaries = state.allPartySummaries,
                                        currencySymbol = state.currencySymbol,
                                        useBanglaDigits = state.useBanglaDigits
                                    )
                                    ShareUtils.sharePlainText(
                                        context = context,
                                        text = text,
                                        title = "${state.shopName} — আমার হিসাব রিপোর্ট",
                                        targetPackage = "com.whatsapp"
                                    )
                                },
                                onBackupJson = {
                                    jsonBackupLauncher.launch("AmarHisab_Backup_${System.currentTimeMillis()}.json")
                                },
                                onRestoreJson = {
                                    jsonRestoreLauncher.launch(arrayOf("application/json", "*/*"))
                                },
                                onPrintReceipt = {
                                    val cb = if (state.reportPeriod == ReportPeriod.TODAY) {
                                        state.todayCashbook
                                    } else {
                                        state.monthCashbook
                                    }
                                    BackupUtils.printReceiptStatement(
                                        context = context,
                                        shopName = state.shopName,
                                        proprietorName = state.proprietorName,
                                        shopAddress = state.shopAddress,
                                        ownerPhone = state.ownerPhone,
                                        currencySymbol = state.currencySymbol,
                                        totalReceivable = state.dashboard.totalReceivable,
                                        totalPayable = state.dashboard.totalPayable,
                                        cashIn = cb.cashIn,
                                        cashOut = cb.cashOut,
                                        summaries = state.allPartySummaries
                                    )
                                },
                                onResetDemoData = viewModel::resetToDemoData,
                                isCheckingUpdate = isCheckingUpdate,
                                onCheckForUpdates = { viewModel.checkForUpdates(isManual = true) },
                                autoBackupFolderUri = state.autoBackupFolderUri,
                                lastAutoBackupAt = state.lastAutoBackupAt,
                                lastAutoBackupParties = state.lastAutoBackupParties,
                                lastAutoBackupTxs = state.lastAutoBackupTxs,
                                onPickAutoBackupFolder = { autoBackupFolderLauncher.launch(null) },
                                onClearAutoBackupFolder = viewModel::clearAutoBackupFolder,
                                onBackupNow = { viewModel.performAutoBackupNow(showToast = true) },
                                onRestoreAutoBackup = viewModel::restoreFromLatestAutoBackup
                            )

                            RootDestination.LEDGER -> if (selectedParty != null) {
                                CustomerLedgerScreen(
                                    summary = selectedParty,
                                    ledgerRows = state.selectedPartyLedger,
                                    shopName = state.shopName,
                                    proprietorName = state.proprietorName,
                                    shopAddress = state.shopAddress,
                                    ownerPhone = state.ownerPhone,
                                    currencySymbol = state.currencySymbol,
                                    strings = strings,
                                    useBanglaDigits = state.useBanglaDigits,
                                    isPinProtected = state.isDeletePinActive,
                                    savedPinHash = state.deletePinHash,
                                    onBack = viewModel::closePartyLedger,
                                    onOpenTransactionSheet = { type ->
                                        txSheetInitialNote = ""
                                        txSheetType = type
                                    },
                                    onOpenMfsPaymentTx = { notePrefix ->
                                        txSheetInitialNote = notePrefix
                                        txSheetType = TxType.GAVE
                                    },
                                    onEditPartyClick = { party -> editingParty = party },
                                    onDeleteParty = viewModel::deleteParty,
                                    onDeleteTransaction = viewModel::deleteTransaction,
                                    onUpdateTransactionAttachment = viewModel::updateTransactionAttachment,
                                    onToast = viewModel::emitMessage
                                )
                            }

                            RootDestination.MAIN_TABS -> Box(modifier = Modifier.fillMaxSize()) {
                                AnimatedContent(
                                    targetState = state.activeTab,
                                    transitionSpec = {
                                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                                    },
                                    label = "tabTransition"
                                ) { tab ->
                                    when (tab) {
                                        MainTab.HOME -> HomeScreen(
                                            strings = strings,
                                            language = state.language,
                                            shopName = state.shopName,
                                            useBanglaDigits = state.useBanglaDigits,
                                            currencySymbol = state.currencySymbol,
                                            isPinProtected = state.isDeletePinActive,
                                            settingsBadgeCount = state.trashItems.size,
                                            balancesHidden = balancesHidden,
                                            dashboard = state.dashboard,
                                            searchQuery = state.searchQuery,
                                            activeFilter = state.homeFilter,
                                            parties = state.filteredHomeParties,
                                            onToggleLanguage = viewModel::toggleLanguage,
                                            onOpenSettings = viewModel::openSettings,
                                            onToggleBalancesHidden = { balancesHidden = !balancesHidden },
                                            onQuickAddParty = { showAddPartySheet = true },
                                            onQuickCashSale = { quickEntryInitialType = CashbookType.SALE },
                                            onQuickExpense = { quickEntryInitialType = CashbookType.EXPENSE },
                                            onOpenReports = { viewModel.selectTab(MainTab.REPORTS) },
                                            onSearchChange = viewModel::updateSearchQuery,
                                            onFilterChange = viewModel::selectHomeFilter,
                                            onOpenParty = viewModel::openPartyLedger
                                        )

                                        MainTab.PARTIES -> PartyDirectoryScreen(
                                            strings = strings,
                                            language = state.language,
                                            useBanglaDigits = state.useBanglaDigits,
                                            currencySymbol = state.currencySymbol,
                                            isPinProtected = state.isDeletePinActive,
                                            directoryTab = state.directoryTab,
                                            parties = state.directoryParties,
                                            onToggleLanguage = viewModel::toggleLanguage,
                                            onSelectDirectoryTab = viewModel::selectDirectoryTab,
                                            onOpenParty = viewModel::openPartyLedger,
                                            onAddPartyClick = { showAddPartySheet = true }
                                        )

                                        MainTab.REPORTS -> ReportsScreen(
                                            strings = strings,
                                            language = state.language,
                                            useBanglaDigits = state.useBanglaDigits,
                                            currencySymbol = state.currencySymbol,
                                            isPinProtected = state.isDeletePinActive,
                                            savedPinHash = state.deletePinHash,
                                            trashCount = state.trashItems.size,
                                            reportPeriod = state.reportPeriod,
                                            dashboard = state.dashboard,
                                            todayCashbook = state.todayCashbook,
                                            monthCashbook = state.monthCashbook,
                                            allPartySummaries = state.allPartySummaries,
                                            onToggleLanguage = viewModel::toggleLanguage,
                                            onOpenSettings = viewModel::openSettings,
                                            onSelectPeriod = viewModel::selectReportPeriod,
                                            onDeleteCashbookEntry = viewModel::deleteCashbookEntry
                                        )
                                    }
                                }

                                FloatingBottomNavBar(
                                    activeTab = state.activeTab,
                                    strings = strings,
                                    onSelectTab = viewModel::selectTab,
                                    onQuickAddClick = { quickEntryInitialType = CashbookType.SALE },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddPartySheet) {
        AddEditPartyBottomSheet(
            defaultType = state.directoryTab,
            strings = strings,
            onDismiss = { showAddPartySheet = false },
            onSaveNew = { name, phone, type, openingBal, isReceivable, note ->
                viewModel.addParty(name, phone, type, openingBal, isReceivable, note)
            }
        )
    }

    editingParty?.let { party ->
        AddEditPartyBottomSheet(
            existingParty = party,
            strings = strings,
            onDismiss = { editingParty = null },
            onSaveNew = { _, _, _, _, _, _ -> },
            onSaveEdit = { updated -> viewModel.updateParty(updated) }
        )
    }

    quickEntryInitialType?.let { initialType ->
        QuickEntryBottomSheet(
            strings = strings,
            useBanglaDigits = state.useBanglaDigits,
            initialType = initialType,
            onDismiss = { quickEntryInitialType = null },
            onSave = { type, amount, note ->
                viewModel.addCashbookEntry(type, amount, note)
            }
        )
    }

    val selectedSummary = state.selectedPartySummary
    val selectedParty = selectedSummary?.party
    val activeTxType = txSheetType
    if (selectedParty != null && activeTxType != null) {
        TransactionBottomSheet(
            partyName = selectedParty.name,
            partyType = selectedParty.type,
            initialType = activeTxType,
            initialNote = txSheetInitialNote,
            strings = strings,
            useBanglaDigits = state.useBanglaDigits,
            onDismiss = {
                txSheetType = null
                txSheetInitialNote = ""
            },
            onSave = { type, amount, note, timestamp, sendOnWhatsApp, attachmentPath, attachmentName ->
                viewModel.addTransaction(
                    partyId = selectedParty.id,
                    type = type,
                    amount = amount,
                    note = note,
                    timestamp = timestamp,
                    attachmentPath = attachmentPath,
                    attachmentName = attachmentName
                )
                if (sendOnWhatsApp) {
                    val delta = if (type == TxType.GAVE) amount else -amount
                    val updatedBal = selectedSummary.netBalance + delta
                    val receipt = ShareUtils.buildTransactionReceiptText(
                        partyName = selectedParty.name,
                        partyType = selectedParty.type,
                        tx = com.example.data.model.TransactionEntity(
                            partyId = selectedParty.id,
                            type = type,
                            amount = amount,
                            note = note,
                            timestamp = timestamp,
                            attachmentPath = attachmentPath,
                            attachmentName = attachmentName
                        ),
                        runningBalance = updatedBal,
                        shopName = state.shopName,
                        proprietorName = state.proprietorName,
                        shopAddress = state.shopAddress,
                        ownerPhone = state.ownerPhone,
                        currencySymbol = state.currencySymbol,
                        useBanglaDigits = state.useBanglaDigits
                    )
                    ShareUtils.openWhatsAppWithMessage(context, selectedParty.phone, receipt)
                }
            }
        )
    }

    availableUpdate?.let { updateInfo ->
        UpdateDialog(
            updateInfo = updateInfo,
            onUpdateNow = {
                viewModel.dismissUpdateDialog()
                UpdateChecker.openDownloadInBrowser(context, updateInfo.apkDownloadUrl)
            },
            onDismiss = viewModel::dismissUpdateDialog
        )
    }
}
