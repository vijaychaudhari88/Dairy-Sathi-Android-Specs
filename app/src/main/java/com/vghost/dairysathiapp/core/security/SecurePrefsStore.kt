package com.vghost.dairysathiapp.core.security

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.ProviderException
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Strongly typed schema for Step 020 encrypted preferences.
 * Stored as whole-file Tink AES-256-GCM ciphertext inside Jetpack DataStore 1.3.0.
 */
data class SecurePrefsData(
    val deviceId: String? = null,
    val authTokenLastRefreshEpochMs: Long = 0L,
    val lastActiveEpochMs: Long = 0L,
    val pinHash: String? = null,
    val pinSalt: String? = null,
    val pinFailedAttempts: Int = 0,
    val pinLockoutUntilMs: Long = 0L,
    val sqlcipherEnabled: Boolean = false,
    val rollingClockOffsetsJson: String = "[]",
)

/**
 * Bounded, privacy-safe event reasons for security recovery counters.
 * Never carries keys, IVs, ciphertexts, plaintexts, PIN material, or raw exception messages.
 */
enum class SecurePrefsEventReason {
    KEYSTORE_ERROR,
    DECRYPT_FAILED,
    CORRUPT_PAYLOAD,
    RECOVERY_RESET,
}

internal interface SecurePrefsAead {
    fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray
    fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray
    fun resetKeyset()
}

internal class TinkAndroidAead(
    private val context: Context,
    private val keysetPrefsName: String = SecurePrefsStore.DEFAULT_KEYSET_PREFS_NAME,
    private val masterKeyAlias: String = SecurePrefsStore.MASTER_KEY_ALIAS,
) : SecurePrefsAead {

    private val keysetLock = Any()
    private val masterKeyUri: String = "$ANDROID_KEYSTORE_SCHEME$masterKeyAlias"
    private var cachedAead: Aead? = null

    private fun getOrCreateAeadLocked(): Aead {
        cachedAead?.let { return it }
        AeadConfig.register()
        val keysetHandle = try {
            AndroidKeysetManager.Builder()
                .withSharedPref(context, KEYSET_PREF_KEY, keysetPrefsName)
                .withKeyTemplate(KeyTemplates.get(AES256_GCM_TEMPLATE))
                .withMasterKeyUri(masterKeyUri)
                .build()
                .keysetHandle
        } catch (e: IOException) {
            throw KeyStoreException("Corrupted keyset preferences", e)
        }
        return keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java).also {
            cachedAead = it
        }
    }

    override fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray =
        synchronized(keysetLock) {
            getOrCreateAeadLocked().encrypt(plaintext, associatedData)
        }

    override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray =
        synchronized(keysetLock) {
            getOrCreateAeadLocked().decrypt(ciphertext, associatedData)
        }

    override fun resetKeyset() {
        synchronized(keysetLock) {
            cachedAead = null
            // Synchronous commit guarantees immediate regeneration never reads stale keyset bytes.
            context.getSharedPreferences(keysetPrefsName, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .commit()
            try {
                val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE_PROVIDER).apply { load(null) }
                if (keyStore.containsAlias(masterKeyAlias)) {
                    keyStore.deleteEntry(masterKeyAlias)
                }
            } catch (_: GeneralSecurityException) {
                // Best-effort cleanup; next lazy build handles missing/invalidated alias.
            } catch (_: ProviderException) {
                // Some OEM TEE/StrongBox implementations throw unchecked ProviderException.
            } catch (_: IOException) {
                // Best-effort cleanup.
            }
        }
    }

    private companion object {
        const val ANDROID_KEYSTORE_PROVIDER = "AndroidKeyStore"
        const val ANDROID_KEYSTORE_SCHEME = "android-keystore://"
        const val KEYSET_PREF_KEY = "master_keyset"
        const val AES256_GCM_TEMPLATE = "AES256_GCM"
    }
}

