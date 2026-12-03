package com.vghost.dairysathiapp.services

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import java.io.File

interface DriveVaultClient {
    suspend fun uploadBackup(
        file: File,
        checksumSha256: String,
        oauthScope: String = DRIVE_FILE_SCOPE
    ): Result<String>

    companion object {
        const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"
    }
}

class NoOpOfflineDriveVaultClient : DriveVaultClient {
    override suspend fun uploadBackup(
        file: File,
        checksumSha256: String,
        oauthScope: String
    ): Result<String> = Result.failure(IllegalStateException("Google Drive client not configured"))
}

class DriveUploadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = overrideDb ?: DairySathiDatabase.build(applicationContext)
        val client = overrideDriveClient ?: NoOpOfflineDriveVaultClient()
        val prefs = db.preferencesDao().get() ?: return Result.success()
        if (!prefs.driveBackupEnabled) return Result.success()

        val explicitPath = inputData.getString(KEY_FILE_PATH)
        val explicitChecksum = inputData.getString(KEY_CHECKSUM_SHA256)

        val targetFile: File
        val targetChecksum: String
        if (!explicitPath.isNullOrBlank() && !explicitChecksum.isNullOrBlank()) {
            targetFile = File(explicitPath)
            targetChecksum = explicitChecksum
        } else {
            val latest = db.backupRecordDao().getForFarmer(prefs.activeFarmerId).firstOrNull()
                ?: return Result.success()
            targetFile = File(latest.filePath)
            targetChecksum = latest.checksumSha256
        }

        if (!targetFile.exists()) return Result.failure()

        return client.uploadBackup(
            file = targetFile,
            checksumSha256 = targetChecksum,
            oauthScope = DriveVaultClient.DRIVE_FILE_SCOPE
        ).fold(
            onSuccess = { Result.success() },
            onFailure = { Result.retry() }
        )
    }

    companion object {
        const val WORK_TAG = "dairy_sathi_drive_upload"
        const val KEY_BACKUP_ID = "backup_id"
        const val KEY_FILE_PATH = "file_path"
        const val KEY_CHECKSUM_SHA256 = "checksum_sha256"

        @Volatile
        private var overrideDb: DairySathiDatabase? = null

        @Volatile
        private var overrideDriveClient: DriveVaultClient? = null

        fun overrideDependencies(database: DairySathiDatabase, driveClient: DriveVaultClient) {
            overrideDb = database
            overrideDriveClient = driveClient
        }

        fun enqueue(
            context: Context,
            backupId: String,
            filePath: String,
            checksumSha256: String
        ) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val data = Data.Builder()
                .putString(KEY_BACKUP_ID, backupId)
                .putString(KEY_FILE_PATH, filePath)
                .putString(KEY_CHECKSUM_SHA256, checksumSha256)
                .build()
            val request = OneTimeWorkRequestBuilder<DriveUploadWorker>()
                .setConstraints(constraints)
                .setInputData(data)
                .addTag(WORK_TAG)
                .build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
}
