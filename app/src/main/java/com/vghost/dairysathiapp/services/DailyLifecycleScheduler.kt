package com.vghost.dairysathiapp.services

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object DailyLifecycleScheduler {
    const val DAILY_LIFECYCLE_WORK_NAME = "dairy_sathi_daily_lifecycle_02am"
    const val CATCH_UP_WORK_NAME = "dairy_sathi_daily_lifecycle_catchup"
    const val TAG_DAILY_LIFECYCLE = "daily_lifecycle_audit"
    const val TAG_CATCH_UP = "daily_lifecycle_catchup"

    const val PREFS_NAME = "dairy_sathi_lifecycle_prefs"
    const val KEY_LAST_AUDIT_RUN_UTC_MS = "last_audit_run_utc_ms"
    private val STALE_THRESHOLD_MS = TimeUnit.HOURS.toMillis(24)

    fun buildDailyWorkRequest(nowZoned: ZonedDateTime = ZonedDateTime.now()): PeriodicWorkRequest {
        val next2Am = nowZoned.withHour(2).withMinute(0).withSecond(0).withNano(0).let { target ->
            if (nowZoned.isBefore(target)) target else target.plusDays(1)
        }
        val initialDelayMs = Duration.between(nowZoned, next2Am).toMillis().coerceAtLeast(1L)

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        return PeriodicWorkRequestBuilder<DailyLifecycleAndIntegrityWorker>(
            24, TimeUnit.HOURS,
            2, TimeUnit.HOURS
        )
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .addTag(TAG_DAILY_LIFECYCLE)
            .build()
    }

    fun scheduleDaily(context: Context) {
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DAILY_LIFECYCLE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            buildDailyWorkRequest()
        )
    }

    fun getLastAuditRunUtcMs(context: Context): Long {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_LAST_AUDIT_RUN_UTC_MS, 0L)
    }

    fun recordAuditRun(context: Context, utcMs: Long) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_AUDIT_RUN_UTC_MS, utcMs)
            .apply()
    }

    fun enqueueCatchUpIfStale(
        context: Context,
        nowUtcMs: Long = System.currentTimeMillis(),
        lastAuditRunUtcMs: Long = getLastAuditRunUtcMs(context)
    ): Boolean {
        val isStale = lastAuditRunUtcMs <= 0L || (nowUtcMs - lastAuditRunUtcMs) > STALE_THRESHOLD_MS
        if (!isStale) return false

        val request = OneTimeWorkRequestBuilder<DailyLifecycleAndIntegrityWorker>()
            .addTag(TAG_CATCH_UP)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            CATCH_UP_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            request
        )
        return true
    }
}