internal class SecurePrefsSerializer(
    private val aead: SecurePrefsAead,
    private val associatedData: ByteArray = SecurePrefsStore.associatedData(),
    private val lastFailureReason: AtomicReference<SecurePrefsEventReason?> = AtomicReference(null),
    private val onSecurityEvent: (event: String, reason: SecurePrefsEventReason) -> Unit = { _, _ -> },
) : Serializer<SecurePrefsData> {

    override val defaultValue: SecurePrefsData = SecurePrefsData()

    override suspend fun readFrom(input: InputStream): SecurePrefsData {
        // Clear any prior failure reason before reading so direct calls never leave stale state.
        lastFailureReason.set(null)
        // DataStore owns the stream; never close input here.
        val ciphertext = input.readBytes()
        if (ciphertext.isEmpty()) return defaultValue

        val plaintextBytes = try {
            aead.decrypt(ciphertext, associatedData)
        } catch (_: KeyStoreException) {
            lastFailureReason.set(SecurePrefsEventReason.KEYSTORE_ERROR)
            onSecurityEvent(EVENT_SECURE_PREFS_ERROR, SecurePrefsEventReason.KEYSTORE_ERROR)
            throw CorruptionException(STATIC_CORRUPT_CRYPTO_MESSAGE)
        } catch (_: GeneralSecurityException) {
            lastFailureReason.set(SecurePrefsEventReason.DECRYPT_FAILED)
            onSecurityEvent(EVENT_SECURE_PREFS_ERROR, SecurePrefsEventReason.DECRYPT_FAILED)
            throw CorruptionException(STATIC_CORRUPT_CRYPTO_MESSAGE)
        }

        return try {
            val json = JSONObject(plaintextBytes.toString(Charsets.UTF_8))
            SecurePrefsData(
                deviceId = json.optNullableString(KEY_DEVICE_ID),
                authTokenLastRefreshEpochMs = json.optLong(KEY_AUTH_TOKEN_LAST_REFRESH, 0L),
                lastActiveEpochMs = json.optLong(KEY_LAST_ACTIVE_EPOCH_MS, 0L),
                pinHash = json.optNullableString(KEY_PIN_HASH),
                pinSalt = json.optNullableString(KEY_PIN_SALT),
                pinFailedAttempts = json.optInt(KEY_PIN_FAILED_ATTEMPTS, 0),
                pinLockoutUntilMs = json.optLong(KEY_PIN_LOCKOUT_UNTIL_MS, 0L),
                sqlcipherEnabled = json.optBoolean(KEY_SQLCIPHER_ENABLED, false),
                rollingClockOffsetsJson = json.optNullableString(KEY_ROLLING_CLOCK_OFFSETS_JSON) ?: "[]",
            )
        } catch (_: JSONException) {
            lastFailureReason.set(SecurePrefsEventReason.CORRUPT_PAYLOAD)
            onSecurityEvent(EVENT_SECURE_PREFS_ERROR, SecurePrefsEventReason.CORRUPT_PAYLOAD)
            throw CorruptionException(STATIC_CORRUPT_PAYLOAD_MESSAGE)
        } catch (_: IllegalArgumentException) {
            lastFailureReason.set(SecurePrefsEventReason.CORRUPT_PAYLOAD)
            onSecurityEvent(EVENT_SECURE_PREFS_ERROR, SecurePrefsEventReason.CORRUPT_PAYLOAD)
            throw CorruptionException(STATIC_CORRUPT_PAYLOAD_MESSAGE)
        }
    }

    override suspend fun writeTo(t: SecurePrefsData, output: OutputStream) {
        // DataStore owns the stream; never close output here.
        val plaintext = JSONObject().apply {
            put(KEY_DEVICE_ID, t.deviceId ?: JSONObject.NULL)
            put(KEY_AUTH_TOKEN_LAST_REFRESH, t.authTokenLastRefreshEpochMs)
            put(KEY_LAST_ACTIVE_EPOCH_MS, t.lastActiveEpochMs)
            put(KEY_PIN_HASH, t.pinHash ?: JSONObject.NULL)
            put(KEY_PIN_SALT, t.pinSalt ?: JSONObject.NULL)
            put(KEY_PIN_FAILED_ATTEMPTS, t.pinFailedAttempts)
            put(KEY_PIN_LOCKOUT_UNTIL_MS, t.pinLockoutUntilMs)
            put(KEY_SQLCIPHER_ENABLED, t.sqlcipherEnabled)
            put(KEY_ROLLING_CLOCK_OFFSETS_JSON, t.rollingClockOffsetsJson)
        }.toString().toByteArray(Charsets.UTF_8)

        val ciphertext = encryptWithSingleRetry(plaintext)
        // Write only after encrypt succeeds so prior DataStore file stays intact on failure.
        output.write(ciphertext)
    }

    private fun encryptWithSingleRetry(plaintext: ByteArray): ByteArray {
        return try {
            aead.encrypt(plaintext, associatedData)
        } catch (_: GeneralSecurityException) {
            aead.resetKeyset()
            onSecurityEvent(EVENT_SECURE_PREFS_RECOVERY, SecurePrefsEventReason.RECOVERY_RESET)
            aead.encrypt(plaintext, associatedData)
        }
    }

    private fun JSONObject.optNullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else getString(key)

    internal companion object {
        const val KEY_DEVICE_ID = "device_id"
        const val KEY_AUTH_TOKEN_LAST_REFRESH = "auth_token_last_refresh"
        const val KEY_LAST_ACTIVE_EPOCH_MS = "last_active_epoch_ms"
        const val KEY_PIN_HASH = "pin_hash"
        const val KEY_PIN_SALT = "pin_salt"
        const val KEY_PIN_FAILED_ATTEMPTS = "pin_failed_attempts"
        const val KEY_PIN_LOCKOUT_UNTIL_MS = "pin_lockout_until_ms"
        const val KEY_SQLCIPHER_ENABLED = "sqlcipher_enabled"
        const val KEY_ROLLING_CLOCK_OFFSETS_JSON = "rolling_clock_offsets_json"

        const val STATIC_CORRUPT_CRYPTO_MESSAGE = "SecurePrefs decryption failed"
        const val STATIC_CORRUPT_PAYLOAD_MESSAGE = "SecurePrefs payload invalid"
        const val EVENT_SECURE_PREFS_ERROR = "secure_prefs_error"
        const val EVENT_SECURE_PREFS_RECOVERY = "secure_prefs_recovery"
    }
}

