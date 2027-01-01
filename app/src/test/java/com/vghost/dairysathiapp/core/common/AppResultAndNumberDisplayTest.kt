package com.vghost.dairysathiapp.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class AppResultAndNumberDisplayTest {

    @Test
    fun safeDisplayNumber_nonFiniteAndNullReturnPlaceholder() {
        assertEquals("--", MISSING_NUMBER_PLACEHOLDER)
        assertEquals(MISSING_NUMBER_PLACEHOLDER, safeDisplayNumber(null))
        assertEquals(MISSING_NUMBER_PLACEHOLDER, safeDisplayNumber(Double.NaN))
        assertEquals(MISSING_NUMBER_PLACEHOLDER, safeDisplayNumber(Double.POSITIVE_INFINITY))
        assertEquals(MISSING_NUMBER_PLACEHOLDER, safeDisplayNumber(Double.NEGATIVE_INFINITY))
    }

    @Test
    fun safeDisplayNumber_roundingAndDecimalBounds() {
        // Default decimals = 2 and trailing zero padding
        assertEquals("12.34", safeDisplayNumber(12.34))
        assertEquals("1.50", safeDisplayNumber(1.5, 2))
        assertEquals("0.00", safeDisplayNumber(0.0, 2))

        // Exact binary64 midpoint ties distinguishing HALF_UP from HALF_EVEN
        assertEquals("1", safeDisplayNumber(0.5, 0))
        assertEquals("3", safeDisplayNumber(2.5, 0))
        assertEquals("0.13", safeDisplayNumber(0.125, 2))

        // Decimal HALF_UP midpoint formatting via java.util.Formatter on JDK 21
        assertEquals("12.35", safeDisplayNumber(12.345, 2))
        assertEquals("1.01", safeDisplayNumber(1.005, 2))

        // Zero and clamped decimals
        assertEquals("13", safeDisplayNumber(12.6, 0))
        assertEquals("-2", safeDisplayNumber(-1.6, 0))
        assertEquals("13", safeDisplayNumber(12.6, -1))
        assertEquals("1.5000000000", safeDisplayNumber(1.5, 99))
    }

    @Test
    fun safeDisplayNumber_normalizesNegativeZero() {
        assertEquals("0.00", safeDisplayNumber(-0.0, 2))
        assertEquals("0", safeDisplayNumber(-0.0, 0))
        assertEquals("0.00", safeDisplayNumber(-0.001, 2))
        assertEquals("0", safeDisplayNumber(-0.1, 0))
        assertEquals("-1.23", safeDisplayNumber(-1.23, 2))
    }

    @Test
    fun safeDisplayNumber_localeIndependentAsciiDigitsAndDot() {
        // Mutates process-global Locale.getDefault(): safe under single-threaded JUnit 4 only.
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            assertEquals("12.34", safeDisplayNumber(12.34, 2))

            Locale.setDefault(Locale.forLanguageTag("hi-IN-u-nu-deva"))
            assertEquals("12.34", safeDisplayNumber(12.34, 2))
        } finally {
            Locale.setDefault(previous)
        }
    }

    @Test
    fun appResult_combinatorsCovarianceAndNullableValue() {
        val success: AppResult<Int> = AppResult.Success(10)
        val failure: AppResult<Int> = AppResult.Failure(AppError.Validation(field = "fat"))

        // Covariance
        val anyResult: AppResult<Any> = AppResult.Success("ok")
        assertEquals("ok", anyResult.getOrNull())

        // Nullable Success vs Failure
        val nullableSuccess: AppResult<String?> = AppResult.Success(null)
        assertNull(nullableSuccess.getOrNull())
        assertNull(nullableSuccess.errorOrNull())

        // map & flatMap
        assertEquals(AppResult.Success(20), success.map { it * 2 })
        assertEquals(AppResult.Success("10"), success.flatMap { AppResult.Success(it.toString()) })
        var mapRan = false
        var flatMapRan = false
        assertSame(failure, failure.map { mapRan = true; it * 2 })
        assertSame(failure, failure.flatMap { flatMapRan = true; AppResult.Success(it.toString()) })
        assertFalse(mapRan)
        assertFalse(flatMapRan)

        // getOrNull & errorOrNull
        assertEquals(10, success.getOrNull())
        assertNull(success.errorOrNull())
        assertNull(failure.getOrNull())
        assertEquals(AppError.Validation(field = "fat"), failure.errorOrNull())

        // onSuccess & onFailure short-circuit and preserve instance identity
        var onSuccessRanForSuccess = false
        var onFailureRanForSuccess = false
        assertSame(success, success.onSuccess { onSuccessRanForSuccess = true })
        assertSame(success, success.onFailure { onFailureRanForSuccess = true })
        assertTrue(onSuccessRanForSuccess)
        assertFalse(onFailureRanForSuccess)

        var onSuccessRanForFailure = false
        var onFailureRanForFailure = false
        assertSame(failure, failure.onSuccess { onSuccessRanForFailure = true })
        assertSame(failure, failure.onFailure { onFailureRanForFailure = true })
        assertFalse(onSuccessRanForFailure)
        assertTrue(onFailureRanForFailure)
    }

    @Test
    fun appError_exhaustiveWhenCoversAllTenSubtypes() {
        val errors: List<AppError> = listOf(
            AppError.Validation(field = "tag"),
            AppError.BiologicalBlock(ruleCode = "WITHDRAWAL_ACTIVE"),
            AppError.DuplicateFound(entityType = "animal", existingId = "abc"),
            AppError.Network(httpCode = 500, isOffline = false),
            AppError.QuotaExceeded(retryAfterSeconds = 60L),
            AppError.CircuitBreakerError(retryAfterSeconds = 30L),
            AppError.AuthRequired(),
            AppError.StorageFull(requiredBytes = 1024L),
            AppError.Encryption(),
            AppError.Migration(fromVersion = 4, toVersion = 5),
        )

        val labels = errors.map(::errorLabel)
        assertEquals(
            listOf(
                "validation",
                "biological_block",
                "duplicate_found",
                "network",
                "quota_exceeded",
                "circuit_breaker",
                "auth_required",
                "storage_full",
                "encryption",
                "migration",
            ),
            labels,
        )
    }

    private fun errorLabel(error: AppError): String = when (error) {
        is AppError.Validation -> "validation"
        is AppError.BiologicalBlock -> "biological_block"
        is AppError.DuplicateFound -> "duplicate_found"
        is AppError.Network -> "network"
        is AppError.QuotaExceeded -> "quota_exceeded"
        is AppError.CircuitBreakerError -> "circuit_breaker"
        is AppError.AuthRequired -> "auth_required"
        is AppError.StorageFull -> "storage_full"
        is AppError.Encryption -> "encryption"
        is AppError.Migration -> "migration"
    }
}
