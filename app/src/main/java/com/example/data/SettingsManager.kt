package com.example.data

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * ایپ کی زبان کا انتخاب
 */
enum class AppLanguage(val urduLabel: String, val englishLabel: String) {
    URDU("اردو", "Urdu"),
    ENGLISH("انگریزی", "English")
}

/**
 * سیٹنگز اور سیکیورٹی اسٹیٹ (پاسورڈ صرف salted PBKDF2 hash کی صورت میں محفوظ ہوتا ہے)
 */
data class AppSettings(
    val language: AppLanguage = AppLanguage.URDU,
    val lockEnabled: Boolean = false,
    val biometricEnabled: Boolean = false,
    val hasPassword: Boolean = false
)

/**
 * پاسورڈ ہیشنگ اور آف لائن سیٹنگز مینیجر۔
 */
class SettingsManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings {
        val langName = prefs.getString(KEY_LANGUAGE, AppLanguage.URDU.name)
        val language = AppLanguage.entries.firstOrNull { it.name == langName } ?: AppLanguage.URDU
        val hasPassword = hasStoredPassword()
        val biometricEnabled = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false)
        val lockEnabled = prefs.getBoolean(KEY_LOCK_ENABLED, false) && (hasPassword || biometricEnabled)
        return AppSettings(
            language = language,
            lockEnabled = lockEnabled,
            biometricEnabled = biometricEnabled,
            hasPassword = hasPassword
        )
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
    }

    fun setLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOCK_ENABLED, enabled).apply()
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    fun setPassword(rawPassword: String) {
        val (salt, hash) = PasswordHasher.hashPassword(rawPassword)
        prefs.edit()
            .putString(KEY_PASSWORD_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_PASSWORD_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            .apply()
    }

    fun verifyPassword(rawPassword: String): Boolean {
        val saltB64 = prefs.getString(KEY_PASSWORD_SALT, null) ?: return false
        val hashB64 = prefs.getString(KEY_PASSWORD_HASH, null) ?: return false
        return try {
            val salt = Base64.decode(saltB64, Base64.NO_WRAP)
            val expectedHash = Base64.decode(hashB64, Base64.NO_WRAP)
            PasswordHasher.verifyPassword(rawPassword, salt, expectedHash)
        } catch (_: Exception) {
            false
        }
    }

    fun clearPassword() {
        prefs.edit()
            .remove(KEY_PASSWORD_SALT)
            .remove(KEY_PASSWORD_HASH)
            .apply()
    }

    private fun hasStoredPassword(): Boolean {
        return !prefs.getString(KEY_PASSWORD_SALT, null).isNullOrBlank() &&
            !prefs.getString(KEY_PASSWORD_HASH, null).isNullOrBlank()
    }

    companion object {
        private const val PREFS_NAME = "wasiyyat_settings_prefs"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_LOCK_ENABLED = "lock_enabled"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val KEY_PASSWORD_SALT = "password_salt_v1"
        private const val KEY_PASSWORD_HASH = "password_hash_v1"
    }
}

/**
 * PBKDF2WithHmacSHA256 پر مبنی محفوظ پاسورڈ ہیشر (بغیر کسی ہارڈ کوڈڈ پاسورڈ کے)۔
 */
object PasswordHasher {
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 10_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    fun hashPassword(password: String): Pair<ByteArray, ByteArray> {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val hash = deriveKey(password.toCharArray(), salt)
        return salt to hash
    }

    fun verifyPassword(password: String, salt: ByteArray, expectedHash: ByteArray): Boolean {
        if (password.isEmpty() || salt.isEmpty() || expectedHash.isEmpty()) return false
        val actualHash = deriveKey(password.toCharArray(), salt)
        return MessageDigest.isEqual(actualHash, expectedHash)
    }

    private fun deriveKey(chars: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(chars, salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
