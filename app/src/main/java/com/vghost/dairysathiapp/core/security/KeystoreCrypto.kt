package com.vghost.dairysathiapp.core.security

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.security.keystore.UserNotAuthenticatedException
import java.security.GeneralSecurityException
import java.security.InvalidKeyException
import java.security.KeyStore
import java.security.ProviderException
import java.security.UnrecoverableKeyException
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Typed outcome wrapper for Keystore cryptographic operations.
 * Error subclasses never carry raw exception messages, keys, IVs, ciphertexts, or plaintexts.
 */
sealed interface KeystoreResult<out T> {
    data class Success<T>(val value: T) : KeystoreResult<T>

    sealed interface Error : KeystoreResult<Nothing> {
        data class UserAuthRequired(val alias: String) : Error
        data class KeyInvalidated(val alias: String) : Error
        data class InvalidInput(val reason: String) : Error
        data class TamperedOrCorrupted(val alias: String) : Error
        data class CryptoFailure(val alias: String, val errorType: String) : Error
    }
}

/**
 * Per-alias Android Keystore generation policy.
 *
 * [userAuthValiditySeconds] == 0 enforces per-operation authentication via `CryptoObject`.
 */
data class KeyPolicy(
    val requireUserAuth: Boolean = false,
    val requireUnlockedDevice: Boolean = false,
    val userAuthValiditySeconds: Int = 0,
    val allowUnauthenticatedByokFallback: Boolean = false,
)

internal interface KeystoreBackend {
    fun getKey(alias: String): SecretKey?
    fun createAesGcmKey(alias: String, policy: KeyPolicy): SecretKey
    fun deleteKey(alias: String)
    fun containsAlias(alias: String): Boolean
}

internal class AndroidKeystoreBackend : KeystoreBackend {

    @Volatile
    private var cachedKeyStore: KeyStore? = null

    private fun keyStore(): KeyStore {
        cachedKeyStore?.let { return it }
        return KeyStore.getInstance(ANDROID_KEYSTORE_PROVIDER).apply { load(null) }.also {
            cachedKeyStore = it
        }
    }

    override fun getKey(alias: String): SecretKey? =
        keyStore().getKey(alias, null) as? SecretKey

    override fun createAesGcmKey(alias: String, policy: KeyPolicy): SecretKey {
        val builder = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setKeySize(AES_KEY_SIZE_BITS)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            KeystoreCrypto.shouldApplyUnlockedDeviceRequired(Build.VERSION.SDK_INT)
        ) {
            builder.setUnlockedDeviceRequired(policy.requireUnlockedDevice)
        }

        if (policy.requireUserAuth) {
            builder.setUserAuthenticationRequired(true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                KeystoreCrypto.shouldUseAuthParametersApi30(Build.VERSION.SDK_INT)
            ) {
                builder.setUserAuthenticationParameters(
                    policy.userAuthValiditySeconds,
                    KeyProperties.AUTH_BIOMETRIC_STRONG or KeyProperties.AUTH_DEVICE_CREDENTIAL,
                )
            } else if (policy.userAuthValiditySeconds > 0) {
                @Suppress("DEPRECATION")
                builder.setUserAuthenticationValidityDurationSeconds(policy.userAuthValiditySeconds)
            }
        }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE_PROVIDER)
        generator.init(builder.build())
        return generator.generateKey()
    }

    override fun deleteKey(alias: String) {
        val ks = keyStore()
        if (ks.containsAlias(alias)) {
            ks.deleteEntry(alias)
        }
    }

    override fun containsAlias(alias: String): Boolean = keyStore().containsAlias(alias)

    private companion object {
        const val ANDROID_KEYSTORE_PROVIDER = "AndroidKeyStore"
        const val AES_KEY_SIZE_BITS = 256
    }
}

/**
 * Hardware-backed Android Keystore AES-256-GCM wrapper (Step 019, `SPEC-S019-KEYSTORE`).
 *
 * Wire format: `[12-byte IV][ciphertext || 16-byte GCM tag]` (`>= 28` bytes).
 * Keys are generated lazily per alias; `ALIAS_BYOK_KEY` is guarded against accidental
 * unauthenticated creation and `decrypt()` never silently deletes or regenerates keys.
 */
