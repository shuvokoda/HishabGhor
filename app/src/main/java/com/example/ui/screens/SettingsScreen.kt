package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.AppConfig
import com.example.data.AutoBackupManager
import com.example.data.local.PartySortMode
import com.example.data.model.AppLanguage
import com.example.data.model.CashbookSummary
import com.example.data.model.DashboardSummary
import com.example.data.model.PartySummary
import com.example.data.model.ReportPeriod
import com.example.ui.components.DeletePinDialog
import com.example.ui.components.GlassCard
import com.example.ui.components.PinDialogMode
import com.example.ui.strings.AppStrings
import com.example.ui.strings.formatDateTime
import com.example.ui.strings.formatTaka
import com.example.ui.strings.toLocalizedDigits
import com.example.ui.theme.HishabTheme

@Composable
fun SettingsScreen(
    strings: AppStrings,
    language: AppLanguage,
    useBanglaDigits: Boolean,
    currencySymbol: String,
    shopName: String,
    proprietorName: String,
    shopAddress: String,
    ownerPhone: String,
    hideBalanceByDefault: Boolean,
    partySortMode: PartySortMode,
    isPinProtected: Boolean,
    savedPinHash: String,
    trashCount: Int,
    reportPeriod: ReportPeriod,
    dashboard: DashboardSummary,
    todayCashbook: CashbookSummary,
    monthCashbook: CashbookSummary,
    allPartySummaries: List<PartySummary>,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenRecycleBin: () -> Unit,
    onToggleBanglaDigits: (Boolean) -> Unit,
    onToggleHideBalanceByDefault: (Boolean) -> Unit,
    onSelectCurrencySymbol: (String) -> Unit,
    onSelectSortMode: (PartySortMode) -> Unit,
    onSaveShopProfile: (String, String, String, String) -> Unit,
    onSaveDeletePin: (String) -> Unit,
    onRemoveDeletePin: () -> Unit,
    onExportCsv: () -> Unit,
    onShareToGoogleSheets: () -> Unit,
    onShareToGoogleDocs: () -> Unit,
    onShareSummaryWhatsApp: () -> Unit,
    onBackupJson: () -> Unit,
    onRestoreJson: () -> Unit,
    onPrintReceipt: () -> Unit,
    onResetDemoData: () -> Unit,
    isCheckingUpdate: Boolean = false,
    onCheckForUpdates: () -> Unit = {},
    autoBackupFolderUri: String = "",
    lastAutoBackupAt: Long = 0L,
    lastAutoBackupParties: Int = 0,
    lastAutoBackupTxs: Int = 0,
    onPickAutoBackupFolder: () -> Unit = {},
    onClearAutoBackupFolder: () -> Unit = {},
    onBackupNow: () -> Unit = {},
    onRestoreAutoBackup: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val colors = HishabTheme.colors
    val activeCashbook = if (reportPeriod == ReportPeriod.TODAY) todayCashbook else monthCashbook

    var showResetConfirm by remember { mutableStateOf(false) }
    var showPinForReset by remember { mutableStateOf(false) }
    var showRestoreAutoBackupConfirm by remember { mutableStateOf(false) }
    var showReceiptPreview by remember { mutableStateOf(false) }
    var pinDialogMode by remember { mutableStateOf<PinDialogMode?>(null) }

    var shopNameDraft by remember(shopName) { mutableStateOf(shopName) }
    var proprietorDraft by remember(proprietorName) { mutableStateOf(proprietorName) }
    var addressDraft by remember(shopAddress) { mutableStateOf(shopAddress) }
    var ownerPhoneDraft by remember(ownerPhone) { mutableStateOf(ownerPhone) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Frosted Glass Top Bar
        GlassCard(
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            alphaTop = 0.92f,
            alphaBottom = 0.78f,
            elevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.inkPrimary
                    )
                }
                Text(
                    text = strings.settingsPanelTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                GlassCard(
                    shape = RoundedCornerShape(50),
                    alphaTop = 0.92f,
                    alphaBottom = 0.76f,
                    elevation = 2.dp,
                    modifier = Modifier
                        .height(48.dp)
                        .padding(end = 6.dp)
                        .clickable(onClick = onToggleLanguage)
                        .testTag("settings_language_toggle")
                ) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Translate, contentDescription = null, tint = colors.teal, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (language == AppLanguage.BN) "বাং/EN" else "EN/বাং",
                            style = MaterialTheme.typography.labelMedium.copy(color = colors.tealDeep, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 14.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Recycle Bin (Deleted Data) Entry Card
            item {
                GlassCard(
                    shape = RoundedCornerShape(24.dp),
                    alphaTop = 0.92f,
                    alphaBottom = 0.74f,
                    elevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable(onClick = onOpenRecycleBin)
                        .testTag("open_recycle_bin_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(
                                    if (trashCount > 0) Brush.linearGradient(listOf(colors.debit, Color(0xFFBE123C)))
                                    else Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.recycleBinTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = colors.inkPrimary,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (trashCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(colors.debitTint)
                                            .border(0.8.dp, colors.debitBorder, RoundedCornerShape(50))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = trashCount.toString().toLocalizedDigits(useBanglaDigits),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = colors.debit,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                            Text(
                                text = strings.recycleBinSub,
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary),
                                maxLines = 2
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.inkMuted)
                    }
                }
            }

            // Auto Local Backup (Crash-Safe) Card
            item {
                val folderName = remember(autoBackupFolderUri) {
                    AutoBackupManager.getReadableFolderName(autoBackupFolderUri)
                }
                val hasFolder = autoBackupFolderUri.isNotBlank()
                GlassCard(
                    shape = RoundedCornerShape(24.dp),
                    alphaTop = 0.93f,
                    alphaBottom = 0.76f,
                    elevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("auto_backup_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(
                                        if (hasFolder) Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF047857)))
                                        else Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Backup,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (strings.isBangla) "অটো লোকাল ব্যাকআপ" else "Auto Local Backup",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = colors.inkPrimary,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(colors.creditTint)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (strings.isBangla) "চালু" else "ON",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = colors.credit,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }
                                }
                                Text(
                                    text = if (lastAutoBackupAt > 0L) {
                                        val timeText = formatDateTime(lastAutoBackupAt, useBanglaDigits)
                                        val pCount = lastAutoBackupParties.toString().toLocalizedDigits(useBanglaDigits)
                                        val tCount = lastAutoBackupTxs.toString().toLocalizedDigits(useBanglaDigits)
                                        if (strings.isBangla) "সর্বশেষ: $timeText ($pCount পার্টি, $tCount এন্ট্রি)"
                                        else "Last: $timeText ($pCount parties, $tCount entries)"
                                    } else {
                                        if (strings.isBangla) "প্রতিটি পরিবর্তনের পর ফোনে নিরাপদ কপি থাকে"
                                        else "Saves a crash-safe copy after every change"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                                )
                            }
                        }

                        // Selected external SAF folder status row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (hasFolder) colors.creditTint.copy(alpha = 0.65f)
                                    else colors.tealSoft.copy(alpha = 0.72f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (hasFolder) colors.credit.copy(alpha = 0.25f) else colors.teal.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                tint = if (hasFolder) colors.credit else colors.teal,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (hasFolder) {
                                        if (strings.isBangla) "সংরক্ষিত ফোল্ডার: $folderName" else "Backup folder: $folderName"
                                    } else {
                                        if (strings.isBangla) "অ্যাপ ডিলিট হলেও ডেটা বাঁচাতে ফোল্ডার বেছে নিন"
                                        else "Pick a phone folder so backups survive uninstall"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = colors.inkPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    maxLines = 2
                                )
                                Text(
                                    text = if (hasFolder) {
                                        if (strings.isBangla) "ফাইল: AmarHisab_AutoBackup.json (অটো আপডেট)"
                                        else "File: AmarHisab_AutoBackup.json (auto-updated)"
                                    } else {
                                        if (strings.isBangla) "যেমন: Documents/AmarHisab বা Google Drive"
                                        else "e.g., Documents/AmarHisab or Google Drive"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(color = colors.inkSecondary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (hasFolder) {
                                IconButton(
                                    onClick = onClearAutoBackupFolder,
                                    modifier = Modifier.testTag("clear_auto_backup_folder_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = if (strings.isBangla) "ফোল্ডার সরান" else "Remove folder",
                                        tint = colors.inkSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Primary action buttons row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart)))
                                    .clickable(onClick = onPickAutoBackupFolder)
                                    .testTag("pick_auto_backup_folder_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                                    Text(
                                        text = if (hasFolder) {
                                            if (strings.isBangla) "ফোল্ডার বদলান" else "Change Folder"
                                        } else {
                                            if (strings.isBangla) "ফোল্ডার সেট করুন" else "Set Folder"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.tealSoft)
                                    .border(1.dp, colors.teal.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                                    .clickable(onClick = onBackupNow)
                                    .testTag("auto_backup_now_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Save, contentDescription = null, tint = colors.tealDeep, modifier = Modifier.size(17.dp))
                                    Text(
                                        text = if (strings.isBangla) "এখনই ব্যাকআপ" else "Backup Now",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = colors.tealDeep,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        if (lastAutoBackupAt > 0L) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.subtleSurface)
                                    .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                                    .clickable { showRestoreAutoBackupConfirm = true }
                                    .testTag("restore_auto_backup_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Restore, contentDescription = null, tint = colors.inkPrimary, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = if (strings.isBangla) "সর্বশেষ অটো ব্যাকআপ রিস্টোর করুন" else "Restore Latest Auto Backup",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = colors.inkPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Export & Backup Card
            item {
                SettingsSectionLabel(strings.exportBackupTitle)
                Spacer(modifier = Modifier.height(6.dp))
                GlassCard(
                    shape = RoundedCornerShape(24.dp),
                    alphaTop = 0.90f,
                    alphaBottom = 0.72f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column {
                        SettingsActionRow(
                            icon = Icons.AutoMirrored.Rounded.Chat,
                            iconTint = Color(0xFF15803D),
                            iconBg = Color(0xFFDCFCE7),
                            title = if (strings.isBangla) "WhatsApp / অন্য অ্যাপে রিপোর্ট পাঠান" else "Share Report on WhatsApp",
                            subtitle = if (strings.isBangla) "সম্পূর্ণ আয়-ব্যয় ও পার্টি তালিকা এক ট্যাপে পাঠান" else "Send full summary to WhatsApp, IMO or SMS",
                            testTag = "share_summary_whatsapp_button",
                            onClick = onShareSummaryWhatsApp
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsActionRow(
                            icon = Icons.Rounded.TableChart,
                            iconTint = Color(0xFF047857),
                            iconBg = Color(0xFFD1FAE5),
                            title = if (strings.isBangla) "Google Sheets-এ পাঠান (CSV)" else "Send to Google Sheets (CSV)",
                            subtitle = if (strings.isBangla) "সরাসরি Google Sheets / Drive / Excel-এ খুলুন" else "Open full ledger directly in Google Sheets",
                            testTag = "share_google_sheets_button",
                            onClick = onShareToGoogleSheets
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsActionRow(
                            icon = Icons.Rounded.Share,
                            iconTint = Color(0xFF1D4ED8),
                            iconBg = Color(0xFFDBEAFE),
                            title = if (strings.isBangla) "Google Docs-এ পাঠান (রিপোর্ট)" else "Send to Google Docs (Report)",
                            subtitle = if (strings.isBangla) "সাজানো হিসাব বিবরণী Docs / Drive-এ সেভ করুন" else "Send formatted report straight to Google Docs",
                            testTag = "share_google_docs_button",
                            onClick = onShareToGoogleDocs
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsActionRow(
                            icon = Icons.Rounded.Description,
                            iconTint = colors.credit,
                            iconBg = colors.creditTint,
                            title = strings.exportCsvTitle,
                            subtitle = strings.exportCsvSub,
                            testTag = "export_csv_button",
                            onClick = onExportCsv
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsActionRow(
                            icon = Icons.Rounded.Download,
                            iconTint = colors.teal,
                            iconBg = colors.tealSoft,
                            title = strings.backupJsonTitle,
                            subtitle = strings.backupJsonSub,
                            testTag = "backup_json_button",
                            onClick = onBackupJson
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsActionRow(
                            icon = Icons.Rounded.UploadFile,
                            iconTint = colors.inkSecondary,
                            iconBg = colors.subtleSurface,
                            title = strings.restoreJsonTitle,
                            subtitle = strings.restoreJsonSub,
                            testTag = "restore_json_button",
                            onClick = onRestoreJson
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsActionRow(
                            icon = Icons.Rounded.Print,
                            iconTint = colors.tealDeep,
                            iconBg = colors.tealTint,
                            title = strings.printReceiptTitle,
                            subtitle = strings.printReceiptSub,
                            testTag = "print_receipt_button",
                            onClick = { showReceiptPreview = true }
                        )
                    }
                }
            }

            // Security & Delete Protection PIN Card
            item {
                SettingsSectionLabel(strings.securitySectionTitle)
                Spacer(modifier = Modifier.height(6.dp))
                GlassCard(
                    shape = RoundedCornerShape(24.dp),
                    alphaTop = 0.92f,
                    alphaBottom = 0.74f,
                    elevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(
                                        if (isPinProtected) Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF047857)))
                                        else Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPinProtected) Icons.Rounded.VerifiedUser else Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = strings.deletePinTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = colors.inkPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    if (isPinProtected) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(colors.creditTint)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = strings.pinProtectedBadge,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = colors.credit,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (isPinProtected) strings.deletePinActiveSub else strings.deletePinOffSub,
                                    style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (isPinProtected) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart)))
                                        .clickable { pinDialogMode = PinDialogMode.CHANGE_PIN }
                                        .testTag("change_delete_pin_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = strings.changeDeletePinBtn,
                                        style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.debitTint)
                                        .border(1.dp, colors.debitBorder, RoundedCornerShape(14.dp))
                                        .clickable { pinDialogMode = PinDialogMode.REMOVE_PIN }
                                        .testTag("remove_delete_pin_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = strings.removeDeletePinBtn,
                                        style = MaterialTheme.typography.labelLarge.copy(color = colors.debit, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart)))
                                    .clickable { pinDialogMode = PinDialogMode.SET_NEW }
                                    .testTag("set_delete_pin_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = strings.setDeletePinBtn,
                                        style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Shop Profile & Preferences Settings Card
            item {
                SettingsSectionLabel(strings.settingsTitle)
                Spacer(modifier = Modifier.height(6.dp))
                GlassCard(
                    shape = RoundedCornerShape(24.dp),
                    alphaTop = 0.90f,
                    alphaBottom = 0.72f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = shopNameDraft,
                            onValueChange = { shopNameDraft = it },
                            label = { Text(strings.shopNameLabel) },
                            placeholder = { Text(strings.shopNameHint) },
                            leadingIcon = { Icon(Icons.Rounded.Storefront, contentDescription = null, tint = colors.teal) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.teal,
                                unfocusedBorderColor = colors.cardBorder,
                                focusedContainerColor = Color.White.copy(alpha = 0.7f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shop_name_input")
                        )

                        OutlinedTextField(
                            value = proprietorDraft,
                            onValueChange = { proprietorDraft = it },
                            label = { Text(strings.proprietorLabel) },
                            placeholder = { Text(strings.proprietorHint) },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = colors.teal) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.teal,
                                unfocusedBorderColor = colors.cardBorder,
                                focusedContainerColor = Color.White.copy(alpha = 0.7f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("proprietor_name_input")
                        )

                        OutlinedTextField(
                            value = addressDraft,
                            onValueChange = { addressDraft = it },
                            label = { Text(strings.shopAddressLabel) },
                            placeholder = { Text(strings.shopAddressHint) },
                            leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = colors.teal) },
                            singleLine = false,
                            maxLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.teal,
                                unfocusedBorderColor = colors.cardBorder,
                                focusedContainerColor = Color.White.copy(alpha = 0.7f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shop_address_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = ownerPhoneDraft,
                                onValueChange = { ownerPhoneDraft = it },
                                label = { Text(strings.ownerPhoneLabel) },
                                placeholder = { Text(strings.ownerPhoneHint) },
                                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = colors.teal) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.teal,
                                    unfocusedBorderColor = colors.cardBorder,
                                    focusedContainerColor = Color.White.copy(alpha = 0.7f),
                                    unfocusedContainerColor = Color.White.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("owner_phone_input")
                            )
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart)))
                                    .clickable {
                                        onSaveShopProfile(shopNameDraft, proprietorDraft, addressDraft, ownerPhoneDraft)
                                    }
                                    .testTag("save_shop_name_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = strings.saveButton, tint = Color.White)
                            }
                        }

                        // Live preview box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.tealSoft.copy(alpha = 0.72f))
                                .border(1.dp, colors.teal.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("receipt_header_preview_box")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = strings.receiptHeaderPreviewLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = colors.tealDeep,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = shopNameDraft.trim().ifEmpty { strings.appTitle },
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = colors.inkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                if (addressDraft.isNotBlank()) {
                                    Text(
                                        text = "📍 ${addressDraft.trim()}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                                    )
                                }
                                if (proprietorDraft.isNotBlank()) {
                                    Text(
                                        text = "👤 প্রোপাইটর: ${proprietorDraft.trim()}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = colors.inkPrimary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                }
                                if (ownerPhoneDraft.isNotBlank()) {
                                    Text(
                                        text = "📞 ${ownerPhoneDraft.trim()}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = colors.cardBorder)

                        // Currency Symbol Selector
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = strings.currencyLabel,
                                style = MaterialTheme.typography.titleSmall.copy(color = colors.inkPrimary)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("৳", "Tk", "BDT").forEach { sym ->
                                    val selected = currencySymbol == sym
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (selected) Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart))
                                                else Brush.linearGradient(listOf(colors.subtleSurface, colors.subtleSurface))
                                            )
                                            .clickable { onSelectCurrencySymbol(sym) }
                                            .testTag("currency_$sym"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = sym,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = if (selected) Color.White else colors.inkSecondary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // Party Sort Order Selector
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = strings.sortModeLabel,
                                style = MaterialTheme.typography.titleSmall.copy(color = colors.inkPrimary)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val opts = listOf(
                                    PartySortMode.LATEST to strings.sortLatest,
                                    PartySortMode.HIGHEST_DUE to strings.sortHighestDue,
                                    PartySortMode.NAME_AZ to strings.sortNameAZ
                                )
                                opts.forEach { (mode, label) ->
                                    val selected = partySortMode == mode
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (selected) Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart))
                                                else Brush.linearGradient(listOf(colors.subtleSurface, colors.subtleSurface))
                                            )
                                            .clickable { onSelectSortMode(mode) }
                                            .testTag("sort_${mode.code}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = if (selected) Color.White else colors.inkSecondary,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = colors.cardBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.privacyBalanceTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(color = colors.inkPrimary)
                                )
                                Text(
                                    text = strings.privacyBalanceSub,
                                    style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                                )
                            }
                            Switch(
                                checked = hideBalanceByDefault,
                                onCheckedChange = onToggleHideBalanceByDefault,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = colors.teal,
                                    checkedBorderColor = colors.teal,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = colors.switchOffTrack,
                                    uncheckedBorderColor = colors.switchOffBorder
                                ),
                                modifier = Modifier.testTag("toggle_hide_balance")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.digitsSetting,
                                    style = MaterialTheme.typography.titleSmall.copy(color = colors.inkPrimary)
                                )
                                Text(
                                    text = if (useBanglaDigits) strings.digitsBanglaLabel else strings.digitsEnglishLabel,
                                    style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                                )
                            }
                            Switch(
                                checked = useBanglaDigits,
                                onCheckedChange = onToggleBanglaDigits,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = colors.teal,
                                    checkedBorderColor = colors.teal,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = colors.switchOffTrack,
                                    uncheckedBorderColor = colors.switchOffBorder
                                ),
                                modifier = Modifier.testTag("toggle_bangla_digits")
                            )
                        }
                    }
                }
            }

            // Offline Safety Banner
            item {
                GlassCard(
                    shape = RoundedCornerShape(22.dp),
                    tintColor = colors.tealSoft,
                    alphaTop = 0.88f,
                    alphaBottom = 0.72f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(colors.tealTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = colors.teal, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.offlineBadgeTitle,
                                style = MaterialTheme.typography.titleSmall.copy(color = colors.tealDeep, fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = strings.offlineBadgeSub,
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                            )
                        }
                    }
                }
            }

            // Safe Reset Demo Data Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.debitTint.copy(alpha = 0.92f))
                        .border(1.dp, colors.debitBorder, RoundedCornerShape(22.dp))
                        .clickable {
                            if (isPinProtected) showPinForReset = true else showResetConfirm = true
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("reset_demo_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isPinProtected) Icons.Rounded.Lock else Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = colors.debit,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.resetDemoTitle,
                                style = MaterialTheme.typography.titleSmall.copy(color = colors.debit, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = strings.resetDemoSub,
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.debit)
                    }
                }
            }

            // Check for Updates Card
            item {
                GlassCard(
                    shape = RoundedCornerShape(22.dp),
                    alphaTop = 0.90f,
                    alphaBottom = 0.74f,
                    elevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable(enabled = !isCheckingUpdate, onClick = onCheckForUpdates)
                        .testTag("check_for_updates_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.updateTealTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = "Check for updates",
                                tint = colors.updateTeal,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (strings.isBangla) "আপডেট চেক করুন" else "Check for Updates",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = colors.inkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "Version ${AppConfig.CURRENT_VERSION} • ${if (strings.isBangla) "নতুন সংস্করণ আছে কি না দেখুন" else "Tap to check GitHub Releases"}",
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                            )
                        }
                        if (isCheckingUpdate) {
                            CircularProgressIndicator(
                                color = colors.updateTeal,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = colors.updateTeal
                            )
                        }
                    }
                }
            }

            // Refined Developer Credit Footer
            item {
                GlassCard(
                    shape = RoundedCornerShape(20.dp),
                    alphaTop = 0.72f,
                    alphaBottom = 0.56f,
                    elevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("developer_credit_footer")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${strings.appTitle} v${AppConfig.CURRENT_VERSION}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = colors.tealDeep,
                                    fontWeight = FontWeight.Bold
                                ),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = strings.aboutSub,
                                style = MaterialTheme.typography.labelSmall.copy(color = colors.inkMuted),
                                textAlign = TextAlign.Center
                            )
                        }

                        HorizontalDivider(
                            color = colors.cardBorder,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colors.tealSoft.copy(alpha = 0.75f))
                                .border(0.8.dp, colors.teal.copy(alpha = 0.22f), RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Code,
                                contentDescription = null,
                                tint = colors.teal,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${strings.developerCredit}  •  © 2026",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = colors.tealDeep,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.2.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = colors.card,
            title = { Text(strings.resetConfirmTitle) },
            text = { Text(strings.resetConfirmMsg) },
            confirmButton = {
                TextButton(onClick = { showResetConfirm = false; onResetDemoData() }) {
                    Text(strings.confirmAction, color = colors.debit, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(strings.cancelButton, color = colors.inkSecondary)
                }
            }
        )
    }

    if (showRestoreAutoBackupConfirm) {
        AlertDialog(
            onDismissRequest = { showRestoreAutoBackupConfirm = false },
            containerColor = colors.card,
            title = {
                Text(if (strings.isBangla) "অটো ব্যাকআপ রিস্টোর করবেন?" else "Restore Auto Backup?")
            },
            text = {
                Text(
                    if (strings.isBangla) {
                        "সর্বশেষ সংরক্ষিত নিরাপদ অটো ব্যাকআপ থেকে সব পার্টি ও লেনদেন ফিরিয়ে আনা হবে।"
                    } else {
                        "All parties and transactions will be restored from the latest automatic backup snapshot."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestoreAutoBackupConfirm = false
                        onRestoreAutoBackup()
                    }
                ) {
                    Text(
                        text = if (strings.isBangla) "রিস্টোর করুন" else "Restore",
                        color = colors.teal,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreAutoBackupConfirm = false }) {
                    Text(strings.cancelButton, color = colors.inkSecondary)
                }
            }
        )
    }

    pinDialogMode?.let { mode ->
        DeletePinDialog(
            mode = mode,
            savedPinHash = savedPinHash,
            strings = strings,
            useBanglaDigits = useBanglaDigits,
            onDismiss = { pinDialogMode = null },
            onSaveNewPin = { pin -> onSaveDeletePin(pin) },
            onRemovePin = { onRemoveDeletePin() }
        )
    }

    if (showPinForReset) {
        DeletePinDialog(
            mode = PinDialogMode.VERIFY_DELETE,
            savedPinHash = savedPinHash,
            strings = strings,
            useBanglaDigits = useBanglaDigits,
            customSubtitle = strings.resetConfirmTitle,
            onDismiss = { showPinForReset = false },
            onVerified = { onResetDemoData() }
        )
    }

    if (showReceiptPreview) {
        ReceiptPreviewDialog(
            shopName = shopName,
            proprietorName = proprietorName,
            shopAddress = shopAddress,
            ownerPhone = ownerPhone,
            currencySymbol = currencySymbol,
            strings = strings,
            useBanglaDigits = useBanglaDigits,
            dashboard = dashboard,
            cashbook = activeCashbook,
            summaries = allPartySummaries,
            onDismiss = { showReceiptPreview = false },
            onPrint = {
                showReceiptPreview = false
                onPrintReceipt()
            }
        )
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(
            color = HishabTheme.colors.inkSecondary,
            fontWeight = FontWeight.Bold
        ),
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = HishabTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(color = colors.inkPrimary, fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
            )
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.inkMuted)
    }
}

