package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.hishabDataStore by preferencesDataStore(name = "hishabghor_prefs")

enum class PartySortMode(val code: String) {
    LATEST("latest"),
    HIGHEST_DUE("highest_due"),
    NAME_AZ("name_az");

    companion object {
        fun fromCode(code: String?): PartySortMode =
            entries.firstOrNull { it.code == code } ?: LATEST
    }
}

data class UserPreferences(
    val language: AppLanguage = AppLanguage.BN,
    val useBanglaDigits: Boolean = false,
    val shopName: String = "আমার হিসাব স্টোর",
    val proprietorName: String = "",
    val shopAddress: String = "",
    val ownerPhone: String = "",
    val isSeeded: Boolean = false,
    val deletePinHash: String = "",
    val deletePinEnabled: Boolean = false,
    val hideBalanceByDefault: Boolean = false,
    val currencySymbol: String = "৳",
    val partySortMode: PartySortMode = PartySortMode.LATEST,
    val autoBackupFolderUri: String = "",
    val lastAutoBackupAt: Long = 0L,
    val lastAutoBackupParties: Int = 0,
    val lastAutoBackupTxs: Int = 0
) {
    val hasDeletePin: Boolean get() = deletePinHash.isNotBlank()
}

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val USE_BANGLA_DIGITS = booleanPreferencesKey("use_bangla_digits")
        val SHOP_NAME = stringPreferencesKey("shop_name")
        val PROPRIETOR_NAME = stringPreferencesKey("proprietor_name")
        val SHOP_ADDRESS = stringPreferencesKey("shop_address")
        val OWNER_PHONE = stringPreferencesKey("owner_phone")
        val IS_SEEDED = booleanPreferencesKey("is_seeded")
        val DELETE_PIN_HASH = stringPreferencesKey("delete_pin_hash")
        val DELETE_PIN_ENABLED = booleanPreferencesKey("delete_pin_enabled")
        val HIDE_BALANCE_DEFAULT = booleanPreferencesKey("hide_balance_default")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val PARTY_SORT_MODE = stringPreferencesKey("party_sort_mode")
        val AUTO_BACKUP_FOLDER_URI = stringPreferencesKey("auto_backup_folder_uri")
        val LAST_AUTO_BACKUP_AT = longPreferencesKey("last_auto_backup_at")
        val LAST_AUTO_BACKUP_PARTIES = intPreferencesKey("last_auto_backup_parties")
        val LAST_AUTO_BACKUP_TXS = intPreferencesKey("last_auto_backup_txs")
    }

    val preferences: Flow<UserPreferences> = context.hishabDataStore.data.map { prefs ->
        val langCode = prefs[Keys.LANGUAGE] ?: AppLanguage.BN.code
        UserPreferences(
            language = if (langCode == AppLanguage.EN.code) AppLanguage.EN else AppLanguage.BN,
            useBanglaDigits = prefs[Keys.USE_BANGLA_DIGITS] ?: false,
            shopName = prefs[Keys.SHOP_NAME]?.takeIf { it.isNotBlank() } ?: "আমার হিসাব স্টোর",
            proprietorName = prefs[Keys.PROPRIETOR_NAME].orEmpty(),
            shopAddress = prefs[Keys.SHOP_ADDRESS].orEmpty(),
            ownerPhone = prefs[Keys.OWNER_PHONE].orEmpty(),
            isSeeded = prefs[Keys.IS_SEEDED] ?: false,
            deletePinHash = prefs[Keys.DELETE_PIN_HASH].orEmpty(),
            deletePinEnabled = prefs[Keys.DELETE_PIN_ENABLED] ?: false,
            hideBalanceByDefault = prefs[Keys.HIDE_BALANCE_DEFAULT] ?: false,
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL]?.takeIf { it.isNotBlank() } ?: "৳",
            partySortMode = PartySortMode.fromCode(prefs[Keys.PARTY_SORT_MODE]),
            autoBackupFolderUri = prefs[Keys.AUTO_BACKUP_FOLDER_URI].orEmpty(),
            lastAutoBackupAt = prefs[Keys.LAST_AUTO_BACKUP_AT] ?: 0L,
            lastAutoBackupParties = prefs[Keys.LAST_AUTO_BACKUP_PARTIES] ?: 0,
            lastAutoBackupTxs = prefs[Keys.LAST_AUTO_BACKUP_TXS] ?: 0
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.hishabDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setUseBanglaDigits(enabled: Boolean) {
        context.hishabDataStore.edit { it[Keys.USE_BANGLA_DIGITS] = enabled }
    }

    suspend fun setShopName(name: String) {
        context.hishabDataStore.edit {
            it[Keys.SHOP_NAME] = name.trim().ifEmpty { "আমার হিসাব স্টোর" }
        }
    }

    suspend fun setProprietorName(name: String) {
        context.hishabDataStore.edit { it[Keys.PROPRIETOR_NAME] = name.trim() }
    }

    suspend fun setShopAddress(address: String) {
        context.hishabDataStore.edit { it[Keys.SHOP_ADDRESS] = address.trim() }
    }

    suspend fun setOwnerPhone(phone: String) {
        context.hishabDataStore.edit { it[Keys.OWNER_PHONE] = phone.trim() }
    }

    suspend fun markSeeded() {
        context.hishabDataStore.edit { it[Keys.IS_SEEDED] = true }
    }

    suspend fun saveDeletePin(rawPin: String) {
        val hash = hashPin(rawPin)
        context.hishabDataStore.edit {
            it[Keys.DELETE_PIN_HASH] = hash
            it[Keys.DELETE_PIN_ENABLED] = true
        }
    }

    suspend fun setDeletePinEnabled(enabled: Boolean) {
        context.hishabDataStore.edit { it[Keys.DELETE_PIN_ENABLED] = enabled }
    }

    suspend fun clearDeletePin() {
        context.hishabDataStore.edit {
            it[Keys.DELETE_PIN_HASH] = ""
            it[Keys.DELETE_PIN_ENABLED] = false
        }
    }

    suspend fun setHideBalanceByDefault(hidden: Boolean) {
        context.hishabDataStore.edit { it[Keys.HIDE_BALANCE_DEFAULT] = hidden }
    }

    suspend fun setCurrencySymbol(symbol: String) {
        context.hishabDataStore.edit { it[Keys.CURRENCY_SYMBOL] = symbol }
    }

    suspend fun setPartySortMode(mode: PartySortMode) {
        context.hishabDataStore.edit { it[Keys.PARTY_SORT_MODE] = mode.code }
    }

    suspend fun setAutoBackupFolderUri(uri: String) {
        context.hishabDataStore.edit { it[Keys.AUTO_BACKUP_FOLDER_URI] = uri }
    }

    suspend fun recordAutoBackupMeta(timestamp: Long, partyCount: Int, txCount: Int) {
        context.hishabDataStore.edit {
            it[Keys.LAST_AUTO_BACKUP_AT] = timestamp
            it[Keys.LAST_AUTO_BACKUP_PARTIES] = partyCount
            it[Keys.LAST_AUTO_BACKUP_TXS] = txCount
        }
    }

    suspend fun getPreferencesOnce(): UserPreferences = preferences.first()

    companion object {
        fun hashPin(pin: String): String {
            val bytes = MessageDigest.getInstance("SHA-256")
                .digest("amar_hisab_pin_salt_v1:$pin".toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }

        fun matchesPin(rawInput: String, savedHash: String): Boolean {
            if (savedHash.isBlank() || rawInput.isBlank()) return false
            return hashPin(rawInput) == savedHash
        }
    }
}
