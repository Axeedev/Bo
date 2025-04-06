package di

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

    @Singleton
    @Provides
    fun provideMongoRepository(realm: Realm): MongoRepository {
        return MongoRepositoryImpl(realm = realm)
    }
}