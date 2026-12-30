package com.example.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.CashbookSummary
import com.example.data.model.DashboardSummary
import com.example.data.model.LedgerRow
import com.example.data.model.PartySummary
import com.example.data.model.PartyType
import com.example.data.model.TransactionEntity
import com.example.data.model.TxType
import com.example.ui.strings.formatDateTime
import com.example.ui.strings.formatTaka
import com.example.ui.strings.normalizeBdPhone
import java.io.File
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object ShareUtils {

    private fun csvEscape(value: String): String =
        "\"${value.replace("\"", "\"\"")}\""

    fun buildBusinessHeaderLines(
        shopName: String,
        proprietorName: String,
        shopAddress: String,
        ownerPhone: String
    ): List<String> = buildList {
        add(shopName.trim())
        if (shopAddress.isNotBlank()) add(shopAddress.trim())
        if (proprietorName.isNotBlank()) add("প্রোপাইটর: ${proprietorName.trim()}")
        if (ownerPhone.isNotBlank()) add("মোবাইল: ${ownerPhone.trim()}")
    }

    fun buildTransactionReceiptText(
        partyName: String,
        partyType: PartyType = PartyType.CUSTOMER,
        tx: TransactionEntity,
        runningBalance: Double,
        shopName: String,
        proprietorName: String = "",
        shopAddress: String = "",
        ownerPhone: String,
        currencySymbol: String,
        useBanglaDigits: Boolean
    ): String {
        val isSupplier = partyType == PartyType.SUPPLIER
        val typeLabel = if (isSupplier) {
            if (tx.type == TxType.GOT) "মাল নিলাম (বাকি)" else "টাকা দিলাম (পরিশোধ)"
        } else {
            if (tx.type == TxType.GAVE) "দিলাম (বাকি)" else "পেলাম (জমা)"
        }
        val amtStr = formatTaka(tx.amount, useBanglaDigits, currencySymbol = currencySymbol)
        val dateStr = formatDateTime(tx.timestamp, useBanglaDigits)
        val balStr = when {
            runningBalance > 0 -> {
                val tag = if (isSupplier) "অগ্রিম / পাবো" else "বকেয়া / পাবো"
                "${formatTaka(runningBalance, useBanglaDigits, currencySymbol = currencySymbol)} ($tag)"
            }
            runningBalance < 0 -> {
                val tag = if (isSupplier) "দিবো / বকেয়া" else "জমা / দিবো"
                "${formatTaka(abs(runningBalance), useBanglaDigits, currencySymbol = currencySymbol)} ($tag)"
            }
            else -> "পরিশোধিত (৳0)"
        }
        return buildString {
            appendLine("🧾 $shopName")
            if (shopAddress.isNotBlank()) appendLine("📍 ${shopAddress.trim()}")
            if (proprietorName.isNotBlank()) appendLine("👤 প্রোপাইটর: ${proprietorName.trim()}")
            if (ownerPhone.isNotBlank()) appendLine("📞 ${ownerPhone.trim()}")
            appendLine("━━━━━━━━━━━━━━")
            appendLine("ডিজিটাল লেনদেন রিসিট")
            appendLine("পার্টি: $partyName")
            appendLine("ধরন: $typeLabel")
            appendLine("টাকা: $amtStr")
            if (tx.note.isNotBlank()) appendLine("বিবরণ: ${tx.note}")
            appendLine("সময়: $dateStr")
            appendLine("বর্তমান হিসাব: $balStr")
            appendLine("━━━━━━━━━━━━━━")
            append("— আমার হিসাব (Amar Hisab) অ্যাপে তৈরি")
        }
    }

    fun buildPartyStatementText(
        summary: PartySummary,
        ledgerRows: List<LedgerRow>,
        shopName: String,
        proprietorName: String = "",
        shopAddress: String = "",
        ownerPhone: String,
        currencySymbol: String,
        useBanglaDigits: Boolean
    ): String {
        val dateFmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
        val isSupplier = summary.party.type == PartyType.SUPPLIER
        val balStr = when {
            summary.netBalance > 0 -> {
                val tag = if (isSupplier) "অগ্রিম / পাবো" else "পাবো / বকেয়া"
                "${formatTaka(summary.netBalance, useBanglaDigits, currencySymbol = currencySymbol)} ($tag)"
            }
            summary.netBalance < 0 -> {
                val tag = if (isSupplier) "দিবো / বকেয়া" else "দিবো"
                "${formatTaka(abs(summary.netBalance), useBanglaDigits, currencySymbol = currencySymbol)} ($tag)"
            }
            else -> "সম্পূর্ণ পরিশোধিত"
        }
        return buildString {
            appendLine("📒 $shopName — হিসাব বিবরণী")
            if (shopAddress.isNotBlank()) appendLine("📍 ${shopAddress.trim()}")
            if (proprietorName.isNotBlank()) appendLine("👤 প্রোপাইটর: ${proprietorName.trim()}")
            if (ownerPhone.isNotBlank()) appendLine("📞 ${ownerPhone.trim()}")
            appendLine("━━━━━━━━━━━━━━━━━━")
            appendLine("পার্টি: ${summary.party.name}")
            if (summary.party.phone.isNotBlank()) appendLine("মোবাইল: ${summary.party.phone}")
            appendLine("তারিখ: ${dateFmt.format(Date())}")
            appendLine("বর্তমান ব্যালেন্স: $balStr")
            appendLine("━━━━━━━━━━━━━━━━━━")
            if (ledgerRows.isEmpty()) {
                appendLine("এখনো কোনো লেনদেন নেই।")
            } else {
                ledgerRows.forEach { row ->
                    val tx = row.transaction
                    val sign = if (isSupplier) {
                        if (tx.type == TxType.GOT) "মাল নিলাম (বাকি):" else "পরিশোধ:"
                    } else {
                        if (tx.type == TxType.GAVE) "− বাকি:" else "+ জমা:"
                    }
                    val amt = formatTaka(tx.amount, useBanglaDigits, currencySymbol = currencySymbol)
                    val dt = formatDateTime(tx.timestamp, useBanglaDigits)
                    val run = formatTaka(abs(row.runningBalance), useBanglaDigits, currencySymbol = currencySymbol)
                    val runTag = if (row.runningBalance > 0) "পাবো" else if (row.runningBalance < 0) "দিবো" else "শূন্য"
                    appendLine("• $dt | $sign $amt")
                    if (tx.note.isNotBlank()) appendLine("  নোট: ${tx.note}")
                    appendLine("  জের: $run ($runTag)")
                }
            }
            appendLine("━━━━━━━━━━━━━━━━━━")
            append("— আমার হিসাব (Amar Hisab) ডিজিটাল খাতা")
        }
    }

    fun buildPartyCsv(
        summary: PartySummary,
        ledgerRows: List<LedgerRow>,
        shopName: String,
        proprietorName: String = "",
        shopAddress: String = "",
        ownerPhone: String = ""
    ): String {
        val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val sb = StringBuilder()
        sb.append('\uFEFF') // UTF-8 BOM for Google Sheets & Excel Bangla support
        val meta = buildBusinessHeaderLines(shopName, proprietorName, shopAddress, ownerPhone)
            .joinToString(" | ")
        sb.appendLine("${csvEscape(meta)} - Party: ${csvEscape(summary.party.name)}")
        sb.appendLine("Date,Type,Amount (BDT),Running Balance (BDT),Status,Note")
        val isSupplier = summary.party.type == PartyType.SUPPLIER
        ledgerRows.forEach { row ->
            val tx = row.transaction
            val typeLabel = if (isSupplier) {
                if (tx.type == TxType.GOT) "GOODS_DUE (মাল নিলাম/বাকি)" else "PAID (টাকা দিলাম/পরিশোধ)"
            } else {
                if (tx.type == TxType.GAVE) "GAVE (দিলাম/বাকি)" else "GOT (পেলাম/জমা)"
            }
            val status = when {
                row.runningBalance > 0 -> "Receivable (পাবো)"
                row.runningBalance < 0 -> "Payable (দিবো)"
                else -> "Settled"
            }
            sb.appendLine(
                listOf(
                    csvEscape(dateFmt.format(Date(tx.timestamp))),
                    csvEscape(typeLabel),
                    tx.amount.toLong().toString(),
                    abs(row.runningBalance).toLong().toString(),
                    csvEscape(status),
                    csvEscape(tx.note)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun buildFullShopStatementText(
        shopName: String,
        proprietorName: String = "",
        shopAddress: String = "",
        ownerPhone: String,
        dashboard: DashboardSummary,
        cashbook: CashbookSummary,
        summaries: List<PartySummary>,
        currencySymbol: String,
        useBanglaDigits: Boolean
    ): String {
        val dateFmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
        return buildString {
            appendLine("📘 $shopName — পূর্ণাঙ্গ হিসাব রিপোর্ট")
            if (shopAddress.isNotBlank()) appendLine("📍 ${shopAddress.trim()}")
            if (proprietorName.isNotBlank()) appendLine("👤 প্রোপাইটর: ${proprietorName.trim()}")
            if (ownerPhone.isNotBlank()) appendLine("📞 ${ownerPhone.trim()}")
            appendLine("তৈরির সময়: ${dateFmt.format(Date())}")
            appendLine("━━━━━━━━━━━━━━━━━━")
            appendLine("মোট পাবো: ${formatTaka(dashboard.totalReceivable, useBanglaDigits, currencySymbol = currencySymbol)}")
            appendLine("মোট দিবো: ${formatTaka(dashboard.totalPayable, useBanglaDigits, currencySymbol = currencySymbol)}")
            appendLine("ক্যাশ আয়: ${formatTaka(cashbook.cashIn, useBanglaDigits, currencySymbol = currencySymbol)}")
            appendLine("ক্যাশ খরচ: ${formatTaka(cashbook.cashOut, useBanglaDigits, currencySymbol = currencySymbol)}")
            appendLine("নিট ক্যাশ: ${formatTaka(cashbook.net, useBanglaDigits, showPlusSign = true, currencySymbol = currencySymbol)}")
            appendLine("━━━━━━━━━━━━━━━━━━")
            appendLine("পার্টি তালিকা:")
            summaries.forEach { s ->
                val tag = when {
                    s.netBalance > 0 -> "পাবো"
                    s.netBalance < 0 -> "দিবো"
                    else -> "পরিশোধ"
                }
                val amt = formatTaka(abs(s.netBalance), useBanglaDigits, currencySymbol = currencySymbol)
                appendLine("• ${s.party.name} (${s.party.phone.ifBlank { "নম্বর নেই" }}): $amt [$tag]")
            }
            appendLine("━━━━━━━━━━━━━━━━━━")
            append("— আমার হিসাব (Amar Hisab) ডিজিটাল খাতা")
        }
    }

    fun openWhatsAppWithMessage(context: Context, phone: String, message: String): Boolean {
        val normalized = normalizeBdPhone(phone)
        return if (normalized.isNotBlank()) {
            val encoded = URLEncoder.encode(message, "UTF-8")
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$normalized?text=$encoded"))
            runCatching {
                context.startActivity(intent)
                true
            }.getOrElse {
                sharePlainText(context, message, "Amar Hisab", targetPackage = "com.whatsapp")
                false
            }
        } else {
            sharePlainText(context, message, "Amar Hisab", targetPackage = "com.whatsapp")
            true
        }
    }

    fun sharePlainText(
        context: Context,
        text: String,
        title: String,
        targetPackage: String? = null
    ) {
        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        if (targetPackage != null) {
            baseIntent.`package` = targetPackage
            val launched = runCatching { context.startActivity(baseIntent) }.isSuccess
            if (launched) return
            // Fallback to general share sheet if specific app isn't installed
            baseIntent.`package` = null
        }
        context.startActivity(Intent.createChooser(baseIntent, title))
    }

    /**
     * Shares a real UTF-8 BOM `.csv` file via FileProvider so the user can pick
     * Google Sheets, Google Drive, Excel, WhatsApp, or Email directly!
     */
    fun shareCsvFile(
        context: Context,
        fileName: String,
        csvContent: String,
        chooserTitle: String,
        preferredPackage: String? = null
    ): Boolean {
        return runCatching {
            val shareDir = File(context.cacheDir, "shared").apply { mkdirs() }
            val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val file = File(shareDir, safeName)
            file.writeBytes(csvContent.toByteArray(Charsets.UTF_8))

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, fileName)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (preferredPackage != null) {
                intent.`package` = preferredPackage
                if (runCatching { context.startActivity(intent) }.isSuccess) return true
                intent.`package` = null
            }
            context.startActivity(Intent.createChooser(intent, chooserTitle))
            true
        }.getOrDefault(false)
    }

    /**
     * Shares a clean formatted document (`.txt` / `.doc` compatible plain text) directly
     * to Google Docs, Google Drive, Keep, or any document/chat app.
     */
    fun shareToGoogleDocs(
        context: Context,
        title: String,
        contentText: String,
        chooserTitle: String
    ): Boolean {
        return runCatching {
            val shareDir = File(context.cacheDir, "shared").apply { mkdirs() }
            val safeName = "${title.replace(Regex("[^a-zA-Z0-9_-]"), "_")}.txt"
            val file = File(shareDir, safeName)
            file.writeBytes(contentText.toByteArray(Charsets.UTF_8))

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            // First try Google Docs directly with text/plain stream
            val docsIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                `package` = "com.google.android.apps.docs.editors.docs"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, contentText)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (runCatching { context.startActivity(docsIntent) }.isSuccess) return true

            // Fallback to Android chooser showing Drive, Docs, Keep, WhatsApp, Email
            val chooserIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, contentText)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(chooserIntent, chooserTitle))
            true
        }.getOrDefault(false)
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
