package com.vghost.dairysathiapp.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

class DualTimestampTest {

    private class MutableClock(initialMillis: Long) : Clock() {
        @Volatile
        var nowMillis: Long = initialMillis

        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = this
        override fun instant(): Instant = Instant.ofEpochMilli(nowMillis)
        override fun millis(): Long = nowMillis
    }

    private val istZone: ZoneId = ZoneId.of("Asia/Kolkata")
    private val oneHourMs: Long = 3_600_000L
    private val thirtyDaysMs: Long = 30L * 86_400_000L

    private fun newProvider(
        initialMillis: Long = 1_766_470_500_000L, // 2025-12-23T06:15:00.000Z
        zone: ZoneId = istZone,
        rawMillis: () -> Long = { 1_700_000_000_000L },
    ): Pair<MutableClock, DualTimestampProvider> {
        val clock = MutableClock(initialMillis)
        val provider = DualTimestampProvider(
            clock = clock,
            zoneProvider = { zone },
            rawMillisProvider = rawMillis,
        )
        return clock to provider
    }

    @Test
    fun rollingWindow_fiveSamplesAndFifoEviction() {
        val (clock, provider) = newProvider()
        val base = clock.nowMillis

        val offsets = listOf(100L, 200L, 300L, 400L, 500L)
        offsets.forEachIndexed { idx, off ->
            val result = provider.recordOffset(serverTimeMs = base + off, deviceTimeMs = base)
            assertTrue(result.accepted)
            assertFalse(result.outlierRejected)
            assertFalse(result.clockDriftDetected)
            assertEquals(idx + 1, result.sampleCount)
        }
        assertEquals(300L, provider.avgOffsetMs())

        // 6th sample evicts 100L -> [200, 300, 400, 500, 600] => avg 400L
        val sixth = provider.recordOffset(serverTimeMs = base + 600L, deviceTimeMs = base)
        assertTrue(sixth.accepted)
        assertEquals(5, sixth.sampleCount)
        assertEquals(400L, sixth.avgOffsetMs)
        assertEquals(listOf(200L, 300L, 400L, 500L, 600L), provider.snapshotOffsets())
    }

    @Test
    fun coldStart_zeroOffsets_flagsClockUnverifiedAndEstimated() {
        val (_, provider) = newProvider()
        assertEquals(0L, provider.avgOffsetMs())
        assertNull(provider.clockDriftEvent.value)

        val stamp = provider.now(isOffline = false)
        assertTrue(stamp.clockUnverified)
        assertEquals(TimestampConfidence.ESTIMATED, stamp.timestampConfidence)
        assertFalse(stamp.clockDriftDetected)
    }

    @Test
    fun confidence_offlineIsEstimated_onlineCalibratedIsVerified() {
        val (clock, provider) = newProvider()
        provider.recordOffset(serverTimeMs = clock.nowMillis + 500L, deviceTimeMs = clock.nowMillis)

        val offline = provider.now(isOffline = true)
        assertEquals(TimestampConfidence.ESTIMATED, offline.timestampConfidence)
        assertFalse(offline.clockUnverified)

        val online = provider.now(isOffline = false)
        assertEquals(TimestampConfidence.VERIFIED, online.timestampConfidence)
        assertFalse(online.clockUnverified)
    }

    @Test
    fun driftBoundary_positiveAndNegativeOneHour_andClearKeepsDriftedFlag() {
        val (clock, provider) = newProvider()
        val base = clock.nowMillis

        // Exact +1h and -1h do NOT trigger drift (strictly >)
        assertFalse(provider.recordOffset(base + oneHourMs, base).clockDriftDetected)
        assertNull(provider.clockDriftEvent.value)
        assertFalse(provider.recordOffset(base - oneHourMs, base).clockDriftDetected)
        assertNull(provider.clockDriftEvent.value)

        // +1h + 1ms triggers drift
        val pos = provider.recordOffset(base + oneHourMs + 1L, base)
        assertTrue(pos.clockDriftDetected)
        assertFalse(pos.outlierRejected)
        assertNotNull(provider.clockDriftEvent.value)
        assertEquals(oneHourMs + 1L, provider.clockDriftEvent.value?.offsetMs)

        // clearDriftEvent nulls StateFlow but leaves now().clockDriftDetected true
        provider.clearDriftEvent()
        assertNull(provider.clockDriftEvent.value)
        assertTrue(provider.now().clockDriftDetected)

        // Non-drifted sync clears now().clockDriftDetected
        assertFalse(provider.recordOffset(base, base).clockDriftDetected)
        assertFalse(provider.now().clockDriftDetected)

        // -1h - 1ms triggers drift
        val neg = provider.recordOffset(base - oneHourMs - 1L, base)
        assertTrue(neg.clockDriftDetected)
        assertEquals(-(oneHourMs + 1L), provider.clockDriftEvent.value?.offsetMs)
    }

