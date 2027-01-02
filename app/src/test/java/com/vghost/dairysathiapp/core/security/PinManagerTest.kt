package com.vghost.dairysathiapp.core.security

import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

@RunWith(RobolectricTestRunner::class)
class PinManagerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Before
    fun setupTink() {
        AeadConfig.register()
    }

    private class InMemoryAead : SecurePrefsAead {
        private var aead: Aead = newAead()

        private fun newAead(): Aead =
            KeysetHandle.generateNew(KeyTemplates.get("AES256_GCM"))
                .getPrimitive(RegistryConfiguration.get(), Aead::class.java)

        override fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray =
            aead.encrypt(plaintext, associatedData)

        override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray =
            aead.decrypt(ciphertext, associatedData)

        override fun resetKeyset() {
            aead = newAead()
        }
    }

    private fun withPinManager(
        initialNowMs: Long = 1_000_000L,
        block: suspend (PinManager, SecurePrefsStore, AtomicLong) -> Unit,
    ) = runBlocking {
        val job = SupervisorJob()
        val scope = CoroutineScope(job + Dispatchers.IO)
        val file = File(tempFolder.root, "pin_prefs_${System.nanoTime()}.pb")
        val clock = AtomicLong(initialNowMs)
        val store = SecurePrefsStore(
            dataFile = file,
            aead = InMemoryAead(),
            scope = scope,
        )
        val manager = PinManager(
            securePrefsStore = store,
            clockMs = { clock.get() },
            secureRandom = SecureRandom(),
            defaultDispatcher = Dispatchers.Default,
            iterations = PinManager.DEFAULT_PBKDF2_ITERATIONS,
        )
        try {
            block(manager, store, clock)
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun `salt and hash are unique when setting same PIN via resetPin`() = withPinManager { manager, store, _ ->
        assertEquals(PinSetResult.Success, manager.setPin("4829"))
        val first = store.readSnapshot()
        assertNotEquals(null, first.pinSalt)
        assertNotEquals(null, first.pinHash)

        assertEquals(PinResetResult.Success, manager.resetPin("4829") { true })
        val second = store.readSnapshot()
        assertNotEquals(first.pinSalt, second.pinSalt)
        assertNotEquals(first.pinHash, second.pinHash)
    }

    @Test
    fun `valid PIN unlocks and wrong PIN decrements remaining attempts`() = withPinManager { manager, _, _ ->
        assertEquals(PinSetResult.Success, manager.setPin("1234"))
        assertEquals(PinVerifyResult.WrongPin(remainingAttempts = 4), manager.verifyPin("0000"))
        assertEquals(PinVerifyResult.Unlocked, manager.verifyPin("1234"))
    }

    @Test
    fun `invalid PIN formats are rejected without consuming attempts`() = withPinManager { manager, store, _ ->
        val badPins = listOf("", "123", "12345", "abcd", "१२३४", "૧૨૩૪")
        badPins.forEach { bad ->
            assertEquals(PinSetResult.InvalidPinFormat, manager.setPin(bad))
        }
        assertFalse(manager.isPinConfigured())

        assertEquals(PinSetResult.Success, manager.setPin("5678"))
        badPins.forEach { bad ->
            assertEquals(PinVerifyResult.InvalidPinFormat, manager.verifyPin(bad))
        }
        assertEquals(0, store.readSnapshot().pinFailedAttempts)
    }

    @Test
    fun `setPin is first-time setup only and rejects when already configured`() = withPinManager { manager, store, _ ->
        assertEquals(PinSetResult.Success, manager.setPin("2468"))
        assertEquals(PinVerifyResult.WrongPin(4), manager.verifyPin("1111"))

        assertEquals(PinSetResult.AlreadyConfigured, manager.setPin("9999"))
        assertEquals(1, store.readSnapshot().pinFailedAttempts)
        assertEquals(PinVerifyResult.Unlocked, manager.verifyPin("2468"))
    }

    @Test
    fun `inactivity lock boundary enforces 14m59s unlocked vs 15m00s and 15m01s locked`() = withPinManager { manager, store, clock ->
        assertFalse(manager.shouldRequirePin())
        assertEquals(PinSetResult.Success, manager.setPin("1357"))

        val base = clock.get()
        // 14m59s -> unlocked
        clock.set(base + 899_000L)
        assertFalse(manager.shouldRequirePin())

        // 15m00s -> locked
        clock.set(base + 900_000L)
        assertTrue(manager.shouldRequirePin())

        // 15m01s -> locked
        clock.set(base + 901_000L)
        assertTrue(manager.shouldRequirePin())

        // Backward clock skew -> fail-closed
        clock.set(base - 1_000L)
        assertTrue(manager.shouldRequirePin())

        // Missing lastActiveEpochMs -> fail-closed
        store.setLastActiveEpochMs(0L)
        clock.set(base + 1_000L)
        assertTrue(manager.shouldRequirePin())
    }

    @Test
    fun `recordActivity advances only when configured active and unlocked`() = withPinManager { manager, store, clock ->
        // Unconfigured -> no-op
        manager.recordActivity()
        assertEquals(0L, store.readSnapshot().lastActiveEpochMs)

        val base = clock.get()
        assertEquals(PinSetResult.Success, manager.setPin("2580"))

        // Active & unlocked -> advances
        clock.set(base + 60_000L)
        manager.recordActivity()
        assertEquals(base + 60_000L, store.readSnapshot().lastActiveEpochMs)

        // Already inactive -> no-op (cannot bypass idle gate)
        clock.set(base + 60_000L + PinManager.INACTIVITY_TIMEOUT_MS + 1_000L)
        manager.recordActivity()
        assertEquals(base + 60_000L, store.readSnapshot().lastActiveEpochMs)

        // Locked out -> no-op
        repeat(5) { manager.verifyPin("0000") }
        val lockoutTs = store.readSnapshot().lastActiveEpochMs
        clock.set(clock.get() + 5_000L)
        manager.recordActivity()
        assertEquals(lockoutTs, store.readSnapshot().lastActiveEpochMs)
    }

    @Test
    fun `five failures trigger escalating 30s to 2m to 5m lockout and unlock resets counters`() = withPinManager { manager, store, clock ->
        assertEquals(PinSetResult.Success, manager.setPin("4321"))

        assertEquals(PinVerifyResult.WrongPin(4), manager.verifyPin("0000"))
        assertEquals(PinVerifyResult.WrongPin(3), manager.verifyPin("0000"))
        assertEquals(PinVerifyResult.WrongPin(2), manager.verifyPin("0000"))
        assertEquals(PinVerifyResult.WrongPin(1), manager.verifyPin("0000"))

        // Attempt 5 -> 30s lockout
        val lock1 = manager.verifyPin("0000")
        assertTrue(lock1 is PinVerifyResult.LockedOut)
        assertEquals(30_000L, (lock1 as PinVerifyResult.LockedOut).remainingMs)

        // Active cooldown does NOT increment attempts
        clock.addAndGet(5_000L)
        val stillLocked = manager.verifyPin("4321")
        assertTrue(stillLocked is PinVerifyResult.LockedOut)
        assertEquals(5, store.readSnapshot().pinFailedAttempts)

        // Attempt 6 after 30s -> 2m lockout
        clock.set(lock1.lockoutUntilMs)
        val lock2 = manager.verifyPin("0000")
        assertTrue(lock2 is PinVerifyResult.LockedOut)
        assertEquals(120_000L, (lock2 as PinVerifyResult.LockedOut).remainingMs)
        assertEquals(6, store.readSnapshot().pinFailedAttempts)

        // Attempt 7 after 2m -> 5m lockout
        clock.set(lock2.lockoutUntilMs)
        val lock3 = manager.verifyPin("0000")
        assertTrue(lock3 is PinVerifyResult.LockedOut)
        assertEquals(300_000L, (lock3 as PinVerifyResult.LockedOut).remainingMs)
        assertEquals(7, store.readSnapshot().pinFailedAttempts)

        // Attempt 8 after 5m -> stays capped at 5m lockout
        clock.set(lock3.lockoutUntilMs)
        val lock4 = manager.verifyPin("0000")
        assertTrue(lock4 is PinVerifyResult.LockedOut)
        assertEquals(300_000L, (lock4 as PinVerifyResult.LockedOut).remainingMs)
        assertEquals(8, store.readSnapshot().pinFailedAttempts)

        // Valid PIN after cooldown resets attempts and lockout
        clock.set(lock4.lockoutUntilMs)
        assertEquals(PinVerifyResult.Unlocked, manager.verifyPin("4321"))
        val afterUnlock = store.readSnapshot()
        assertEquals(0, afterUnlock.pinFailedAttempts)
        assertEquals(0L, afterUnlock.pinLockoutUntilMs)
    }

    @Test
    fun `concurrent verifyPin calls serialize without losing failed attempt increments`() = withPinManager { manager, store, _ ->
        assertEquals(PinSetResult.Success, manager.setPin("9876"))

        val results = coroutineScope {
            (1..6).map {
                async(Dispatchers.Default) {
                    manager.verifyPin("0000")
                }
            }.awaitAll()
        }

        assertTrue(results.any { it is PinVerifyResult.LockedOut })
        assertEquals(5, store.readSnapshot().pinFailedAttempts)
    }

    @Test
    fun `backward clock rollback during active lockout clamps remainingMs to MAX_LOCKOUT_MS`() = withPinManager { manager, _, clock ->
        assertEquals(PinSetResult.Success, manager.setPin("1122"))
        repeat(5) { manager.verifyPin("9999") }

        clock.addAndGet(-600_000L) // roll clock backward 10 minutes
        val result = manager.verifyPin("1122")
        assertTrue(result is PinVerifyResult.LockedOut)
        assertTrue((result as PinVerifyResult.LockedOut).remainingMs <= PinManager.MAX_LOCKOUT_MS)
    }

    @Test
    fun `corrupt base64 invalid byte lengths and partial state return CorruptState without incrementing attempts`() = withPinManager { manager, store, _ ->
        // Partial state: pinHash present without pinSalt
        store.setPinCredentials(pinHash = Base64.getEncoder().encodeToString(ByteArray(32)), pinSalt = null)
        assertFalse(manager.isPinConfigured())
        assertTrue(manager.shouldRequirePin())
        assertEquals(PinVerifyResult.CorruptState, manager.verifyPin("1234"))
        assertEquals(0, store.readSnapshot().pinFailedAttempts)

        // Corrupt Base64
        store.setPinCredentials(pinHash = "!!!not-base64!!!", pinSalt = "%%%bad%%%")
        assertEquals(PinVerifyResult.CorruptState, manager.verifyPin("1234"))
        assertEquals(0, store.readSnapshot().pinFailedAttempts)

        // Valid Base64 but wrong lengths (8-byte salt, 16-byte hash)
        store.setPinCredentials(
            pinHash = Base64.getEncoder().encodeToString(ByteArray(16)),
            pinSalt = Base64.getEncoder().encodeToString(ByteArray(8)),
        )
        assertEquals(PinVerifyResult.CorruptState, manager.verifyPin("1234"))
        assertEquals(0, store.readSnapshot().pinFailedAttempts)
    }

    @Test
    fun `disablePin and resetPin enforce ReauthVerifier and short-circuit invalid format`() = withPinManager { manager, store, _ ->
        assertEquals(PinSetResult.Success, manager.setPin("3690"))
        val reauthCalls = AtomicInteger(0)

        // Invalid format in resetPin must NOT invoke reauthVerifier
        val invalidReset = manager.resetPin("12") {
            reauthCalls.incrementAndGet()
            true
        }
        assertEquals(PinResetResult.InvalidPinFormat, invalidReset)
        assertEquals(0, reauthCalls.get())

        // False reauth leaves PIN intact
        assertEquals(PinResetResult.ReauthRequired, manager.disablePin { false })
        assertTrue(manager.isPinConfigured())
        assertEquals(PinResetResult.ReauthRequired, manager.resetPin("7777") { false })
        assertEquals(PinVerifyResult.Unlocked, manager.verifyPin("3690"))

        // Throwing verifier fails closed as ReauthRequired
        assertEquals(PinResetResult.ReauthRequired, manager.disablePin { error("biometric error") })
        assertTrue(manager.isPinConfigured())

        // Valid reauth resets PIN and clears attempts
        assertEquals(PinVerifyResult.WrongPin(4), manager.verifyPin("0000"))
        assertEquals(PinResetResult.Success, manager.resetPin("7777") { true })
        assertEquals(0, store.readSnapshot().pinFailedAttempts)
        assertEquals(PinVerifyResult.Unlocked, manager.verifyPin("7777"))

        // Valid reauth disables PIN cleanly
        assertEquals(PinResetResult.Success, manager.disablePin { true })
        assertFalse(manager.isPinConfigured())
        assertNull(store.readSnapshot().pinHash)
        assertNull(store.readSnapshot().pinSalt)
        assertEquals(0L, store.readSnapshot().lastActiveEpochMs)
    }
}
