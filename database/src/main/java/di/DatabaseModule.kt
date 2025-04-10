package di

import android.app.Application
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import data.MongoRepository
import data.MongoRepositoryImpl
import dev.magus.database.model.Contact
import dev.magus.database.model.Date
import dev.magus.database.model.Email
import dev.magus.database.model.PhoneNumber
import dev.magus.database.model.PlaceOfMeeting
import dev.magus.database.model.Profession
import dev.magus.database.model.SocialNetwork
import dev.magus.database.model.Tag
import dev.magus.database.model.Topic
import dev.magus.database.model.User
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import sync.SyncApi
import sync.SyncRepository
import sync.SyncRepositoryImpl
import javax.inject.Singleton


@InstallIn(SingletonComponent::class)
@Module
object DatabaseModule {
    //    const val SHARED_PREFERENCES_KEY = "shared_preferences"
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
                    User::class
                )
            )
            .compactOnLaunch()
            .build()
        return Realm.open(config)
    }

    @Singleton
    @Provides
    fun provideMongoRepository(realm: Realm): MongoRepository {
        return MongoRepositoryImpl(realm = realm)
    }

    @Singleton
    @Provides
    fun provideSyncApi(okHttpClient: OkHttpClient): SyncApi {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
        return Retrofit.Builder()
            .baseUrl("http://192.168.0.193:8080/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SyncApi::class.java)
    }

    @Singleton
    @Provides
    fun provideSyncRepository(
        api: SyncApi,
        preferences: SharedPreferences
    ): SyncRepositoryImpl {
        return SyncRepositoryImpl(api, preferences)
    }

//    @Provides
//    @Singleton
//    fun provideSharedPreferences(app: Application): SharedPreferences {
//        return app.getSharedPreferences(SHARED_PREFERENCES_KEY, MODE_PRIVATE)
//    }


}