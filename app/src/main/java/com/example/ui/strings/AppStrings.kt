package com.example.ui.strings

import com.example.AppConfig
import com.example.data.model.AppLanguage
import com.example.data.model.PartyType
import com.example.data.model.TxType
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class AppStrings(
    val isBangla: Boolean,
    val appTitle: String,
    val appSubtitle: String,
    val navHome: String,
    val navParties: String,
    val navQuickAdd: String,
    val navReports: String,
    val totalReceivable: String,
    val totalPayable: String,
    val todayNetCash: String,
    val tapToViewBalance: String,
    val tapToHideBalance: String,
    val quickActionsTitle: String,
    val quickAddParty: String,
    val quickCashSale: String,
    val quickExpense: String,
    val quickReport: String,
    val searchPlaceholder: String,
    val filterAll: String,
    val filterReceivable: String,
    val filterPayable: String,
    val filterSupplier: String,
    val receivableBadge: String,
    val payableBadge: String,
    val settledBadge: String,
    val customerLabel: String,
    val supplierLabel: String,
    val customersTab: String,
    val suppliersTab: String,
    val addPartyButton: String,
    val addPartyTitle: String,
    val editPartyTitle: String,
    val partyNameLabel: String,
    val partyNameHint: String,
    val phoneLabel: String,
    val phoneHint: String,
    val partyTypeLabel: String,
    val openingBalanceLabel: String,
    val openingBalanceHint: String,
    val openingNoteLabel: String,
    val saveButton: String,
    val cancelButton: String,
    val deleteButton: String,
    val editButton: String,
    val callAction: String,
    val whatsappAction: String,
    val gaveButton: String,
    val gotButton: String,
    val gaveTitle: String,
    val gotTitle: String,
    val supplierGoodsButton: String,
    val supplierPaidButton: String,
    val supplierGoodsTitle: String,
    val supplierPaidTitle: String,
    val supplierWhatsappAction: String,
    val supplierNoteHint: String,
    val amountHint: String,
    val noteLabel: String,
    val noteHint: String,
    val dateLabel: String,
    val runningBalancePrefix: String,
    val quickEntryTitle: String,
    val cashSaleTab: String,
    val dailyExpenseTab: String,
    val cashSaleNoteHint: String,
    val expenseNoteHint: String,
    val saveToCashbook: String,
    val reportsTitle: String,
    val cashbookSummary: String,
    val periodToday: String,
    val periodMonth: String,
    val cashInLabel: String,
    val cashOutLabel: String,
    val netCashLabel: String,
    val recentCashbook: String,
    val exportBackupTitle: String,
    val exportCsvTitle: String,
    val exportCsvSub: String,
    val backupJsonTitle: String,
    val backupJsonSub: String,
    val restoreJsonTitle: String,
    val restoreJsonSub: String,
    val printReceiptTitle: String,
    val printReceiptSub: String,
    val settingsTitle: String,
    val securitySectionTitle: String,
    val deletePinTitle: String,
    val deletePinActiveSub: String,
    val deletePinOffSub: String,
    val setDeletePinBtn: String,
    val changeDeletePinBtn: String,
    val removeDeletePinBtn: String,
    val enterPinTitle: String,
    val enterOldPinTitle: String,
    val enterNewPinTitle: String,
    val confirmNewPinTitle: String,
    val pinVerifySubtitle: String,
    val pinWrongError: String,
    val pinMismatchError: String,
    val pinProtectedBadge: String,
    val pinSavedToast: String,
    val pinRemovedToast: String,
    val pinHintTip: String,
    val shopNameLabel: String,
    val shopNameHint: String,
    val proprietorLabel: String,
    val proprietorHint: String,
    val shopAddressLabel: String,
    val shopAddressHint: String,
    val ownerPhoneLabel: String,
    val ownerPhoneHint: String,
    val receiptHeaderPreviewLabel: String,
    val privacyBalanceTitle: String,
    val privacyBalanceSub: String,
    val currencyLabel: String,
    val sortModeLabel: String,
    val sortLatest: String,
    val sortHighestDue: String,
    val sortNameAZ: String,
    val languageSetting: String,
    val digitsSetting: String,
    val digitsBanglaLabel: String,
    val digitsEnglishLabel: String,
    val offlineBadgeTitle: String,
    val offlineBadgeSub: String,
    val resetDemoTitle: String,
    val resetDemoSub: String,
    val resetConfirmTitle: String,
    val resetConfirmMsg: String,
    val deletePartyConfirmTitle: String,
    val deletePartyConfirmMsg: String,
    val deleteTxConfirmTitle: String,
    val deleteTxConfirmMsg: String,
    val deleteCashbookConfirmTitle: String,
    val deleteCashbookConfirmMsg: String,
    val emptyPartiesTitle: String,
    val emptyPartiesSub: String,
    val emptyLedgerTitle: String,
    val emptyLedgerSub: String,
    val emptyCashbookText: String,
    val noTransactionsYet: String,
    val toastSaved: String,
    val toastPartyAdded: String,
    val toastPartyUpdated: String,
    val toastDeleted: String,
    val toastBackupSaved: String,
    val toastCsvSaved: String,
    val toastDemoReset: String,
    val toastInvalidAmount: String,
    val toastNameRequired: String,
    val toastNoPhone: String,
    val toastCashbookSaved: String,
    val todayText: String,
    val yesterdayText: String,
    val totalLabel: String,
    val countSuffix: String,
    val confirmAction: String,
    val clearKey: String,
    val allClearLabel: String,
    val aboutTitle: String,
    val aboutSub: String,
    val developerCredit: String,
    val reportsOnlyTitle: String,
    val balanceOverviewTitle: String,
    val settingsPanelTitle: String,
    val recycleBinTitle: String,
    val recycleBinSub: String,
    val recycleBinEmptyTitle: String,
    val recycleBinEmptySub: String,
    val restoreAction: String,
    val deleteForeverAction: String,
    val emptyTrashAction: String,
    val emptyTrashConfirmTitle: String,
    val emptyTrashConfirmMsg: String,
    val deleteForeverConfirmTitle: String,
    val deleteForeverConfirmMsg: String,
    val trashPartyBadge: String,
    val trashTxBadge: String,
    val trashCashbookBadge: String,
    val toastMovedToTrash: String,
    val toastRestoredFromTrash: String,
    val toastRestoreFailed: String,
    val toastPermanentlyDeleted: String,
    val toastTrashEmptied: String,
    val deletedAtPrefix: String
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.BN -> AppStrings(
        isBangla = true,
        appTitle = "আমার হিসাব",
        appSubtitle = "স্মার্ট ও নিরাপদ ডিজিটাল খাতা",
        navHome = "হোম",
        navParties = "পার্টি",
        navQuickAdd = "দ্রুত এন্ট্রি",
        navReports = "রিপোর্ট",
        totalReceivable = "মোট পাবো",
        totalPayable = "মোট দিবো",
        todayNetCash = "আজকের ক্যাশ ব্যালেন্স",
        tapToViewBalance = "ব্যালেন্স দেখতে ট্যাপ করুন",
        tapToHideBalance = "ব্যালেন্স লুকান",
        quickActionsTitle = "দ্রুত সেবা",
        quickAddParty = "নতুন পার্টি",
        quickCashSale = "নগদ বিক্রি",
        quickExpense = "দৈনিক খরচ",
        quickReport = "রিপোর্ট",
        searchPlaceholder = "নাম বা মোবাইল নম্বর খুঁজুন...",
        filterAll = "সবাই",
        filterReceivable = "পাবো",
        filterPayable = "দিবো",
        filterSupplier = "সাপ্লায়ার",
        receivableBadge = "পাবো",
        payableBadge = "দিবো",
        settledBadge = "পরিশোধ",
        customerLabel = "কাস্টমার",
        supplierLabel = "সাপ্লায়ার",
        customersTab = "কাস্টমার",
        suppliersTab = "সাপ্লায়ার",
        addPartyButton = "+ নতুন পার্টি যোগ করুন",
        addPartyTitle = "নতুন পার্টি যোগ করুন",
        editPartyTitle = "পার্টির তথ্য পরিবর্তন",
        partyNameLabel = "নাম",
        partyNameHint = "যেমন: রহিম স্টোর",
        phoneLabel = "মোবাইল নম্বর",
        phoneHint = "017XX-XXXXXX",
        partyTypeLabel = "পার্টির ধরন",
        openingBalanceLabel = "পূর্বের বাকি (ঐচ্ছিক)",
        openingBalanceHint = "0",
        openingNoteLabel = "বিবরণ (ঐচ্ছিক)",
        saveButton = "সংরক্ষণ করুন",
        cancelButton = "বাতিল",
        deleteButton = "মুছে ফেলুন",
        editButton = "এডিট",
        callAction = "কল",
        whatsappAction = "তাগাদা",
        gaveButton = "− দিলাম (বাকি)",
        gotButton = "+ পেলাম (জমা)",
        gaveTitle = "দিলাম (বাকি)",
        gotTitle = "পেলাম (জমা)",
        supplierGoodsButton = "মাল নিলাম (বাকি)",
        supplierPaidButton = "টাকা দিলাম (পরিশোধ)",
        supplierGoodsTitle = "মাল নিলাম (বাকি)",
        supplierPaidTitle = "টাকা দিলাম (পরিশোধ)",
        supplierWhatsappAction = "হিসাব বার্তা",
        supplierNoteHint = "যেমন: চালান #৪১২, নগদ বা বিকাশ TrxID...",
        amountHint = "টাকার পরিমাণ লিখুন",
        noteLabel = "নোট / পণ্যের নাম (ঐচ্ছিক)",
        noteHint = "যেমন: চাল ২ বস্তা, বিকাশ জমা...",
        dateLabel = "তারিখ",
        runningBalancePrefix = "জের:",
        quickEntryTitle = "দ্রুত ক্যাশ এন্ট্রি",
        cashSaleTab = "নগদ বিক্রি",
        dailyExpenseTab = "দৈনিক খরচ",
        cashSaleNoteHint = "যেমন: দোকানে নগদ বিক্রি...",
        expenseNoteHint = "যেমন: চা-নাশতা, কুরিয়ার, ভাড়া...",
        saveToCashbook = "ক্যাশবুকে সংরক্ষণ করুন",
        reportsTitle = "রিপোর্ট ও সেটিংস",
        cashbookSummary = "ক্যাশবুক সারাংশ",
        periodToday = "আজকের",
        periodMonth = "এই মাসের",
        cashInLabel = "মোট আয় / জমা",
        cashOutLabel = "মোট খরচ",
        netCashLabel = "নিট ক্যাশ",
        recentCashbook = "সাম্প্রতিক ক্যাশবুক এন্ট্রি",
        exportBackupTitle = "ব্যাকআপ ও এক্সপোর্ট",
        exportCsvTitle = "CSV ডাউনলোড (Excel)",
        exportCsvSub = "সব খাতা ও ক্যাশবুক এক ফাইলে",
        backupJsonTitle = "JSON ব্যাকআপ সেভ",
        backupJsonSub = "সম্পূর্ণ ডেটা নিরাপদে সংরক্ষণ করুন",
        restoreJsonTitle = "JSON ব্যাকআপ রিস্টোর",
        restoreJsonSub = "আগের ব্যাকআপ ফাইল থেকে ফিরিয়ে আনুন",
        printReceiptTitle = "প্রিন্ট রিসিট / PDF",
        printReceiptSub = "পরিষ্কার হিসাব সারাংশ প্রিন্ট বা সেভ করুন",
        settingsTitle = "দোকান ও পছন্দ সেটিংস",
        securitySectionTitle = "নিরাপত্তা ও ডিলিট কোড",
        deletePinTitle = "ডিলিট সুরক্ষা পিন কোড",
        deletePinActiveSub = "চালু আছে — যেকোনো কিছু মুছতে আপনার ৪ ডিজিট কোড লাগবে",
        deletePinOffSub = "ভুল করে ডিলিট ঠেকাতে ৪ ডিজিট কোড সেট করুন",
        setDeletePinBtn = "কোড সেট করুন",
        changeDeletePinBtn = "কোড বদলান",
        removeDeletePinBtn = "কোড মুছুন",
        enterPinTitle = "ডিলিট সুরক্ষা কোড দিন",
        enterOldPinTitle = "বর্তমান কোড দিন",
        enterNewPinTitle = "নতুন ৪ ডিজিট কোড দিন",
        confirmNewPinTitle = "কোডটি আবার দিন",
        pinVerifySubtitle = "মুছে ফেলার জন্য আপনার সংরক্ষিত কোডটি লিখুন",
        pinWrongError = "ভুল কোড! আবার চেষ্টা করুন",
        pinMismatchError = "কোড দুটি মেলেনি! আবার লিখুন",
        pinProtectedBadge = "কোড সুরক্ষিত",
        pinSavedToast = "ডিলিট সুরক্ষা কোড সংরক্ষিত হয়েছে",
        pinRemovedToast = "ডিলিট সুরক্ষা কোড বন্ধ করা হয়েছে",
        pinHintTip = "সেটিংস থেকে ৪ ডিজিট কোড দিলে ভুল করে কিছু মুছে যাবে না",
        shopNameLabel = "দোকানের নাম",
        shopNameHint = "যেমন: বিসমিল্লাহ হার্ডওয়ার",
        proprietorLabel = "প্রোপাইটর / অ্যাডমিনের নাম",
        proprietorHint = "যেমন: মনির",
        shopAddressLabel = "দোকানের ঠিকানা",
        shopAddressHint = "যেমন: নীচাবাজার, নাটোর",
        ownerPhoneLabel = "মালিকের মোবাইল নম্বর",
        ownerPhoneHint = "017XX-XXXXXX",
        receiptHeaderPreviewLabel = "গ্রাহকের মেসেজ ও রিসিটে এভাবে দেখাবে:",
        privacyBalanceTitle = "হোমে ব্যালেন্স লুকিয়ে রাখুন",
        privacyBalanceSub = "অ্যাপ খুলে ট্যাপ করলে তবেই টাকার অংক দেখাবে",
        currencyLabel = "টাকার চিহ্ন",
        sortModeLabel = "পার্টি সাজানোর ধরন",
        sortLatest = "সর্বশেষ",
        sortHighestDue = "বেশি বাকি",
        sortNameAZ = "নাম (A-Z)",
        languageSetting = "ভাষা (Language)",
        digitsSetting = "সংখ্যার ধরন",
        digitsBanglaLabel = "বাংলা (০-৯)",
        digitsEnglishLabel = "English (0-9)",
        offlineBadgeTitle = "অফলাইনে ১০০% নিরাপদ",
        offlineBadgeSub = "ইন্টারনেট ছাড়াই চলে। নিয়মিত JSON ব্যাকআপ নিয়ে রাখুন যাতে ফোন বদলালেও হিসাব না হারায়।",
        resetDemoTitle = "সব ডেমো ডেটা রিসেট",
        resetDemoSub = "প্রাথমিক ৫টি ডেমো পার্টি ও ক্যাশবুক ফিরিয়ে আনুন",
        resetConfirmTitle = "ডেমো ডেটা রিসেট করবেন?",
        resetConfirmMsg = "বর্তমান সব হিসাব মুছে প্রাথমিক ডেমো ডেটা লোড হবে।",
        deletePartyConfirmTitle = "পার্টি মুছে ফেলবেন?",
        deletePartyConfirmMsg = "এই পার্টির সব লেনদেনের ইতিহাস স্থায়ীভাবে মুছে যাবে।",
        deleteTxConfirmTitle = "লেনদেনটি মুছে ফেলবেন?",
        deleteTxConfirmMsg = "এই এন্ট্রিটি মুছে দিলে ব্যালেন্স সাথে সাথে আপডেট হবে।",
        deleteCashbookConfirmTitle = "ক্যাশবুক এন্ট্রি মুছবেন?",
        deleteCashbookConfirmMsg = "এই আয়/খরচের এন্ট্রিটি ক্যাশবুক থেকে মুছে যাবে।",
        emptyPartiesTitle = "কোনো পার্টি পাওয়া যায়নি",
        emptyPartiesSub = "নতুন কাস্টমার বা সাপ্লায়ার যোগ করতে নিচের বাটনে ট্যাপ করুন।",
        emptyLedgerTitle = "এখনো কোনো লেনদেন নেই",
        emptyLedgerSub = "নিচের 'দিলাম' বা 'পেলাম' বাটনে ট্যাপ করে প্রথম হিসাব লিখুন।",
        emptyCashbookText = "এই সময়ে এখনো কোনো ক্যাশ এন্ট্রি নেই।",
        noTransactionsYet = "নতুন খাতা",
        toastSaved = "হিসাব সফলভাবে সংরক্ষিত হয়েছে",
        toastPartyAdded = "নতুন পার্টি যোগ হয়েছে",
        toastPartyUpdated = "পার্টির তথ্য আপডেট হয়েছে",
        toastDeleted = "মুছে ফেলা হয়েছে",
        toastBackupSaved = "JSON ব্যাকআপ সফলভাবে সংরক্ষিত হয়েছে",
        toastCsvSaved = "CSV ফাইল এক্সপোর্ট হয়েছে",
        toastDemoReset = "ডেমো ডেটা রিসেট সম্পন্ন হয়েছে",
        toastInvalidAmount = "সঠিক টাকার পরিমাণ লিখুন",
        toastNameRequired = "অনুগ্রহ করে নাম লিখুন",
        toastNoPhone = "মোবাইল নম্বর যোগ করা নেই",
        toastCashbookSaved = "ক্যাশবুকে এন্ট্রি যোগ হয়েছে",
        todayText = "আজ",
        yesterdayText = "গতকাল",
        totalLabel = "মোট",
        countSuffix = "জন",
        confirmAction = "হ্যাঁ, নিশ্চিত",
        clearKey = "মুছুন",
        allClearLabel = "কোনো বাকি নেই",
        aboutTitle = "আমার হিসাব v${AppConfig.CURRENT_VERSION}",
        aboutSub = "অফলাইন • পিন সুরক্ষিত • গ্লাস ইউআই",
        developerCredit = "Developed by Shuvo",
        reportsOnlyTitle = "হিসাব রিপোর্ট",
        balanceOverviewTitle = "মোট বকেয়া ও দেনা",
        settingsPanelTitle = "সেটিংস ও ব্যাকআপ",
        recycleBinTitle = "রিসাইকেল বিন (ডিলিট করা ডেটা)",
        recycleBinSub = "মুছে ফেলা পার্টি, লেনদেন ও ক্যাশবুক পুনরুদ্ধার বা স্থায়ীভাবে মুছুন",
        recycleBinEmptyTitle = "রিসাইকেল বিন ফাঁকা",
        recycleBinEmptySub = "কোনো পার্টি, লেনদেন বা ক্যাশবুক মুছে ফেললে এখানে নিরাপদে জমা থাকবে।",
        restoreAction = "পুনরুদ্ধার",
        deleteForeverAction = "স্থায়ীভাবে মুছুন",
        emptyTrashAction = "সব মুছুন",
        emptyTrashConfirmTitle = "রিসাইকেল বিন খালি করবেন?",
        emptyTrashConfirmMsg = "এখানে থাকা সব ডেটা স্থায়ীভাবে মুছে যাবে। আর ফিরিয়ে আনা যাবে না।",
        deleteForeverConfirmTitle = "স্থায়ীভাবে মুছে ফেলবেন?",
        deleteForeverConfirmMsg = "এই ডেটাটি চিরতরে মুছে যাবে। আর পুনরুদ্ধার করা যাবে না।",
        trashPartyBadge = "পার্টি",
        trashTxBadge = "লেনদেন",
        trashCashbookBadge = "ক্যাশবুক",
        toastMovedToTrash = "রিসাইকেল বিনে পাঠানো হয়েছে — সেটিংস থেকে ফিরিয়ে আনতে পারবেন",
        toastRestoredFromTrash = "ডেটা সফলভাবে আগের জায়গায় পুনরুদ্ধার হয়েছে",
        toastRestoreFailed = "পুনরুদ্ধার করা যায়নি",
        toastPermanentlyDeleted = "স্থায়ীভাবে মুছে ফেলা হয়েছে",
        toastTrashEmptied = "রিসাইকেল বিন খালি করা হয়েছে",
        deletedAtPrefix = "মুছে ফেলা:"
    )

    AppLanguage.EN -> AppStrings(
        isBangla = false,
        appTitle = "Amar Hisab",
        appSubtitle = "Smart & secure digital ledger",
        navHome = "Home",
        navParties = "Parties",
        navQuickAdd = "Quick Add",
        navReports = "Reports",
        totalReceivable = "To Receive",
        totalPayable = "To Pay",
        todayNetCash = "Today's Cash Balance",
        tapToViewBalance = "Tap to view balance",
        tapToHideBalance = "Hide balance",
        quickActionsTitle = "Quick Actions",
        quickAddParty = "Add Party",
        quickCashSale = "Cash Sale",
        quickExpense = "Expense",
        quickReport = "Reports",
        searchPlaceholder = "Search name or phone...",
        filterAll = "All",
        filterReceivable = "To Receive",
        filterPayable = "To Pay",
        filterSupplier = "Suppliers",
        receivableBadge = "Receive",
        payableBadge = "Pay",
        settledBadge = "Settled",
        customerLabel = "Customer",
        supplierLabel = "Supplier",
        customersTab = "Customers",
        suppliersTab = "Suppliers",
        addPartyButton = "+ Add New Party",
        addPartyTitle = "Add New Party",
        editPartyTitle = "Edit Party Details",
        partyNameLabel = "Name",
        partyNameHint = "e.g., Rahim Store",
        phoneLabel = "Phone Number",
        phoneHint = "017XX-XXXXXX",
        partyTypeLabel = "Party Type",
        openingBalanceLabel = "Opening Balance (Optional)",
        openingBalanceHint = "0",
        openingNoteLabel = "Note (Optional)",
        saveButton = "Save Entry",
        cancelButton = "Cancel",
        deleteButton = "Delete",
        editButton = "Edit",
        callAction = "Call",
        whatsappAction = "Remind",
        gaveButton = "− Gave (Due)",
        gotButton = "+ Got (Cash)",
        gaveTitle = "Gave (Due)",
        gotTitle = "Got (Payment)",
        supplierGoodsButton = "Took Goods (Due)",
        supplierPaidButton = "Paid (Given)",
        supplierGoodsTitle = "Took Goods (Due)",
        supplierPaidTitle = "Paid (Given)",
        supplierWhatsappAction = "Message",
        supplierNoteHint = "e.g., Invoice #412, Cash / bKash TrxID...",
        amountHint = "Enter amount",
        noteLabel = "Note / Item (Optional)",
        noteHint = "e.g., Rice 2 bags, bKash payment...",
        dateLabel = "Date",
        runningBalancePrefix = "Bal:",
        quickEntryTitle = "Quick Cash Entry",
        cashSaleTab = "Cash Sale",
        dailyExpenseTab = "Daily Expense",
        cashSaleNoteHint = "e.g., Walk-in cash sale...",
        expenseNoteHint = "e.g., Tea, courier, rent...",
        saveToCashbook = "Save to Cashbook",
        reportsTitle = "Reports & Settings",
        cashbookSummary = "Cashbook Summary",
        periodToday = "Today",
        periodMonth = "This Month",
        cashInLabel = "Cash In",
        cashOutLabel = "Cash Out",
        netCashLabel = "Net Cash",
        recentCashbook = "Recent Cashbook Entries",
        exportBackupTitle = "Backup & Export",
        exportCsvTitle = "Download CSV (Excel)",
        exportCsvSub = "All ledger & cashbook entries in one sheet",
        backupJsonTitle = "Save JSON Backup",
        backupJsonSub = "Keep a safe offline copy of all data",
        restoreJsonTitle = "Restore JSON Backup",
        restoreJsonSub = "Import records from a saved JSON file",
        printReceiptTitle = "Print Receipt / PDF",
        printReceiptSub = "Generate a clean printable summary",
        settingsTitle = "Shop & Preferences",
        securitySectionTitle = "Security & Delete PIN",
        deletePinTitle = "Delete Protection PIN",
        deletePinActiveSub = "Active — 4-digit PIN required before any deletion",
        deletePinOffSub = "Set a 4-digit code to prevent accidental deletes",
        setDeletePinBtn = "Set PIN",
        changeDeletePinBtn = "Change PIN",
        removeDeletePinBtn = "Remove PIN",
        enterPinTitle = "Enter Delete PIN",
        enterOldPinTitle = "Enter Current PIN",
        enterNewPinTitle = "Create 4-Digit PIN",
        confirmNewPinTitle = "Confirm Your PIN",
        pinVerifySubtitle = "Enter your saved code to authorize deletion",
        pinWrongError = "Wrong PIN! Please try again",
        pinMismatchError = "PINs did not match! Try again",
        pinProtectedBadge = "PIN Protected",
        pinSavedToast = "Delete protection PIN saved",
        pinRemovedToast = "Delete protection PIN turned off",
        pinHintTip = "Tip: Enable Delete PIN in Settings to protect records",
        shopNameLabel = "Shop Name",
        shopNameHint = "e.g., Bismillah Hardware",
        proprietorLabel = "Proprietor / Admin Name",
        proprietorHint = "e.g., Monir",
        shopAddressLabel = "Shop Address",
        shopAddressHint = "e.g., Nichabazar, Natore",
        ownerPhoneLabel = "Owner Phone Number",
        ownerPhoneHint = "017XX-XXXXXX",
        receiptHeaderPreviewLabel = "Preview on customer receipts & messages:",
        privacyBalanceTitle = "Hide Balance on Launch",
        privacyBalanceSub = "Tap the balance pill on Home to reveal amounts",
        currencyLabel = "Currency Symbol",
        sortModeLabel = "Party Sort Order",
        sortLatest = "Latest",
        sortHighestDue = "Top Due",
        sortNameAZ = "Name (A-Z)",
        languageSetting = "Language",
        digitsSetting = "Number Style",
        digitsBanglaLabel = "বাংলা (০-৯)",
        digitsEnglishLabel = "English (0-9)",
        offlineBadgeTitle = "100% Offline & Private",
        offlineBadgeSub = "Works with zero internet. Save a JSON backup regularly so your ledger stays safe when switching phones.",
        resetDemoTitle = "Reset Demo Data",
        resetDemoSub = "Restore the 5 starter Bangladeshi demo parties",
        resetConfirmTitle = "Reset demo data?",
        resetConfirmMsg = "This replaces current entries with the starter demo ledger.",
        deletePartyConfirmTitle = "Delete this party?",
        deletePartyConfirmMsg = "All transaction history for this party will be permanently deleted.",
        deleteTxConfirmTitle = "Delete this transaction?",
        deleteTxConfirmMsg = "The party balance will be recalculated immediately.",
        deleteCashbookConfirmTitle = "Delete cashbook entry?",
        deleteCashbookConfirmMsg = "This cash entry will be removed from your cashbook.",
        emptyPartiesTitle = "No parties found",
        emptyPartiesSub = "Tap the button below to add your first customer or supplier.",
        emptyLedgerTitle = "No transactions yet",
        emptyLedgerSub = "Tap 'Gave' or 'Got' below to record the first entry.",
        emptyCashbookText = "No cashbook entries for this period yet.",
        noTransactionsYet = "New ledger",
        toastSaved = "Entry saved successfully",
        toastPartyAdded = "New party added",
        toastPartyUpdated = "Party details updated",
        toastDeleted = "Deleted successfully",
        toastBackupSaved = "JSON backup saved",
        toastCsvSaved = "CSV exported successfully",
        toastDemoReset = "Demo data restored",
        toastInvalidAmount = "Please enter a valid amount",
        toastNameRequired = "Please enter a name",
        toastNoPhone = "No phone number saved",
        toastCashbookSaved = "Cashbook entry logged",
        todayText = "Today",
        yesterdayText = "Yesterday",
        totalLabel = "Total",
        countSuffix = "",
        confirmAction = "Yes, confirm",
        clearKey = "Clear",
        allClearLabel = "All settled",
        aboutTitle = "Amar Hisab v${AppConfig.CURRENT_VERSION}",
        aboutSub = "Offline • PIN Protected • Glass UI",
        developerCredit = "Developed by Shuvo",
        reportsOnlyTitle = "Financial Reports",
        balanceOverviewTitle = "Receivable vs Payable",
        settingsPanelTitle = "Settings & Backup",
        recycleBinTitle = "Recycle Bin (Deleted Data)",
        recycleBinSub = "Restore or permanently delete removed records",
        recycleBinEmptyTitle = "Recycle Bin is empty",
        recycleBinEmptySub = "Deleted parties, ledger entries, and cashbook records are kept safe here.",
        restoreAction = "Restore",
        deleteForeverAction = "Delete Forever",
        emptyTrashAction = "Empty Bin",
        emptyTrashConfirmTitle = "Empty Recycle Bin?",
        emptyTrashConfirmMsg = "All items here will be permanently deleted and cannot be recovered.",
        deleteForeverConfirmTitle = "Delete permanently?",
        deleteForeverConfirmMsg = "This record will be removed forever and cannot be restored.",
        trashPartyBadge = "Party",
        trashTxBadge = "Transaction",
        trashCashbookBadge = "Cashbook",
        toastMovedToTrash = "Moved to Recycle Bin — restore anytime from Settings",
        toastRestoredFromTrash = "Item restored back to its place",
        toastRestoreFailed = "Could not restore item",
        toastPermanentlyDeleted = "Deleted permanently",
        toastTrashEmptied = "Recycle Bin emptied",
        deletedAtPrefix = "Deleted:"
    )
}

