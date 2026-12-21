package com.vghost.dairysathiapp.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import com.vghost.dairysathiapp.domain.model.DashboardViewMode
import com.vghost.dairysathiapp.domain.model.FabPosition
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FormMode
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import java.io.IOException

data class BarnDisplaySnapshot(
    val themePreference: BarnThemePreference = BarnThemePreference.AUTO_SCHEDULE,
    val locale: BarnLocale = BarnLocale.GU,
    val fabSize: FabSize = FabSize.NORMAL,
    val formMode: FormMode = FormMode.QUICK,
    val onboardingCompleted: Boolean = false,
    val isCacheHydrated: Boolean = false,
    val dashboardLayoutJson: String = "[]",
    val dashboardViewMode: DashboardViewMode = DashboardViewMode.STANDARD,
    val showFertilityPct: Boolean = true,
    val showSpeciesIcons: Boolean = true,
    val dashboardAlertCount: Int = 6,
    val fabPosition: FabPosition = FabPosition.RIGHT,
    val fabContextAwareness: Boolean = true
)

interface BarnDisplayCache {
    suspend fun readSnapshot(): BarnDisplaySnapshot
    suspend fun writeSnapshot(snapshot: BarnDisplaySnapshot)
    suspend fun writeTheme(preference: BarnThemePreference)
    suspend fun writeLocale(locale: BarnLocale)
    suspend fun writeFabSize(fabSize: FabSize)
    suspend fun writeFormMode(formMode: FormMode)
    suspend fun writeOnboardingCompleted(completed: Boolean)
}

class DataStoreBarnDisplayCache(
    private val dataStore: DataStore<Preferences>
) : BarnDisplayCache {

    override suspend fun readSnapshot(): BarnDisplaySnapshot {
        val prefs = dataStore.data
            .catch { throwable ->
                if (throwable is IOException) emit(emptyPreferences()) else throw throwable
            }
            .first()
        val version = prefs[CACHE_SCHEMA_VERSION]
        if (version != CURRENT_CACHE_VERSION) {
            return BarnDisplaySnapshot(
                themePreference = BarnThemePreference.AUTO_SCHEDULE,
                isCacheHydrated = false
            )
        }
        return BarnDisplaySnapshot(
            themePreference = prefs[THEME_PREFERENCE]?.let(BarnThemePreference::fromPersisted)
                ?: BarnThemePreference.AUTO_SCHEDULE,
            locale = parseLocale(prefs[LOCALE_CODE]),
            fabSize = parseFabSize(prefs[FAB_SIZE]),
            formMode = parseFormMode(prefs[FORM_MODE]),
            onboardingCompleted = prefs[ONBOARDING_COMPLETED] ?: false,
            isCacheHydrated = true
        )
    }

    override suspend fun writeSnapshot(snapshot: BarnDisplaySnapshot) {
        dataStore.edit { prefs ->
            prefs[CACHE_SCHEMA_VERSION] = CURRENT_CACHE_VERSION
            prefs[THEME_PREFERENCE] = snapshot.themePreference.name
            prefs[LOCALE_CODE] = snapshot.locale.tag
            prefs[FAB_SIZE] = snapshot.fabSize.name
            prefs[FORM_MODE] = snapshot.formMode.name
            prefs[ONBOARDING_COMPLETED] = snapshot.onboardingCompleted
        }
    }

    override suspend fun writeTheme(preference: BarnThemePreference) {
        dataStore.edit { prefs ->
            prefs[CACHE_SCHEMA_VERSION] = CURRENT_CACHE_VERSION
            prefs[THEME_PREFERENCE] = preference.name
        }
    }

    override suspend fun writeLocale(locale: BarnLocale) {
        dataStore.edit { prefs ->
            prefs[CACHE_SCHEMA_VERSION] = CURRENT_CACHE_VERSION
            prefs[LOCALE_CODE] = locale.tag
        }
    }

    override suspend fun writeFabSize(fabSize: FabSize) {
        dataStore.edit { prefs ->
            prefs[CACHE_SCHEMA_VERSION] = CURRENT_CACHE_VERSION
            prefs[FAB_SIZE] = fabSize.name
        }
    }

    override suspend fun writeFormMode(formMode: FormMode) {
        dataStore.edit { prefs ->
            prefs[CACHE_SCHEMA_VERSION] = CURRENT_CACHE_VERSION
            prefs[FORM_MODE] = formMode.name
        }
    }

    override suspend fun writeOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs ->
            prefs[CACHE_SCHEMA_VERSION] = CURRENT_CACHE_VERSION
            prefs[ONBOARDING_COMPLETED] = completed
        }
    }

    companion object {
        const val CURRENT_CACHE_VERSION = 1
        const val DATASTORE_FILE_NAME = "barn_display_cache"

        private val CACHE_SCHEMA_VERSION = intPreferencesKey("cache_schema_version")
        private val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
        private val LOCALE_CODE = stringPreferencesKey("locale_code")
        private val FAB_SIZE = stringPreferencesKey("fab_size")
        private val FORM_MODE = stringPreferencesKey("form_mode")
        private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")

        internal fun parseLocale(raw: String?): BarnLocale =
            BarnLocale.entries.firstOrNull { it.tag == raw } ?: BarnLocale.GU

        internal fun parseFabSize(raw: String?): FabSize =
            FabSize.entries.firstOrNull { it.name == raw } ?: FabSize.NORMAL

        internal fun parseFormMode(raw: String?): FormMode =
            FormMode.entries.firstOrNull { it.name == raw } ?: FormMode.QUICK
    }
}

object BarnDisplayCacheProvider {
    @Volatile
    private var instance: DataStoreBarnDisplayCache? = null

    fun getOrCreate(context: Context): BarnDisplayCache {
        instance?.let { return it }
        return synchronized(this) {
            instance ?: DataStoreBarnDisplayCache(
                PreferenceDataStoreFactory.create(
                    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
                ) {
                    context.applicationContext.preferencesDataStoreFile(DataStoreBarnDisplayCache.DATASTORE_FILE_NAME)
                }
            ).also { instance = it }
        }
    }
}
