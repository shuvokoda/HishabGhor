package com.example.data

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.model.CashbookEntity
import com.example.data.model.CashbookType
import com.example.data.model.PartyEntity
import com.example.data.model.PartySummary
import com.example.data.model.PartyType
import com.example.data.model.TransactionEntity
import com.example.data.model.TxType
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupUtils {

    data class BackupData(
        val shopName: String,
        val proprietorName: String = "",
        val shopAddress: String = "",
        val ownerPhone: String = "",
        val parties: List<PartyEntity>,
        val transactions: List<TransactionEntity>,
        val cashbook: List<CashbookEntity>
    )

    sealed class ImportResult {
        data class Success(val partyCount: Int, val txCount: Int, val cashbookCount: Int) : ImportResult()
        data class Error(val message: String) : ImportResult()
    }

    fun buildJsonBackup(
        shopName: String,
        proprietorName: String = "",
        shopAddress: String = "",
        ownerPhone: String = "",
        parties: List<PartyEntity>,
        transactions: List<TransactionEntity>,
        cashbook: List<CashbookEntity>
    ): String {
        val root = JSONObject().apply {
            put("app", "AmarHisab")
            put("version", 2)
            put("exportedAt", System.currentTimeMillis())
            put("shopName", shopName)
            put("proprietorName", proprietorName)
            put("shopAddress", shopAddress)
            put("ownerPhone", ownerPhone)

            val partiesArr = JSONArray()
            parties.forEach { p ->
                partiesArr.put(
                    JSONObject().apply {
                        put("id", p.id)
                        put("name", p.name)
                        put("phone", p.phone)
                        put("type", p.type.name)
                        put("avatarColorIndex", p.avatarColorIndex)
                        put("createdAt", p.createdAt)
                    }
                )
            }
            put("parties", partiesArr)

            val txArr = JSONArray()
            transactions.forEach { t ->
                txArr.put(
                    JSONObject().apply {
                        put("id", t.id)
                        put("partyId", t.partyId)
                        put("type", t.type.name)
                        put("amount", t.amount)
                        put("note", t.note)
                        put("timestamp", t.timestamp)
                        put("attachmentPath", t.attachmentPath)
                        put("attachmentName", t.attachmentName)
                    }
                )
            }
            put("transactions", txArr)

            val cbArr = JSONArray()
            cashbook.forEach { c ->
                cbArr.put(
                    JSONObject().apply {
                        put("id", c.id)
                        put("type", c.type.name)
                        put("amount", c.amount)
                        put("note", c.note)
                        put("timestamp", c.timestamp)
                    }
                )
            }
            put("cashbook", cbArr)
        }
        return root.toString(2)
    }

    fun parseJsonBackup(raw: String): BackupData? {
        return runCatching {
            val root = JSONObject(raw)
            val shopName = root.optString("shopName", "")
            val proprietorName = root.optString("proprietorName", "")
            val shopAddress = root.optString("shopAddress", "")
            val ownerPhone = root.optString("ownerPhone", "")

            val parties = mutableListOf<PartyEntity>()
            val partiesArr = root.optJSONArray("parties") ?: JSONArray()
            for (i in 0 until partiesArr.length()) {
                val obj = partiesArr.getJSONObject(i)
                parties.add(
                    PartyEntity(
                        id = obj.getLong("id"),
                        name = obj.getString("name").trim(),
                        phone = obj.optString("phone", "").trim(),
                        type = runCatching { PartyType.valueOf(obj.getString("type")) }
                            .getOrDefault(PartyType.CUSTOMER),
                        avatarColorIndex = obj.optInt("avatarColorIndex", i % 8),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
            val validPartyIds = parties.map { it.id }.toSet()

            val transactions = mutableListOf<TransactionEntity>()
            val txArr = root.optJSONArray("transactions") ?: JSONArray()
            for (i in 0 until txArr.length()) {
                val obj = txArr.getJSONObject(i)
                val partyId = obj.getLong("partyId")
                if (partyId in validPartyIds) {
                    transactions.add(
                        TransactionEntity(
                            id = obj.getLong("id"),
                            partyId = partyId,
                            type = runCatching { TxType.valueOf(obj.getString("type")) }
                                .getOrDefault(TxType.GAVE),
                            amount = obj.getDouble("amount"),
                            note = obj.optString("note", ""),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                            attachmentPath = obj.optString("attachmentPath", ""),
                            attachmentName = obj.optString("attachmentName", "")
                        )
                    )
                }
            }

            val cashbook = mutableListOf<CashbookEntity>()
            val cbArr = root.optJSONArray("cashbook") ?: JSONArray()
            for (i in 0 until cbArr.length()) {
                val obj = cbArr.getJSONObject(i)
                cashbook.add(
                    CashbookEntity(
                        id = obj.getLong("id"),
                        type = runCatching { CashbookType.valueOf(obj.getString("type")) }
                            .getOrDefault(CashbookType.SALE),
                        amount = obj.getDouble("amount"),
                        note = obj.optString("note", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }

            BackupData(shopName, proprietorName, shopAddress, ownerPhone, parties, transactions, cashbook)
        }.getOrNull()
    }

    private fun csvEscape(value: String): String {
        val cleaned = value.replace("\"", "\"\"")
        return "\"$cleaned\""
    }

    fun buildCsvExport(
        shopName: String,
        proprietorName: String = "",
        shopAddress: String = "",
        ownerPhone: String = "",
        parties: List<PartyEntity>,
        transactions: List<TransactionEntity>,
        cashbook: List<CashbookEntity>
    ): String {
        val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val partyMap = parties.associateBy { it.id }
        val sb = StringBuilder()
        // UTF-8 BOM so Excel displays Bangla script properly
        sb.append('\uFEFF')
        val headerMeta = buildString {
            append(shopName)
            if (shopAddress.isNotBlank()) append(" | $shopAddress")
            if (proprietorName.isNotBlank()) append(" | প্রোপাইটর: $proprietorName")
            if (ownerPhone.isNotBlank()) append(" | ফোন: $ownerPhone")
        }
        sb.appendLine("Amar Hisab (আমার হিসাব) Ledger Export - ${csvEscape(headerMeta)}")
        sb.appendLine("Section,Date,Party,Phone,Type,Amount (BDT),Note")

        transactions.sortedByDescending { it.timestamp }.forEach { tx ->
            val p = partyMap[tx.partyId]
            val isSupplier = p?.type == PartyType.SUPPLIER
            val typeLabel = if (isSupplier) {
                if (tx.type == TxType.GOT) "GOODS_DUE (মাল নিলাম/বাকি)" else "PAID (টাকা দিলাম/পরিশোধ)"
            } else {
                if (tx.type == TxType.GAVE) "GAVE (দিলাম/বাকি)" else "GOT (পেলাম/জমা)"
            }
            sb.appendLine(
                listOf(
                    "Ledger",
                    csvEscape(dateFmt.format(Date(tx.timestamp))),
                    csvEscape(p?.name ?: "Unknown"),
                    csvEscape(p?.phone ?: ""),
                    csvEscape(typeLabel),
                    tx.amount.toLong().toString(),
                    csvEscape(tx.note)
                ).joinToString(",")
            )
        }

        cashbook.sortedByDescending { it.timestamp }.forEach { cb ->
            val typeLabel = if (cb.type == CashbookType.SALE) "Cash Sale (নগদ বিক্রি)" else "Expense (দৈনিক খরচ)"
            sb.appendLine(
                listOf(
                    "Cashbook",
                    csvEscape(dateFmt.format(Date(cb.timestamp))),
                    csvEscape("-"),
                    csvEscape("-"),
                    csvEscape(typeLabel),
                    cb.amount.toLong().toString(),
                    csvEscape(cb.note)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    private fun htmlEscape(input: String): String =
        input.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")

    fun printReceiptStatement(
        context: Context,
        shopName: String,
        proprietorName: String = "",
        shopAddress: String = "",
        ownerPhone: String = "",
        currencySymbol: String = "৳",
        totalReceivable: Double,
        totalPayable: Double,
        cashIn: Double,
        cashOut: Double,
        summaries: List<PartySummary>
    ) {
        val dateFmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
        val nowStr = dateFmt.format(Date())

        val rowsHtml = summaries.joinToString("\n") { s ->
            val statusColor = when {
                s.netBalance > 0 -> "#059669"
                s.netBalance < 0 -> "#E11D48"
                else -> "#64748B"
            }
            val statusText = when {
                s.netBalance > 0 -> "পাবো"
                s.netBalance < 0 -> "দিবো"
                else -> "পরিশোধ"
            }
            val absAmt = kotlin.math.abs(s.netBalance).toLong()
            """
            <tr>
              <td>${htmlEscape(s.party.name)}<br><small style="color:#64748B">${htmlEscape(s.party.phone)}</small></td>
              <td style="text-align:center">${if (s.party.type == PartyType.CUSTOMER) "কাস্টমার" else "সাপ্লায়ার"}</td>
              <td style="text-align:right;font-weight:700;color:$statusColor">৳$absAmt <small>($statusText)</small></td>
            </tr>
            """.trimIndent()
        }

        val html = """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8" />
              <style>
                body { font-family: sans-serif; color: #0F172A; padding: 24px; background: #FFFFFF; }
                .header { border-bottom: 2px solid #0F766E; padding-bottom: 12px; margin-bottom: 18px; }
                .brand { font-size: 22px; font-weight: 800; color: #0F766E; }
                .sub { font-size: 12px; color: #64748B; margin-top: 4px; }
                .summary-grid { display: flex; gap: 12px; margin-bottom: 20px; }
                .box { flex: 1; padding: 12px; border-radius: 10px; border: 1px solid #E2E8F0; }
                .label { font-size: 11px; color: #64748B; }
                .value { font-size: 18px; font-weight: 800; margin-top: 4px; }
                table { width: 100%; border-collapse: collapse; margin-top: 12px; }
                th { text-align: left; font-size: 12px; color: #475569; border-bottom: 1px solid #CBD5E1; padding: 8px 6px; }
                td { font-size: 13px; border-bottom: 1px solid #F1F5F9; padding: 10px 6px; }
                .footer { margin-top: 24px; font-size: 11px; color: #94A3B8; text-align: center; }
              </style>
            </head>
            <body>
              <div class="header">
                <div class="brand">${htmlEscape(shopName)}</div>
                ${if (shopAddress.isNotBlank()) "<div class=\"sub\" style=\"color:#334155;font-size:13px;\">${htmlEscape(shopAddress)}</div>" else ""}
                ${if (proprietorName.isNotBlank()) "<div class=\"sub\" style=\"color:#0F172A;font-weight:700;font-size:13px;\">প্রোপাইটর: ${htmlEscape(proprietorName)}</div>" else ""}
                <div class="sub">${if (ownerPhone.isNotBlank()) "ফোন: ${htmlEscape(ownerPhone)} • " else ""}রিপোর্ট তৈরির সময়: $nowStr</div>
              </div>
              <div class="summary-grid">
                <div class="box">
                  <div class="label">মোট পাবো</div>
                  <div class="value" style="color:#059669">$currencySymbol${totalReceivable.toLong()}</div>
                </div>
                <div class="box">
                  <div class="label">মোট দিবো</div>
                  <div class="value" style="color:#E11D48">$currencySymbol${totalPayable.toLong()}</div>
                </div>
                <div class="box">
                  <div class="label">ক্যাশ ইন / আউট</div>
                  <div class="value" style="color:#0E7490">$currencySymbol${(cashIn - cashOut).toLong()}</div>
                </div>
              </div>
              <table>
                <thead>
                  <tr>
                    <th>পার্টির নাম</th>
                    <th style="text-align:center">ধরন</th>
                    <th style="text-align:right">বর্তমান ব্যালেন্স</th>
                  </tr>
                </thead>
                <tbody>
                  $rowsHtml
                </tbody>
              </table>
              <div class="footer">আমার হিসাব (Amar Hisab) অফলাইন ডিজিটাল খাতা</div>
            </body>
            </html>
        """.trimIndent()

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val jobName = "AmarHisab_Receipt_${System.currentTimeMillis()}"
                val printAdapter = view.createPrintDocumentAdapter(jobName)
                printManager.print(
                    jobName,
                    printAdapter,
                    PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .build()
                )
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }
}
