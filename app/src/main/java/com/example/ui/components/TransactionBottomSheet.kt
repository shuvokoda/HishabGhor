package com.example.ui.components

import android.app.DatePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MemoAttachmentManager
import com.example.data.model.PartyType
import com.example.data.model.TxType
import com.example.ui.strings.AppStrings
import com.example.ui.strings.formatDateOnly
import com.example.ui.strings.formatTaka
import com.example.ui.strings.txButtonLabel
import com.example.ui.strings.txTitleLabel
import com.example.ui.theme.HishabTheme
import com.example.ui.theme.NumberTextStyle
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionBottomSheet(
    partyName: String,
    partyType: PartyType = PartyType.CUSTOMER,
    initialType: TxType,
    initialNote: String = "",
    strings: AppStrings,
    useBanglaDigits: Boolean,
    onDismiss: () -> Unit,
    onSave: (TxType, Double, String, Long, Boolean, String, String) -> Unit
) {
    val colors = HishabTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isSupplier = partyType == PartyType.SUPPLIER

    var txType by remember(initialType) { mutableStateOf(initialType) }
    var amountDigits by remember { mutableStateOf("") }
    var note by remember(initialNote) { mutableStateOf(initialNote) }
    var selectedTimestamp by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var sendReceiptOnWhatsApp by remember { mutableStateOf(false) }
    var attachmentPath by remember { mutableStateOf("") }
    var attachmentName by remember { mutableStateOf("") }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = MemoAttachmentManager.saveFromUri(context, uri)
                if (saved != null) {
                    if (attachmentPath.isNotBlank()) MemoAttachmentManager.deleteFile(context, attachmentPath)
                    attachmentPath = saved.fileName
                    attachmentName = saved.displayName
                }
            }
        }
    }

    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = MemoAttachmentManager.saveFromUri(context, uri)
                if (saved != null) {
                    if (attachmentPath.isNotBlank()) MemoAttachmentManager.deleteFile(context, attachmentPath)
                    attachmentPath = saved.fileName
                    attachmentName = saved.displayName
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val camFile = pendingCameraFile
        pendingCameraFile = null
        if (success && camFile != null) {
            scope.launch {
                val saved = MemoAttachmentManager.saveFromCameraFile(context, camFile)
                if (saved != null) {
                    if (attachmentPath.isNotBlank()) MemoAttachmentManager.deleteFile(context, attachmentPath)
                    attachmentPath = saved.fileName
                    attachmentName = saved.displayName
                }
            }
        } else {
            camFile?.delete()
        }
    }

    val dismissWithCleanup = {
        if (attachmentPath.isNotBlank()) {
            MemoAttachmentManager.deleteFile(context, attachmentPath)
        }
        onDismiss()
    }

    // Red when balance owed increases (Customer GAVE / Supplier GOT goods on credit)
    val isDebtIncrease = if (isSupplier) txType == TxType.GOT else txType == TxType.GAVE
    val accentColor = if (isDebtIncrease) colors.debit else colors.credit
    val accentTint = if (isDebtIncrease) colors.debitTint else colors.creditTint
    val parsedAmount = amountDigits.toDoubleOrNull() ?: 0.0

    ModalBottomSheet(
        onDismissRequest = dismissWithCleanup,
        sheetState = sheetState,
        containerColor = colors.card,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 18.dp)
        ) {
            // Header & Type toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.txTitleLabel(txType, partyType),
                        style = MaterialTheme.typography.titleLarge.copy(color = accentColor)
                    )
                    Text(
                        text = partyName,
                        style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                    )
                }
                // Date picker pill (48dp touch target)
                Surface(
                    onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = selectedTimestamp }
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                val picked = Calendar.getInstance().apply {
                                    set(Calendar.YEAR, year)
                                    set(Calendar.MONTH, month)
                                    set(Calendar.DAY_OF_MONTH, day)
                                }
                                selectedTimestamp = picked.timeInMillis
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = colors.subtleSurface,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("tx_date_picker")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = strings.dateLabel,
                            tint = colors.teal,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = formatDateOnly(selectedTimestamp, useBanglaDigits),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick switch (Left = Red debt-increasing, Right = Green payment)
            val leftTxType = if (isSupplier) TxType.GOT else TxType.GAVE
            val rightTxType = if (isSupplier) TxType.GAVE else TxType.GOT
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.canvas)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = { txType = leftTxType },
                    shape = RoundedCornerShape(12.dp),
                    color = if (txType == leftTxType) colors.debit else colors.canvas,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("switch_tx_gave")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                        Text(
                            text = strings.txButtonLabel(leftTxType, partyType),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (txType == leftTxType) colors.onTeal else colors.debit
                            ),
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    onClick = { txType = rightTxType },
                    shape = RoundedCornerShape(12.dp),
                    color = if (txType == rightTxType) colors.credit else colors.canvas,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("switch_tx_got")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                        Text(
                            text = strings.txButtonLabel(rightTxType, partyType),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (txType == rightTxType) colors.onTeal else colors.credit
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Big readable Amount Display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(accentTint)
                    .border(1.5.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = if (amountDigits.isEmpty()) "৳0" else formatTaka(parsedAmount, useBanglaDigits),
                    style = NumberTextStyle.copy(
                        fontSize = 32.sp,
                        color = if (amountDigits.isEmpty()) accentColor.copy(alpha = 0.45f) else accentColor
                    ),
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Optional note input
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                placeholder = {
                    Text(
                        text = if (isSupplier) strings.supplierNoteHint else strings.noteHint,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = colors.inkMuted
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedContainerColor = colors.canvas,
                    unfocusedContainerColor = colors.canvas
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_note_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            CalculatorAmountKeypad(
                amountText = amountDigits,
                accentColor = accentColor,
                useBanglaDigits = useBanglaDigits,
                clearLabel = strings.clearKey,
                onDigit = { d ->
                    amountDigits = if (amountDigits == "0") d else amountDigits + d
                },
                onAddPreset = { add ->
                    val next = (amountDigits.toLongOrNull() ?: 0L) + add
                    amountDigits = next.coerceAtMost(999999999L).toString()
                },
                onBackspace = {
                    if (amountDigits.isNotEmpty()) amountDigits = amountDigits.dropLast(1)
                },
                onClear = { amountDigits = "" }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Zero-permission Memo / Proof Attachment section (works for BOTH Customer & Supplier!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.canvas)
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AttachFile,
                        contentDescription = null,
                        tint = colors.teal,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (strings.isBangla) "মেমো / প্রমাণ ফাইল (ঐচ্ছিক)" else "Attach Memo / Proof (Optional)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                if (attachmentPath.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.tealSoft.copy(alpha = 0.72f))
                            .border(1.dp, colors.teal.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (MemoAttachmentManager.isPdf(attachmentPath)) {
                                Icons.Rounded.PictureAsPdf
                            } else {
                                Icons.Rounded.Image
                            },
                            contentDescription = null,
                            tint = if (MemoAttachmentManager.isPdf(attachmentPath)) Color(0xFFDC2626) else colors.teal,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = attachmentName.ifBlank { if (strings.isBangla) "মেমো সংযুক্ত" else "Memo attached" },
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        androidx.compose.material3.IconButton(
                            onClick = {
                                MemoAttachmentManager.deleteFile(context, attachmentPath)
                                attachmentPath = ""
                                attachmentName = ""
                            },
                            modifier = Modifier.testTag("tx_remove_memo_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.debitTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = if (strings.isBangla) "মেমো সরান" else "Remove memo",
                                    tint = colors.debit,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = {
                                val (file, uri) = MemoAttachmentManager.createTempCameraCapture(context)
                                pendingCameraFile = file
                                runCatching { cameraLauncher.launch(uri) }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = colors.card,
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tx_attach_camera_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = colors.teal, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (strings.isBangla) "ক্যামেরা" else "Camera",
                                    style = MaterialTheme.typography.labelSmall.copy(color = colors.inkPrimary, fontWeight = FontWeight.SemiBold),
                                    maxLines = 1
                                )
                            }
                        }
                        Surface(
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = colors.card,
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tx_attach_gallery_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = null, tint = colors.credit, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (strings.isBangla) "গ্যালারি" else "Gallery",
                                    style = MaterialTheme.typography.labelSmall.copy(color = colors.inkPrimary, fontWeight = FontWeight.SemiBold),
                                    maxLines = 1
                                )
                            }
                        }
                        Surface(
                            onClick = {
                                fileLauncher.launch(arrayOf("application/pdf", "image/*"))
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = colors.card,
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tx_attach_pdf_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (strings.isBangla) "ফাইল/PDF" else "PDF/File",
                                    style = MaterialTheme.typography.labelSmall.copy(color = colors.inkPrimary, fontWeight = FontWeight.SemiBold),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 1-tap toggle to share digital receipt on WhatsApp right after saving
            Surface(
                onClick = { sendReceiptOnWhatsApp = !sendReceiptOnWhatsApp },
                shape = RoundedCornerShape(14.dp),
                color = if (sendReceiptOnWhatsApp) colors.whatsAppTint else colors.canvas,
                border = BorderStroke(
                    1.dp,
                    if (sendReceiptOnWhatsApp) colors.whatsApp.copy(alpha = 0.45f) else colors.cardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_send_whatsapp_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = sendReceiptOnWhatsApp,
                        onCheckedChange = { sendReceiptOnWhatsApp = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = colors.whatsApp,
                            uncheckedColor = colors.inkMuted
                        )
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Chat,
                        contentDescription = null,
                        tint = colors.whatsApp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (strings.isBangla) "সেভ করে WhatsApp-এ রিসিট পাঠান" else "Send receipt on WhatsApp after saving",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (sendReceiptOnWhatsApp) colors.whatsApp else colors.inkSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    onSave(
                        txType,
                        parsedAmount,
                        note,
                        selectedTimestamp,
                        sendReceiptOnWhatsApp,
                        attachmentPath,
                        attachmentName
                    )
                    onDismiss()
                },
                enabled = parsedAmount > 0.0,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = colors.onTeal
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("tx_save_button")
            ) {
                Icon(imageVector = Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.saveButton,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.onTeal,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
