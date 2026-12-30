package com.example.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HishabTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareOptionsBottomSheet(
    title: String,
    subtitle: String,
    isBangla: Boolean,
    isPinProtected: Boolean = false,
    onDismiss: () -> Unit,
    onWhatsApp: () -> Unit,
    onGoogleSheets: (() -> Unit)? = null,
    onGoogleDocs: () -> Unit,
    onOtherApps: () -> Unit,
    onCopy: () -> Unit,
    onDelete: (() -> Unit)? = null,
    memoActionTitle: String? = null,
    memoActionSubtitle: String? = null,
    onMemoAction: (() -> Unit)? = null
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
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                )
            }

            if (onMemoAction != null && memoActionTitle != null) {
                ShareActionOptionCard(
                    icon = Icons.Rounded.AttachFile,
                    iconBg = Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9))),
                    title = memoActionTitle,
                    subtitle = memoActionSubtitle.orEmpty(),
                    testTag = "share_opt_memo",
                    onClick = { onDismiss(); onMemoAction() }
                )
            }

            ShareActionOptionCard(
                icon = Icons.AutoMirrored.Rounded.Chat,
                iconBg = Brush.linearGradient(listOf(Color(0xFF22C55E), Color(0xFF15803D))),
                title = if (isBangla) "WhatsApp-এ পাঠান" else "Send on WhatsApp",
                subtitle = if (isBangla) "জমা/বাকির রিসিট সরাসরি চ্যাটে পাঠান" else "Send receipt straight to WhatsApp chat",
                testTag = "share_opt_whatsapp",
                onClick = { onDismiss(); onWhatsApp() }
            )

            onGoogleSheets?.let { sheetsAction ->
                ShareActionOptionCard(
                    icon = Icons.Rounded.TableChart,
                    iconBg = Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF047857))),
                    title = if (isBangla) "Google Sheets-এ পাঠান (CSV)" else "Send to Google Sheets (CSV)",
                    subtitle = if (isBangla) "স্প্রেডশিট বা Excel ফাইল হিসেবে খুলুন" else "Open directly in Sheets, Drive or Excel",
                    testTag = "share_opt_sheets",
                    onClick = { onDismiss(); sheetsAction() }
                )
            }

            ShareActionOptionCard(
                icon = Icons.Rounded.Description,
                iconBg = Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))),
                title = if (isBangla) "Google Docs-এ পাঠান" else "Send to Google Docs",
                subtitle = if (isBangla) "সাজানো হিসাব বিবরণী ডকুমেন্ট হিসেবে সেভ করুন" else "Save formatted statement in Google Docs",
                testTag = "share_opt_docs",
                onClick = { onDismiss(); onGoogleDocs() }
            )

            ShareActionOptionCard(
                icon = Icons.Rounded.Share,
                iconBg = Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart)),
                title = if (isBangla) "অন্য অ্যাপে শেয়ার" else "Share to Other Apps",
                subtitle = if (isBangla) "Messenger, IMO, Telegram, SMS, Email" else "Messenger, IMO, Telegram, SMS, Email",
                testTag = "share_opt_other",
                onClick = { onDismiss(); onOtherApps() }
            )

            ShareActionOptionCard(
                icon = Icons.Rounded.ContentCopy,
                iconBg = Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFB45309))),
                title = if (isBangla) "ক্লিপবোর্ডে কপি করুন" else "Copy Text",
                subtitle = if (isBangla) "যেকোনো জায়গায় পেস্ট করতে এক ট্যাপে কপি" else "Copy formatted text to paste anywhere",
                testTag = "share_opt_copy",
                onClick = { onDismiss(); onCopy() }
            )

            onDelete?.let { deleteAction ->
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.debitTint)
                        .border(1.dp, colors.debitBorder, RoundedCornerShape(18.dp))
                        .clickable { onDismiss(); deleteAction() }
                        .padding(horizontal = 14.dp, vertical = 13.dp)
                        .testTag("share_opt_delete")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.debit.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPinProtected) Icons.Rounded.Lock else Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = colors.debit,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBangla) "লেনদেনটি মুছে ফেলুন" else "Delete This Entry",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = colors.debit,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = if (isPinProtected) {
                                    if (isBangla) "ডিলিট করতে ৪ ডিজিট পিন কোড লাগবে" else "Requires your 4-digit Delete PIN"
                                } else {
                                    if (isBangla) "ব্যালেন্স সাথে সাথে আপডেট হবে" else "Balance updates immediately"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.debit)
                    }
                }
            }
        }
    }
}

@Composable
private fun ShareActionOptionCard(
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
            .background(colors.canvas.copy(alpha = 0.85f))
            .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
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
            Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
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
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.inkMuted)
    }
}
