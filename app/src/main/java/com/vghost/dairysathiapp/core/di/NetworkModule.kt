package com.vghost.dairysathiapp.core.di

import android.util.Log
import com.vghost.dairysathiapp.BuildConfig
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.ConnectionPool
import okhttp3.ConnectionSpec
import okhttp3.EventListener
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Converter
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

enum class NetworkTier {
    WIFI_4G,
    CELL_3G,
    CELL_2G,
}

data class NetworkTimeoutPolicy(
    val tier: NetworkTier,
    val connectTimeoutMs: Int,
    val readTimeoutMs: Int,
    val writeTimeoutMs: Int,
    val callTimeoutMs: Long,
    val shouldWarnSlowNetwork: Boolean,
) {
    companion object {
        fun forTier(tier: NetworkTier): NetworkTimeoutPolicy = when (tier) {
            NetworkTier.WIFI_4G -> NetworkTimeoutPolicy(
                tier = tier,
                connectTimeoutMs = 30_000,
                readTimeoutMs = 30_000,
                writeTimeoutMs = 30_000,
                callTimeoutMs = 35_000L,
                shouldWarnSlowNetwork = false,
            )
            NetworkTier.CELL_3G -> NetworkTimeoutPolicy(
                tier = tier,
                connectTimeoutMs = 25_000,
                readTimeoutMs = 25_000,
                writeTimeoutMs = 25_000,
                callTimeoutMs = 30_000L,
                shouldWarnSlowNetwork = true,
            )
            NetworkTier.CELL_2G -> NetworkTimeoutPolicy(
                tier = tier,
                connectTimeoutMs = 10_000,
                readTimeoutMs = 10_000,
                writeTimeoutMs = 10_000,
                callTimeoutMs = 12_000L,
                shouldWarnSlowNetwork = true,
            )
        }
    }
}

interface NetworkTierProvider {
    fun currentTier(): NetworkTier
}

@Singleton
class DefaultNetworkTierProvider @Inject constructor() : NetworkTierProvider {
    override fun currentTier(): NetworkTier = NetworkTier.WIFI_4G
}

object SensitiveDataRedactor {
    private const val REDACTED = "[REDACTED]"

    private val queryParamRegex = Regex(
        pattern = """([?&](?:key|api_key|token|access_token)=)[^&\s#]+""",
        option = RegexOption.IGNORE_CASE,
    )

    private val headerRegex = Regex(
        pattern = """^((?:authorization|x-api-key|cookie|set-cookie)\s*:\s*).*$""",
        options = setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE),
    )

    fun redact(input: String): String {
        val queryMasked = queryParamRegex.replace(input) { match ->
            "${match.groupValues[1]}$REDACTED"
        }
        return headerRegex.replace(queryMasked) { match ->
            "${match.groupValues[1]}$REDACTED"
        }
    }
}

class AdaptiveTimeoutInterceptor(
    private val tierProvider: NetworkTierProvider,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val policy = NetworkTimeoutPolicy.forTier(tierProvider.currentTier())
        chain.call().timeout().timeout(policy.callTimeoutMs, TimeUnit.MILLISECONDS)
        val updatedChain = chain
            .withConnectTimeout(policy.connectTimeoutMs, TimeUnit.MILLISECONDS)
            .withReadTimeout(policy.readTimeoutMs, TimeUnit.MILLISECONDS)
            .withWriteTimeout(policy.writeTimeoutMs, TimeUnit.MILLISECONDS)
        return updatedChain.proceed(updatedChain.request())
    }
}

class RetrofitFactory(
    private val okHttpClient: OkHttpClient,
) {
    fun create(
        baseUrl: String,
        converterFactory: Converter.Factory? = null,
    ): Retrofit {
        val builder = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
        if (converterFactory != null) {
            builder.addConverterFactory(converterFactory)
        }
        return builder.build()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkBindingsModule {

    @Binds
    @Singleton
    abstract fun bindNetworkTierProvider(impl: DefaultNetworkTierProvider): NetworkTierProvider
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val LOG_TAG = "DairySathiHttp"
    private const val MAX_IDLE_CONNECTIONS = 5
    private const val KEEP_ALIVE_MINUTES = 5L
    private const val DEFAULT_TIMEOUT_SECONDS = 30L
    private const val DEFAULT_CALL_TIMEOUT_SECONDS = 35L

    @Provides
    @Singleton
    fun provideConnectionPool(): ConnectionPool =
        ConnectionPool(MAX_IDLE_CONNECTIONS, KEEP_ALIVE_MINUTES, TimeUnit.MINUTES)

    @Provides
    @Singleton
    fun provideEventListenerFactory(): EventListener.Factory =
        EventListener.Factory { EventListener.NONE }

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor { message ->
            Log.d(LOG_TAG, SensitiveDataRedactor.redact(message))
        }.apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        connectionPool: ConnectionPool,
        eventListenerFactory: EventListener.Factory,
        tierProvider: NetworkTierProvider,
        loggingInterceptor: HttpLoggingInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
        .connectionPool(connectionPool)
        .eventListenerFactory(eventListenerFactory)
        .connectTimeout(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(DEFAULT_CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(AdaptiveTimeoutInterceptor(tierProvider))
        .addInterceptor(loggingInterceptor)
        .build()

    @Provides
    @Singleton
    fun provideRetrofitFactory(okHttpClient: OkHttpClient): RetrofitFactory =
        RetrofitFactory(okHttpClient)
}
