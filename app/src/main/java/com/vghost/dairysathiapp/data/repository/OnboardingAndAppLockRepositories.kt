package com.vghost.dairysathiapp.data.repository

import androidx.room.withTransaction
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.UserPreferencesEntity
import com.vghost.dairysathiapp.domain.model.BarnLocale
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlin.math.ceil

class RoomOnboardingRepository(
    private val db: DairySathiDatabase,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    private val farmerDao = db.farmerDao()
    private val prefsDao = db.preferencesDao()

    fun observePreferences(): Flow<UserPreferencesEntity?> = prefsDao.observe()

    suspend fun getPreferences(): UserPreferencesEntity? = prefsDao.get()

    suspend fun getFarmer(farmerId: String): FarmerEntity? = farmerDao.getById(farmerId)

    suspend fun updateLocale(locale: BarnLocale) {
        val current = prefsDao.get() ?: return
        prefsDao.upsert(current.copy(localeCode = locale.tag))
    }

    suspend fun completeOnboarding(
        locale: BarnLocale,
        ownerName: String,
        farmName: String,
        village: String,
        coopName: String
    ): Result<FarmerEntity> = runCatching {
        val trimmedOwner = ownerName.trim()
        require(trimmedOwner.length >= 2) { "Owner name must be at least 2 characters" }
        val resolvedFarmName = farmName.trim().ifBlank { "$trimmedOwner's Farm" }
        val resolvedVillage = village.trim().ifBlank { null }
        val resolvedCoop = coopName.trim().ifBlank { null }
        val now = clockMs()
        val farmerId = "guest_${UUID.randomUUID()}"

        val farmer = FarmerEntity(
            farmerId = farmerId,
            ownerName = trimmedOwner,
            farmName = resolvedFarmName,
            village = resolvedVillage,
            coopName = resolvedCoop,
            createdAt = now,
            updatedAt = now
        )

        db.withTransaction {
            farmerDao.upsert(farmer)
            val existingPrefs = prefsDao.get()
            val updatedPrefs = (existingPrefs ?: UserPreferencesEntity(activeFarmerId = farmerId)).copy(
                prefId = 1,
                activeFarmerId = farmerId,
                localeCode = locale.tag,
                onboardingCompleted = true
            )
            prefsDao.upsert(updatedPrefs)
        }
        farmer
    }
}

sealed interface AppLockVerifyResult {
    data object Unlocked : AppLockVerifyResult
    data class WrongPin(val remainingAttempts: Int) : AppLockVerifyResult
    data class LockedOut(val remainingSec: Long) : AppLockVerifyResult
    data object Unavailable : AppLockVerifyResult
}

