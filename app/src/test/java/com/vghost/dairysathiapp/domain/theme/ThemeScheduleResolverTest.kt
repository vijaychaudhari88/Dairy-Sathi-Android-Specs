package com.vghost.dairysathiapp.domain.theme

import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.ZoneId
import java.time.ZonedDateTime

class ThemeScheduleResolverTest {

    private val istZone: ZoneId = ZoneId.of("Asia/Kolkata")

    private fun fixedClock(
        year: Int = 2026,
        month: Int = 12,
        day: Int = 18,
        hour: Int,
        minute: Int,
        second: Int = 0,
        nano: Int = 0,
        zone: ZoneId = istZone
    ): Clock {
        val instant = ZonedDateTime.of(year, month, day, hour, minute, second, nano, zone).toInstant()
        return Clock.fixed(instant, zone)
    }

    @Test
    fun `BarnThemePreference fromPersisted handles canonical values, AUTO alias, whitespace, case, and corrupt inputs`() {
        assertEquals(BarnThemePreference.AUTO_SCHEDULE, BarnThemePreference.fromPersisted("AUTO_SCHEDULE"))
        assertEquals(BarnThemePreference.AUTO_SCHEDULE, BarnThemePreference.fromPersisted("AUTO"))
        assertEquals(BarnThemePreference.AUTO_SCHEDULE, BarnThemePreference.fromPersisted("  auto_schedule  "))
        assertEquals(BarnThemePreference.AUTO_SCHEDULE, BarnThemePreference.fromPersisted("\tAuto\n"))

        assertEquals(BarnThemePreference.SUNLIGHT_FLAT, BarnThemePreference.fromPersisted("SUNLIGHT_FLAT"))
        assertEquals(BarnThemePreference.SUNLIGHT_FLAT, BarnThemePreference.fromPersisted(" sunlight_flat "))
        assertEquals(BarnThemePreference.NIGHT_VISION, BarnThemePreference.fromPersisted("NIGHT_VISION"))
        assertEquals(BarnThemePreference.NIGHT_VISION, BarnThemePreference.fromPersisted("night_vision"))
        assertEquals(BarnThemePreference.STANDARD, BarnThemePreference.fromPersisted("STANDARD"))
        assertEquals(BarnThemePreference.STANDARD, BarnThemePreference.fromPersisted(" standard "))

        assertEquals(BarnThemePreference.SUNLIGHT_FLAT, BarnThemePreference.fromPersisted(null))
        assertEquals(BarnThemePreference.SUNLIGHT_FLAT, BarnThemePreference.fromPersisted(""))
        assertEquals(BarnThemePreference.SUNLIGHT_FLAT, BarnThemePreference.fromPersisted("   "))
        assertEquals(BarnThemePreference.SUNLIGHT_FLAT, BarnThemePreference.fromPersisted("DARK_MODE_INVALID"))
    }

    @Test
    fun `BarnThemeMode fromPersisted handles valid, lowercase, whitespace, legacy, and corrupt inputs`() {
        assertEquals(BarnThemeMode.SUNLIGHT_FLAT, BarnThemeMode.fromPersisted("SUNLIGHT_FLAT"))
        assertEquals(BarnThemeMode.NIGHT_VISION, BarnThemeMode.fromPersisted("NIGHT_VISION"))
        assertEquals(BarnThemeMode.NIGHT_VISION, BarnThemeMode.fromPersisted(" night_vision "))
        assertEquals(BarnThemeMode.STANDARD, BarnThemeMode.fromPersisted("STANDARD"))
        assertEquals(BarnThemeMode.STANDARD, BarnThemeMode.fromPersisted("standard"))

        assertEquals(BarnThemeMode.SUNLIGHT_FLAT, BarnThemeMode.fromPersisted("AUTO"))
        assertEquals(BarnThemeMode.SUNLIGHT_FLAT, BarnThemeMode.fromPersisted("AUTO_SCHEDULE"))
        assertEquals(BarnThemeMode.SUNLIGHT_FLAT, BarnThemeMode.fromPersisted(null))
        assertEquals(BarnThemeMode.SUNLIGHT_FLAT, BarnThemeMode.fromPersisted("corrupt_value"))
    }

    @Test
    fun `resolveForLocalHour maps full 24-hour clock deterministically`() {
        for (hour in 0..3) {
            assertEquals("Hour $hour should be STANDARD", BarnThemeMode.STANDARD, ThemeScheduleResolver.resolveForLocalHour(hour))
        }
        for (hour in 4..5) {
            assertEquals("Hour $hour should be NIGHT_VISION", BarnThemeMode.NIGHT_VISION, ThemeScheduleResolver.resolveForLocalHour(hour))
        }
        for (hour in 6..19) {
            assertEquals("Hour $hour should be SUNLIGHT_FLAT", BarnThemeMode.SUNLIGHT_FLAT, ThemeScheduleResolver.resolveForLocalHour(hour))
        }
        for (hour in 20..23) {
            assertEquals("Hour $hour should be STANDARD", BarnThemeMode.STANDARD, ThemeScheduleResolver.resolveForLocalHour(hour))
        }
    }

