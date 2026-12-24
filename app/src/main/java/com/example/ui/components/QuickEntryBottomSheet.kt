package com.example.ui.components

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
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CashbookType
import com.example.ui.strings.AppStrings
import com.example.ui.strings.formatTaka
import com.example.ui.theme.HishabTheme
import com.example.ui.theme.NumberTextStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickEntryBottomSheet(
    strings: AppStrings,
    useBanglaDigits: Boolean,
    initialType: CashbookType = CashbookType.SALE,
    onDismiss: () -> Unit,
    onSave: (CashbookType, Double, String) -> Unit
) {
    val colors = HishabTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var entryType by remember(initialType) { mutableStateOf(initialType) }
    var amountDigits by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val accentColor = if (entryType == CashbookType.SALE) colors.credit else colors.debit
    val accentTint = if (entryType == CashbookType.SALE) colors.creditTint else colors.debitTint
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
            Text(
                text = strings.quickEntryTitle,
                style = MaterialTheme.typography.titleLarge.copy(color = colors.inkPrimary)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 2-tap Sale / Expense switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.canvas)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = { entryType = CashbookType.SALE },
                    shape = RoundedCornerShape(12.dp),
                    color = if (entryType == CashbookType.SALE) colors.credit else colors.canvas,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("quick_tab_sale")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = null,
                            tint = if (entryType == CashbookType.SALE) colors.onTeal else colors.credit,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.cashSaleTab,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (entryType == CashbookType.SALE) colors.onTeal else colors.credit
                            )
                        )
                    }
                }
                Surface(
                    onClick = { entryType = CashbookType.EXPENSE },
                    shape = RoundedCornerShape(12.dp),
                    color = if (entryType == CashbookType.EXPENSE) colors.debit else colors.canvas,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("quick_tab_expense")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = null,
                            tint = if (entryType == CashbookType.EXPENSE) colors.onTeal else colors.debit,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.dailyExpenseTab,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (entryType == CashbookType.EXPENSE) colors.onTeal else colors.debit
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Amount display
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

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                placeholder = {
                    Text(
                        text = if (entryType == CashbookType.SALE) strings.cashSaleNoteHint else strings.expenseNoteHint,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.EditNote, contentDescription = null, tint = colors.inkMuted)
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
                    .testTag("quick_note_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            CalculatorAmountKeypad(
                amountText = amountDigits,
                accentColor = accentColor,
                useBanglaDigits = useBanglaDigits,
                clearLabel = strings.clearKey,
                onDigit = { d -> amountDigits = if (amountDigits == "0") d else amountDigits + d },
                onAddPreset = { add ->
                    val next = (amountDigits.toLongOrNull() ?: 0L) + add
                    amountDigits = next.coerceAtMost(999999999L).toString()
                },
                onBackspace = { if (amountDigits.isNotEmpty()) amountDigits = amountDigits.dropLast(1) },
                onClear = { amountDigits = "" }
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = {
                    onSave(entryType, parsedAmount, note)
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
                    .testTag("quick_save_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.saveToCashbook,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.onTeal,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
