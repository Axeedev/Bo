package com.example.keeplink.di

import android.app.Application
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import com.example.keeplink.auth.AuthApi
import com.example.keeplink.auth.AuthRepository
import com.example.keeplink.auth.AuthRepositoryImpl
import com.example.keeplink.auth.RefreshTokenInterceptor
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.create
import javax.inject.Singleton

const val SHARED_PREFERENCES_KEY = "shared_preferences"

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideRefreshTokenInterceptor(@ApplicationContext context: Context): RefreshTokenInterceptor {
        return RefreshTokenInterceptor(context)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(refreshTokenInterceptor: RefreshTokenInterceptor): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(refreshTokenInterceptor)
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApi(okHttpClient: OkHttpClient): AuthApi {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory()) // Добавьте эту строку
            .build()

        return Retrofit.Builder()
            .baseUrl("http://192.168.0.193:8080/") // not localhost, local for emulator. Use PC IP
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AuthApi::class.java)
    }

    @Provides
    @Singleton
    fun provideSharedPreferences(app: Application): SharedPreferences {
        return app.getSharedPreferences(SHARED_PREFERENCES_KEY, MODE_PRIVATE)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(api: AuthApi, preferences: SharedPreferences): AuthRepository {
        return AuthRepositoryImpl(api, preferences)
    }
}