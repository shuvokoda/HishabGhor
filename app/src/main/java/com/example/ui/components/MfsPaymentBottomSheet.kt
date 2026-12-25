package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ShareUtils
import com.example.ui.strings.AppStrings
import com.example.ui.strings.formatTaka
import com.example.ui.theme.HishabTheme
import kotlin.math.abs

enum class MfsProvider(
    val displayNameBn: String,
    val displayNameEn: String,
    val shortBadge: String,
    val packageName: String,
    val ussdCode: String,
    val colorStart: Color,
    val colorEnd: Color
) {
    BKASH(
        displayNameBn = "বিকাশ (bKash)",
        displayNameEn = "bKash",
        shortBadge = "bK",
        packageName = "com.bKash.customerapp",
        ussdCode = "*247#",
        colorStart = Color(0xFFE2136E),
        colorEnd = Color(0xFFB50D57)
    ),
    NAGAD(
        displayNameBn = "নগদ (Nagad)",
        displayNameEn = "Nagad",
        shortBadge = "NG",
        packageName = "com.konasl.nagad",
        ussdCode = "*167#",
        colorStart = Color(0xFFF7941D),
        colorEnd = Color(0xFFD9531E)
    ),
    ROCKET(
        displayNameBn = "রকেট (Rocket)",
        displayNameEn = "Rocket",
        shortBadge = "RK",
        packageName = "com.dbbl.mbs.apps.main",
        ussdCode = "*322#",
        colorStart = Color(0xFF8C3494),
        colorEnd = Color(0xFF5E1E64)
    )
}

