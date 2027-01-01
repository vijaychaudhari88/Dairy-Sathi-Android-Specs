package com.vghost.dairysathiapp.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.security.SecureRandom
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

class IdGeneratorTest {

    private class MutableClock(initialMillis: Long) : Clock() {
        @Volatile
        var nowMillis: Long = initialMillis

        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = this
        override fun instant(): Instant = Instant.ofEpochMilli(nowMillis)
        override fun millis(): Long = nowMillis
    }

    private class FixedNextIntRandom(
        private val provider: (index: Int, bound: Int) -> Int,
    ) : SecureRandom() {
        private var callIndex = 0
        override fun nextInt(bound: Int): Int = provider(callIndex++, bound)
        override fun nextLong(): Long = 0x1234_5678_9ABC_DEF0L
    }

    private val pushIdRegex = Regex("^[0-9A-Za-z]{20}$")
    private val uuidV7Regex = Regex("^[0-9a-f]{8}-[0-9a-f]{4}-7[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$")

    @Test
    fun pushId_100k_uniqueValidAndStrictlyMonotonic() {
        val generator = IdGenerator(Clock.systemUTC(), SecureRandom())
        val count = 100_000
        val seen = HashSet<String>(count)
        var prev: String? = null

        repeat(count) { i ->
            val id = generator.pushId()
            assertEquals("length mismatch at $i", 20, id.length)
            assertTrue("regex mismatch at $i: $id", pushIdRegex.matches(id))
            assertTrue("collision at $i: $id", seen.add(id))
            if (prev != null) {
                assertTrue("not strictly monotonic at $i: $prev >= $id", prev!! < id)
            }
            prev = id
        }
    }

    @Test
    fun uuidV7_10k_uniqueValidAndStrictlyChronological() {
        val generator = IdGenerator(Clock.systemUTC(), SecureRandom())
        val count = 10_000
        val seen = HashSet<String>(count)
        var prev: String? = null

        repeat(count) { i ->
            val id = generator.uuidV7()
            assertEquals("length mismatch at $i", 36, id.length)
            assertTrue("regex mismatch at $i: $id", uuidV7Regex.matches(id))
            assertTrue("collision at $i: $id", seen.add(id))
            if (prev != null) {
                assertTrue("not strictly chronological at $i: $prev >= $id", prev!! < id)
            }
            prev = id
        }
    }

    @Test
    fun coldNegativeEpoch_clampsToZeroWithoutCrashOrWrap() {
        val clock = MutableClock(-5_000L)
        val generator = IdGenerator(clock, SecureRandom())

        val push = generator.pushId()
        assertTrue("pushId should left-pad zero epoch: $push", push.startsWith("00000000"))
        assertTrue(pushIdRegex.matches(push))

        val uuid = generator.uuidV7()
        assertTrue("uuidV7 should start with zero epoch: $uuid", uuid.startsWith("00000000-0000-7"))
        assertTrue(uuidV7Regex.matches(uuid))
    }

    @Test
    fun backwardClockJump_clampsAndStaysStrictlyMonotonic() {
        val clock = MutableClock(1_700_000_000_000L)
        val generator = IdGenerator(clock, SecureRandom())

        val p1 = generator.pushId()
        val u1 = generator.uuidV7()

        clock.nowMillis -= 3_600_000L
        val p2 = generator.pushId()
        val u2 = generator.uuidV7()

        clock.nowMillis = -5_000L
        val p3 = generator.pushId()
        val u3 = generator.uuidV7()

        assertTrue("$p1 < $p2 < $p3", p1 < p2 && p2 < p3)
        assertTrue("$u1 < $u2 < $u3", u1 < u2 && u2 < u3)
    }

    @Test
    fun pushId_partialCarry_stopsAtCorrectDigit() {
        val clock = MutableClock(1_700_000_000_000L)
        val random = FixedNextIntRandom { index, _ -> if (index == 11) 61 else 0 }
        val generator = IdGenerator(clock, random)

        val first = generator.pushId()
        val second = generator.pushId()

        assertEquals(first.take(8), second.take(8))
        assertEquals("00000000000z", first.substring(8))
        assertEquals("000000000010", second.substring(8))
    }

    @Test
    fun pushId_fullSuffixCarry_advancesTimestampAndResetsSuffixToZeros() {
        val clock = MutableClock(1_700_000_000_000L)
        val random = FixedNextIntRandom { _, _ -> 61 }
        val generator = IdGenerator(clock, random)

        val first = generator.pushId()
        val second = generator.pushId()

        assertEquals("zzzzzzzzzzzz", first.substring(8))
        assertEquals("000000000000", second.substring(8))
        assertTrue("timestamp prefix must advance: $first -> $second", first.take(8) < second.take(8))
    }

