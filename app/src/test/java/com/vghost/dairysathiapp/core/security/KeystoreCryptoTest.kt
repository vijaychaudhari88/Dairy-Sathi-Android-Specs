package com.vghost.dairysathiapp.core.security

import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.UserNotAuthenticatedException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.security.InvalidKeyException
import java.security.ProviderException
import java.security.UnrecoverableKeyException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

@RunWith(RobolectricTestRunner::class)
class KeystoreCryptoTest {

    private class FakeKeystoreBackend : KeystoreBackend {
        val keys = linkedMapOf<String, SecretKey>()
        val policies = linkedMapOf<String, KeyPolicy>()
        var nextGetKeyError: Throwable? = null
        var nextCreateKeyError: Throwable? = null
        var createCalls = 0

        override fun getKey(alias: String): SecretKey? {
            nextGetKeyError?.let {
                nextGetKeyError = null
                throw it
            }
            return keys[alias]
        }

        override fun createAesGcmKey(alias: String, policy: KeyPolicy): SecretKey {
            nextCreateKeyError?.let {
                nextCreateKeyError = null
                throw it
            }
            createCalls++
            val generator = KeyGenerator.getInstance("AES")
            generator.init(256)
            val key = generator.generateKey()
            keys[alias] = key
            policies[alias] = policy
            return key
        }

        override fun deleteKey(alias: String) {
            keys.remove(alias)
            policies.remove(alias)
        }

        override fun containsAlias(alias: String): Boolean = keys.containsKey(alias)
    }

    private fun newCrypto(
        backend: FakeKeystoreBackend = FakeKeystoreBackend(),
    ): KeystoreCrypto = KeystoreCrypto(backend = backend)

    @Test
    fun roundTrip_emptyShortAndLargePayloads_succeedAndUseFreshIvs() {
        val crypto = newCrypto()

        val empty = ByteArray(0)
        val encEmpty = crypto.encrypt(KeystoreCrypto.ALIAS_SESSION_STORE, empty)
        assertTrue(encEmpty is KeystoreResult.Success)
        val emptyPayload = (encEmpty as KeystoreResult.Success).value
        assertEquals(KeystoreCrypto.MIN_PAYLOAD_LENGTH_BYTES, emptyPayload.size)
        val decEmpty = crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, emptyPayload)
        assertTrue(decEmpty is KeystoreResult.Success)
        assertArrayEquals(empty, (decEmpty as KeystoreResult.Success).value)

