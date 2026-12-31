package com.threedollar.network.di

import android.content.Context
import com.chuckerteam.chucker.api.ChuckerCollector
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.threedollar.common.utils.GlobalEvent
import com.threedollar.common.utils.SharedPrefUtils
import com.threedollar.network.BuildConfig
import com.threedollar.network.api.AddressApi
import com.threedollar.network.api.FeedApi
import com.threedollar.network.api.InterestAreaApi
import com.threedollar.network.api.KakaoLoginApi
import com.threedollar.network.api.LoginApi
import com.threedollar.network.api.ServerApi
import com.threedollar.network.api.ServiceCreatorApi
import com.threedollar.network.api.StoreApi
import com.threedollar.network.api.StoreMenuExtractionApi
import com.threedollar.network.interceptor.ABTestInterceptor
import com.threedollar.network.sdui.core.gson.SDUIGson
import com.threedollar.network.util.AppUserAgent
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val KAKAO_LOGIN_URL = "https://kauth.kakao.com/"
    private const val BASE_URL: String = BuildConfig.BASE_URL
    private const val TIME_OUT_SEC = 5L
    private const val MENU_EXTRACTION_TIME_OUT_SEC = 60L

    @Qualifier
    @Retention(AnnotationRetention.BINARY)
    annotation class NoHeaderOkhttpClient

    @Qualifier
    @Retention(AnnotationRetention.BINARY)
    annotation class OkhttpClient

    @Provides
    @Singleton
    fun getLoggerInterceptor() = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    @Provides
    @Singleton
    fun authInterceptor() = Authenticator { _, response ->
        if (response.code == 401) {
            GlobalEvent.triggerLogout()
        }
        return@Authenticator null
    }

    @Singleton
    @Provides
    @OkhttpClient
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
        sharedPrefUtils: SharedPrefUtils,
        interceptor: HttpLoggingInterceptor,
        authenticator: Authenticator,
        abTestInterceptor: ABTestInterceptor,
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .addInterceptor {
                val request = it.request().newBuilder()
                    .removeHeader("User-Agent")
                    .addHeader("User-Agent", AppUserAgent.value)
                    .addHeader(
                        "Authorization",
                        sharedPrefUtils.getAccessToken() ?: ""
                    )
                    .addHeader(
                        "X-ANDROID-SERVICE-VERSION",
                        BuildConfig.BUILD_TYPE + "_" + BuildConfig.VERSION_NAME
                    )
                    .build()

                it.proceed(request)
            }
            .addInterceptor(abTestInterceptor)
            .addInterceptor(chuckerInterceptor(context))
            .authenticator(authenticator)
            .connectTimeout(TIME_OUT_SEC, TimeUnit.SECONDS)
            .build()

    private fun chuckerInterceptor(context: Context): ChuckerInterceptor =
        ChuckerInterceptor.Builder(context)
            .collector(ChuckerCollector(context, showNotification = false))
            .build()

    @Singleton
    @Provides
    @NoHeaderOkhttpClient
    fun provideNoHeaderOkHttpClient(interceptor: HttpLoggingInterceptor): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .connectTimeout(TIME_OUT_SEC, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun provideAddressApi(@OkhttpClient okHttpClient: OkHttpClient): AddressApi =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
            .create(AddressApi::class.java)

    @Provides
    @Singleton
    fun provideInterestAreaApi(@OkhttpClient okHttpClient: OkHttpClient): InterestAreaApi =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
            .create(InterestAreaApi::class.java)

    @Provides
    @Singleton
    fun provideServerApiApi(@OkhttpClient okHttpClient: OkHttpClient): ServerApi =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
            .create(ServerApi::class.java)

    @Provides
    @Singleton
    fun provideKakaoLoginApi(@NoHeaderOkhttpClient okHttpClient: OkHttpClient): KakaoLoginApi =
        Retrofit.Builder()
            .baseUrl(KAKAO_LOGIN_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
            .create(KakaoLoginApi::class.java)

    @Provides
    @Singleton
    fun provideLoginApi(@OkhttpClient okHttpClient: OkHttpClient): LoginApi =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
            .create(LoginApi::class.java)

    @Provides
    @Singleton
    fun provideStoreMenuExtractionApi(@OkhttpClient okHttpClient: OkHttpClient): StoreMenuExtractionApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .client(
            okHttpClient.newBuilder()
                .readTimeout(MENU_EXTRACTION_TIME_OUT_SEC, TimeUnit.SECONDS)
                .writeTimeout(MENU_EXTRACTION_TIME_OUT_SEC, TimeUnit.SECONDS)
                .build()
        )
        .build()
        .create(StoreMenuExtractionApi::class.java)

    @Provides
    @Singleton
    fun provideStoreApi(@OkhttpClient okHttpClient: OkHttpClient) = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create(SDUIGson.provideGson()))
        .client(okHttpClient)
        .build()
        .create(StoreApi::class.java)

    @Provides
    @Singleton
    fun provideFeedApi(@OkhttpClient okHttpClient: OkHttpClient) = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .client(okHttpClient)
        .build()
        .create(FeedApi::class.java)

    @Provides
    @Singleton
    fun provideServiceCreatorApi(@OkhttpClient okHttpClient: OkHttpClient): ServiceCreatorApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .client(okHttpClient)
        .build()
        .create(ServiceCreatorApi::class.java)
}