private val BANGLA_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

fun String.toLocalizedDigits(useBanglaDigits: Boolean): String {
    if (!useBanglaDigits) return this
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') sb.append(BANGLA_DIGITS[ch - '0']) else sb.append(ch)
    }
    return sb.toString()
}

/** Formats number with South Asian comma grouping (e.g., 1,25,000) and customizable currency symbol */
fun formatTaka(
    amount: Double,
    useBanglaDigits: Boolean,
    includeSymbol: Boolean = true,
    showPlusSign: Boolean = false,
    currencySymbol: String = "৳"
): String {
    val isNegative = amount < -0.001
    val rounded = kotlin.math.round(abs(amount)).toLong()
    val raw = rounded.toString()
    val formatted = if (raw.length <= 3) {
        raw
    } else {
        val lastThree = raw.takeLast(3)
        val rest = raw.dropLast(3)
        val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
        "$groupedRest,$lastThree"
    }
    val prefix = when {
        isNegative -> "−"
        showPlusSign && rounded > 0 -> "+"
        else -> ""
    }
    val symbol = if (includeSymbol) {
        if (currencySymbol == "৳") "৳" else "$currencySymbol "
    } else ""
    return "$prefix$symbol${formatted.toLocalizedDigits(useBanglaDigits)}"
}

