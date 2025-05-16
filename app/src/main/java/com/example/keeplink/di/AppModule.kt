package com.example.keeplink.di

import android.app.Application
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import androidx.work.WorkManager
import com.example.keeplink.ai.AiFeatureApi
import com.example.keeplink.ai.AiRepository
import com.example.keeplink.ai.AiRepositoryImpl
import com.example.keeplink.auth.AuthApi
import com.example.keeplink.auth.AuthRepository
import com.example.keeplink.auth.AuthRepositoryImpl
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import data.MongoRepository
import data.MongoRepositoryImpl
import di.AiHttpClient
import di.BasicHttpClient
import io.realm.kotlin.Realm
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.create
import shared_preferences.UserAuthDataRepositoryImpl
import sync.SyncInterceptor
import sync.SyncRepository
import java.util.concurrent.TimeUnit
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    const val BASE_URL = "http://172.24.112.1:8081/"

    @Provides
    @Singleton
    fun provideAuthApi(@BasicHttpClient okHttpClient: OkHttpClient): AuthApi {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL) // not localhost, local for emulator. Use PC IP
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AuthApi::class.java)
    }

    @AiHttpClient
    @Provides
    fun provideAiHttpClient(
        syncInterceptor: SyncInterceptor
    ): OkHttpClient {
        val interceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .readTimeout(180, TimeUnit.SECONDS)
            .addInterceptor(interceptor)
            .addInterceptor(syncInterceptor)
            .build()
    }

    @Singleton
    @Provides
    fun provideAiApi(@AiHttpClient okHttpClient: OkHttpClient) : AiFeatureApi {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AiFeatureApi::class.java)
    }

    @Singleton
    @Provides
    fun provideAiRepository(
        api: AiFeatureApi,
        mongoRepositoryImpl: MongoRepository,
        syncRepositoryImpl: SyncRepository
    ): AiRepository {
        return AiRepositoryImpl(
            mongoRepositoryImpl,
            api,
            syncRepositoryImpl
        )
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        api: AuthApi,
        userAuthDataRepository: UserAuthDataRepositoryImpl, 
        syncRepositoryImpl: SyncRepository
    ): AuthRepository {
        return AuthRepositoryImpl(api, userAuthDataRepository, syncRepositoryImpl)
    }

    @Provides
    @Singleton
    fun provideApplicationContext(application: Application): Context = application.applicationContext

    @Provides
    @Singleton
    fun provideWorkManager(
        context: Context,
    ): WorkManager {
        return WorkManager.getInstance(context)
    }
}