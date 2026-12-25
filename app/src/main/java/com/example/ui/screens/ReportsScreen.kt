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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.strings.toLocalizedDigits
import com.example.ui.theme.HishabTheme
import com.example.ui.theme.NumberTextStyle

@Composable
fun ReportsScreen(
    strings: AppStrings,
    language: AppLanguage,
    useBanglaDigits: Boolean,
    currencySymbol: String,
    isPinProtected: Boolean,
    savedPinHash: String,
    trashCount: Int,
    reportPeriod: ReportPeriod,
    dashboard: DashboardSummary,
    todayCashbook: CashbookSummary,
    monthCashbook: CashbookSummary,
    allPartySummaries: List<PartySummary>,
    onToggleLanguage: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onDeleteCashbookEntry: (Long) -> Unit,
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

    val totalDueSum = (dashboard.totalReceivable + dashboard.totalPayable).coerceAtLeast(1.0)
    val receivableRatio by animateFloatAsState(
        targetValue = (dashboard.totalReceivable / totalDueSum).toFloat().coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "receivableBar"
    )

    var cashbookPendingDelete by remember { mutableStateOf<CashbookEntity?>(null) }
    var cashbookPendingPinDelete by remember { mutableStateOf<CashbookEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 118.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HishabTopHeader(
                strings = strings,
                language = language,
                subtitle = strings.reportsOnlyTitle,
                isPinProtected = isPinProtected,
                settingsBadgeCount = trashCount,
                onToggleLanguage = onToggleLanguage,
                onOpenSettings = onOpenSettings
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
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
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

        // Pure Report Card: Receivable vs Payable Overview
        item {
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                alphaTop = 0.90f,
                alphaBottom = 0.72f,
                elevation = 6.dp,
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
                            text = strings.balanceOverviewTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = colors.inkPrimary
                            )
                        )
                        Text(
                            text = "${strings.totalLabel} ${allPartySummaries.size.toString().toLocalizedDigits(useBanglaDigits)} ${strings.countSuffix}".trim(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = colors.tealDeep,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CashStatTile(
                            label = strings.totalReceivable,
                            amount = formatTaka(dashboard.totalReceivable, useBanglaDigits, currencySymbol = currencySymbol),
                            color = colors.credit,
                            bg = colors.creditTint,
                            modifier = Modifier.weight(1f)
                        )
                        CashStatTile(
                            label = strings.totalPayable,
                            amount = formatTaka(dashboard.totalPayable, useBanglaDigits, currencySymbol = currencySymbol),
                            color = colors.debit,
                            bg = colors.debitTint,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (dashboard.totalPayable > 0.0) colors.debit.copy(alpha = 0.72f)
                                else colors.subtleSurface
                            )
                    ) {
                        if (dashboard.totalReceivable > 0.0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(receivableRatio)
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(colors.teal, colors.credit)))
                            )
                        }
                    }
                }
            }
        }

        // Recent cashbook entries
        item {
            Text(
                text = strings.recentCashbook,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = colors.inkSecondary,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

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
            items(activeCashbook.entries, key = { it.id }) { entry ->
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
                style = NumberTextStyle.copy(fontSize = 19.sp, color = color),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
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
                    style = MaterialTheme.typography.labelSmall.copy(color = colors.inkMuted),
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = (if (isSale) "+" else "−") + formatTaka(entry.amount, useBanglaDigits, currencySymbol = currencySymbol),
                style = NumberTextStyle.copy(fontSize = 15.sp, color = accent),
                maxLines = 1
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
