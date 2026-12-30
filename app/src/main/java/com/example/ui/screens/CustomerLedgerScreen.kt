package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MemoAttachmentManager
import com.example.data.ShareUtils
import com.example.data.model.LedgerRow
import com.example.data.model.PartyEntity
import com.example.data.model.PartySummary
import com.example.data.model.PartyType
import com.example.data.model.TransactionEntity
import com.example.data.model.TxType
import com.example.ui.components.DeletePinDialog
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.GlassCard
import com.example.ui.components.MemoAttachmentChip
import com.example.ui.components.MemoPickerSourceSheet
import com.example.ui.components.MemoPreviewDialog
import com.example.ui.components.MfsPaymentBottomSheet
import com.example.ui.components.PartyAvatar
import com.example.ui.components.PinDialogMode
import com.example.ui.components.ShareOptionsBottomSheet
import com.example.ui.strings.AppStrings
import com.example.ui.strings.buildWhatsAppReminderUrl
import com.example.ui.strings.formatDateTime
import com.example.ui.strings.formatTaka
import com.example.ui.strings.toLocalizedDigits
import com.example.ui.strings.txButtonLabel
import com.example.ui.strings.txTitleLabel
import com.example.ui.theme.HishabTheme
import com.example.ui.theme.NumberTextStyle
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun CustomerLedgerScreen(
    summary: PartySummary,
    ledgerRows: List<LedgerRow>,
    shopName: String,
    proprietorName: String = "",
    shopAddress: String = "",
    ownerPhone: String = "",
    currencySymbol: String,
    strings: AppStrings,
    useBanglaDigits: Boolean,
    isPinProtected: Boolean,
    savedPinHash: String,
    onBack: () -> Unit,
    onOpenTransactionSheet: (TxType) -> Unit,
    onOpenMfsPaymentTx: (String) -> Unit = {},
    onEditPartyClick: (PartyEntity) -> Unit,
    onDeleteParty: (Long) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    onUpdateTransactionAttachment: (txId: Long, oldPath: String, newPath: String, newName: String) -> Unit = { _, _, _, _ -> },
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val colors = HishabTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val party = summary.party
    val listState = rememberLazyListState()

    var showMenu by remember { mutableStateOf(false) }
    var showPartyShareSheet by remember { mutableStateOf(false) }
    var showMfsPaymentSheet by remember { mutableStateOf(false) }
    var selectedRowForAction by remember { mutableStateOf<LedgerRow?>(null) }
    var memoViewerRow by remember { mutableStateOf<LedgerRow?>(null) }
    var memoPickerTargetTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var showDeletePartyConfirm by remember { mutableStateOf(false) }
    var showPinForPartyDelete by remember { mutableStateOf(false) }
    var txPendingDelete by remember { mutableStateOf<TransactionEntity?>(null) }
    var txPendingPinDelete by remember { mutableStateOf<TransactionEntity?>(null) }

    val galleryMemoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val target = memoPickerTargetTx
        if (uri != null && target != null) {
            scope.launch {
                val saved = MemoAttachmentManager.saveFromUri(context, uri)
                if (saved != null) {
                    onUpdateTransactionAttachment(target.id, target.attachmentPath, saved.fileName, saved.displayName)
                } else {
                    onToast(if (strings.isBangla) "ফাইলটি সেভ করা যায়নি" else "Could not attach file")
                }
            }
        }
        memoPickerTargetTx = null
    }

    val fileMemoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val target = memoPickerTargetTx
        if (uri != null && target != null) {
            scope.launch {
                val saved = MemoAttachmentManager.saveFromUri(context, uri)
                if (saved != null) {
                    onUpdateTransactionAttachment(target.id, target.attachmentPath, saved.fileName, saved.displayName)
                } else {
                    onToast(if (strings.isBangla) "ফাইলটি সেভ করা যায়নি" else "Could not attach file")
                }
            }
        }
        memoPickerTargetTx = null
    }

    val cameraMemoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val target = memoPickerTargetTx
        val camFile = pendingCameraFile
        pendingCameraFile = null
        memoPickerTargetTx = null
        if (success && target != null && camFile != null) {
            scope.launch {
                val saved = MemoAttachmentManager.saveFromCameraFile(context, camFile)
                if (saved != null) {
                    onUpdateTransactionAttachment(target.id, target.attachmentPath, saved.fileName, saved.displayName)
                } else {
                    onToast(if (strings.isBangla) "ছবি সংরক্ষণ করা যায়নি" else "Could not save photo")
                }
            }
        } else {
            camFile?.delete()
        }
    }

    LaunchedEffect(ledgerRows.size) {
        if (ledgerRows.isNotEmpty()) {
            listState.animateScrollToItem(ledgerRows.lastIndex)
        }
    }

    val balance = summary.netBalance
    val isSupplier = party.type == PartyType.SUPPLIER
    val statusColor = when {
        balance > 0.0 -> colors.credit
        balance < 0.0 -> colors.debit
        else -> colors.inkSecondary
    }
    val statusBg = when {
        balance > 0.0 -> colors.creditTint
        balance < 0.0 -> colors.debitTint
        else -> colors.subtleSurface
    }
    val statusText = when {
        balance > 0.0 -> strings.receivableBadge
        balance < 0.0 -> strings.payableBadge
        else -> strings.allClearLabel
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Frosted Glass Header Card
            GlassCard(
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                alphaTop = 0.92f,
                alphaBottom = 0.78f,
                elevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("ledger_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.inkPrimary
                            )
                        }
                        PartyAvatar(
                            name = party.name,
                            colorIndex = party.avatarColorIndex,
                            size = 44.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = party.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = colors.inkPrimary
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val phoneText = party.phone.ifBlank {
                                if (party.type == PartyType.CUSTOMER) strings.customerLabel else strings.supplierLabel
                            }.toLocalizedDigits(useBanglaDigits)
                            Text(
                                text = phoneText,
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary),
                                maxLines = 1
                            )
                        }
                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = 6.dp)) {
                            Text(
                                text = formatTaka(kotlin.math.abs(balance), useBanglaDigits, currencySymbol = currencySymbol),
                                style = NumberTextStyle.copy(
                                    fontSize = 18.sp,
                                    color = statusColor
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(statusBg)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3 glossy circular action buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CircularQuickAction(
                            icon = Icons.Rounded.Call,
                            label = strings.callAction,
                            tint = Color.White,
                            bgBrush = Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart)),
                            testTag = "ledger_call_button",
                            onClick = {
                                if (party.phone.isBlank()) {
                                    onToast(strings.toastNoPhone)
                                } else {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${party.phone.filter { it.isDigit() || it == '+' }}"))
                                    runCatching { context.startActivity(intent) }
                                }
                            }
                        )
                        CircularQuickAction(
                            icon = Icons.AutoMirrored.Rounded.Chat,
                            label = if (isSupplier) strings.supplierWhatsappAction else strings.whatsappAction,
                            tint = Color.White,
                            bgBrush = Brush.linearGradient(listOf(Color(0xFF22C55E), Color(0xFF15803D))),
                            testTag = "ledger_whatsapp_button",
                            onClick = {
                                if (party.phone.isBlank()) {
                                    onToast(strings.toastNoPhone)
                                } else {
                                    val url = buildWhatsAppReminderUrl(
                                        phone = party.phone,
                                        partyName = party.name,
                                        amount = balance,
                                        shopName = shopName,
                                        proprietorName = proprietorName,
                                        shopAddress = shopAddress,
                                        ownerPhone = ownerPhone,
                                        currencySymbol = currencySymbol
                                    )
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    runCatching { context.startActivity(intent) }
                                }
                            }
                        )
                        CircularQuickAction(
                            icon = Icons.Rounded.Share,
                            label = if (strings.isBangla) "শেয়ার/Docs" else "Share",
                            tint = Color.White,
                            bgBrush = Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))),
                            testTag = "ledger_share_statement_button",
                            onClick = { showPartyShareSheet = true }
                        )
                        Box {
                            CircularQuickAction(
                                icon = if (isPinProtected) Icons.Rounded.Lock else Icons.Rounded.MoreVert,
                                label = "${strings.editButton}/${strings.deleteButton}",
                                tint = colors.inkPrimary,
                                bgBrush = Brush.linearGradient(listOf(colors.subtleSurface, Color.White)),
                                testTag = "ledger_more_button",
                                onClick = { showMenu = true }
                            )
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                containerColor = colors.card
                            ) {
                                DropdownMenuItem(
                                    text = { Text(strings.editButton) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = colors.teal)
                                    },
                                    onClick = {
                                        showMenu = false
                                        onEditPartyClick(party)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(strings.deleteButton, color = colors.debit) },
                                    leadingIcon = {
                                        Icon(
                                            if (isPinProtected) Icons.Rounded.Lock else Icons.Rounded.DeleteOutline,
                                            contentDescription = null,
                                            tint = colors.debit
                                        )
                                    },
                                    onClick = {
                                        showMenu = false
                                        if (isPinProtected) {
                                            showPinForPartyDelete = true
                                        } else {
                                            showDeletePartyConfirm = true
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Supplier-only sleek Mobile Banking Payment shortcut pill (bKash / Nagad / Rocket)
                    if (party.type == PartyType.SUPPLIER) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                                .height(48.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFE2136E), Color(0xFFD9531E), Color(0xFF8C3494))
                                    )
                                )
                                .clickable { showMfsPaymentSheet = true }
                                .padding(horizontal = 14.dp)
                                .testTag("supplier_mfs_pay_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (strings.isBangla) "বিকাশ / নগদ / রকেট পেমেন্ট" else "Pay via bKash / Nagad / Rocket",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Chat-timeline transaction history
            if (ledgerRows.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyLedgerState(
                        title = strings.emptyLedgerTitle,
                        subtitle = strings.emptyLedgerSub
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ledgerRows, key = { it.transaction.id }) { row ->
                        ChatTimelineBubble(
                            row = row,
                            partyType = party.type,
                            strings = strings,
                            useBanglaDigits = useBanglaDigits,
                            currencySymbol = currencySymbol,
                            onTapBubble = { selectedRowForAction = row },
                            onTapMemo = { memoViewerRow = row }
                        )
                    }
                }
            }

            // Sticky Frosted Glass Bottom Bar with big gradient Gave/Got buttons
            GlassCard(
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                alphaTop = 0.94f,
                alphaBottom = 0.88f,
                elevation = 14.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left (Red / Debt increasing): Customer -> GAVE (দিলাম বাকি), Supplier -> GOT (মাল নিলাম বাকি)
                    val leftTxType = if (isSupplier) TxType.GOT else TxType.GAVE
                    // Right (Green / Payment): Customer -> GOT (পেলাম জমা), Supplier -> GAVE (টাকা দিলাম পরিশোধ)
                    val rightTxType = if (isSupplier) TxType.GAVE else TxType.GOT
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .shadow(6.dp, RoundedCornerShape(18.dp), ambientColor = colors.debit.copy(alpha = 0.3f))
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(colors.debit, Color(0xFFBE123C))))
                            .clickable { onOpenTransactionSheet(leftTxType) }
                            .testTag("ledger_gave_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.txButtonLabel(leftTxType, party.type),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .shadow(6.dp, RoundedCornerShape(18.dp), ambientColor = colors.credit.copy(alpha = 0.3f))
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF047857))))
                            .clickable { onOpenTransactionSheet(rightTxType) }
                            .testTag("ledger_got_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.txButtonLabel(rightTxType, party.type),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
            }
        }
    }

    // Standard confirm dialogs (when PIN is off)
    if (showDeletePartyConfirm) {
        AlertDialog(
            onDismissRequest = { showDeletePartyConfirm = false },
            containerColor = colors.card,
            title = { Text(strings.deletePartyConfirmTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.deletePartyConfirmMsg)
                    Text(
                        text = strings.pinHintTip,
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.teal)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showDeletePartyConfirm = false; onDeleteParty(party.id) }) {
                    Text(strings.deleteButton, color = colors.debit, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeletePartyConfirm = false }) {
                    Text(strings.cancelButton, color = colors.inkSecondary)
                }
            }
        )
    }

    txPendingDelete?.let { tx ->
        AlertDialog(
            onDismissRequest = { txPendingDelete = null },
            containerColor = colors.card,
            title = { Text(strings.deleteTxConfirmTitle) },
            text = { Text(strings.deleteTxConfirmMsg) },
            confirmButton = {
                TextButton(onClick = { onDeleteTransaction(tx.id); txPendingDelete = null }) {
                    Text(strings.deleteButton, color = colors.debit, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { txPendingDelete = null }) {
                    Text(strings.cancelButton, color = colors.inkSecondary)
                }
            }
        )
    }

    // Share Full Party Statement (WhatsApp / Google Sheets / Google Docs / Other Apps / Copy)
    if (showPartyShareSheet) {
        val statementText = remember(summary, ledgerRows, shopName, proprietorName, shopAddress, ownerPhone, currencySymbol, useBanglaDigits) {
            ShareUtils.buildPartyStatementText(
                summary = summary,
                ledgerRows = ledgerRows,
                shopName = shopName,
                proprietorName = proprietorName,
                shopAddress = shopAddress,
                ownerPhone = ownerPhone,
                currencySymbol = currencySymbol,
                useBanglaDigits = useBanglaDigits
            )
        }
        ShareOptionsBottomSheet(
            title = if (strings.isBangla) "${party.name} — হিসাব পাঠান" else "Share ${party.name} Statement",
            subtitle = if (strings.isBangla) "WhatsApp, Google Sheets বা Google Docs-এ পাঠান" else "Send via WhatsApp, Google Sheets, or Docs",
            isBangla = strings.isBangla,
            onDismiss = { showPartyShareSheet = false },
            onWhatsApp = { ShareUtils.openWhatsAppWithMessage(context, party.phone, statementText) },
            onGoogleSheets = {
                val csv = ShareUtils.buildPartyCsv(
                    summary = summary,
                    ledgerRows = ledgerRows,
                    shopName = shopName,
                    proprietorName = proprietorName,
                    shopAddress = shopAddress,
                    ownerPhone = ownerPhone
                )
                ShareUtils.shareCsvFile(
                    context = context,
                    fileName = "AmarHisab_${party.name}_${System.currentTimeMillis()}.csv",
                    csvContent = csv,
                    chooserTitle = if (strings.isBangla) "Google Sheets / Excel নির্বাচন করুন" else "Choose Google Sheets / Excel"
                )
            },
            onGoogleDocs = {
                ShareUtils.shareToGoogleDocs(
                    context = context,
                    title = "AmarHisab_${party.name}_Statement",
                    contentText = statementText,
                    chooserTitle = if (strings.isBangla) "Google Docs / Drive নির্বাচন করুন" else "Choose Google Docs / Drive"
                )
            },
            onOtherApps = { ShareUtils.sharePlainText(context, statementText, "${party.name} - $shopName") },
            onCopy = {
                ShareUtils.copyToClipboard(context, "${party.name} Statement", statementText)
                onToast(if (strings.isBangla) "হিসাব বিবরণী কপি হয়েছে" else "Statement copied")
            }
        )
    }

    // Per-transaction Share / Copy / Delete Sheet
    selectedRowForAction?.let { row ->
        val tx = row.transaction
        val receiptText = ShareUtils.buildTransactionReceiptText(
            partyName = party.name,
            partyType = party.type,
            tx = tx,
            runningBalance = row.runningBalance,
            shopName = shopName,
            proprietorName = proprietorName,
            shopAddress = shopAddress,
            ownerPhone = ownerPhone,
            currencySymbol = currencySymbol,
            useBanglaDigits = useBanglaDigits
        )
        val hasMemo = tx.attachmentPath.isNotBlank()
        ShareOptionsBottomSheet(
            title = "${strings.txTitleLabel(tx.type, party.type)} • ${formatTaka(tx.amount, useBanglaDigits, currencySymbol = currencySymbol)}",
            subtitle = if (strings.isBangla) "মেমো যোগ, রিসিট শেয়ার অথবা এন্ট্রি মুছুন" else "Attach memo, share receipt, or delete",
            isBangla = strings.isBangla,
            isPinProtected = isPinProtected,
            memoActionTitle = if (hasMemo) {
                if (strings.isBangla) "মেমো / প্রমাণ দেখুন" else "View Memo / Proof"
            } else {
                if (strings.isBangla) "মেমো / প্রমাণ যোগ করুন" else "Attach Memo / Proof"
            },
            memoActionSubtitle = if (hasMemo) {
                tx.attachmentName.ifBlank { if (strings.isBangla) "সংযুক্ত ছবি বা ফাইল খুলুন/শেয়ার করুন" else "Open, share, or replace memo" }
            } else {
                if (strings.isBangla) "বাকি/জমার রিসিট ছবি বা PDF সংযুক্ত করুন" else "Add receipt photo, screenshot, or PDF"
            },
            onMemoAction = {
                if (hasMemo) {
                    memoViewerRow = row
                } else {
                    memoPickerTargetTx = tx
                }
            },
            onDismiss = { selectedRowForAction = null },
            onWhatsApp = { ShareUtils.openWhatsAppWithMessage(context, party.phone, receiptText) },
            onGoogleDocs = {
                ShareUtils.shareToGoogleDocs(
                    context = context,
                    title = "AmarHisab_Receipt_${tx.id}",
                    contentText = receiptText,
                    chooserTitle = if (strings.isBangla) "Google Docs / Drive নির্বাচন করুন" else "Choose Google Docs / Drive"
                )
            },
            onOtherApps = { ShareUtils.sharePlainText(context, receiptText, "$shopName Receipt") },
            onCopy = {
                ShareUtils.copyToClipboard(context, "Receipt", receiptText)
                onToast(if (strings.isBangla) "রিসিট কপি হয়েছে" else "Receipt copied")
            },
            onDelete = {
                if (isPinProtected) {
                    txPendingPinDelete = tx
                } else {
                    txPendingDelete = tx
                }
            }
        )
    }

    memoPickerTargetTx?.let { targetTx ->
        if (pendingCameraFile == null) {
            MemoPickerSourceSheet(
                isBangla = strings.isBangla,
                onDismiss = { memoPickerTargetTx = null },
                onCameraClick = {
                    val (file, uri) = MemoAttachmentManager.createTempCameraCapture(context)
                    pendingCameraFile = file
                    memoPickerTargetTx = targetTx
                    runCatching { cameraMemoLauncher.launch(uri) }
                },
                onGalleryClick = {
                    memoPickerTargetTx = targetTx
                    galleryMemoLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onFileClick = {
                    memoPickerTargetTx = targetTx
                    fileMemoLauncher.launch(arrayOf("application/pdf", "image/*"))
                }
            )
        }
    }

    memoViewerRow?.let { row ->
        val tx = row.transaction
        val receiptCaption = "${party.name} • ${strings.txTitleLabel(tx.type, party.type)} • ${formatTaka(tx.amount, useBanglaDigits, currencySymbol = currencySymbol)}"
        MemoPreviewDialog(
            attachmentPath = tx.attachmentPath,
            attachmentName = tx.attachmentName,
            caption = receiptCaption,
            isBangla = strings.isBangla,
            onDismiss = { memoViewerRow = null },
            onReplace = { memoPickerTargetTx = tx },
            onRemove = {
                onUpdateTransactionAttachment(tx.id, tx.attachmentPath, "", "")
            }
        )
    }

    // PIN-protected Delete Gates (when PIN is ON!)
    if (showPinForPartyDelete) {
        DeletePinDialog(
            mode = PinDialogMode.VERIFY_DELETE,
            savedPinHash = savedPinHash,
            strings = strings,
            useBanglaDigits = useBanglaDigits,
            customSubtitle = "${party.name} — ${strings.deletePartyConfirmTitle}",
            onDismiss = { showPinForPartyDelete = false },
            onVerified = { onDeleteParty(party.id) }
        )
    }

    if (showMfsPaymentSheet) {
        MfsPaymentBottomSheet(
            supplierName = party.name,
            supplierPhone = party.phone,
            currentBalance = balance,
            currencySymbol = currencySymbol,
            strings = strings,
            useBanglaDigits = useBanglaDigits,
            onDismiss = { showMfsPaymentSheet = false },
            onToast = onToast,
            onRecordPaymentWithNote = { prefilledNote -> onOpenMfsPaymentTx(prefilledNote) }
        )
    }

    txPendingPinDelete?.let { tx ->
        DeletePinDialog(
            mode = PinDialogMode.VERIFY_DELETE,
            savedPinHash = savedPinHash,
            strings = strings,
            useBanglaDigits = useBanglaDigits,
            customSubtitle = "${formatTaka(tx.amount, useBanglaDigits, currencySymbol = currencySymbol)} — ${strings.deleteTxConfirmTitle}",
            onDismiss = { txPendingPinDelete = null },
            onVerified = { onDeleteTransaction(tx.id) }
        )
    }
}

@Composable
private fun CircularQuickAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    bgBrush: Brush,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = HishabTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(bgBrush)
                .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = colors.inkSecondary,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ChatTimelineBubble(
    row: LedgerRow,
    partyType: PartyType,
    strings: AppStrings,
    useBanglaDigits: Boolean,
    currencySymbol: String,
    onTapBubble: () -> Unit,
    onTapMemo: () -> Unit
) {
    val colors = HishabTheme.colors
    val tx = row.transaction
    val isSupplier = partyType == PartyType.SUPPLIER
    // Red = increases debt (Customer GAVE / Supplier GOT goods on credit)
    // Green = payment/settlement (Customer GOT cash / Supplier GAVE payment)
    val isDebtIncrease = if (isSupplier) tx.type == TxType.GOT else tx.type == TxType.GAVE

    val accent = if (isDebtIncrease) colors.debit else colors.credit
    val bubbleTint = if (isDebtIncrease) Color(0xFFFFF1F2) else Color(0xFFECFDF5)
    val bubbleBorder = if (isDebtIncrease) colors.debitBorder else colors.creditBorder
    val alignment = if (isDebtIncrease) Alignment.End else Alignment.Start
    val bubbleShape = if (isDebtIncrease) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
    } else {
        RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .widthIn(min = 195.dp, max = 305.dp)
                .shadow(3.dp, bubbleShape, ambientColor = accent.copy(alpha = 0.08f))
                .clip(bubbleShape)
                .background(
                    Brush.linearGradient(
                        listOf(bubbleTint.copy(alpha = 0.94f), Color.White.copy(alpha = 0.85f))
                    )
                )
                .border(1.dp, bubbleBorder, bubbleShape)
                .clickable(onClick = onTapBubble)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.txTitleLabel(tx.type, partyType),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    val amountPrefix = when {
                        isSupplier -> ""
                        isDebtIncrease -> "− "
                        else -> "+ "
                    }
                    Text(
                        text = amountPrefix + formatTaka(tx.amount, useBanglaDigits, currencySymbol = currencySymbol),
                        style = NumberTextStyle.copy(
                            fontSize = 18.sp,
                            color = accent
                        )
                    )
                }

                if (tx.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tx.note,
                        style = MaterialTheme.typography.bodyMedium.copy(color = colors.inkPrimary)
                    )
                }

                if (tx.attachmentPath.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    MemoAttachmentChip(
                        attachmentPath = tx.attachmentPath,
                        attachmentName = tx.attachmentName,
                        accentColor = accent,
                        isBangla = strings.isBangla,
                        onClick = onTapMemo
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatDateTime(tx.timestamp, useBanglaDigits),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = colors.inkMuted,
                            fontSize = 10.sp
                        )
                    )
                    val positiveBadge = if (isSupplier && strings.isBangla) "অগ্রিম / পাবো" else strings.receivableBadge
                    val runningTag = when {
                        row.runningBalance > 0 -> "${strings.runningBalancePrefix} ${formatTaka(row.runningBalance, useBanglaDigits, currencySymbol = currencySymbol)} ($positiveBadge)"
                        row.runningBalance < 0 -> "${strings.runningBalancePrefix} ${formatTaka(kotlin.math.abs(row.runningBalance), useBanglaDigits, currencySymbol = currencySymbol)} (${strings.payableBadge})"
                        else -> "${strings.runningBalancePrefix} ${strings.settledBadge}"
                    }
                    Text(
                        text = runningTag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = colors.inkSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
