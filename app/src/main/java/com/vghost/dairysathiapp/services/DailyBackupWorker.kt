package com.vghost.dairysathiapp.services

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.vghost.dairysathiapp.data.backup.BackupExportFormat
import com.vghost.dairysathiapp.data.backup.LocalBackupManager
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import java.util.concurrent.TimeUnit

object BackupWorkScheduler {
    const val DAILY_BACKUP_WORK_NAME = "dairy_sathi_daily_backup_02am"
    const val MAINTENANCE_WORK_NAME = "dairy_sathi_trash_and_maintenance"

    fun buildDailyBackupWorkRequest(): PeriodicWorkRequest {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .setRequiresBatteryNotLow(true)
            .build()

        return PeriodicWorkRequestBuilder<DailyBackupWorker>(
            24, TimeUnit.HOURS,
            2, TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()
    }

    fun scheduleAll(context: Context) {
        val manager = WorkManager.getInstance(context)
        manager.enqueueUniquePeriodicWork(
            DAILY_BACKUP_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            buildDailyBackupWorkRequest()
        )
        val maintenanceRequest = PeriodicWorkRequestBuilder<TrashPurgeAndMaintenanceWorker>(
            24, TimeUnit.HOURS
        ).build()
        manager.enqueueUniquePeriodicWork(
            MAINTENANCE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            maintenanceRequest
        )
    }
}

class DailyBackupWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = overrideDb ?: DairySathiDatabase.build(applicationContext)
        val manager = overrideBackupManager ?: LocalBackupManager.defaultForContext(applicationContext, db)
        val prefs = db.preferencesDao().get() ?: return Result.success()

        val exported = manager.exportBackup(
            farmerId = prefs.activeFarmerId,
            backupType = LocalBackupManager.TYPE_SCHEDULED,
            format = BackupExportFormat.ZIP
        ).getOrElse { return Result.retry() }

        manager.pruneScheduledBackups(prefs.activeFarmerId, prefs.backupRetentionCount)

        if (prefs.driveBackupEnabled) {
            DriveUploadWorker.enqueue(
                context = applicationContext,
                backupId = exported.backupId,
                filePath = exported.filePath,
                checksumSha256 = exported.checksumSha256
            )
        }
        return Result.success()
    }

    companion object {
        @Volatile
        private var overrideDb: DairySathiDatabase? = null

        @Volatile
        private var overrideBackupManager: LocalBackupManager? = null

        fun overrideDependencies(db: DairySathiDatabase, manager: LocalBackupManager) {
            overrideDb = db
            overrideBackupManager = manager
        }
    }
}