fun formatRelativeDate(timestamp: Long, strings: AppStrings, useBanglaDigits: Boolean): String {
    val nowCal = Calendar.getInstance()
    val targetCal = Calendar.getInstance().apply { timeInMillis = timestamp }
    val timeFmt = SimpleDateFormat("hh:mm a", Locale.US)
    val dateFmt = SimpleDateFormat("dd MMM", Locale.US)

    val sameYear = nowCal.get(Calendar.YEAR) == targetCal.get(Calendar.YEAR)
    val todayDay = nowCal.get(Calendar.DAY_OF_YEAR)
    val targetDay = targetCal.get(Calendar.DAY_OF_YEAR)

    val raw = when {
        sameYear && todayDay == targetDay -> "${strings.todayText}, ${timeFmt.format(Date(timestamp))}"
        sameYear && todayDay - 1 == targetDay -> strings.yesterdayText
        else -> dateFmt.format(Date(timestamp))
    }
    return raw.toLocalizedDigits(useBanglaDigits)
}

fun formatDateOnly(timestamp: Long, useBanglaDigits: Boolean): String {
    val fmt = SimpleDateFormat("dd MMM yyyy", Locale.US)
    return fmt.format(Date(timestamp)).toLocalizedDigits(useBanglaDigits)
}

fun formatDateTime(timestamp: Long, useBanglaDigits: Boolean): String {
    val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
    return fmt.format(Date(timestamp)).toLocalizedDigits(useBanglaDigits)
}

