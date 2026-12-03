package com.vghost.dairysathiapp.services

import android.content.Context
import androidx.room.withTransaction
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import java.time.LocalDate

class TrashPurgeAndMaintenanceWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = overrideDb ?: DairySathiDatabase.build(applicationContext)
        val nowMs = overrideClockMs()
        val todayEpochDay = overrideEpochDayClock()

        db.withTransaction {
            val expiredAnimals = db.deletionMetadataDao().getExpiredAnimals(nowMs)
            if (expiredAnimals.isNotEmpty()) {
                db.animalDao().deleteByIds(expiredAnimals.map { it.entityId })
                db.deletionMetadataDao().deleteByIds(expiredAnimals.map { it.deletionId })
            }
            db.formDraftDao().deleteExpired(nowMs)
            db.backupRecordDao().deleteExpired(nowMs)
            db.animalDao().ratchetGrandfathered(todayEpochDay)
        }

        return Result.success()
    }

    companion object {
        @Volatile
        private var overrideDb: DairySathiDatabase? = null

        @Volatile
        private var overrideClockMs: () -> Long = { System.currentTimeMillis() }

        @Volatile
        private var overrideEpochDayClock: () -> Long = { LocalDate.now().toEpochDay() }

        fun overrideDependencies(
            database: DairySathiDatabase,
            clockMs: () -> Long = { System.currentTimeMillis() },
            epochDayClock: () -> Long = { LocalDate.now().toEpochDay() }
        ) {
            overrideDb = database
            overrideClockMs = clockMs
            overrideEpochDayClock = epochDayClock
        }
    }
}