@Composable
private fun ReceiptPreviewDialog(
    shopName: String,
    proprietorName: String = "",
    shopAddress: String = "",
    ownerPhone: String,
    currencySymbol: String,
    strings: AppStrings,
    useBanglaDigits: Boolean,
    dashboard: DashboardSummary,
    cashbook: CashbookSummary,
    summaries: List<PartySummary>,
    onDismiss: () -> Unit,
    onPrint: () -> Unit
) {
    val colors = HishabTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "$shopName — ${strings.appTitle}",
                    style = MaterialTheme.typography.titleLarge.copy(color = colors.heroStart)
                )
                if (shopAddress.isNotBlank()) {
                    Text(
                        text = shopAddress.trim(),
                        style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                    )
                }
                if (proprietorName.isNotBlank()) {
                    Text(
                        text = "প্রোপাইটর: ${proprietorName.trim()}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
                if (ownerPhone.isNotBlank()) {
                    Text(
                        text = ownerPhone,
                        style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.canvas)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SettingsReceiptLine(strings.totalReceivable, formatTaka(dashboard.totalReceivable, useBanglaDigits, currencySymbol = currencySymbol), colors.credit)
                        SettingsReceiptLine(strings.totalPayable, formatTaka(dashboard.totalPayable, useBanglaDigits, currencySymbol = currencySymbol), colors.debit)
                        HorizontalDivider(color = colors.cardBorder)
                        SettingsReceiptLine(strings.netCashLabel, formatTaka(cashbook.net, useBanglaDigits, showPlusSign = true, currencySymbol = currencySymbol), colors.teal)
                    }
                }
                summaries.forEach { s ->
                    SettingsReceiptLine(
                        label = s.party.name,
                        value = formatTaka(kotlin.math.abs(s.netBalance), useBanglaDigits, currencySymbol = currencySymbol) + " " +
                            when {
                                s.netBalance > 0 -> "(${strings.receivableBadge})"
                                s.netBalance < 0 -> "(${strings.payableBadge})"
                                else -> "(${strings.settledBadge})"
                            },
                        valueColor = when {
                            s.netBalance > 0 -> colors.credit
                            s.netBalance < 0 -> colors.debit
                            else -> colors.inkMuted
                        }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onPrint,
                colors = ButtonDefaults.buttonColors(containerColor = colors.heroEnd)
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.printReceiptTitle)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelButton, color = colors.inkSecondary)
            }
        }
    )
}

@Composable
private fun SettingsReceiptLine(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = HishabTheme.colors.inkPrimary),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                color = valueColor,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
