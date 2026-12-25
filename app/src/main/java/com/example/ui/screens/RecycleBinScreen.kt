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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RestoreFromTrash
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TrashItemEntity
import com.example.data.model.TrashItemType
import com.example.ui.components.DeletePinDialog
import com.example.ui.components.GlassCard
import com.example.ui.components.PinDialogMode
import com.example.ui.strings.AppStrings
import com.example.ui.strings.formatDateTime
import com.example.ui.strings.formatTaka
import com.example.ui.strings.toLocalizedDigits
import com.example.ui.theme.HishabTheme
import com.example.ui.theme.NumberTextStyle
import kotlin.math.abs

@Composable
fun RecycleBinScreen(
    trashItems: List<TrashItemEntity>,
    strings: AppStrings,
    useBanglaDigits: Boolean,
    currencySymbol: String,
    isPinProtected: Boolean,
    savedPinHash: String,
    onBack: () -> Unit,
    onRestore: (TrashItemEntity) -> Unit,
    onDeleteForever: (Long) -> Unit,
    onEmptyTrash: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val colors = HishabTheme.colors
    var itemPendingDeleteConfirm by remember { mutableStateOf<TrashItemEntity?>(null) }
    var itemPendingPinDelete by remember { mutableStateOf<TrashItemEntity?>(null) }
    var showEmptyConfirm by remember { mutableStateOf(false) }
    var showPinForEmpty by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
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
                    modifier = Modifier.testTag("recycle_bin_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.inkPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.recycleBinTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${trashItems.size.toString().toLocalizedDigits(useBanglaDigits)} ${if (strings.isBangla) "টি আইটেম জমা আছে" else "items stored"}",
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.inkSecondary)
                    )
                }
                if (trashItems.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.debitTint)
                            .border(1.dp, colors.debitBorder, RoundedCornerShape(14.dp))
                            .clickable {
                                if (isPinProtected) showPinForEmpty = true else showEmptyConfirm = true
                            }
                            .padding(horizontal = 12.dp)
                            .testTag("empty_recycle_bin_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.emptyTrashAction,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = colors.debit,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (trashItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    shape = RoundedCornerShape(26.dp),
                    alphaTop = 0.88f,
                    alphaBottom = 0.72f,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(colors.tealSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = colors.teal,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Text(
                            text = strings.recycleBinEmptyTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = strings.recycleBinEmptySub,
                            style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(trashItems, key = { it.id }) { item ->
                    TrashItemCard(
                        item = item,
                        strings = strings,
                        useBanglaDigits = useBanglaDigits,
                        currencySymbol = currencySymbol,
                        onRestore = { onRestore(item) },
                        onDeleteForever = {
                            if (isPinProtected) itemPendingPinDelete = item
                            else itemPendingDeleteConfirm = item
                        }
                    )
                }
            }
        }
    }

    itemPendingDeleteConfirm?.let { item ->
        AlertDialog(
            onDismissRequest = { itemPendingDeleteConfirm = null },
            containerColor = colors.card,
            title = { Text(strings.deleteForeverConfirmTitle) },
            text = { Text("${item.title}\n\n${strings.deleteForeverConfirmMsg}") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteForever(item.id)
                    itemPendingDeleteConfirm = null
                }) {
                    Text(strings.deleteForeverAction, color = colors.debit, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemPendingDeleteConfirm = null }) {
                    Text(strings.cancelButton, color = colors.inkSecondary)
                }
            }
        )
    }

    if (showEmptyConfirm) {
        AlertDialog(
            onDismissRequest = { showEmptyConfirm = false },
            containerColor = colors.card,
            title = { Text(strings.emptyTrashConfirmTitle) },
            text = { Text(strings.emptyTrashConfirmMsg) },
            confirmButton = {
                TextButton(onClick = {
                    showEmptyConfirm = false
                    onEmptyTrash()
                }) {
                    Text(strings.emptyTrashAction, color = colors.debit, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyConfirm = false }) {
                    Text(strings.cancelButton, color = colors.inkSecondary)
                }
            }
        )
    }

    itemPendingPinDelete?.let { item ->
        DeletePinDialog(
            mode = PinDialogMode.VERIFY_DELETE,
            savedPinHash = savedPinHash,
            strings = strings,
            useBanglaDigits = useBanglaDigits,
            customSubtitle = "${item.title} — ${strings.deleteForeverConfirmTitle}",
            onDismiss = { itemPendingPinDelete = null },
            onVerified = { onDeleteForever(item.id) }
        )
    }

    if (showPinForEmpty) {
        DeletePinDialog(
            mode = PinDialogMode.VERIFY_DELETE,
            savedPinHash = savedPinHash,
            strings = strings,
            useBanglaDigits = useBanglaDigits,
            customSubtitle = strings.emptyTrashConfirmTitle,
            onDismiss = { showPinForEmpty = false },
            onVerified = { onEmptyTrash() }
        )
    }
}

@Composable
private fun TrashItemCard(
    item: TrashItemEntity,
    strings: AppStrings,
    useBanglaDigits: Boolean,
    currencySymbol: String,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit
) {
    val colors = HishabTheme.colors
    val (badgeLabel, icon, badgeColor, badgeBg) = when (item.itemType) {
        TrashItemType.PARTY -> Quad(strings.trashPartyBadge, Icons.Rounded.Person, colors.heroEnd, colors.tealSoft)
        TrashItemType.TRANSACTION -> Quad(strings.trashTxBadge, Icons.Rounded.ReceiptLong, Color(0xFFB45309), Color(0xFFFEF3C7))
        TrashItemType.CASHBOOK -> Quad(strings.trashCashbookBadge, Icons.Rounded.AccountBalanceWallet, colors.credit, colors.creditTint)
    }

    GlassCard(
        shape = RoundedCornerShape(22.dp),
        alphaTop = 0.90f,
        alphaBottom = 0.74f,
        elevation = 5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(badgeBg)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = badgeColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                        if (item.itemType == TrashItemType.PARTY && item.itemCount > 0) {
                            Text(
                                text = "${item.itemCount.toString().toLocalizedDigits(useBanglaDigits)} ${if (strings.isBangla) "টি লেনদেনসহ" else "entries"}",
                                style = MaterialTheme.typography.labelSmall.copy(color = colors.inkMuted)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val meta = buildString {
                        if (item.subtitle.isNotBlank()) append("${item.subtitle} • ")
                        append("${strings.deletedAtPrefix} ${formatDateTime(item.deletedAt, useBanglaDigits)}")
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.inkSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatTaka(abs(item.amount), useBanglaDigits, currencySymbol = currencySymbol),
                    style = NumberTextStyle.copy(
                        fontSize = 16.sp,
                        color = when {
                            item.amount > 0 -> colors.credit
                            item.amount < 0 -> colors.debit
                            else -> colors.inkSecondary
                        }
                    ),
                    maxLines = 1
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF047857))))
                        .clickable(onClick = onRestore)
                        .testTag("restore_trash_${item.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.RestoreFromTrash, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text(
                            text = strings.restoreAction,
                            style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.debitTint)
                        .border(1.dp, colors.debitBorder, RoundedCornerShape(14.dp))
                        .clickable(onClick = onDeleteForever)
                        .testTag("delete_forever_trash_${item.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = colors.debit, modifier = Modifier.size(18.dp))
                        Text(
                            text = strings.deleteForeverAction,
                            style = MaterialTheme.typography.labelLarge.copy(color = colors.debit, fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
