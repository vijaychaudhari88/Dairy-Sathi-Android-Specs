package com.vghost.dairysathiapp.domain.theme

import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import java.time.Clock
import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime

/**
 * Pure Kotlin adaptive schedule resolver mapping BarnThemePreference + local clock time
 * into the active BarnThemeMode without Android framework dependencies.
 */
object ThemeScheduleResolver {
    private const val NIGHT_START_HOUR = 4
    private const val SUNLIGHT_START_HOUR = 6
    private const val STANDARD_START_HOUR = 20
    private const val MIN_BOUNDARY_DELAY_MS = 1_000L

    fun resolve(
        preference: BarnThemePreference,
        clock: Clock = Clock.systemDefaultZone()
    ): BarnThemeMode = when (preference) {
        BarnThemePreference.SUNLIGHT_FLAT -> BarnThemeMode.SUNLIGHT_FLAT
        BarnThemePreference.NIGHT_VISION -> BarnThemeMode.NIGHT_VISION
        BarnThemePreference.STANDARD -> BarnThemeMode.STANDARD
        BarnThemePreference.AUTO_SCHEDULE -> resolveForLocalHour(ZonedDateTime.now(clock).hour)
    }

    fun resolveForLocalHour(hour24: Int): BarnThemeMode = when (hour24) {
        in NIGHT_START_HOUR until SUNLIGHT_START_HOUR -> BarnThemeMode.NIGHT_VISION
        in SUNLIGHT_START_HOUR until STANDARD_START_HOUR -> BarnThemeMode.SUNLIGHT_FLAT
        else -> BarnThemeMode.STANDARD
    }

    fun nextBoundaryMillis(clock: Clock = Clock.systemDefaultZone()): Long {
        val now = ZonedDateTime.now(clock)
        val today = now.toLocalDate()
        val zone = now.zone
        val nextTransition = when {
            now.hour < NIGHT_START_HOUR -> ZonedDateTime.of(today, LocalTime.of(NIGHT_START_HOUR, 0), zone)
            now.hour < SUNLIGHT_START_HOUR -> ZonedDateTime.of(today, LocalTime.of(SUNLIGHT_START_HOUR, 0), zone)
            now.hour < STANDARD_START_HOUR -> ZonedDateTime.of(today, LocalTime.of(STANDARD_START_HOUR, 0), zone)
            else -> ZonedDateTime.of(today.plusDays(1), LocalTime.of(NIGHT_START_HOUR, 0), zone)
        }
        return Duration.between(now, nextTransition).toMillis().coerceAtLeast(MIN_BOUNDARY_DELAY_MS)
    }
}