/**
 * Encrypted Jetpack DataStore 1.3.0 backed by Google Tink 1.24.0 (`AndroidKeysetManager` +
 * dedicated Android Keystore AES-256-GCM master key).
 *
 * Replaces deprecated `EncryptedSharedPreferences` / `security-crypto`.
 * Recovery recreates only the encrypted DataStore/keyset and NEVER touches Room SQLite DB.
 */
@Singleton
class SecurePrefsStore internal constructor(
    private val dataFile: java.io.File,
    private val aead: SecurePrefsAead,
    scope: CoroutineScope,
    private val onSecurityEvent: (event: String, reason: SecurePrefsEventReason) -> Unit = { _, _ -> },
) {

    @Inject
    constructor(@ApplicationContext context: Context) : this(
        dataFile = context.dataStoreFile(DATASTORE_FILE_NAME),
        aead = TinkAndroidAead(context.applicationContext),
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    )

    private val lastFailureReason = AtomicReference<SecurePrefsEventReason?>(null)

    private val serializer = SecurePrefsSerializer(
        aead = aead,
        associatedData = associatedData(),
        lastFailureReason = lastFailureReason,
        onSecurityEvent = onSecurityEvent,
    )

    private val dataStore: DataStore<SecurePrefsData> = DataStoreFactory.create(
        serializer = serializer,
        corruptionHandler = ReplaceFileCorruptionHandler { _ ->
            val reason = lastFailureReason.getAndSet(null)
            if (reason != SecurePrefsEventReason.CORRUPT_PAYLOAD) {
                aead.resetKeyset()
                onSecurityEvent(EVENT_RECOVERY_RESET, SecurePrefsEventReason.RECOVERY_RESET)
            }
            SecurePrefsData()
        },
        scope = scope,
        produceFile = { dataFile },
    )

    val dataFlow: Flow<SecurePrefsData> = dataStore.data

    suspend fun readSnapshot(): SecurePrefsData = dataFlow.first()

    suspend fun update(transform: (SecurePrefsData) -> SecurePrefsData): SecurePrefsData =
        dataStore.updateData(transform)

    suspend fun setDeviceId(deviceId: String?): SecurePrefsData =
        update { it.copy(deviceId = deviceId) }

    suspend fun setAuthTokenLastRefreshEpochMs(epochMs: Long): SecurePrefsData =
        update { it.copy(authTokenLastRefreshEpochMs = epochMs) }

    suspend fun setLastActiveEpochMs(epochMs: Long): SecurePrefsData =
        update { it.copy(lastActiveEpochMs = epochMs) }

    suspend fun setPinCredentials(pinHash: String?, pinSalt: String?): SecurePrefsData =
        update { it.copy(pinHash = pinHash, pinSalt = pinSalt) }

    suspend fun setPinLockoutState(failedAttempts: Int, lockoutUntilMs: Long): SecurePrefsData =
        update { it.copy(pinFailedAttempts = failedAttempts, pinLockoutUntilMs = lockoutUntilMs) }

    suspend fun setSqlcipherEnabled(enabled: Boolean): SecurePrefsData =
        update { it.copy(sqlcipherEnabled = enabled) }

    suspend fun setRollingClockOffsetsJson(json: String): SecurePrefsData =
        update { it.copy(rollingClockOffsetsJson = json) }

    suspend fun clearAll(): SecurePrefsData = update { SecurePrefsData() }

    companion object {
        const val DATASTORE_FILE_NAME = "dairy_sathi_secure_prefs.pb"
        const val DEFAULT_KEYSET_PREFS_NAME = "dairy_sathi_tink_keyset"
        const val MASTER_KEY_ALIAS = "dairysathi.secure_prefs_master.v1"
        private val ASSOCIATED_DATA_BYTES: ByteArray = "dairysathi.secure_prefs.v1".toByteArray(Charsets.UTF_8)

        fun associatedData(): ByteArray = ASSOCIATED_DATA_BYTES.copyOf()

        private const val EVENT_RECOVERY_RESET = "secure_prefs_recovery"
    }
}