fun normalizeBdPhone(phone: String): String {
    val digits = phone.filter { it.isDigit() }
    return when {
        digits.startsWith("880") -> digits
        digits.startsWith("01") -> "88$digits"
        digits.startsWith("1") && digits.length == 10 -> "880$digits"
        else -> digits
    }
}

fun buildWhatsAppReminderUrl(
    phone: String,
    partyName: String,
    amount: Double,
    shopName: String,
    proprietorName: String = "",
    shopAddress: String = "",
    ownerPhone: String = "",
    currencySymbol: String = "৳"
): String {
    val normalized = normalizeBdPhone(phone)
    val absAmt = formatTaka(abs(amount), useBanglaDigits = false, includeSymbol = true, currencySymbol = currencySymbol)
    val footer = buildString {
        append(shopName.trim())
        if (shopAddress.isNotBlank()) append("\n${shopAddress.trim()}")
        if (proprietorName.isNotBlank()) append("\nপ্রোপাইটর: ${proprietorName.trim()}")
        if (ownerPhone.isNotBlank()) append("\nমোবাইল: ${ownerPhone.trim()}")
    }
    val message = if (amount > 0) {
        "আসসালামু আলাইকুম $partyName,\n$shopName-এ আপনার কাছে বর্তমান বকেয়া $absAmt। সুবিধামতো পরিশোধ করলে কৃতজ্ঞ থাকবো। ধন্যবাদ!\n\n— $footer"
    } else if (amount < 0) {
        "আসসালামু আলাইকুম $partyName,\n$shopName থেকে আপনার পাওনা হিসাব $absAmt। শীঘ্রই পরিশোধ করা হবে ইনশাআল্লাহ।\n\n— $footer"
    } else {
        "আসসালামু আলাইকুম $partyName,\n$shopName-এ আপনার হিসাব বর্তমানে সম্পূর্ণ পরিশোধিত আছে। ধন্যবাদ!\n\n— $footer"
    }
    val encoded = URLEncoder.encode(message, "UTF-8")
    return "https://wa.me/$normalized?text=$encoded"
}

