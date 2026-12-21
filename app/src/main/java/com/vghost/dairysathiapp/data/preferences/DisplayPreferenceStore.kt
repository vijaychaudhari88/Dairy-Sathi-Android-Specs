package com.vghost.dairysathiapp.data.preferences

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.UserPreferencesEntity
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import com.vghost.dairysathiapp.domain.model.DashboardViewMode
import com.vghost.dairysathiapp.domain.model.FabPosition
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.theme.ThemeScheduleResolver
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.Clock

typealias ThemeController = DisplayPreferenceStore

/**
 * Serialized write-through display store bridging Room user_preferences with BarnDisplayCache,
 * owning resolved activeThemeFlow and protecting optimistic state against stale Room emissions.
 */
class DisplayPreferenceStore(
    private val db: DairySathiDatabase,
    private val displayCache: BarnDisplayCache,
    initialSnapshot: BarnDisplaySnapshot,
    private val clock: Clock = Clock.systemDefaultZone(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val writeMutex = Mutex()

    @Volatile
    private var mutationVersion: Long = 0L

    private val _snapshotFlow = MutableStateFlow(initialSnapshot)
    val snapshotFlow: StateFlow<BarnDisplaySnapshot> = _snapshotFlow.asStateFlow()

    private val _activeThemeFlow = MutableStateFlow(
        ThemeScheduleResolver.resolve(initialSnapshot.themePreference, clock)
    )
    val activeThemeFlow: StateFlow<BarnThemeMode> = _activeThemeFlow.asStateFlow()

    private val _errors = MutableSharedFlow<Throwable>(extraBufferCapacity = 8)
    val errors: SharedFlow<Throwable> = _errors.asSharedFlow()

    fun currentMutationVersion(): Long = mutationVersion

    internal fun resolveTheme(preference: BarnThemePreference): BarnThemeMode =
        ThemeScheduleResolver.resolve(preference, clock)

    fun refreshSchedule(nowClock: Clock = clock) {
        val currentPref = _snapshotFlow.value.themePreference
        _activeThemeFlow.value = ThemeScheduleResolver.resolve(currentPref, nowClock)
    }

    fun startObservingRoom(scope: CoroutineScope): Job = scope.launch {
        db.preferencesDao().observe().collectLatest { entity ->
            val seenVersion = mutationVersion
            if (entity != null) {
                reconcileFromObserved(entity, seenVersion)
            }
        }
    }

    suspend fun updateThemePreference(preference: BarnThemePreference): Result<Unit> =
        updateDisplayField(
            transform = { it.copy(themePreference = preference) },
            roomWrite = { db.preferencesDao().updateThemeMode(preference.name) },
            cacheWrite = { displayCache.writeTheme(preference) }
        )

    suspend fun updateLocale(locale: BarnLocale): Result<Unit> =
        updateDisplayField(
            transform = { it.copy(locale = locale) },
            roomWrite = { db.preferencesDao().updateLocaleCode(locale.tag) },
            cacheWrite = { displayCache.writeLocale(locale) }
        )

    suspend fun updateFabSize(fabSize: FabSize): Result<Unit> =
        updateDisplayField(
            transform = { it.copy(fabSize = fabSize) },
            roomWrite = { db.preferencesDao().updateFabSize(fabSize.name) },
            cacheWrite = { displayCache.writeFabSize(fabSize) }
        )

    suspend fun updateFormMode(formMode: FormMode): Result<Unit> =
        updateDisplayField(
            transform = { it.copy(formMode = formMode) },
            roomWrite = { db.preferencesDao().updateFormMode(formMode.name) },
            cacheWrite = { displayCache.writeFormMode(formMode) }
        )

    suspend fun updateDashboardLayoutJson(layoutJson: String): Result<Unit> =
        updateDisplayField(
            transform = { it.copy(dashboardLayoutJson = layoutJson) },
            roomWrite = { db.preferencesDao().updateDashboardLayoutJson(layoutJson) },
            cacheWrite = { displayCache.writeSnapshot(_snapshotFlow.value) }
        )

    suspend fun updateDashboardViewMode(viewMode: DashboardViewMode): Result<Unit> =
        updateDisplayField(
            transform = { it.copy(dashboardViewMode = viewMode) },
            roomWrite = { db.preferencesDao().updateDashboardViewMode(viewMode.name) },
            cacheWrite = { displayCache.writeSnapshot(_snapshotFlow.value) }
        )

    suspend fun updateShowFertilityPct(show: Boolean): Result<Unit> =
        updateDisplayField(
            transform = { it.copy(showFertilityPct = show) },
            roomWrite = { db.preferencesDao().updateShowFertilityPct(show) },
            cacheWrite = { displayCache.writeSnapshot(_snapshotFlow.value) }
        )

    suspend fun updateShowSpeciesIcons(show: Boolean): Result<Unit> =
        updateDisplayField(
            transform = { it.copy(showSpeciesIcons = show) },
            roomWrite = { db.preferencesDao().updateShowSpeciesIcons(show) },
            cacheWrite = { displayCache.writeSnapshot(_snapshotFlow.value) }
        )

    suspend fun updateDashboardAlertCount(count: Int): Result<Unit> {
        val clamped = count.coerceIn(3, 10)
        return updateDisplayField(
            transform = { it.copy(dashboardAlertCount = clamped) },
            roomWrite = { db.preferencesDao().updateDashboardAlertCount(clamped) },
            cacheWrite = { displayCache.writeSnapshot(_snapshotFlow.value) }
        )
    }

    suspend fun updateFabPosition(position: FabPosition): Result<Unit> =
        updateDisplayField(
            transform = { it.copy(fabPosition = position) },
            roomWrite = { db.preferencesDao().updateFabPosition(position.name) },
            cacheWrite = { displayCache.writeSnapshot(_snapshotFlow.value) }
        )

    suspend fun updateFabContextAwareness(enabled: Boolean): Result<Unit> =
        updateDisplayField(
            transform = { it.copy(fabContextAwareness = enabled) },
            roomWrite = { db.preferencesDao().updateFabContextAwareness(enabled) },
            cacheWrite = { displayCache.writeSnapshot(_snapshotFlow.value) }
        )

    suspend fun reconcileFromDb(): BarnDisplaySnapshot = writeMutex.withLock {
        val entity = withContext(ioDispatcher) { db.preferencesDao().get() } ?: return@withLock _snapshotFlow.value
        val synced = entityToSnapshot(entity)
        withContext(ioDispatcher + NonCancellable) {
            displayCache.writeSnapshot(synced)
        }
        mutationVersion += 1L
        applySnapshot(synced)
        synced
    }

    internal suspend fun reconcileFromObserved(entity: UserPreferencesEntity?, observedAtVersion: Long) {
        if (entity == null || writeMutex.isLocked || observedAtVersion != mutationVersion) return
        writeMutex.withLock {
            if (observedAtVersion != mutationVersion) return@withLock
            val latest = withContext(ioDispatcher) { db.preferencesDao().get() } ?: entity
            val synced = entityToSnapshot(latest)
            if (synced != _snapshotFlow.value) {
                withContext(ioDispatcher + NonCancellable) {
                    displayCache.writeSnapshot(synced)
                }
                applySnapshot(synced)
            }
        }
    }

    private suspend fun updateDisplayField(
        transform: (BarnDisplaySnapshot) -> BarnDisplaySnapshot,
        roomWrite: suspend () -> Int,
        cacheWrite: suspend () -> Unit
    ): Result<Unit> = writeMutex.withLock {
        val previous = _snapshotFlow.value
        mutationVersion += 1L
        val next = transform(previous).copy(isCacheHydrated = true)
        applySnapshot(next)

        try {
            withContext(ioDispatcher + NonCancellable) {
                val updated = roomWrite()
                if (updated == 0) {
                    val farmerId = db.farmerDao().getAll().firstOrNull()?.farmerId
                    if (farmerId != null) {
                        db.preferencesDao().insertIfAbsent(UserPreferencesEntity(activeFarmerId = farmerId))
                        roomWrite()
                    }
                }
                cacheWrite()
            }
            Result.success(Unit)
        } catch (t: Throwable) {
            if (t is CancellationException) throw t
            applySnapshot(previous)
            _errors.tryEmit(t)
            Result.failure(t)
        }
    }

    private fun applySnapshot(snapshot: BarnDisplaySnapshot) {
        _snapshotFlow.value = snapshot
        _activeThemeFlow.value = ThemeScheduleResolver.resolve(snapshot.themePreference, clock)
    }

    private fun entityToSnapshot(entity: UserPreferencesEntity): BarnDisplaySnapshot =
        BarnDisplaySnapshot(
            themePreference = BarnThemePreference.fromPersisted(entity.themeMode),
            locale = DataStoreBarnDisplayCache.parseLocale(entity.localeCode),
            fabSize = DataStoreBarnDisplayCache.parseFabSize(entity.fabSize),
            formMode = DataStoreBarnDisplayCache.parseFormMode(entity.formMode),
            onboardingCompleted = entity.onboardingCompleted,
            isCacheHydrated = true,
            dashboardLayoutJson = entity.dashboardLayoutJson,
            dashboardViewMode = DashboardViewMode.fromPersisted(entity.dashboardViewMode),
            showFertilityPct = entity.showFertilityPct,
            showSpeciesIcons = entity.showSpeciesIcons,
            dashboardAlertCount = entity.dashboardAlertCount.coerceIn(3, 10),
            fabPosition = FabPosition.fromPersisted(entity.fabPosition),
            fabContextAwareness = entity.fabContextAwareness
        )
}

class DisplayCacheSynchronizer(
    private val db: DairySathiDatabase,
    private val displayCache: BarnDisplayCache,
    private val store: DisplayPreferenceStore
) {
    suspend fun reconcileFromDb(): BarnDisplaySnapshot = store.reconcileFromDb()
}

class ThemeClockLifecycleObserver(
    context: Context,
    private val onScheduleRefresh: () -> Unit
) : DefaultLifecycleObserver {
    private val appContext = context.applicationContext
    private var receiverRegistered = false

    private val timeChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED -> onScheduleRefresh()
            }
        }
    }

    override fun onStart(owner: LifecycleOwner) {
        if (!receiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
            }
            ContextCompat.registerReceiver(
                appContext,
                timeChangeReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            receiverRegistered = true
        }
    }

    override fun onResume(owner: LifecycleOwner) {
        onScheduleRefresh()
    }

    override fun onStop(owner: LifecycleOwner) {
        if (receiverRegistered) {
            runCatching { appContext.unregisterReceiver(timeChangeReceiver) }
            receiverRegistered = false
        }
    }
}
