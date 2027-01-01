package com.vghost.dairysathiapp

import android.app.Application
import android.os.StrictMode
import android.os.SystemClock
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Application entry point for Dairy Sathi.
 *
 * Uses [HiltWorkerFactory] via [Configuration.Provider]; default
 * `WorkManagerInitializer` is removed in `AndroidManifest.xml`.
 */
@HiltAndroidApp
class DairySathiApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    /** Cold-start marker captured at [onCreate] entry for `< 2.0s` SLA telemetry. */
    @Volatile
    var coldStartEpochMs: Long = 0L
        private set

    /** Duration of [onCreate] in milliseconds. */
    @Volatile
    var onCreateDurationMs: Long = 0L
        private set

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        coldStartEpochMs = SystemClock.elapsedRealtime()
        if (BuildConfig.DEBUG) {
            enableDebugStrictMode()
        }
        super.onCreate()
        onCreateDurationMs = SystemClock.elapsedRealtime() - coldStartEpochMs
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "onCreate completed in ${onCreateDurationMs}ms")
        }
    }

    private fun enableDebugStrictMode() {
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectDiskReads()
                .detectDiskWrites()
                .detectNetwork()
                .penaltyLog()
                .build(),
        )
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder()
                .detectLeakedClosableObjects()
                .detectLeakedSqlLiteObjects()
                .penaltyLog()
                .build(),
        )
    }

    companion object {
        private const val TAG = "DairySathiApp"
    }
}