fun launchMfsProvider(
    context: Context,
    provider: MfsProvider,
    phoneNumber: String,
    isBangla: Boolean,
    onToast: (String) -> Unit
) {
    val cleanPhone = phoneNumber.filter { it.isDigit() || it == '+' }
    if (cleanPhone.isNotBlank()) {
        ShareUtils.copyToClipboard(context, "Supplier Number", cleanPhone)
    }

    val providerName = if (isBangla) provider.displayNameBn else provider.displayNameEn
    val launchIntent = runCatching {
        context.packageManager.getLaunchIntentForPackage(provider.packageName)
    }.getOrNull()

    if (launchIntent != null) {
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(launchIntent) }
        val msg = when {
            isBangla && cleanPhone.isNotBlank() -> "$cleanPhone কপি হয়েছে — $providerName খুলছে..."
            isBangla -> "$providerName খুলছে..."
            cleanPhone.isNotBlank() -> "$cleanPhone copied — opening $providerName..."
            else -> "Opening $providerName..."
        }
        onToast(msg)
    } else {
        // Fallback to USSD dialer if the official app isn't installed
        val dialUri = Uri.parse("tel:${Uri.encode(provider.ussdCode)}")
        val dialIntent = Intent(Intent.ACTION_DIAL, dialUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(dialIntent) }
        val msg = when {
            isBangla && cleanPhone.isNotBlank() -> "অ্যাপ নেই — $cleanPhone কপি হয়েছে, ডায়াল (${provider.ussdCode}) খোলা হলো"
            isBangla -> "অ্যাপ পাওয়া যায়নি — ডায়াল (${provider.ussdCode}) খোলা হলো"
            cleanPhone.isNotBlank() -> "App not installed — $cleanPhone copied, opened ${provider.ussdCode}"
            else -> "App not installed — opened ${provider.ussdCode}"
        }
        onToast(msg)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MfsPaymentBottomSheet(
    supplierName: String,
    supplierPhone: String,
    currentBalance: Double,
    currencySymbol: String,
    strings: AppStrings,
    useBanglaDigits: Boolean,
    onDismiss: () -> Unit,
    onToast: (String) -> Unit,
    onRecordPaymentWithNote: (String) -> Unit
) {
    val colors = HishabTheme.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var lastChosenProvider by remember { mutableStateOf<MfsProvider?>(null) }

    val cleanPhone = supplierPhone.filter { it.isDigit() || it == '+' }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (strings.isBangla) "সাপ্লায়ার পেমেন্ট" else "Pay Supplier",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                val balanceHint = if (currentBalance < 0) {
                    val amt = formatTaka(abs(currentBalance), useBanglaDigits, currencySymbol = currencySymbol)
                    if (strings.isBangla) "$supplierName • বর্তমান দেনা: $amt" else "$supplierName • Due to pay: $amt"
                } else {
                    supplierName
                }
                Text(
                    text = balanceHint,
                    style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary)
                )
            }

            // Copyable phone card
            if (cleanPhone.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.tealSoft.copy(alpha = 0.78f))
                        .border(1.dp, colors.teal.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                        .clickable {
                            ShareUtils.copyToClipboard(context, "Supplier Number", cleanPhone)
                            onToast(if (strings.isBangla) "$cleanPhone কপি হয়েছে" else "$cleanPhone copied")
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("mfs_copy_supplier_phone"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (strings.isBangla) "সাপ্লায়ারের নম্বর (কপি করতে ট্যাপ করুন)" else "Supplier Number (tap to copy)",
                            style = MaterialTheme.typography.labelSmall.copy(color = colors.tealDeep)
                        )
                        Text(
                            text = supplierPhone,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy",
                        tint = colors.teal,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.debitTint)
                        .border(1.dp, colors.debitBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (strings.isBangla) "নম্বর সেভ করা নেই — অ্যাপ খুলে ম্যানুয়ালি নম্বর দিন অথবা এডিট করে নম্বর যোগ করুন।" else "No phone saved — enter manually in the app or edit supplier details.",
                        style = MaterialTheme.typography.bodySmall.copy(color = colors.debit)
                    )
                }
            }

            // 3 MFS provider tiles
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MfsProvider.entries.forEach { provider ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.horizontalGradient(listOf(provider.colorStart, provider.colorEnd)))
                            .clickable {
                                lastChosenProvider = provider
                                launchMfsProvider(
                                    context = context,
                                    provider = provider,
                                    phoneNumber = supplierPhone,
                                    isBangla = strings.isBangla,
                                    onToast = onToast
                                )
                            }
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .testTag("mfs_pay_${provider.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = provider.shortBadge,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (strings.isBangla) provider.displayNameBn else provider.displayNameEn,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (strings.isBangla) {
                                    "নম্বর কপি করে অ্যাপ খুলুন (${provider.ussdCode})"
                                } else {
                                    "Copy number & open app (${provider.ussdCode})"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.88f)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Record TrxID button
            Button(
                onClick = {
                    val label = when (lastChosenProvider) {
                        MfsProvider.BKASH -> if (strings.isBangla) "বিকাশ পেমেন্ট | TrxID: " else "bKash Payment | TrxID: "
                        MfsProvider.NAGAD -> if (strings.isBangla) "নগদ পেমেন্ট | TrxID: " else "Nagad Payment | TrxID: "
                        MfsProvider.ROCKET -> if (strings.isBangla) "রকেট পেমেন্ট | TrxID: " else "Rocket Payment | TrxID: "
                        null -> if (strings.isBangla) "মোবাইল ব্যাংকিং পেমেন্ট | TrxID: " else "MFS Payment | TrxID: "
                    }
                    onDismiss()
                    onRecordPaymentWithNote(label)
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.heroEnd,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("mfs_record_trxid_button")
            ) {
                Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (strings.isBangla) "পেমেন্ট ও TrxID হিসাব লিখুন" else "Record Payment & TrxID",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // Safety reassurance strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.creditTint.copy(alpha = 0.75f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = colors.credit,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (strings.isBangla) {
                        "পিন ও আসল টাকা লেনদেন সরাসরি আপনার অফিশিয়াল অ্যাপেই হবে — ১০০% নিরাপদ।"
                    } else {
                        "PIN entry and real money transfer happen only inside the official app."
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = colors.inkSecondary,
                        fontSize = 11.sp
                    )
                )
            }
        }
    }
}