@Singleton
class KeystoreCrypto internal constructor(
    private val backend: KeystoreBackend,
) {
    private val keyLock = Any()

    @Inject
    constructor() : this(backend = AndroidKeystoreBackend())

    fun encrypt(
        alias: String,
        plaintext: ByteArray,
        associatedData: ByteArray? = null,
        policy: KeyPolicy = defaultPolicyFor(alias),
    ): KeystoreResult<ByteArray> {
        validateAliasAndPolicy(alias, policy)?.let { return it }
        return try {
            val key = synchronized(keyLock) {
                backend.getKey(alias) ?: backend.createAesGcmKey(alias, policy)
            }
            val cipher = Cipher.getInstance(TRANSFORMATION_AES_GCM)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            if (associatedData != null && associatedData.isNotEmpty()) {
                cipher.updateAAD(associatedData)
            }
            val iv = cipher.iv
            if (iv == null || iv.size != GCM_IV_LENGTH_BYTES) {
                return KeystoreResult.Error.CryptoFailure(alias, "InvalidIvLength")
            }
            val ciphertextWithTag = cipher.doFinal(plaintext)
            KeystoreResult.Success(packPayload(iv, ciphertextWithTag))
        } catch (t: Throwable) {
            mapCryptoException(alias, t)
        }
    }

    fun decrypt(
        alias: String,
        payload: ByteArray,
        associatedData: ByteArray? = null,
    ): KeystoreResult<ByteArray> {
        if (alias.isBlank()) {
            return KeystoreResult.Error.InvalidInput("Alias must not be blank")
        }
        val parts = unpackPayload(payload)
            ?: return KeystoreResult.Error.InvalidInput("Payload must be at least $MIN_PAYLOAD_LENGTH_BYTES bytes")
        val (iv, ciphertextWithTag) = parts
        return try {
            val key = synchronized(keyLock) { backend.getKey(alias) }
                ?: return KeystoreResult.Error.KeyInvalidated(alias)
            val cipher = Cipher.getInstance(TRANSFORMATION_AES_GCM)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            if (associatedData != null && associatedData.isNotEmpty()) {
                cipher.updateAAD(associatedData)
            }
            KeystoreResult.Success(cipher.doFinal(ciphertextWithTag))
        } catch (t: Throwable) {
            mapCryptoException(alias, t)
        }
    }

    fun deleteKey(alias: String): Boolean {
        if (alias.isBlank()) return false
        return synchronized(keyLock) {
            try {
                backend.deleteKey(alias)
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun hasKey(alias: String): Boolean {
        if (alias.isBlank()) return false
        return synchronized(keyLock) {
            try {
                backend.containsAlias(alias)
            } catch (_: Exception) {
                false
            }
        }
    }

    /**
     * Deletes [alias] and then creates a fresh key with [policy].
     *
     * Note: NOT atomic — `deleteKey` executes before `createAesGcmKey`, so if creation fails
     * (e.g., no secure lock screen), the previous alias entry is already removed.
     */
    fun resetKey(
        alias: String,
        policy: KeyPolicy = defaultPolicyFor(alias),
    ): KeystoreResult<Unit> {
        validateAliasAndPolicy(alias, policy)?.let { return it }
        return try {
            synchronized(keyLock) {
                backend.deleteKey(alias)
                backend.createAesGcmKey(alias, policy)
            }
            KeystoreResult.Success(Unit)
        } catch (t: Throwable) {
            mapCryptoException(alias, t)
        }
    }

    fun createCipherForAuth(
        alias: String,
        mode: Int,
        iv: ByteArray? = null,
        policy: KeyPolicy = defaultPolicyFor(alias),
    ): KeystoreResult<Cipher> {
        validateAliasAndPolicy(alias, policy)?.let { return it }
        when (mode) {
            Cipher.ENCRYPT_MODE -> {
                if (iv != null) {
                    return KeystoreResult.Error.InvalidInput("IV must be null for ENCRYPT_MODE")
                }
            }
            Cipher.DECRYPT_MODE -> {
                if (iv == null || iv.size != GCM_IV_LENGTH_BYTES) {
                    return KeystoreResult.Error.InvalidInput("IV must be $GCM_IV_LENGTH_BYTES bytes for DECRYPT_MODE")
                }
            }
            else -> return KeystoreResult.Error.InvalidInput("Unsupported cipher mode")
        }
        return try {
            val key = synchronized(keyLock) {
                when (mode) {
                    Cipher.ENCRYPT_MODE -> backend.getKey(alias) ?: backend.createAesGcmKey(alias, policy)
                    else -> backend.getKey(alias)
                }
            } ?: return KeystoreResult.Error.KeyInvalidated(alias)

            val cipher = Cipher.getInstance(TRANSFORMATION_AES_GCM)
            if (mode == Cipher.ENCRYPT_MODE) {
                cipher.init(Cipher.ENCRYPT_MODE, key)
            } else {
                cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            }
            KeystoreResult.Success(cipher)
        } catch (t: Throwable) {
            mapCryptoException(alias, t)
        }
    }

    private fun validateAliasAndPolicy(alias: String, policy: KeyPolicy): KeystoreResult.Error? {
        if (alias.isBlank()) {
            return KeystoreResult.Error.InvalidInput("Alias must not be blank")
        }
        if (policy.userAuthValiditySeconds < 0) {
            return KeystoreResult.Error.InvalidInput("userAuthValiditySeconds must be >= 0")
        }
        if (alias == ALIAS_BYOK_KEY && !policy.requireUserAuth && !policy.allowUnauthenticatedByokFallback) {
            return KeystoreResult.Error.InvalidInput("ALIAS_BYOK_KEY requires user authentication")
        }
        return null
    }

    private fun mapCryptoException(alias: String, t: Throwable): KeystoreResult.Error =
        when (t) {
            // UserNotAuthenticatedException extends InvalidKeyException; MUST be matched first.
            is UserNotAuthenticatedException -> KeystoreResult.Error.UserAuthRequired(alias)
            is KeyPermanentlyInvalidatedException -> KeystoreResult.Error.KeyInvalidated(alias)
            is InvalidKeyException -> KeystoreResult.Error.KeyInvalidated(alias)
            is AEADBadTagException -> KeystoreResult.Error.TamperedOrCorrupted(alias)
            is UnrecoverableKeyException -> KeystoreResult.Error.KeyInvalidated(alias)
            is GeneralSecurityException -> KeystoreResult.Error.CryptoFailure(alias, t.javaClass.simpleName)
            is ProviderException -> KeystoreResult.Error.CryptoFailure(alias, t.javaClass.simpleName)
            is IllegalStateException -> KeystoreResult.Error.CryptoFailure(alias, t.javaClass.simpleName)
            is IllegalArgumentException -> KeystoreResult.Error.CryptoFailure(alias, t.javaClass.simpleName)
            else -> throw t
        }

    companion object {
        const val ALIAS_SESSION_STORE = "dairysathi.session_store.v1"
        const val ALIAS_BYOK_KEY = "dairysathi.byok_key.v1"
        const val ALIAS_SQLCIPHER_PASSPHRASE = "dairysathi.sqlcipher_passphrase.v1"

        const val GCM_IV_LENGTH_BYTES = 12
        const val GCM_TAG_LENGTH_BYTES = 16
        const val GCM_TAG_LENGTH_BITS = 128
        const val MIN_PAYLOAD_LENGTH_BYTES = GCM_IV_LENGTH_BYTES + GCM_TAG_LENGTH_BYTES

        private const val TRANSFORMATION_AES_GCM = "AES/GCM/NoPadding"

        fun defaultPolicyFor(alias: String): KeyPolicy =
            when (alias) {
                ALIAS_BYOK_KEY -> KeyPolicy(
                    requireUserAuth = true,
                    requireUnlockedDevice = true,
                    userAuthValiditySeconds = 0,
                )
                else -> KeyPolicy(
                    requireUserAuth = false,
                    requireUnlockedDevice = false,
                    userAuthValiditySeconds = 0,
                )
            }

        fun packPayload(iv: ByteArray, ciphertextWithTag: ByteArray): ByteArray {
            require(iv.size == GCM_IV_LENGTH_BYTES) { "IV must be $GCM_IV_LENGTH_BYTES bytes" }
            return ByteArray(iv.size + ciphertextWithTag.size).also { out ->
                System.arraycopy(iv, 0, out, 0, iv.size)
                System.arraycopy(ciphertextWithTag, 0, out, iv.size, ciphertextWithTag.size)
            }
        }

        fun unpackPayload(payload: ByteArray): Pair<ByteArray, ByteArray>? {
            if (payload.size < MIN_PAYLOAD_LENGTH_BYTES) return null
            val iv = payload.copyOfRange(0, GCM_IV_LENGTH_BYTES)
            val body = payload.copyOfRange(GCM_IV_LENGTH_BYTES, payload.size)
            return iv to body
        }

        fun shouldApplyUnlockedDeviceRequired(sdkInt: Int): Boolean =
            sdkInt >= Build.VERSION_CODES.P

        fun shouldUseAuthParametersApi30(sdkInt: Int): Boolean =
            sdkInt >= Build.VERSION_CODES.R
    }
}