        val shortBytes = "dairy-sathi-secret-token-₹1,50,000".toByteArray(Charsets.UTF_8)
        val enc1 = (crypto.encrypt(KeystoreCrypto.ALIAS_SESSION_STORE, shortBytes) as KeystoreResult.Success).value
        val enc2 = (crypto.encrypt(KeystoreCrypto.ALIAS_SESSION_STORE, shortBytes) as KeystoreResult.Success).value
        assertFalse(enc1.contentEquals(enc2))
        assertFalse(
            enc1.copyOfRange(0, KeystoreCrypto.GCM_IV_LENGTH_BYTES)
                .contentEquals(enc2.copyOfRange(0, KeystoreCrypto.GCM_IV_LENGTH_BYTES)),
        )
        assertArrayEquals(
            shortBytes,
            (crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, enc1) as KeystoreResult.Success).value,
        )
        assertArrayEquals(
            shortBytes,
            (crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, enc2) as KeystoreResult.Success).value,
        )

        val large = ByteArray(64 * 1024) { (it * 31).toByte() }
        val encLarge = (crypto.encrypt(KeystoreCrypto.ALIAS_SQLCIPHER_PASSPHRASE, large) as KeystoreResult.Success).value
        assertArrayEquals(
            large,
            (crypto.decrypt(KeystoreCrypto.ALIAS_SQLCIPHER_PASSPHRASE, encLarge) as KeystoreResult.Success).value,
        )
    }

    @Test
    fun associatedData_matchingDecrypts_mismatchedOrMissingFails_emptyEqualsNull() {
        val crypto = newCrypto()
        val plaintext = "bank-account-1234".toByteArray(Charsets.UTF_8)
        val aad = "insurance_claims.bank_account_number".toByteArray(Charsets.UTF_8)

        val encrypted = (crypto.encrypt(
            KeystoreCrypto.ALIAS_SESSION_STORE,
            plaintext,
            associatedData = aad,
        ) as KeystoreResult.Success).value

        assertArrayEquals(
            plaintext,
            (crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, encrypted, associatedData = aad) as KeystoreResult.Success).value,
        )
        assertTrue(
            crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, encrypted, associatedData = "other".toByteArray())
                is KeystoreResult.Error.TamperedOrCorrupted,
        )
        assertTrue(
            crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, encrypted, associatedData = null)
                is KeystoreResult.Error.TamperedOrCorrupted,
        )

        val encEmptyAad = (crypto.encrypt(
            KeystoreCrypto.ALIAS_SESSION_STORE,
            plaintext,
            associatedData = ByteArray(0),
        ) as KeystoreResult.Success).value
        assertArrayEquals(
            plaintext,
            (crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, encEmptyAad, associatedData = null) as KeystoreResult.Success).value,
        )
    }

    @Test
    fun tamperDetection_flippingIvCiphertextOrTag_returnsTamperedOrCorrupted() {
        val crypto = newCrypto()
        val plaintext = "sensitive-payload-data".toByteArray(Charsets.UTF_8)
        val payload = (crypto.encrypt(KeystoreCrypto.ALIAS_SESSION_STORE, plaintext) as KeystoreResult.Success).value

        val ivTampered = payload.copyOf().apply { this[0] = (this[0].toInt() xor 0x01).toByte() }
        val bodyTampered = payload.copyOf().apply {
            val idx = KeystoreCrypto.GCM_IV_LENGTH_BYTES + 2
            this[idx] = (this[idx].toInt() xor 0x01).toByte()
        }
        val tagTampered = payload.copyOf().apply {
            this[lastIndex] = (this[lastIndex].toInt() xor 0x01).toByte()
        }

        assertTrue(crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, ivTampered) is KeystoreResult.Error.TamperedOrCorrupted)
        assertTrue(crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, bodyTampered) is KeystoreResult.Error.TamperedOrCorrupted)
        assertTrue(crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, tagTampered) is KeystoreResult.Error.TamperedOrCorrupted)
    }

    @Test
    fun invalidInputs_blankAliasAndShortPayload_rejected() {
        val crypto = newCrypto()

        assertTrue(crypto.encrypt("   ", byteArrayOf(1)) is KeystoreResult.Error.InvalidInput)
        assertTrue(crypto.decrypt("", ByteArray(32)) is KeystoreResult.Error.InvalidInput)
        assertTrue(
            crypto.decrypt(
                KeystoreCrypto.ALIAS_SESSION_STORE,
                ByteArray(KeystoreCrypto.MIN_PAYLOAD_LENGTH_BYTES - 1),
            ) is KeystoreResult.Error.InvalidInput,
        )
    }

    @Test
    fun exceptionMapping_userAuthPrecedesInvalidKey_andMissingKeyDoesNotAutoCreate() {
        val backend = FakeKeystoreBackend()
        val crypto = newCrypto(backend)

        val missing = crypto.decrypt(
            KeystoreCrypto.ALIAS_SESSION_STORE,
            ByteArray(KeystoreCrypto.MIN_PAYLOAD_LENGTH_BYTES + 4),
        )
        assertTrue(missing is KeystoreResult.Error.KeyInvalidated)
        assertFalse(crypto.hasKey(KeystoreCrypto.ALIAS_SESSION_STORE))
        assertEquals(0, backend.createCalls)

        val payload = (crypto.encrypt(KeystoreCrypto.ALIAS_SESSION_STORE, "hello".toByteArray()) as KeystoreResult.Success).value

        backend.nextGetKeyError = UserNotAuthenticatedException("auth-needed-secret-detail")
        val authErr = crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, payload)
        assertTrue(authErr is KeystoreResult.Error.UserAuthRequired)
        assertFalse(authErr.toString().contains("auth-needed-secret-detail"))

        backend.nextGetKeyError = KeyPermanentlyInvalidatedException("bio-enrolled")
        assertTrue(crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, payload) is KeystoreResult.Error.KeyInvalidated)

        backend.nextGetKeyError = InvalidKeyException("bad-key")
        assertTrue(crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, payload) is KeystoreResult.Error.KeyInvalidated)

        backend.nextGetKeyError = UnrecoverableKeyException("unrecoverable")
        assertTrue(crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, payload) is KeystoreResult.Error.KeyInvalidated)

        backend.nextGetKeyError = ProviderException("tee-error-secret")
        val providerErr = crypto.encrypt(KeystoreCrypto.ALIAS_SESSION_STORE, "x".toByteArray())
        assertTrue(providerErr is KeystoreResult.Error.CryptoFailure)
        assertFalse(providerErr.toString().contains("tee-error-secret"))

        backend.nextCreateKeyError = IllegalStateException("no-lock-screen-secret")
        val stateErr = crypto.resetKey(KeystoreCrypto.ALIAS_SESSION_STORE)
        assertTrue(stateErr is KeystoreResult.Error.CryptoFailure)
        assertFalse(stateErr.toString().contains("no-lock-screen-secret"))

        assertTrue(crypto.resetKey(KeystoreCrypto.ALIAS_SESSION_STORE) is KeystoreResult.Success)
        val reEncrypted = (crypto.encrypt(KeystoreCrypto.ALIAS_SESSION_STORE, "fresh".toByteArray()) as KeystoreResult.Success).value
        assertArrayEquals(
            "fresh".toByteArray(),
            (crypto.decrypt(KeystoreCrypto.ALIAS_SESSION_STORE, reEncrypted) as KeystoreResult.Success).value,
        )
    }

    @Test
    fun byokPolicyGuard_rejectsUnauthenticatedCreation_unlessExplicitFallback() {
        val backend = FakeKeystoreBackend()
        val crypto = newCrypto(backend)

        val unauthPolicy = KeyPolicy(requireUserAuth = false)
        assertTrue(
            crypto.encrypt(KeystoreCrypto.ALIAS_BYOK_KEY, "AIza-secret".toByteArray(), policy = unauthPolicy)
                is KeystoreResult.Error.InvalidInput,
        )
        assertTrue(
            crypto.resetKey(KeystoreCrypto.ALIAS_BYOK_KEY, policy = unauthPolicy)
                is KeystoreResult.Error.InvalidInput,
        )
        assertTrue(
            crypto.createCipherForAuth(KeystoreCrypto.ALIAS_BYOK_KEY, Cipher.ENCRYPT_MODE, policy = unauthPolicy)
                is KeystoreResult.Error.InvalidInput,
        )
        assertFalse(crypto.hasKey(KeystoreCrypto.ALIAS_BYOK_KEY))

        val fallbackPolicy = KeyPolicy(requireUserAuth = false, allowUnauthenticatedByokFallback = true)
        assertTrue(
            crypto.encrypt(KeystoreCrypto.ALIAS_BYOK_KEY, "AIza-secret".toByteArray(), policy = fallbackPolicy)
                is KeystoreResult.Success,
        )
        assertTrue(crypto.hasKey(KeystoreCrypto.ALIAS_BYOK_KEY))
    }

    @Test
    fun createCipherForAuth_validatesModeAndIv_andSupportsRoundTrip() {
        val crypto = newCrypto()

        assertTrue(
            crypto.createCipherForAuth(
                KeystoreCrypto.ALIAS_BYOK_KEY,
                Cipher.ENCRYPT_MODE,
                iv = ByteArray(KeystoreCrypto.GCM_IV_LENGTH_BYTES),
            ) is KeystoreResult.Error.InvalidInput,
        )
        assertTrue(
            crypto.createCipherForAuth(KeystoreCrypto.ALIAS_BYOK_KEY, Cipher.DECRYPT_MODE, iv = null)
                is KeystoreResult.Error.InvalidInput,
        )
        assertTrue(
            crypto.createCipherForAuth(KeystoreCrypto.ALIAS_BYOK_KEY, Cipher.DECRYPT_MODE, iv = ByteArray(8))
                is KeystoreResult.Error.InvalidInput,
        )
        assertTrue(
            crypto.createCipherForAuth(KeystoreCrypto.ALIAS_BYOK_KEY, Cipher.WRAP_MODE)
                is KeystoreResult.Error.InvalidInput,
        )

        val encCipher = (crypto.createCipherForAuth(KeystoreCrypto.ALIAS_BYOK_KEY, Cipher.ENCRYPT_MODE) as KeystoreResult.Success).value
        val plaintext = "gemini-byok-key".toByteArray(Charsets.UTF_8)
        val ciphertext = encCipher.doFinal(plaintext)
        val packed = KeystoreCrypto.packPayload(encCipher.iv, ciphertext)

        val unpacked = KeystoreCrypto.unpackPayload(packed)
        assertNotNull(unpacked)
        val (iv, body) = unpacked!!
        val decCipher = (crypto.createCipherForAuth(KeystoreCrypto.ALIAS_BYOK_KEY, Cipher.DECRYPT_MODE, iv = iv) as KeystoreResult.Success).value
        assertArrayEquals(plaintext, decCipher.doFinal(body))
        assertNull(KeystoreCrypto.unpackPayload(ByteArray(KeystoreCrypto.MIN_PAYLOAD_LENGTH_BYTES - 1)))
    }

    @Test
    fun lazyAliasIsolation_defaults_andApiLevelGuards() {
        val backend = FakeKeystoreBackend()
        val crypto = newCrypto(backend)

        val aliases = listOf(
            KeystoreCrypto.ALIAS_SESSION_STORE,
            KeystoreCrypto.ALIAS_BYOK_KEY,
            KeystoreCrypto.ALIAS_SQLCIPHER_PASSPHRASE,
        )
        assertTrue(aliases.all { it.isNotBlank() })
        assertEquals(aliases.size, aliases.toSet().size)
        assertNotEquals(KeystoreCrypto.ALIAS_SESSION_STORE, KeystoreCrypto.ALIAS_BYOK_KEY)

        assertFalse(KeystoreCrypto.defaultPolicyFor(KeystoreCrypto.ALIAS_SESSION_STORE).requireUnlockedDevice)
        assertFalse(KeystoreCrypto.defaultPolicyFor(KeystoreCrypto.ALIAS_SQLCIPHER_PASSPHRASE).requireUnlockedDevice)
        assertTrue(KeystoreCrypto.defaultPolicyFor(KeystoreCrypto.ALIAS_BYOK_KEY).requireUserAuth)
        assertTrue(KeystoreCrypto.defaultPolicyFor(KeystoreCrypto.ALIAS_BYOK_KEY).requireUnlockedDevice)

        crypto.encrypt(KeystoreCrypto.ALIAS_SESSION_STORE, "session".toByteArray())
        assertTrue(crypto.hasKey(KeystoreCrypto.ALIAS_SESSION_STORE))
        assertFalse(crypto.hasKey(KeystoreCrypto.ALIAS_BYOK_KEY))
        assertFalse(crypto.hasKey(KeystoreCrypto.ALIAS_SQLCIPHER_PASSPHRASE))

        assertFalse(KeystoreCrypto.shouldApplyUnlockedDeviceRequired(26))
        assertFalse(KeystoreCrypto.shouldApplyUnlockedDeviceRequired(27))
        assertTrue(KeystoreCrypto.shouldApplyUnlockedDeviceRequired(28))
        assertTrue(KeystoreCrypto.shouldApplyUnlockedDeviceRequired(36))

        assertFalse(KeystoreCrypto.shouldUseAuthParametersApi30(29))
        assertTrue(KeystoreCrypto.shouldUseAuthParametersApi30(30))
        assertTrue(KeystoreCrypto.shouldUseAuthParametersApi30(36))
    }

    @Test
    fun deleteKey_removesExistingKeyAndIsIdempotent() {
        val crypto = newCrypto()
        assertTrue(crypto.encrypt(KeystoreCrypto.ALIAS_SESSION_STORE, "v".toByteArray()) is KeystoreResult.Success)
        assertTrue(crypto.hasKey(KeystoreCrypto.ALIAS_SESSION_STORE))
        assertTrue(crypto.deleteKey(KeystoreCrypto.ALIAS_SESSION_STORE))
        assertFalse(crypto.hasKey(KeystoreCrypto.ALIAS_SESSION_STORE))
        assertTrue(crypto.deleteKey(KeystoreCrypto.ALIAS_SESSION_STORE))
    }

    @Test
    fun createCipherForAuth_decryptModeOnMissingAlias_returnsKeyInvalidatedWithoutCreatingKey() {
        val backend = FakeKeystoreBackend()
        val crypto = newCrypto(backend)

        val result = crypto.createCipherForAuth(
            alias = KeystoreCrypto.ALIAS_BYOK_KEY,
            mode = Cipher.DECRYPT_MODE,
            iv = ByteArray(KeystoreCrypto.GCM_IV_LENGTH_BYTES),
        )
        assertTrue(result is KeystoreResult.Error.KeyInvalidated)
        assertFalse(crypto.hasKey(KeystoreCrypto.ALIAS_BYOK_KEY))
        assertEquals(0, backend.createCalls)
    }

    @Test
    fun encrypt_keyPermanentlyInvalidated_returnsKeyInvalidated() {
        val backend = FakeKeystoreBackend()
        val crypto = newCrypto(backend)

        backend.nextGetKeyError = KeyPermanentlyInvalidatedException("bio-changed")
        val result = crypto.encrypt(KeystoreCrypto.ALIAS_SESSION_STORE, "secret".toByteArray())
        assertTrue(result is KeystoreResult.Error.KeyInvalidated)
    }

    @Test
    fun negativeUserAuthValiditySeconds_rejectedWithInvalidInput() {
        val backend = FakeKeystoreBackend()
        val crypto = newCrypto(backend)
        val badPolicy = KeyPolicy(requireUserAuth = true, userAuthValiditySeconds = -1)

        assertTrue(
            crypto.encrypt(KeystoreCrypto.ALIAS_BYOK_KEY, "k".toByteArray(), policy = badPolicy)
                is KeystoreResult.Error.InvalidInput,
        )
        assertTrue(
            crypto.resetKey(KeystoreCrypto.ALIAS_BYOK_KEY, policy = badPolicy)
                is KeystoreResult.Error.InvalidInput,
        )
        assertTrue(
            crypto.createCipherForAuth(KeystoreCrypto.ALIAS_BYOK_KEY, Cipher.ENCRYPT_MODE, policy = badPolicy)
                is KeystoreResult.Error.InvalidInput,
        )
        assertFalse(crypto.hasKey(KeystoreCrypto.ALIAS_BYOK_KEY))
        assertEquals(0, backend.createCalls)
    }

    @Test
    fun resetKey_createFailure_returnsCryptoFailureAndDocumentsNonAtomicDelete() {
        val backend = FakeKeystoreBackend()
        val crypto = newCrypto(backend)

        assertTrue(crypto.encrypt(KeystoreCrypto.ALIAS_SESSION_STORE, "old".toByteArray()) is KeystoreResult.Success)
        assertTrue(crypto.hasKey(KeystoreCrypto.ALIAS_SESSION_STORE))

        backend.nextCreateKeyError = IllegalArgumentException("unsupported-param")
        val result = crypto.resetKey(KeystoreCrypto.ALIAS_SESSION_STORE)
        assertTrue(result is KeystoreResult.Error.CryptoFailure)
        assertFalse(crypto.hasKey(KeystoreCrypto.ALIAS_SESSION_STORE))
    }
}