    @Test
    fun uuidV7_frozenClockOverflow_advancesEmbeddedMsCleanly() {
        val startMs = 1_700_000_000_000L
        val clock = MutableClock(startMs)
        val generator = IdGenerator(clock, SecureRandom())

        val count = 5_000
        val seen = HashSet<String>(count)
        var prev: String? = null
        var firstMs = -1L
        var lastMs = -1L

        repeat(count) { i ->
            val id = generator.uuidV7()
            assertTrue("invalid uuidV7 at $i: $id", uuidV7Regex.matches(id))
            assertTrue("collision at $i: $id", seen.add(id))
            if (prev != null) {
                assertTrue("not sorted at $i: $prev >= $id", prev!! < id)
            }
            val embeddedMs = id.replace("-", "").take(12).toLong(16)
            if (i == 0) firstMs = embeddedMs
            lastMs = embeddedMs
            prev = id
        }

        assertEquals(startMs, firstMs)
        assertTrue("expected embedded ms to advance beyond $startMs, got $lastMs", lastMs > startMs)
    }

    @Test
    fun upperBoundOverflow_throwsWithoutCorruptingState() {
        // PushID carry overflow at MAX_PUSH_MS
        val pushClock = MutableClock(IdGenerator.MAX_PUSH_MS)
        val pushGenerator = IdGenerator(pushClock, FixedNextIntRandom { _, _ -> 61 })
        val lastValidPush = pushGenerator.pushId()
        assertTrue(pushIdRegex.matches(lastValidPush))

        assertThrowsIllegalState { pushGenerator.pushId() }
        // Must still throw on subsequent call (state not wiped to all '0's)
        assertThrowsIllegalState { pushGenerator.pushId() }

        // PushID corrupted future clock > MAX_PUSH_MS
        val futurePushClock = MutableClock(IdGenerator.MAX_PUSH_MS + 1)
        val futurePushGen = IdGenerator(futurePushClock, SecureRandom())
        assertThrowsIllegalState { futurePushGen.pushId() }

        // UUIDv7 rand_a overflow at MAX_UUID_MS (seed = 0x07FF => 2,048 valid increments, #2,049 overflows)
        val uuidClock = MutableClock(IdGenerator.MAX_UUID_MS)
        val uuidGenerator = IdGenerator(
            uuidClock,
            FixedNextIntRandom { _, _ -> IdGenerator.UUID_SEQ_SEED_BOUND - 1 },
        )
        repeat(2_049) {
            val id = uuidGenerator.uuidV7()
            assertTrue(uuidV7Regex.matches(id))
        }
        assertThrowsIllegalState { uuidGenerator.uuidV7() }
        assertThrowsIllegalState { uuidGenerator.uuidV7() }

        // UUIDv7 corrupted future clock > MAX_UUID_MS
        val futureUuidClock = MutableClock(IdGenerator.MAX_UUID_MS + 1)
        val futureUuidGen = IdGenerator(futureUuidClock, SecureRandom())
        assertThrowsIllegalState { futureUuidGen.uuidV7() }
    }

    @Test
    fun multiThreadedContention_zeroCollisionsAndValidFormat() {
        val generator = IdGenerator(Clock.systemUTC(), SecureRandom())
        val threads = 4
        val pushPerThread = 5_000
        val uuidPerThread = 2_000
        val pool = Executors.newFixedThreadPool(threads)
        val latch = CountDownLatch(threads)
        val error = AtomicReference<Throwable?>(null)
        val pushIds = ConcurrentHashMap.newKeySet<String>()
        val uuidIds = ConcurrentHashMap.newKeySet<String>()

        repeat(threads) {
            pool.submit {
                try {
                    repeat(pushPerThread) {
                        val id = generator.pushId()
                        assertTrue("invalid pushId: $id", pushIdRegex.matches(id))
                        assertTrue("pushId collision: $id", pushIds.add(id))
                    }
                    repeat(uuidPerThread) {
                        val id = generator.uuidV7()
                        assertTrue("invalid uuidV7: $id", uuidV7Regex.matches(id))
                        assertTrue("uuidV7 collision: $id", uuidIds.add(id))
                    }
                } catch (t: Throwable) {
                    error.compareAndSet(null, t)
                } finally {
                    latch.countDown()
                }
            }
        }

        assertTrue("timed out waiting for worker threads", latch.await(30, TimeUnit.SECONDS))
        pool.shutdown()
        error.get()?.let { throw it }

        assertEquals(threads * pushPerThread, pushIds.size)
        assertEquals(threads * uuidPerThread, uuidIds.size)
    }

    private fun assertThrowsIllegalState(block: () -> Unit) {
        try {
            block()
            fail("Expected IllegalStateException")
        } catch (_: IllegalStateException) {
            // expected
        }
    }
}
