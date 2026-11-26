package com.wamdapro.app.core.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * تخزين آمن ومشفر لرمز الجلسة (Bearer Token) وتفضيلات العميل المحلية فقط.
 * لا يتم تخزين أي كلمات مرور أو مفاتيح سرية داخل التطبيق مطلقاً.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences = try {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "wamda_pro_secure_session",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (_: Exception) {
        context.getSharedPreferences("wamda_pro_session_fallback", Context.MODE_PRIVATE)
    }

    fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token.trim()).apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)?.takeIf { it.isNotBlank() }

    fun clearSession() {
        prefs.edit().remove(KEY_TOKEN).apply()
    }

    fun isLoggedIn(): Boolean = getToken() != null

    fun saveCurrency(currency: String) {
        prefs.edit().putString(KEY_CURRENCY, if (currency == "USD") "USD" else "SDG").apply()
    }

    fun getCurrency(): String = prefs.getString(KEY_CURRENCY, "SDG") ?: "SDG"

    fun getFavorites(): Set<String> = prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()

    fun toggleFavorite(productId: String): Set<String> {
        val current = getFavorites().toMutableSet()
        if (!current.add(productId)) {
            current.remove(productId)
        }
        prefs.edit().putStringSet(KEY_FAVORITES, current).apply()
        return current
    }

    fun getLastNotifiedId(): String? = prefs.getString(KEY_LAST_NOTIF_ID, null)

    fun saveLastNotifiedId(id: String) {
        prefs.edit().putString(KEY_LAST_NOTIF_ID, id).apply()
    }

    companion object {
        private const val KEY_TOKEN = "bearer_token"
        private const val KEY_CURRENCY = "preferred_currency"
        private const val KEY_FAVORITES = "favorite_product_ids"
        private const val KEY_LAST_NOTIF_ID = "last_notified_id"
    }
}