    @Test
    fun drift_freshFiveHourJumpFlagsNowEvenWhenAverageIsOneHour() {
        val (clock, provider) = newProvider()
        val base = clock.nowMillis
        repeat(4) { provider.recordOffset(base, base) }

        val res = provider.recordOffset(base + 5L * oneHourMs, base)
        assertTrue(res.clockDriftDetected)
        assertEquals(oneHourMs, provider.avgOffsetMs())
        assertTrue(provider.now().clockDriftDetected)
    }

    @Test
    fun outlierBoundary_thirtyDaysAndLongOverflow() {
        val (clock, provider) = newProvider()
        val base = clock.nowMillis

        // Exact +30d and -30d are accepted
        assertTrue(provider.recordOffset(base + thirtyDaysMs, base).accepted)
        assertTrue(provider.recordOffset(base - thirtyDaysMs, base).accepted)
        assertEquals(2, provider.snapshotOffsets().size)
        val avgBeforeOutlier = provider.avgOffsetMs()

        // +(30d + 1ms) and -(30d + 1ms) rejected without mutating window
        val posOutlier = provider.recordOffset(base + thirtyDaysMs + 1L, base)
        assertFalse(posOutlier.accepted)
        assertTrue(posOutlier.outlierRejected)
        assertTrue(posOutlier.clockDriftDetected)
        assertEquals(2, provider.snapshotOffsets().size)
        assertEquals(avgBeforeOutlier, provider.avgOffsetMs())
        assertTrue(provider.clockDriftEvent.value?.outlierRejected == true)

        val negOutlier = provider.recordOffset(base - thirtyDaysMs - 1L, base)
        assertFalse(negOutlier.accepted)
        assertTrue(negOutlier.outlierRejected)
        assertTrue(negOutlier.clockDriftDetected)
        assertEquals(avgBeforeOutlier, provider.avgOffsetMs())

        // Long subtraction overflows caught cleanly
        val overflowPos = provider.recordOffset(Long.MAX_VALUE, Long.MIN_VALUE)
        assertFalse(overflowPos.accepted)
        assertTrue(overflowPos.outlierRejected)
        assertNull(overflowPos.offsetMs)
        assertNull(provider.clockDriftEvent.value?.offsetMs)

        val overflowNeg = provider.recordOffset(Long.MIN_VALUE, Long.MAX_VALUE)
        assertFalse(overflowNeg.accepted)
        assertTrue(overflowNeg.outlierRejected)
        assertNull(overflowNeg.offsetMs)
    }

