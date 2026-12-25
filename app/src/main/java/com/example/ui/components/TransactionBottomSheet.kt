package com.example.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EditNote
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TxType
import com.example.ui.strings.AppStrings
import com.example.ui.strings.formatDateOnly
import com.example.ui.strings.formatTaka
import com.example.ui.theme.HishabTheme
import com.example.ui.theme.NumberTextStyle
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionBottomSheet(
    partyName: String,
    initialType: TxType,
    initialNote: String = "",
    strings: AppStrings,
    useBanglaDigits: Boolean,
    onDismiss: () -> Unit,
    onSave: (TxType, Double, String, Long, Boolean) -> Unit
) {
    val colors = HishabTheme.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var txType by remember(initialType) { mutableStateOf(initialType) }
    var amountDigits by remember { mutableStateOf("") }
    var note by remember(initialNote) { mutableStateOf(initialNote) }
    var selectedTimestamp by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var sendReceiptOnWhatsApp by remember { mutableStateOf(false) }

    val accentColor = if (txType == TxType.GAVE) colors.debit else colors.credit
    val accentTint = if (txType == TxType.GAVE) colors.debitTint else colors.creditTint
    val parsedAmount = amountDigits.toDoubleOrNull() ?: 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                        text = if (txType == TxType.GAVE) strings.gaveTitle else strings.gotTitle,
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

            // Quick switch Gave / Got
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.canvas)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = { txType = TxType.GAVE },
                    shape = RoundedCornerShape(12.dp),
                    color = if (txType == TxType.GAVE) colors.debit else colors.canvas,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("switch_tx_gave")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = strings.gaveButton,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (txType == TxType.GAVE) colors.onTeal else colors.debit
                            )
                        )
                    }
                }
                Surface(
                    onClick = { txType = TxType.GOT },
                    shape = RoundedCornerShape(12.dp),
                    color = if (txType == TxType.GOT) colors.credit else colors.canvas,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("switch_tx_got")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = strings.gotButton,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (txType == TxType.GOT) colors.onTeal else colors.credit
                            )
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
                placeholder = { Text(strings.noteHint, style = MaterialTheme.typography.bodyMedium) },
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
                    onSave(txType, parsedAmount, note, selectedTimestamp, sendReceiptOnWhatsApp)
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
