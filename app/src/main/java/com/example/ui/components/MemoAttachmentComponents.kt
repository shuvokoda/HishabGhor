package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.MemoAttachmentManager
import com.example.ui.theme.HishabTheme

@Composable
fun rememberMemoBitmap(fileName: String, maxPx: Int = 520): Bitmap? {
    val context = LocalContext.current
    val state by produceState<Bitmap?>(initialValue = null, key1 = fileName, key2 = maxPx) {
        value = if (fileName.isNotBlank() && MemoAttachmentManager.isImage(fileName)) {
            MemoAttachmentManager.loadThumbnailBitmap(context, fileName, maxPx)
        } else {
            null
        }
    }
    return state
}

/**
 * Compact memo thumbnail or PDF pill rendered right inside Customer & Supplier ledger bubbles.
 */
@Composable
fun MemoAttachmentChip(
    attachmentPath: String,
    attachmentName: String,
    accentColor: Color,
    isBangla: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HishabTheme.colors
    val isImg = MemoAttachmentManager.isImage(attachmentPath)
    val thumb = rememberMemoBitmap(attachmentPath, maxPx = 420)

    if (isImg && thumb != null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, accentColor.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
                .testTag("memo_thumbnail_preview")
        ) {
            Image(
                bitmap = thumb.asImageBitmap(),
                contentDescription = attachmentName.ifBlank { "Memo photo" },
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.58f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = attachmentName.ifBlank { if (isBangla) "মেমো ছবি" else "Memo" },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.86f))
                .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 10.dp)
                .testTag("memo_file_chip"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (MemoAttachmentManager.isPdf(attachmentPath)) {
                    Icons.Rounded.PictureAsPdf
                } else {
                    Icons.Rounded.AttachFile
                },
                contentDescription = null,
                tint = if (MemoAttachmentManager.isPdf(attachmentPath)) Color(0xFFDC2626) else colors.teal,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = attachmentName.ifBlank { if (isBangla) "সংযুক্ত মেমো / ফাইল" else "Attached Memo" },
                style = MaterialTheme.typography.labelMedium.copy(
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (isBangla) "দেখুন" else "View",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

/**
 * Zero-permission chooser bottom sheet for attaching a memo via Camera, Photo Picker, or PDF/File picker.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoPickerSourceSheet(
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onFileClick: () -> Unit
) {
    val colors = HishabTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.card,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isBangla) "মেমো / প্রমাণ যোগ করুন" else "Attach Memo / Proof",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = if (isBangla) "বাকি বা জমার রিসিট, চালান ছবি অথবা PDF ফাইল বেছে নিন" else "Attach a receipt photo, invoice, or PDF proof",
                style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
            )
            Spacer(modifier = Modifier.height(2.dp))

            MemoSourceOption(
                icon = Icons.Rounded.CameraAlt,
                iconBg = Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart)),
                title = if (isBangla) "ক্যামেরা দিয়ে ছবি তুলুন" else "Take Photo with Camera",
                subtitle = if (isBangla) "সরাসরি মেমো বা রিসিটের ছবি তুলুন" else "Snap a fresh photo of the memo",
                testTag = "memo_pick_camera",
                onClick = { onDismiss(); onCameraClick() }
            )
            MemoSourceOption(
                icon = Icons.Rounded.Image,
                iconBg = Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF047857))),
                title = if (isBangla) "গ্যালারি থেকে ছবি নিন" else "Choose from Gallery",
                subtitle = if (isBangla) "ফোনে থাকা বিকাশ/নগদ স্ক্রিনশট বা মেমো" else "Pick screenshot or saved memo photo",
                testTag = "memo_pick_gallery",
                onClick = { onDismiss(); onGalleryClick() }
            )
            MemoSourceOption(
                icon = Icons.Rounded.PictureAsPdf,
                iconBg = Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFB91C1C))),
                title = if (isBangla) "PDF বা অন্য ফাইল বেছে নিন" else "Choose PDF or Document",
                subtitle = if (isBangla) "ইনভয়েস PDF বা যেকোনো ডকুমেন্ট ফাইল" else "Attach invoice PDF or receipt file",
                testTag = "memo_pick_file",
                onClick = { onDismiss(); onFileClick() }
            )
        }
    }
}

@Composable
private fun MemoSourceOption(
    icon: ImageVector,
    iconBg: Brush,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = HishabTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.canvas.copy(alpha = 0.88f))
            .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
            )
        }
    }
}

/**
 * Clean modal viewer for inspecting, sharing, opening externally, replacing, or removing an attached memo.
 */
@Composable
fun MemoPreviewDialog(
    attachmentPath: String,
    attachmentName: String,
    caption: String,
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onReplace: () -> Unit,
    onRemove: () -> Unit
) {
    val colors = HishabTheme.colors
    val context = LocalContext.current
    val isImg = MemoAttachmentManager.isImage(attachmentPath)
    val fullBitmap = rememberMemoBitmap(attachmentPath, maxPx = 1280)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = colors.card,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBangla) "মেমো / প্রমাণ" else "Memo / Proof",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        if (attachmentName.isNotBlank()) {
                            Text(
                                text = attachmentName,
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("memo_viewer_close")) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(colors.subtleSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.inkPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                if (isImg && fullBitmap != null) {
                    Image(
                        bitmap = fullBitmap.asImageBitmap(),
                        contentDescription = attachmentName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 380.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.canvas)
                            .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.canvas)
                            .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                            .padding(vertical = 28.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (MemoAttachmentManager.isPdf(attachmentPath)) {
                                Icons.Rounded.PictureAsPdf
                            } else {
                                Icons.Rounded.AttachFile
                            },
                            contentDescription = null,
                            tint = if (MemoAttachmentManager.isPdf(attachmentPath)) Color(0xFFDC2626) else colors.teal,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = attachmentName.ifBlank { if (isBangla) "সংযুক্ত ফাইল" else "Attached File" },
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Primary row: Share & Open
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
                            .clickable {
                                MemoAttachmentManager.shareAttachment(
                                    context = context,
                                    fileName = attachmentPath,
                                    caption = caption,
                                    chooserTitle = if (isBangla) "মেমো শেয়ার করুন" else "Share Memo"
                                )
                            }
                            .testTag("memo_viewer_share"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (isBangla) "শেয়ার করুন" else "Share",
                                style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.tealSoft)
                            .border(1.dp, colors.teal.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                            .clickable { MemoAttachmentManager.openAttachmentExternally(context, attachmentPath) }
                            .testTag("memo_viewer_open"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = colors.tealDeep, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (isBangla) "ফাইল খুলুন" else "Open",
                                style = MaterialTheme.typography.labelLarge.copy(color = colors.tealDeep, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                // Secondary row: Replace & Remove
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.subtleSurface)
                            .clickable { onDismiss(); onReplace() }
                            .testTag("memo_viewer_replace"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = colors.inkPrimary, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (isBangla) "বদলান" else "Replace",
                                style = MaterialTheme.typography.labelMedium.copy(color = colors.inkPrimary, fontWeight = FontWeight.SemiBold)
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
                            .clickable { onDismiss(); onRemove() }
                            .testTag("memo_viewer_remove"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = colors.debit, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (isBangla) "মুছুন" else "Remove",
                                style = MaterialTheme.typography.labelMedium.copy(color = colors.debit, fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }
            }
        }
    }
}
