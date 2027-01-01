package com.vghost.dairysathiapp.core.common

/** Typed outcome wrapper for repository and domain contracts (Step 015). */
sealed interface AppResult<out T> {
    data class Success<out T>(val value: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

/**
 * Exhaustive application error hierarchy (Step 015, PRD 8.1, PRD 9.4).
 *
 * UI must map subtypes via localized strings (`ui/i18n/BarnStrings.kt` or string resources);
 * when [messageKey] is `null`, fall back to a generic localized message per subtype.
 * Never display `toString()` or internal keys (`field`, `ruleCode`, `entityType`, `existingId`)
 * directly to farmers. Log raw `Throwable` causes at the repository boundary before mapping here.
 */
sealed interface AppError {
    val messageKey: String?

    data class Validation(
        val field: String? = null,
        override val messageKey: String? = null,
    ) : AppError

    /** Domain safety block (e.g., withdrawal lock, quarantine, male-animal guard); [ruleCode] identifies the invariant. */
    data class BiologicalBlock(
        val ruleCode: String,
        override val messageKey: String? = null,
    ) : AppError

    data class DuplicateFound(
        val entityType: String? = null,
        val existingId: String? = null,
        override val messageKey: String? = null,
    ) : AppError

    /** Transport/HTTP failure. Future HTTP mapper must route HTTP `429` to [CircuitBreakerError], not [Network]. */
    data class Network(
        val httpCode: Int? = null,
        val isOffline: Boolean = false,
        override val messageKey: String? = null,
    ) : AppError

    /** Plan or daily/monthly usage quota exhausted (distinct from transient HTTP `429` rate-limiting). */
    data class QuotaExceeded(
        val retryAfterSeconds: Long? = null,
        override val messageKey: String? = null,
    ) : AppError

    /** Transient upstream rate-limit or circuit-breaker trip (including HTTP `429` per PRD 8.1). */
    data class CircuitBreakerError(
        val retryAfterSeconds: Long? = null,
        override val messageKey: String? = null,
    ) : AppError

    data class AuthRequired(
        override val messageKey: String? = null,
    ) : AppError

    data class StorageFull(
        val requiredBytes: Long? = null,
        override val messageKey: String? = null,
    ) : AppError

    data class Encryption(
        override val messageKey: String? = null,
    ) : AppError

    /** Database schema, backup format, or app-data migration failure between versions. */
    data class Migration(
        val fromVersion: Int? = null,
        val toVersion: Int? = null,
        override val messageKey: String? = null,
    ) : AppError
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(value))
    is AppResult.Failure -> this
}

inline fun <T, R> AppResult<T>.flatMap(transform: (T) -> AppResult<R>): AppResult<R> = when (this) {
    is AppResult.Success -> transform(value)
    is AppResult.Failure -> this
}

/**
 * Returns the wrapped value on [AppResult.Success] or `null` on [AppResult.Failure].
 * For nullable `T`, use a `when` check if you must distinguish `Success(null)` from `Failure`.
 */
fun <T> AppResult<T>.getOrNull(): T? = when (this) {
    is AppResult.Success -> value
    is AppResult.Failure -> null
}

fun <T> AppResult<T>.errorOrNull(): AppError? = when (this) {
    is AppResult.Success -> null
    is AppResult.Failure -> error
}

inline fun <T> AppResult<T>.onSuccess(action: (T) -> Unit): AppResult<T> {
    if (this is AppResult.Success) action(value)
    return this
}

inline fun <T> AppResult<T>.onFailure(action: (AppError) -> Unit): AppResult<T> {
    if (this is AppResult.Failure) action(error)
    return this
}
