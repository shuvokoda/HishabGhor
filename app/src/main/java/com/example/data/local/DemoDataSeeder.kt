package com.example.data.local

import com.example.data.model.CashbookEntity
import com.example.data.model.CashbookType
import com.example.data.model.PartyEntity
import com.example.data.model.PartyType
import com.example.data.model.TransactionEntity
import com.example.data.model.TxType
import java.util.concurrent.TimeUnit

object DemoDataSeeder {

    data class SeedBundle(
        val parties: List<PartyEntity>,
        val transactions: List<TransactionEntity>,
        val cashbook: List<CashbookEntity>
    )

    fun createSeedBundle(now: Long = System.currentTimeMillis()): SeedBundle {
        val hour = TimeUnit.HOURS.toMillis(1)
        val day = TimeUnit.DAYS.toMillis(1)

        val parties = listOf(
            PartyEntity(
                id = 1L,
                name = "রহিম স্টোর",
                phone = "01711-234567",
                type = PartyType.CUSTOMER,
                avatarColorIndex = 0,
                createdAt = now - 25 * day
            ),
            PartyEntity(
                id = 2L,
                name = "করিম গ্যাজেটস",
                phone = "01819-445566",
                type = PartyType.CUSTOMER,
                avatarColorIndex = 1,
                createdAt = now - 18 * day
            ),
            PartyEntity(
                id = 3L,
                name = "তানভীর ট্রেডার্স",
                phone = "01912-887766",
                type = PartyType.SUPPLIER,
                avatarColorIndex = 2,
                createdAt = now - 20 * day
            ),
            PartyEntity(
                id = 4L,
                name = "সাদিয়া বুটিক",
                phone = "01675-332211",
                type = PartyType.CUSTOMER,
                avatarColorIndex = 3,
                createdAt = now - 14 * day
            ),
            PartyEntity(
                id = 5L,
                name = "মঈন এন্টারপ্রাইজ",
                phone = "01755-990011",
                type = PartyType.SUPPLIER,
                avatarColorIndex = 4,
                createdAt = now - 11 * day
            )
        )

        val transactions = listOf(
            // রহিম স্টোর — net +৳4,850 (পাবো)
            TransactionEntity(1L, 1L, TxType.GAVE, 5200.0, "মিনিকেট চাল ২ বস্তা ও তেল", now - 6 * day),
            TransactionEntity(2L, 1L, TxType.GOT, 2000.0, "নগদ জমা দিলেন", now - 3 * day),
            TransactionEntity(3L, 1L, TxType.GAVE, 1650.0, "ডাল, চিনি ও মশলা বাকি", now - 4 * hour),

            // করিম গ্যাজেটস — net +৳2,200 (পাবো)
            TransactionEntity(4L, 2L, TxType.GAVE, 3700.0, "ইয়ারবাড ৩ পিস ও ফাস্ট চার্জার", now - 8 * day),
            TransactionEntity(5L, 2L, TxType.GOT, 1500.0, "বিকাশে পরিশোধ (Trx: BK92)", now - 1 * day),

            // তানভীর ট্রেডার্স (সাপ্লায়ার) — net -৳6,500 (দিবো)
            TransactionEntity(6L, 3L, TxType.GOT, 12500.0, "পাইকারি চালান #৪১২ (মাল গ্রহণ)", now - 9 * day),
            TransactionEntity(7L, 3L, TxType.GAVE, 6000.0, "ব্যাংক ট্রান্সফারে আংশিক বিল", now - 2 * day),

            // সাদিয়া বুটিক — net +৳1,650 (পাবো)
            TransactionEntity(8L, 4L, TxType.GAVE, 2650.0, "কটন থ্রি-পিস ডেলিভারি", now - 5 * day),
            TransactionEntity(9L, 4L, TxType.GOT, 1000.0, "নগদে অগ্রিম জমা", now - 7 * hour),

            // মঈন এন্টারপ্রাইজ (সাপ্লায়ার) — net -৳3,400 (দিবো)
            TransactionEntity(10L, 5L, TxType.GOT, 5400.0, "প্যাকেজিং বক্স ও টেপ পাইকারি", now - 7 * day),
            TransactionEntity(11L, 5L, TxType.GAVE, 2000.0, "নগদ পরিশোধ", now - 1 * day - 3 * hour)
        )

        val cashbook = listOf(
            CashbookEntity(1L, CashbookType.SALE, 3450.0, "সকালের নগদ বিক্রি", now - 3 * hour),
            CashbookEntity(2L, CashbookType.EXPENSE, 450.0, "দোকানের চা ও নাশতা", now - 2 * hour),
            CashbookEntity(3L, CashbookType.SALE, 1800.0, "অনলাইন অর্ডার ক্যাশ অন ডেলিভারি", now - 55 * 60 * 1000L),
            CashbookEntity(4L, CashbookType.EXPENSE, 1200.0, "কুরিয়ার ও প্যাকিং খরচ", now - 3 * day),
            CashbookEntity(5L, CashbookType.SALE, 6200.0, "দোকানের দৈনিক বিক্রি", now - 4 * day),
            CashbookEntity(6L, CashbookType.EXPENSE, 850.0, "বিদ্যুৎ বিল আংশিক", now - 6 * day),
            CashbookEntity(7L, CashbookType.SALE, 4900.0, "পাইকারি কাস্টমার নগদ", now - 8 * day)
        )

        return SeedBundle(parties, transactions, cashbook)
    }
}
