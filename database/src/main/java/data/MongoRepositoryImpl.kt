package data

import android.util.Log
import dev.magus.database.model.Contact
import dev.magus.database.model.Tag
import dev.magus.database.model.toContact
import dev.magus.database.model.toDto
import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.mongodb.kbson.ObjectId
import java.lang.IllegalArgumentException

class MongoRepositoryImpl(val realm: Realm) : MongoRepository {
    override fun getData(): Flow<List<Contact>> {
        Log.d(this.javaClass.name, "getData() called")
        Log.d(this.javaClass.name, "getData() got ${realm.query<Contact>().asFlow().map { it.list }.javaClass}")
        return realm.query<Contact>().asFlow().map { it.list }
    }

    override fun filterData(tag: Tag): Flow<List<Contact>> {
        TODO("Not yet implemented")
    }

    override fun findContact(id: ObjectId): Contact? {
        return realm.query<Contact>(query = "_id = $0", id).first().find()
    }

    override suspend fun insertContact(contact: Contact) {
        realm.write {
            copyToRealm(contact)
        }
    }

    override suspend fun updateContact(contact: Contact) {
        Log.d("MongoRepositoryImpl", "updateContact() fun called with contact $contact.")
        realm.write {
            val queriedContact = query<Contact>(query = "_id == $0", contact._id).first().find()
            Log.d("MongoRepositoryImpl", "Realm is writing to queries contact: $queriedContact")
            queriedContact?.apply {
                name = contact.name
                surname = contact.surname
                patronymic = contact.patronymic
                photoPath = contact.photoPath
                placeOfMeeting = contact.placeOfMeeting
                tags = contact.tags
                telephones = contact.telephones
                dates = contact.dates
                socialNetworks = contact.socialNetworks
                professions = contact.professions
                emails = contact.emails
                appearance = contact.appearance
                contextOfMeeting = contact.contextOfMeeting
                city = contact.city
                street = contact.street
                house = contact.house
                flat = contact.flat
                notes = contact.notes
                site = contact.site
                serverEditTimestamp = contact.serverEditTimestamp
                clientEditTimestamp = System.currentTimeMillis()
            }
            Log.d("MongoRepositoryImpl", "Realm wrote to queries contact, now it is: $queriedContact")
        }
    }

    override suspend fun deleteContact(id: ObjectId) {
        Log.d("MongoRepositoryImpl", "Delete operation requested")
        realm.write {
            val contact = query<Contact>(query = "_id == $0", id).first().find()
            Log.d("MongoRepositoryImpl", "Found contact: $contact")
            try {
                contact?.let {
                    delete(it)
                }
            } catch (e: IllegalArgumentException){
                Log.d("MongoRepositoryImpl", "${e.message}")
            }
        }
    }
}