    @Test
    fun formatting_localIstAndUtcOffsets_negativeAvg_andFixedMillisLexSort() {
        val base = 1_766_470_500_000L // 2025-12-23T06:15:00.000Z
        val (clock, istProvider) = newProvider(initialMillis = base, zone = istZone)
        istProvider.recordOffset(serverTimeMs = base - 2_000L, deviceTimeMs = base)

        val istStamp = istProvider.now()
        assertTrue("expected +05:30 suffix: ${istStamp.userRecordedAtIsoTz}", istStamp.userRecordedAtIsoTz.endsWith("+05:30"))
        assertTrue("expected .000Z suffix: ${istStamp.serverNormalizedAtUtcIso}", istStamp.serverNormalizedAtUtcIso.endsWith(".000Z"))
        assertEquals(base, istStamp.userRecordedAtEpochMs)
        assertEquals(base - 2_000L, istStamp.serverNormalizedAtEpochMs)

        // Exact-second .000Z must sort strictly before .500Z
        clock.nowMillis = base + 500L
        val halfSecStamp = istProvider.now()
        assertTrue(
            "${istStamp.serverNormalizedAtUtcIso} should sort < ${halfSecStamp.serverNormalizedAtUtcIso}",
            istStamp.serverNormalizedAtUtcIso < halfSecStamp.serverNormalizedAtUtcIso,
        )

        // Local UTC zone emits numeric +00:00 (not Z)
        val (_, utcLocalProvider) = newProvider(initialMillis = base, zone = ZoneOffset.UTC)
        assertTrue(utcLocalProvider.now().userRecordedAtIsoTz.endsWith("+00:00"))
    }

    @Test
    fun rawSystemStamp_immuneToOffsetDriftAndMutatedClock() {
        val rawMs = 1_700_000_000_123L
        val (clock, provider) = newProvider(rawMillis = { rawMs })

        provider.recordOffset(serverTimeMs = clock.nowMillis + 2L * oneHourMs, deviceTimeMs = clock.nowMillis)
        val driftEventBefore = provider.clockDriftEvent.value
        assertNotNull(driftEventBefore)

        clock.nowMillis += 10L * 86_400_000L
        val raw = provider.rawSystemStamp()

        assertEquals(rawMs, raw.userRecordedAtEpochMs)
        assertEquals(rawMs, raw.serverNormalizedAtEpochMs)
        assertEquals(TimestampConfidence.ESTIMATED, raw.timestampConfidence)
        assertFalse(raw.clockDriftDetected)
        assertFalse(raw.clockUnverified)
        assertEquals(driftEventBefore, provider.clockDriftEvent.value)
    }

    @Test
    fun snapshotAndRestore_filtersInvalidCapsAtFiveAndIsSilent() {
        val (_, provider) = newProvider()
        val snapshot = provider.snapshotOffsets()
        assertTrue(snapshot.isEmpty())

        provider.restoreOffsets(
            listOf(
                Long.MIN_VALUE,
                thirtyDaysMs + 1L,
                100L,
                200L,
                300L,
                400L,
                500L,
                2L * oneHourMs,
            ),
        )
        assertEquals(listOf(200L, 300L, 400L, 500L, 2L * oneHourMs), provider.snapshotOffsets())
        // Restore does not emit ClockDriftEvent
        assertNull(provider.clockDriftEvent.value)
        assertTrue(provider.now().clockDriftDetected)

        // All-invalid restore resets cleanly to cold-start unverified
        provider.restoreOffsets(listOf(Long.MIN_VALUE, -(thirtyDaysMs + 1L)))
        assertTrue(provider.snapshotOffsets().isEmpty())
        assertTrue(provider.now().clockUnverified)
        assertFalse(provider.now().clockDriftDetected)
    }

    @Test
    fun multiThreadedStress_concurrentRecordNowSnapshotRestore() {
        val (clock, provider) = newProvider()
        val base = clock.nowMillis
        val threads = 4
        val pool = Executors.newFixedThreadPool(threads)
        val latch = CountDownLatch(threads)
        val error = AtomicReference<Throwable?>(null)

        repeat(threads) { t ->
            pool.submit {
                try {
                    repeat(500) { i ->
                        when ((t + i) % 4) {
                            0 -> provider.recordOffset(base + (i % 50) * 100L, base)
                            1 -> provider.now(isOffline = i % 2 == 0)
                            2 -> assertTrue(provider.snapshotOffsets().size <= 5)
                            3 -> provider.restoreOffsets(listOf(10L, 20L, Long.MIN_VALUE, 30L))
                        }
                    }
                } catch (ex: Throwable) {
                    error.compareAndSet(null, ex)
                } finally {
                    latch.countDown()
                }
            }
        }

        assertTrue(latch.await(20, TimeUnit.SECONDS))
        pool.shutdown()
        error.get()?.let { throw it }
        assertTrue(provider.snapshotOffsets().size <= 5)
    }
}
