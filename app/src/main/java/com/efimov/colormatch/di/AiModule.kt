package com.efimov.colormatch.di

import com.efimov.colormatch.BuildConfig
import com.efimov.colormatch.data.remote.api.GigaChatApiService
import com.efimov.colormatch.data.remote.repository.AiRepositoryImpl
import com.efimov.colormatch.domain.repository.AiRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * DI модуль для AI-функционала
 */
@Module
@InstallIn(SingletonComponent::class)
object AiModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        // Создаем TrustManager, который доверяет всем сертификатам (для работы со Сбером без установки сертификатов Минцифры)
        val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        })

        val sslContext = SSLContext.getInstance("SSL")
        sslContext.init(null, trustAllCerts, SecureRandom())

        return OkHttpClient.Builder()
            .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
            .hostnameVerifier { _, _ -> true } // Игнорируем проверку хоста
            .addInterceptor { chain ->
                val original = chain.request()
                val requestBuilder = original.newBuilder()
                    .header("Content-Type", "application/json")
                
                // Для GigaChat авторизация управляется в репозитории (Basic для токена, Bearer для чата)
                // поэтому здесь не добавляем фиксированный хедер
                
                val request = requestBuilder.build()
                chain.proceed(request)
            }
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
            )
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideGigaChatApiService(okHttpClient: OkHttpClient): GigaChatApiService {
        return Retrofit.Builder()
            .baseUrl(GigaChatApiService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GigaChatApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAiRepository(apiService: GigaChatApiService): AiRepository {
        return AiRepositoryImpl(apiService)
    }
}