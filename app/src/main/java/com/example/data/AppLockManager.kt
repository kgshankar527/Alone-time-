package com.example.data

import android.content.Context
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.appLockDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_lock_prefs")

data class AppLockConfig(
    val isLoaded: Boolean = false,
    val enabled: Boolean = false,
    val biometricEnabled: Boolean = false,
    val hasPin: Boolean = false
)

/**
 * Device-local optional App Lock store backed by DataStore Preferences.
 * PINs are never stored in plaintext; only a salted hash is persisted.
 */
class AppLockManager(private val context: Context) {

    private val keyEnabled = booleanPreferencesKey("lock_enabled")
    private val keyBiometric = booleanPreferencesKey("lock_biometric")
    private val keySalt = stringPreferencesKey("lock_pin_salt")
    private val keyHash = stringPreferencesKey("lock_pin_hash")

    val configFlow: Flow<AppLockConfig> = context.appLockDataStore.data.map { prefs ->
        val enabled = prefs[keyEnabled] ?: false
        val bio = prefs[keyBiometric] ?: false
        val hash = prefs[keyHash].orEmpty()
        AppLockConfig(
            isLoaded = true,
            enabled = enabled && hash.isNotBlank(),
            biometricEnabled = bio,
            hasPin = hash.isNotBlank()
        )
    }

    fun isBiometricAvailable(): Boolean {
        val manager = BiometricManager.from(context)
        val result = manager.canAuthenticate(BIOMETRIC_STRONG or BIOMETRIC_WEAK)
        return result == BiometricManager.BIOMETRIC_SUCCESS
    }

    suspend fun enableOrUpdatePin(pin: String, biometricEnabled: Boolean) {
        require(pin.length == 4 && pin.all { it.isDigit() }) { "4 अंकों का PIN दर्ज करें" }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = hashPin(pin, salt)
        val allowBio = biometricEnabled && isBiometricAvailable()

        context.appLockDataStore.edit { prefs ->
            prefs[keySalt] = saltB64
            prefs[keyHash] = hashB64
            prefs[keyBiometric] = allowBio
            prefs[keyEnabled] = true
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        val allowBio = enabled && isBiometricAvailable()
        context.appLockDataStore.edit { prefs ->
            prefs[keyBiometric] = allowBio
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val prefs = context.appLockDataStore.data.first()
        val saltB64 = prefs[keySalt].orEmpty()
        val expectedHashB64 = prefs[keyHash].orEmpty()
        if (saltB64.isBlank() || expectedHashB64.isBlank()) return false

        val salt = Base64.decode(saltB64, Base64.NO_WRAP)
        val expected = Base64.decode(expectedHashB64, Base64.NO_WRAP)
        val actual = Base64.decode(hashPin(pin, salt), Base64.NO_WRAP)
        return MessageDigest.isEqual(expected, actual)
    }

    suspend fun disableLock() {
        context.appLockDataStore.edit { prefs ->
            prefs[keyEnabled] = false
            prefs[keyBiometric] = false
            prefs.remove(keySalt)
            prefs.remove(keyHash)
        }
    }

    private fun hashPin(pin: String, salt: ByteArray): String {
        return try {
            val spec = PBEKeySpec(pin.toCharArray(), salt, 12000, 256)
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            Base64.encodeToString(factory.generateSecret(spec).encoded, Base64.NO_WRAP)
        } catch (_: Exception) {
            val md = MessageDigest.getInstance("SHA-256")
            md.update(salt)
            Base64.encodeToString(md.digest(pin.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
        }
    }
}