fun isSameDay(ts1: Long, ts2: Long): Boolean {
    val c1 = Calendar.getInstance().apply { timeInMillis = ts1 }
    val c2 = Calendar.getInstance().apply { timeInMillis = ts2 }
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
        c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
}

fun isSameMonth(ts1: Long, ts2: Long): Boolean {
    val c1 = Calendar.getInstance().apply { timeInMillis = ts1 }
    val c2 = Calendar.getInstance().apply { timeInMillis = ts2 }
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
        c1.get(Calendar.MONTH) == c2.get(Calendar.MONTH)
}

fun firstLetterAvatar(name: String): String {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return "?"
    val codePoint = trimmed.codePointAt(0)
    return String(Character.toChars(codePoint))
}

fun AppStrings.txButtonLabel(type: TxType, partyType: PartyType): String = when (partyType) {
    PartyType.CUSTOMER -> if (type == TxType.GAVE) gaveButton else gotButton
    PartyType.SUPPLIER -> if (type == TxType.GOT) supplierGoodsButton else supplierPaidButton
}

fun AppStrings.txTitleLabel(type: TxType, partyType: PartyType): String = when (partyType) {
    PartyType.CUSTOMER -> if (type == TxType.GAVE) gaveTitle else gotTitle
    PartyType.SUPPLIER -> if (type == TxType.GOT) supplierGoodsTitle else supplierPaidTitle
}
