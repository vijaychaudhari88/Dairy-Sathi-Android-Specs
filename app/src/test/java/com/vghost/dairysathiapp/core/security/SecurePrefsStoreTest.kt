package com.vghost.dairysathiapp.core.security

import androidx.datastore.core.CorruptionException
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayInputStream
import java.io.File
import java.security.GeneralSecurityException
import java.security.KeyStoreException

@RunWith(RobolectricTestRunner::class)
class SecurePrefsStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Before
    fun setupTink() {
        AeadConfig.register()
    }

    private fun newSoftwareAead(): Aead {
        val handle = KeysetHandle.generateNew(KeyTemplates.get("AES256_GCM"))
        return handle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    private class FakeSecurePrefsAead(
        initialAead: Aead,
        private val aeadFactory: () -> Aead,
        var failNextDecrypt: Throwable? = null,
        var failEncryptCount: Int = 0,
        var failEncryptThrowable: Throwable = KeyStoreException("simulated keystore failure"),
        private val overrideAad: ByteArray? = null,
    ) : SecurePrefsAead {
        private var currentAead: Aead = initialAead
        var resetCount: Int = 0
            private set

        override fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray {
            if (failEncryptCount > 0) {
                failEncryptCount--
                throw failEncryptThrowable
            }
            return currentAead.encrypt(plaintext, overrideAad ?: associatedData)
        }

        override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray {
            failNextDecrypt?.let { err ->
                failNextDecrypt = null
                throw err
            }
            return currentAead.decrypt(ciphertext, overrideAad ?: associatedData)
        }

        override fun resetKeyset() {
            resetCount++
            currentAead = aeadFactory()
        }
    }

    private fun newScope(): Pair<CoroutineScope, Job> {
        val job = SupervisorJob()
        return CoroutineScope(job + Dispatchers.IO) to job
    }

    private fun newStore(
        file: File,
        aead: SecurePrefsAead,
        scope: CoroutineScope,
        onEvent: (String, SecurePrefsEventReason) -> Unit = { _, _ -> },
    ): SecurePrefsStore = SecurePrefsStore(
        dataFile = file,
        aead = aead,
        scope = scope,
        onSecurityEvent = onEvent,
    )

    @Test
    fun `new empty store returns default values`() = runBlocking {
        val file = tempFolder.newFile("empty_prefs.pb").apply { delete() }
        val (scope, job) = newScope()
        try {
            val aead = FakeSecurePrefsAead(newSoftwareAead(), ::newSoftwareAead)
            val store = newStore(file, aead, scope)
            val data = store.readSnapshot()
            assertNull(data.deviceId)
            assertEquals(0L, data.authTokenLastRefreshEpochMs)
            assertEquals(0L, data.lastActiveEpochMs)
            assertNull(data.pinHash)
            assertNull(data.pinSalt)
            assertEquals(0, data.pinFailedAttempts)
            assertEquals(0L, data.pinLockoutUntilMs)
            assertFalse(data.sqlcipherEnabled)
            assertEquals("[]", data.rollingClockOffsetsJson)
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun `stored values and json keys are encrypted ciphertext on disk`() = runBlocking {
        val file = File(tempFolder.root, "ciphertext_prefs.pb")
        val (scope, job) = newScope()
        try {
            val aead = FakeSecurePrefsAead(newSoftwareAead(), ::newSoftwareAead)
            val store = newStore(file, aead, scope)

            store.update {
                SecurePrefsData(
                    deviceId = "dev-sentinel-123",
                    authTokenLastRefreshEpochMs = 1735700000123L,
                    lastActiveEpochMs = 1735700009999L,
                    pinHash = "hash-sentinel-xyz",
                    pinSalt = "salt-sentinel-abc",
                    pinFailedAttempts = 3,
                    pinLockoutUntilMs = 1735700060000L,
                    sqlcipherEnabled = true,
                    rollingClockOffsetsJson = "[120,-45]",
                )
            }

            assertTrue(file.exists() && file.length() > 0L)
            val rawText = file.readBytes().toString(Charsets.ISO_8859_1)
            val forbiddenPlaintexts = listOf(
                "dev-sentinel-123",
                "1735700000123",
                "1735700009999",
                "hash-sentinel-xyz",
                "salt-sentinel-abc",
                "1735700060000",
                "[120,-45]",
                "device_id",
                "auth_token_last_refresh",
                "last_active_epoch_ms",
                "pin_hash",
                "pin_salt",
                "pin_failed_attempts",
                "pin_lockout_until_ms",
                "sqlcipher_enabled",
                "rolling_clock_offsets_json",
            )
            forbiddenPlaintexts.forEach { token ->
                assertFalse("Plaintext token leaked to disk: $token", rawText.contains(token))
            }
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun `all 9 keys and explicit nulls round trip across fresh store instance`() = runBlocking {
        val file = File(tempFolder.root, "roundtrip_prefs.pb")
        val sharedAead = FakeSecurePrefsAead(newSoftwareAead(), ::newSoftwareAead)

        val (scope1, job1) = newScope()
        try {
            val store1 = newStore(file, sharedAead, scope1)
            store1.setDeviceId("device-alpha")
            store1.setAuthTokenLastRefreshEpochMs(1001L)
            store1.setLastActiveEpochMs(2002L)
            store1.setPinCredentials("pin-hash-1", "pin-salt-1")
            store1.setPinLockoutState(failedAttempts = 2, lockoutUntilMs = 3003L)
            store1.setSqlcipherEnabled(true)
            store1.setRollingClockOffsetsJson("[10,-20,30]")
        } finally {
            job1.cancelAndJoin()
        }

        val (scope2, job2) = newScope()
        try {
            val store2 = newStore(file, sharedAead, scope2)
            val loaded = store2.dataFlow.first()
            assertEquals("device-alpha", loaded.deviceId)
            assertEquals(1001L, loaded.authTokenLastRefreshEpochMs)
            assertEquals(2002L, loaded.lastActiveEpochMs)
            assertEquals("pin-hash-1", loaded.pinHash)
            assertEquals("pin-salt-1", loaded.pinSalt)
            assertEquals(2, loaded.pinFailedAttempts)
            assertEquals(3003L, loaded.pinLockoutUntilMs)
            assertTrue(loaded.sqlcipherEnabled)
            assertEquals("[10,-20,30]", loaded.rollingClockOffsetsJson)

            // Verify JSON nulls stay Kotlin null (never literal "null")
            store2.setDeviceId(null)
            store2.setPinCredentials(null, null)
        } finally {
            job2.cancelAndJoin()
        }

        val (scope3, job3) = newScope()
        try {
            val store3 = newStore(file, sharedAead, scope3)
            val afterNull = store3.readSnapshot()
            assertNull(afterNull.deviceId)
            assertNull(afterNull.pinHash)
            assertNull(afterNull.pinSalt)
            assertEquals("[10,-20,30]", afterNull.rollingClockOffsetsJson)
        } finally {
            job3.cancelAndJoin()
        }
    }

    @Test
    fun `tampered byte triggers keyset reset and safe default recovery`() = runBlocking {
        val file = File(tempFolder.root, "tampered_prefs.pb")
        val aead = FakeSecurePrefsAead(newSoftwareAead(), ::newSoftwareAead)
        val events = mutableListOf<Pair<String, SecurePrefsEventReason>>()

        val (scope1, job1) = newScope()
        try {
            newStore(file, aead, scope1).setDeviceId("secret-dev")
        } finally {
            job1.cancelAndJoin()
        }

        val bytes = file.readBytes()
        bytes[bytes.size / 2] = (bytes[bytes.size / 2].toInt() xor 0xFF).toByte()
        file.writeBytes(bytes)

        val (scope2, job2) = newScope()
        try {
            val recovered = newStore(file, aead, scope2) { e, r -> events.add(e to r) }.readSnapshot()
            assertNull(recovered.deviceId)
            assertEquals(1, aead.resetCount)
            assertTrue(events.any { it.second == SecurePrefsEventReason.RECOVERY_RESET })
        } finally {
            job2.cancelAndJoin()
        }
    }

    @Test
    fun `truncated file triggers safe recovery without crash`() = runBlocking {
        val file = File(tempFolder.root, "truncated_prefs.pb")
        file.writeBytes(byteArrayOf(1, 2, 3, 4, 5))
        val aead = FakeSecurePrefsAead(newSoftwareAead(), ::newSoftwareAead)
        val events = mutableListOf<SecurePrefsEventReason>()

        val (scope, job) = newScope()
        try {
            val recovered = newStore(file, aead, scope) { _, r -> events.add(r) }.readSnapshot()
            assertEquals(SecurePrefsData(), recovered)
            assertEquals(1, aead.resetCount)
            assertTrue(events.contains(SecurePrefsEventReason.RECOVERY_RESET))
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun `valid ciphertext with corrupt json recovers without rotating keyset`() = runBlocking {
        val file = File(tempFolder.root, "corrupt_json_prefs.pb")
        val aead = FakeSecurePrefsAead(newSoftwareAead(), ::newSoftwareAead)
        val events = mutableListOf<SecurePrefsEventReason>()
        file.writeBytes(aead.encrypt("not-json{".toByteArray(Charsets.UTF_8), SecurePrefsStore.associatedData()))

        val (scope, job) = newScope()
        try {
            val recovered = newStore(file, aead, scope) { _, r -> events.add(r) }.readSnapshot()
            assertEquals(SecurePrefsData(), recovered)
            assertEquals(0, aead.resetCount)
            assertTrue(events.contains(SecurePrefsEventReason.CORRUPT_PAYLOAD))
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun `simulated KeyStoreException on decrypt resets keyset and allows subsequent write`() = runBlocking {
        val file = File(tempFolder.root, "ks_error_prefs.pb")
        val aead = FakeSecurePrefsAead(newSoftwareAead(), ::newSoftwareAead)

        val (scope1, job1) = newScope()
        try {
            newStore(file, aead, scope1).setDeviceId("old-device")
        } finally {
            job1.cancelAndJoin()
        }

        aead.failNextDecrypt = KeyStoreException("hardware key lost")
        val (scope2, job2) = newScope()
        try {
            val store2 = newStore(file, aead, scope2)
            assertNull(store2.readSnapshot().deviceId)
            assertEquals(1, aead.resetCount)

            store2.setDeviceId("new-device")
            assertEquals("new-device", store2.readSnapshot().deviceId)
        } finally {
            job2.cancelAndJoin()
        }
    }

    @Test
    fun `writeTo retries once after KeyStoreException and surfaces error if retry fails`() = runBlocking {
        val file = File(tempFolder.root, "write_retry_prefs.pb")
        val aead = FakeSecurePrefsAead(newSoftwareAead(), ::newSoftwareAead)
        val (scope, job) = newScope()
        try {
            val store = newStore(file, aead, scope)
            store.setDeviceId("initial-ok")

            // Fail once -> resets keyset once, retries, succeeds
            aead.failEncryptCount = 1
            store.setDeviceId("after-single-retry")
            assertEquals("after-single-retry", store.readSnapshot().deviceId)
            assertEquals(1, aead.resetCount)

            // Fail twice -> bounded failure surfaced, no infinite loop, prior file intact
            val priorBytes = file.readBytes()
            aead.failEncryptCount = 2
            var threw = false
            try {
                store.setDeviceId("should-fail")
            } catch (_: GeneralSecurityException) {
                threw = true
            }
            assertTrue("Expected bounded GeneralSecurityException on double encrypt failure", threw)
            assertEquals(2, aead.resetCount)
            assertArrayEquals(priorBytes, file.readBytes())
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun `AAD mismatch rejects ciphertext and triggers safe recovery`() = runBlocking {
        val file = File(tempFolder.root, "aad_mismatch_prefs.pb")
        val writerAead = FakeSecurePrefsAead(
            newSoftwareAead(),
            ::newSoftwareAead,
            overrideAad = "wrong-aad".toByteArray(Charsets.UTF_8),
        )
        val (scope1, job1) = newScope()
        try {
            newStore(file, writerAead, scope1).setDeviceId("aad-secret")
        } finally {
            job1.cancelAndJoin()
        }

        val readerAead = FakeSecurePrefsAead(newSoftwareAead(), ::newSoftwareAead)
        val (scope2, job2) = newScope()
        try {
            val recovered = newStore(file, readerAead, scope2).readSnapshot()
            assertNull(recovered.deviceId)
            assertEquals(1, readerAead.resetCount)
        } finally {
            job2.cancelAndJoin()
        }
    }

    @Test
    fun `serializer CorruptionException carries no raw cause and room db sentinel stays untouched`() = runBlocking {
        val dbSentinel = File(tempFolder.root, "dairy_sathi.db")
        val sentinelBytes = "SQLite format 3\u0000sentinel-room-bytes".toByteArray(Charsets.UTF_8)
        dbSentinel.writeBytes(sentinelBytes)

        val aead = FakeSecurePrefsAead(newSoftwareAead(), ::newSoftwareAead)
        aead.failNextDecrypt = KeyStoreException("TOP-SECRET-KEY-MATERIAL-LEAK")
        val serializer = SecurePrefsSerializer(aead)

        var caught: CorruptionException? = null
        try {
            serializer.readFrom(ByteArrayInputStream(byteArrayOf(9, 8, 7, 6)))
        } catch (e: CorruptionException) {
            caught = e
        }
        assertNotNull(caught)
        assertNull("CorruptionException must not wrap raw crypto cause", caught?.cause)
        assertFalse(caught?.message.orEmpty().contains("TOP-SECRET-KEY-MATERIAL-LEAK"))

        val prefsFile = File(tempFolder.root, "room_isolation_prefs.pb")
        prefsFile.writeBytes(byteArrayOf(1, 2, 3))
        val (scope, job) = newScope()
        try {
            val store = newStore(prefsFile, aead, scope)
            assertEquals(SecurePrefsData(), store.readSnapshot())
        } finally {
            job.cancelAndJoin()
        }
        assertArrayEquals(sentinelBytes, dbSentinel.readBytes())
    }
}
