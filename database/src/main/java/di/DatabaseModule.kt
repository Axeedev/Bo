package di

import RealmMigrationImpl
import android.app.Application
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import android.graphics.Insets.add
import android.system.Os.remove
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import data.MongoRepository
import data.MongoRepositoryImpl
import dev.magus.database.model.Contact
import dev.magus.database.model.Date
import dev.magus.database.model.Email
import dev.magus.database.model.Meeting
import dev.magus.database.model.PhoneNumber
import dev.magus.database.model.PlaceOfMeeting
import dev.magus.database.model.Profession
import dev.magus.database.model.SocialNetwork
import dev.magus.database.model.Tag
import dev.magus.database.model.Topic
import dev.magus.database.model.User
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.migration.AutomaticSchemaMigration
import io.realm.kotlin.schema.RealmPropertyType
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import sync.SyncApi
import sync.SyncInterceptor
import sync.SyncRepository
import sync.SyncRepositoryImpl
import sync.TokenProvider
import sync.TokenProviderImpl
import javax.inject.Singleton


@InstallIn(SingletonComponent::class)
@Module
object DatabaseModule {

    @Singleton
    @Provides
    fun provideRealm(): Realm {
        val config = RealmConfiguration
            .Builder(
                schema = setOf(
                    Contact::class,
                    Date::class,
                    Email::class,
                    PhoneNumber::class,
                    PlaceOfMeeting::class,
                    Profession::class,
                    SocialNetwork::class,
                    Tag::class,
                    Topic::class,
                    User::class,
                    Meeting::class,
                )
            )
            .compactOnLaunch()
            .build()
        return Realm.open(config)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(syncInterceptor: SyncInterceptor): OkHttpClient {

        val interceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(syncInterceptor)
            .addInterceptor(interceptor)
            .build()
    }

    @Singleton
    @Provides
    fun provideMongoRepository(realm: Realm): MongoRepository {
        return MongoRepositoryImpl(realm = realm)
    }

    @Provides
    fun provideTokenProvider(sharedPreferences: SharedPreferences):TokenProvider = TokenProviderImpl(sharedPreferences)


    @Provides
    fun provideInterceptor(tokenProvider: TokenProvider) = SyncInterceptor(tokenProvider)



    @Singleton
    @Provides
    fun provideSyncApi(okHttpClient: OkHttpClient): SyncApi {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
        return Retrofit.Builder()
            .baseUrl("http://192.168.0.143:8081/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SyncApi::class.java)
    }

    @Singleton
    @Provides
    fun provideSyncRepository(
        api: SyncApi,
        preferences: SharedPreferences,
        mongoRepositoryImpl: MongoRepository
    ): SyncRepository {
        return SyncRepositoryImpl(api, preferences, mongoRepositoryImpl)
    }



}