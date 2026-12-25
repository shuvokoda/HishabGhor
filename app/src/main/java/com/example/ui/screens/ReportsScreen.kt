package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.data.local.PartySortMode
import com.example.data.model.AppLanguage
import com.example.data.model.CashbookEntity
import com.example.data.model.CashbookSummary
import com.example.data.model.CashbookType
import com.example.data.model.DashboardSummary
import com.example.data.model.PartySummary
import com.example.data.model.ReportPeriod
import com.example.ui.components.DeletePinDialog
import com.example.ui.components.GlassCard
import com.example.ui.components.HishabTopHeader
import com.example.ui.components.PinDialogMode
import com.example.ui.strings.AppStrings
import com.example.ui.strings.formatDateTime
import com.example.ui.strings.formatTaka
import com.example.ui.theme.HishabTheme
import com.example.ui.theme.NumberTextStyle

@Composable
fun ReportsScreen(
    strings: AppStrings,
    language: AppLanguage,
    useBanglaDigits: Boolean,
    currencySymbol: String,
    shopName: String,
    proprietorName: String = "",
    shopAddress: String = "",
    ownerPhone: String,
    hideBalanceByDefault: Boolean,
    partySortMode: PartySortMode,
    isPinProtected: Boolean,
    savedPinHash: String,
    reportPeriod: ReportPeriod,
    dashboard: DashboardSummary,
    todayCashbook: CashbookSummary,
    monthCashbook: CashbookSummary,
    allPartySummaries: List<PartySummary>,
    onToggleLanguage: () -> Unit,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onToggleBanglaDigits: (Boolean) -> Unit,
    onToggleHideBalanceByDefault: (Boolean) -> Unit,
    onSelectCurrencySymbol: (String) -> Unit,
    onSelectSortMode: (PartySortMode) -> Unit,
    onSaveShopProfile: (String, String, String, String) -> Unit,
    onSaveDeletePin: (String) -> Unit,
    onRemoveDeletePin: () -> Unit,
    onDeleteCashbookEntry: (Long) -> Unit,
    onExportCsv: () -> Unit,
    onShareToGoogleSheets: () -> Unit,
    onShareToGoogleDocs: () -> Unit,
    onShareSummaryWhatsApp: () -> Unit,
    onBackupJson: () -> Unit,
    onRestoreJson: () -> Unit,
    onPrintReceipt: () -> Unit,
    onResetDemoData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HishabTheme.colors
    val activeCashbook = if (reportPeriod == ReportPeriod.TODAY) todayCashbook else monthCashbook
    val totalFlow = (activeCashbook.cashIn + activeCashbook.cashOut).coerceAtLeast(1.0)
    val inRatio by animateFloatAsState(
        targetValue = (activeCashbook.cashIn / totalFlow).toFloat().coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "cashInBar"
    )

    var showResetConfirm by remember { mutableStateOf(false) }
    var showPinForReset by remember { mutableStateOf(false) }
    var showReceiptPreview by remember { mutableStateOf(false) }
    var pinDialogMode by remember { mutableStateOf<PinDialogMode?>(null) }
    var cashbookPendingDelete by remember { mutableStateOf<CashbookEntity?>(null) }
    var cashbookPendingPinDelete by remember { mutableStateOf<CashbookEntity?>(null) }

    var shopNameDraft by remember(shopName) { mutableStateOf(shopName) }
    var proprietorDraft by remember(proprietorName) { mutableStateOf(proprietorName) }
    var addressDraft by remember(shopAddress) { mutableStateOf(shopAddress) }
    var ownerPhoneDraft by remember(ownerPhone) { mutableStateOf(ownerPhone) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 118.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HishabTopHeader(
                strings = strings,
                language = language,
                subtitle = strings.reportsTitle,
                isPinProtected = isPinProtected,
                onToggleLanguage = onToggleLanguage
            )
        }

        // Frosted Glass Cashbook Summary Card
        item {
            GlassCard(
                shape = RoundedCornerShape(26.dp),
                alphaTop = 0.90f,
                alphaBottom = 0.72f,
                elevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.cashbookSummary,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = colors.inkPrimary
                            )
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.subtleSurface)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            PeriodPill(
                                label = strings.periodToday,
                                selected = reportPeriod == ReportPeriod.TODAY,
                                onClick = { onSelectPeriod(ReportPeriod.TODAY) },
                                testTag = "period_today"
                            )
                            PeriodPill(
                                label = strings.periodMonth,
                                selected = reportPeriod == ReportPeriod.MONTH,
                                onClick = { onSelectPeriod(ReportPeriod.MONTH) },
                                testTag = "period_month"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CashStatTile(
                            label = strings.cashInLabel,
                            amount = formatTaka(activeCashbook.cashIn, useBanglaDigits, currencySymbol = currencySymbol),
                            color = colors.credit,
                            bg = colors.creditTint,
                            modifier = Modifier.weight(1f)
                        )
                        CashStatTile(
                            label = strings.cashOutLabel,
                            amount = formatTaka(activeCashbook.cashOut, useBanglaDigits, currencySymbol = currencySymbol),
                            color = colors.debit,
                            bg = colors.debitTint,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (activeCashbook.cashOut > 0.0) colors.debit.copy(alpha = 0.78f)
                                else colors.subtleSurface
                            )
                    ) {
                        if (activeCashbook.cashIn > 0.0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(inRatio)
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(colors.credit, Color(0xFF34D399))))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.netCashLabel,
                            style = MaterialTheme.typography.titleSmall.copy(color = colors.inkSecondary)
                        )
                        Text(
                            text = formatTaka(activeCashbook.net, useBanglaDigits, showPlusSign = true, currencySymbol = currencySymbol),
                            style = NumberTextStyle.copy(
                                fontSize = 21.sp,
                                color = if (activeCashbook.net >= 0) colors.heroEnd else colors.debit
                            )
                        )
                    }
                }
            }
        }

        // Security & Delete Protection PIN Card (Prominent!)
        item {
            SectionLabel(strings.securitySectionTitle)
            Spacer(modifier = Modifier.height(6.dp))
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                alphaTop = 0.92f,
                alphaBottom = 0.74f,
                elevation = 8.dp,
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

        // Recent cashbook entries
        item { SectionLabel(strings.recentCashbook) }

        if (activeCashbook.entries.isEmpty()) {
            item {
                GlassCard(
                    shape = RoundedCornerShape(18.dp),
                    alphaTop = 0.85f,
                    alphaBottom = 0.68f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = strings.emptyCashbookText,
                        style = MaterialTheme.typography.bodyMedium.copy(color = colors.inkMuted),
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(activeCashbook.entries.take(6), key = { it.id }) { entry ->
                CashbookRowCard(
                    entry = entry,
                    strings = strings,
                    useBanglaDigits = useBanglaDigits,
                    currencySymbol = currencySymbol,
                    isPinProtected = isPinProtected,
                    onDelete = {
                        if (isPinProtected) {
                            cashbookPendingPinDelete = entry
                        } else {
                            cashbookPendingDelete = entry
                        }
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Export & Backup Card
        item {
            SectionLabel(strings.exportBackupTitle)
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
                    ActionRowItem(
                        icon = Icons.AutoMirrored.Rounded.Chat,
                        iconTint = Color(0xFF15803D),
                        iconBg = Color(0xFFDCFCE7),
                        title = if (strings.isBangla) "WhatsApp / অন্য অ্যাপে রিপোর্ট পাঠান" else "Share Report on WhatsApp",
                        subtitle = if (strings.isBangla) "সম্পূর্ণ আয়-ব্যয় ও পার্টি তালিকা এক ট্যাপে পাঠান" else "Send full summary to WhatsApp, IMO or SMS",
                        testTag = "share_summary_whatsapp_button",
                        onClick = onShareSummaryWhatsApp
                    )
                    HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    ActionRowItem(
                        icon = Icons.Rounded.TableChart,
                        iconTint = Color(0xFF047857),
                        iconBg = Color(0xFFD1FAE5),
                        title = if (strings.isBangla) "Google Sheets-এ পাঠান (CSV)" else "Send to Google Sheets (CSV)",
                        subtitle = if (strings.isBangla) "সরাসরি Google Sheets / Drive / Excel-এ খুলুন" else "Open full ledger directly in Google Sheets",
                        testTag = "share_google_sheets_button",
                        onClick = onShareToGoogleSheets
                    )
                    HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    ActionRowItem(
                        icon = Icons.Rounded.Share,
                        iconTint = Color(0xFF1D4ED8),
                        iconBg = Color(0xFFDBEAFE),
                        title = if (strings.isBangla) "Google Docs-এ পাঠান (রিপোর্ট)" else "Send to Google Docs (Report)",
                        subtitle = if (strings.isBangla) "সাজানো হিসাব বিবরণী Docs / Drive-এ সেভ করুন" else "Send formatted report straight to Google Docs",
                        testTag = "share_google_docs_button",
                        onClick = onShareToGoogleDocs
                    )
                    HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    ActionRowItem(
                        icon = Icons.Rounded.Description,
                        iconTint = colors.credit,
                        iconBg = colors.creditTint,
                        title = strings.exportCsvTitle,
                        subtitle = strings.exportCsvSub,
                        testTag = "export_csv_button",
                        onClick = onExportCsv
                    )
                    HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    ActionRowItem(
                        icon = Icons.Rounded.Download,
                        iconTint = colors.teal,
                        iconBg = colors.tealSoft,
                        title = strings.backupJsonTitle,
                        subtitle = strings.backupJsonSub,
                        testTag = "backup_json_button",
                        onClick = onBackupJson
                    )
                    HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    ActionRowItem(
                        icon = Icons.Rounded.UploadFile,
                        iconTint = colors.inkSecondary,
                        iconBg = colors.subtleSurface,
                        title = strings.restoreJsonTitle,
                        subtitle = strings.restoreJsonSub,
                        testTag = "restore_json_button",
                        onClick = onRestoreJson
                    )
                    HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    ActionRowItem(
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

        // Rich Shop & Preferences Settings Card
        item {
            SectionLabel(strings.settingsTitle)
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

                    // Live preview of business header on customer messages, receipts & reports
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

                    // Hide Balance on Launch toggle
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
                                checkedTrackColor = colors.teal
                            ),
                            modifier = Modifier.testTag("toggle_hide_balance")
                        )
                    }

                    // Bangla Digits toggle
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
                                checkedTrackColor = colors.teal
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

        // Safe Reset Demo Data Card (Protected by Delete PIN!)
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

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = strings.aboutTitle,
                    style = MaterialTheme.typography.labelLarge.copy(color = colors.tealDeep, fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = strings.aboutSub,
                    style = MaterialTheme.typography.labelSmall.copy(color = colors.inkMuted),
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    // Standard confirms (when PIN is off)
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

    cashbookPendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { cashbookPendingDelete = null },
            containerColor = colors.card,
            title = { Text(strings.deleteCashbookConfirmTitle) },
            text = { Text(strings.deleteCashbookConfirmMsg) },
            confirmButton = {
                TextButton(onClick = { onDeleteCashbookEntry(entry.id); cashbookPendingDelete = null }) {
                    Text(strings.deleteButton, color = colors.debit, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { cashbookPendingDelete = null }) {
                    Text(strings.cancelButton, color = colors.inkSecondary)
                }
            }
        )
    }

    // PIN Dialogs for Setup / Change / Remove / Reset / Cashbook delete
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

    cashbookPendingPinDelete?.let { entry ->
        DeletePinDialog(
            mode = PinDialogMode.VERIFY_DELETE,
            savedPinHash = savedPinHash,
            strings = strings,
            useBanglaDigits = useBanglaDigits,
            customSubtitle = "${formatTaka(entry.amount, useBanglaDigits, currencySymbol = currencySymbol)} — ${strings.deleteCashbookConfirmTitle}",
            onDismiss = { cashbookPendingPinDelete = null },
            onVerified = { onDeleteCashbookEntry(entry.id) }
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
private fun SectionLabel(text: String) {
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
private fun PeriodPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = HishabTheme.colors
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(
                if (selected) Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart))
                else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (selected) Color.White else colors.inkSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun CashStatTile(
    label: String,
    amount: String,
    color: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(0.8.dp, color.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = amount,
                style = NumberTextStyle.copy(fontSize = 20.sp, color = color),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CashbookRowCard(
    entry: CashbookEntity,
    strings: AppStrings,
    useBanglaDigits: Boolean,
    currencySymbol: String,
    isPinProtected: Boolean,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HishabTheme.colors
    val isSale = entry.type == CashbookType.SALE
    val accent = if (isSale) colors.credit else colors.debit
    val tint = if (isSale) colors.creditTint else colors.debitTint

    GlassCard(
        shape = RoundedCornerShape(18.dp),
        alphaTop = 0.88f,
        alphaBottom = 0.70f,
        elevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSale) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.note.ifBlank { if (isSale) strings.cashSaleTab else strings.dailyExpenseTab },
                    style = MaterialTheme.typography.titleSmall.copy(color = colors.inkPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatDateTime(entry.timestamp, useBanglaDigits),
                    style = MaterialTheme.typography.labelSmall.copy(color = colors.inkMuted)
                )
            }
            Text(
                text = (if (isSale) "+" else "−") + formatTaka(entry.amount, useBanglaDigits, currencySymbol = currencySymbol),
                style = NumberTextStyle.copy(fontSize = 16.sp, color = accent)
            )
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = if (isPinProtected) Icons.Rounded.Lock else Icons.Rounded.DeleteOutline,
                    contentDescription = strings.deleteButton,
                    tint = if (isPinProtected) colors.teal else colors.inkMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ActionRowItem(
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
                        ReceiptLine(strings.totalReceivable, formatTaka(dashboard.totalReceivable, useBanglaDigits, currencySymbol = currencySymbol), colors.credit)
                        ReceiptLine(strings.totalPayable, formatTaka(dashboard.totalPayable, useBanglaDigits, currencySymbol = currencySymbol), colors.debit)
                        HorizontalDivider(color = colors.cardBorder)
                        ReceiptLine(strings.netCashLabel, formatTaka(cashbook.net, useBanglaDigits, showPlusSign = true, currencySymbol = currencySymbol), colors.teal)
                    }
                }
                summaries.forEach { s ->
                    ReceiptLine(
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
private fun ReceiptLine(label: String, value: String, valueColor: Color) {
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