    @Test
    fun `resolve AUTO_SCHEDULE respects exact minute boundaries across 24 hours`() {
        assertEquals(
            BarnThemeMode.STANDARD,
            ThemeScheduleResolver.resolve(BarnThemePreference.AUTO_SCHEDULE, fixedClock(hour = 3, minute = 59))
        )
        assertEquals(
            BarnThemeMode.NIGHT_VISION,
            ThemeScheduleResolver.resolve(BarnThemePreference.AUTO_SCHEDULE, fixedClock(hour = 4, minute = 0))
        )
        assertEquals(
            BarnThemeMode.NIGHT_VISION,
            ThemeScheduleResolver.resolve(BarnThemePreference.AUTO_SCHEDULE, fixedClock(hour = 5, minute = 59))
        )
        assertEquals(
            BarnThemeMode.SUNLIGHT_FLAT,
            ThemeScheduleResolver.resolve(BarnThemePreference.AUTO_SCHEDULE, fixedClock(hour = 6, minute = 0))
        )
        assertEquals(
            BarnThemeMode.SUNLIGHT_FLAT,
            ThemeScheduleResolver.resolve(BarnThemePreference.AUTO_SCHEDULE, fixedClock(hour = 19, minute = 59))
        )
        assertEquals(
            BarnThemeMode.STANDARD,
            ThemeScheduleResolver.resolve(BarnThemePreference.AUTO_SCHEDULE, fixedClock(hour = 20, minute = 0))
        )
        assertEquals(
            BarnThemeMode.STANDARD,
            ThemeScheduleResolver.resolve(BarnThemePreference.AUTO_SCHEDULE, fixedClock(hour = 23, minute = 59))
        )
    }

    @Test
    fun `manual overrides ignore schedule clock hour`() {
        val clocks = listOf(
            fixedClock(hour = 4, minute = 30),
            fixedClock(hour = 12, minute = 0),
            fixedClock(hour = 22, minute = 15)
        )
        clocks.forEach { clock ->
            assertEquals(BarnThemeMode.SUNLIGHT_FLAT, ThemeScheduleResolver.resolve(BarnThemePreference.SUNLIGHT_FLAT, clock))
            assertEquals(BarnThemeMode.NIGHT_VISION, ThemeScheduleResolver.resolve(BarnThemePreference.NIGHT_VISION, clock))
            assertEquals(BarnThemeMode.STANDARD, ThemeScheduleResolver.resolve(BarnThemePreference.STANDARD, clock))
        }
    }

    @Test
    fun `nextBoundaryMillis computes exact window transitions and midnight rollover`() {
        assertEquals(
            3_600_000L,
            ThemeScheduleResolver.nextBoundaryMillis(fixedClock(hour = 3, minute = 0))
        )
        assertEquals(
            5_400_000L,
            ThemeScheduleResolver.nextBoundaryMillis(fixedClock(hour = 4, minute = 30))
        )
        assertEquals(
            28_800_000L,
            ThemeScheduleResolver.nextBoundaryMillis(fixedClock(hour = 12, minute = 0))
        )
        // 23:59 -> next day 04:00 = 4 hours 1 minute = 14,460,000 ms
        assertEquals(
            14_460_000L,
            ThemeScheduleResolver.nextBoundaryMillis(fixedClock(hour = 23, minute = 59))
        )
    }

    @Test
    fun `nextBoundaryMillis accounts for DST spring-forward and fall-back transitions`() {
        val nyZone = ZoneId.of("America/New_York")

        // 2026-03-08 spring-forward: 02:00 EST jumps to 03:00 EDT; 01:30 -> 04:00 is 1h 30m (5,400,000 ms)
        val springForwardClock = fixedClock(
            year = 2026, month = 3, day = 8,
            hour = 1, minute = 30, zone = nyZone
        )
        assertEquals(5_400_000L, ThemeScheduleResolver.nextBoundaryMillis(springForwardClock))

        // 2026-11-01 fall-back: 02:00 EDT repeats 01:00 EST; 00:30 -> 04:00 is 4h 30m (16,200,000 ms)
        val fallBackClock = fixedClock(
            year = 2026, month = 11, day = 1,
            hour = 0, minute = 30, zone = nyZone
        )
        assertEquals(16_200_000L, ThemeScheduleResolver.nextBoundaryMillis(fallBackClock))
    }

    @Test
    fun `nextBoundaryMillis clamps durations under 1 second to at least 1000 ms`() {
        val subSecondBefore4am = fixedClock(
            hour = 3, minute = 59, second = 59, nano = 500_000_000
        )
        assertEquals(1_000L, ThemeScheduleResolver.nextBoundaryMillis(subSecondBefore4am))

        val oneMsBefore20pm = Clock.fixed(
            ZonedDateTime.of(2026, 12, 18, 20, 0, 0, 0, istZone).toInstant().minusMillis(1L),
            istZone
        )
        assertEquals(1_000L, ThemeScheduleResolver.nextBoundaryMillis(oneMsBefore20pm))
    }
}