class RoomAppLockRepository(
    private val db: DairySathiDatabase,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    private val prefsDao = db.preferencesDao()

    fun observePreferences(): Flow<UserPreferencesEntity?> = prefsDao.observe()

    suspend fun getPreferences(): UserPreferencesEntity? = prefsDao.get()

    suspend fun configurePin(pin: String): Result<Unit> = runCatching {
        require(pin.length == PIN_LENGTH && pin.all { it.isDigit() }) {
            "PIN must be exactly 4 digits"
        }
        val prefs = prefsDao.get() ?: error("User preferences not initialized")
        val salt = generateSaltBase64()
        val hash = hashPin(pin, salt)
        prefsDao.upsert(
            prefs.copy(
                pinHash = hash,
                pinSalt = salt,
                failedPinAttempts = 0,
                lockoutUntilEpochMs = null,
                isLocked = false,
                lastBackgroundedEpochMs = null
            )
        )
    }

    suspend fun setBiometricEnabled(enabled: Boolean): Result<Unit> = runCatching {
        val prefs = prefsDao.get() ?: error("User preferences not initialized")
        if (enabled) {
            require(!prefs.pinHash.isNullOrBlank() && !prefs.pinSalt.isNullOrBlank()) {
                "Configure a 4-digit PIN before enabling biometric unlock"
            }
        }
        prefsDao.upsert(prefs.copy(biometricEnabled = enabled))
    }

    suspend fun onAppBackgrounded() {
        val prefs = prefsDao.get() ?: return
        if (prefs.pinHash.isNullOrBlank()) return
        prefsDao.upsert(prefs.copy(lastBackgroundedEpochMs = clockMs()))
    }

    suspend fun onAppForegrounded() {
        val prefs = prefsDao.get() ?: return
        if (prefs.pinHash.isNullOrBlank()) return
        if (prefs.isLocked) return
        val lastBg = prefs.lastBackgroundedEpochMs ?: return
        val elapsedMs = clockMs() - lastBg
        val timeoutMs = prefs.autoLockMinutes.coerceAtLeast(1) * 60_000L
        if (elapsedMs >= timeoutMs) {
            prefsDao.upsert(prefs.copy(isLocked = true))
        }
    }

    suspend fun verifyPin(pin: String): AppLockVerifyResult {
        val prefs = prefsDao.get() ?: return AppLockVerifyResult.Unavailable
        val expectedHash = prefs.pinHash ?: return AppLockVerifyResult.Unavailable
        val salt = prefs.pinSalt ?: return AppLockVerifyResult.Unavailable
        val now = clockMs()
        val lockoutRemaining = remainingLockoutSec(prefs.lockoutUntilEpochMs, now)
        if (lockoutRemaining > 0L) {
            return AppLockVerifyResult.LockedOut(lockoutRemaining)
        }

        val candidateHash = hashPin(pin, salt)
        if (MessageDigest.isEqual(candidateHash.toByteArray(), expectedHash.toByteArray())) {
            prefsDao.upsert(
                prefs.copy(
                    isLocked = false,
                    failedPinAttempts = 0,
                    lockoutUntilEpochMs = null,
                    lastBackgroundedEpochMs = null
                )
            )
            return AppLockVerifyResult.Unlocked
        }

        val nextAttempts = prefs.failedPinAttempts + 1
        return if (nextAttempts >= MAX_FAILED_ATTEMPTS) {
            prefsDao.upsert(
                prefs.copy(
                    isLocked = true,
                    failedPinAttempts = MAX_FAILED_ATTEMPTS,
                    lockoutUntilEpochMs = now + LOCKOUT_DURATION_MS
                )
            )
            AppLockVerifyResult.LockedOut(LOCKOUT_DURATION_MS / 1000L)
        } else {
            prefsDao.upsert(
                prefs.copy(
                    isLocked = true,
                    failedPinAttempts = nextAttempts
                )
            )
            AppLockVerifyResult.WrongPin(MAX_FAILED_ATTEMPTS - nextAttempts)
        }
    }

    suspend fun unlockWithBiometric(): AppLockVerifyResult {
        val prefs = prefsDao.get() ?: return AppLockVerifyResult.Unavailable
        if (prefs.pinHash.isNullOrBlank() || !prefs.biometricEnabled) {
            return AppLockVerifyResult.Unavailable
        }
        val now = clockMs()
        val lockoutRemaining = remainingLockoutSec(prefs.lockoutUntilEpochMs, now)
        if (lockoutRemaining > 0L) {
            return AppLockVerifyResult.LockedOut(lockoutRemaining)
        }
        prefsDao.upsert(
            prefs.copy(
                isLocked = false,
                failedPinAttempts = 0,
                lockoutUntilEpochMs = null,
                lastBackgroundedEpochMs = null
            )
        )
        return AppLockVerifyResult.Unlocked
    }

    fun remainingLockoutSec(lockoutUntilEpochMs: Long?, nowMs: Long = clockMs()): Long {
        if (lockoutUntilEpochMs == null || lockoutUntilEpochMs <= nowMs) return 0L
        return ceil((lockoutUntilEpochMs - nowMs) / 1000.0).toLong().coerceAtLeast(1L)
    }

    private fun generateSaltBase64(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    private fun hashPin(pin: String, saltBase64: String): String {
        val salt = Base64.getDecoder().decode(saltBase64)
        val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val encoded = factory.generateSecret(spec).encoded
        return Base64.getEncoder().encodeToString(encoded)
    }

    companion object {
        const val PIN_LENGTH = 4
        const val MAX_FAILED_ATTEMPTS = 5
        const val LOCKOUT_DURATION_MS = 30_000L
        private const val PBKDF2_ITERATIONS = 12_000
    }
}
