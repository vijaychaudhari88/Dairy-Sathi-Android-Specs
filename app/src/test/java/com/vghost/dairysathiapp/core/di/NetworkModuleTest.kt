package com.vghost.dairysathiapp.core.di

import okhttp3.Call
import okhttp3.Callback
import okhttp3.Connection
import okhttp3.ConnectionSpec
import okhttp3.EventListener
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Timeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class NetworkModuleTest {

    @Test
    fun redact_masksQueryKeyParams_andPreservesOthers() {
        val url = "https://example.com/v1?page=2&key=AIzaSyExample123&lang=gu#frag"
        val redacted = SensitiveDataRedactor.redact(url)
        assertEquals("https://example.com/v1?page=2&key=[REDACTED]&lang=gu#frag", redacted)

        val leading = "https://example.com/v1?key=AIzaSyLeading999"
        assertEquals("https://example.com/v1?key=[REDACTED]", SensitiveDataRedactor.redact(leading))
    }

    @Test
    fun redact_masksApiKeyTokenAndAccessToken_caseInsensitive() {
        val input = "https://example.com?API_KEY=abc%2F123&Token=xyz&access_token=tok_456&ok=1"
        val redacted = SensitiveDataRedactor.redact(input)
        assertEquals(
            "https://example.com?API_KEY=[REDACTED]&Token=[REDACTED]&access_token=[REDACTED]&ok=1",
            redacted,
        )
    }

    @Test
    fun redact_masksSensitiveHeaders() {
        val headers = """
            Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.secret
            X-API-Key: my-secret-key
            Cookie: session=abc123
            Set-Cookie: session=def456; HttpOnly
            Accept: application/json
        """.trimIndent()

        val redacted = SensitiveDataRedactor.redact(headers)
        assertTrue(redacted.contains("Authorization: [REDACTED]"))
        assertTrue(redacted.contains("X-API-Key: [REDACTED]"))
        assertTrue(redacted.contains("Cookie: [REDACTED]"))
        assertTrue(redacted.contains("Set-Cookie: [REDACTED]"))
        assertTrue(redacted.contains("Accept: application/json"))
        assertFalse(redacted.contains("eyJhbGciOiJIUzI1NiJ9"))
        assertFalse(redacted.contains("my-secret-key"))
        assertFalse(redacted.contains("abc123"))
        assertFalse(redacted.contains("def456"))
    }

    @Test
    fun timeoutPolicy_forTier_matchesContract() {
        val wifi = NetworkTimeoutPolicy.forTier(NetworkTier.WIFI_4G)
        assertEquals(30_000, wifi.connectTimeoutMs)
        assertEquals(30_000, wifi.readTimeoutMs)
        assertEquals(30_000, wifi.writeTimeoutMs)
        assertEquals(35_000L, wifi.callTimeoutMs)
        assertFalse(wifi.shouldWarnSlowNetwork)

        val g3 = NetworkTimeoutPolicy.forTier(NetworkTier.CELL_3G)
        assertEquals(25_000, g3.connectTimeoutMs)
        assertEquals(25_000, g3.readTimeoutMs)
        assertEquals(25_000, g3.writeTimeoutMs)
        assertEquals(30_000L, g3.callTimeoutMs)
        assertTrue(g3.shouldWarnSlowNetwork)

        val g2 = NetworkTimeoutPolicy.forTier(NetworkTier.CELL_2G)
        assertEquals(10_000, g2.connectTimeoutMs)
        assertEquals(10_000, g2.readTimeoutMs)
        assertEquals(10_000, g2.writeTimeoutMs)
        assertEquals(12_000L, g2.callTimeoutMs)
        assertTrue(g2.shouldWarnSlowNetwork)
    }

    @Test
    fun okHttpClient_usesModernTls_andForbidsCleartext() {
        val client = NetworkModule.provideOkHttpClient(
            connectionPool = NetworkModule.provideConnectionPool(),
            eventListenerFactory = EventListener.Factory { EventListener.NONE },
            tierProvider = DefaultNetworkTierProvider(),
            loggingInterceptor = NetworkModule.provideHttpLoggingInterceptor(),
        )
        assertTrue(client.connectionSpecs.contains(ConnectionSpec.MODERN_TLS))
        assertFalse(client.connectionSpecs.contains(ConnectionSpec.CLEARTEXT))
    }

    @Test
    fun adaptiveTimeoutInterceptor_appliesTierTimeoutsPerRequest() {
        val callTimeout = Timeout()
        val request = Request.Builder().url("https://example.com/ping").build()
        val chain = FakeChain(request = request, callTimeout = callTimeout)
        val interceptor = AdaptiveTimeoutInterceptor(
            tierProvider = object : NetworkTierProvider {
                override fun currentTier(): NetworkTier = NetworkTier.CELL_2G
            },
        )

        interceptor.intercept(chain)

        assertEquals(10_000, chain.connectMs)
        assertEquals(10_000, chain.readMs)
        assertEquals(10_000, chain.writeMs)
        assertEquals(TimeUnit.MILLISECONDS.toNanos(12_000L), callTimeout.timeoutNanos())
    }

    private class FakeChain(
        private val request: Request,
        private val callTimeout: Timeout,
    ) : Interceptor.Chain {
        var connectMs: Int = -1
        var readMs: Int = -1
        var writeMs: Int = -1

        override fun request(): Request = request

        override fun proceed(request: Request): Response = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body("".toResponseBody(null))
            .build()

        override fun connection(): Connection? = null

        override fun call(): Call = object : Call {
            override fun request(): Request = request
            override fun execute(): Response = error("Unused")
            override fun enqueue(responseCallback: Callback) = error("Unused")
            override fun cancel() {}
            override fun isExecuted(): Boolean = false
            override fun isCanceled(): Boolean = false
            override fun timeout(): Timeout = callTimeout
            override fun clone(): Call = this
        }

        override fun connectTimeoutMillis(): Int = connectMs
        override fun withConnectTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = apply {
            connectMs = unit.toMillis(timeout.toLong()).toInt()
        }

        override fun readTimeoutMillis(): Int = readMs
        override fun withReadTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = apply {
            readMs = unit.toMillis(timeout.toLong()).toInt()
        }

        override fun writeTimeoutMillis(): Int = writeMs
        override fun withWriteTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = apply {
            writeMs = unit.toMillis(timeout.toLong()).toInt()
        }
    }
}
