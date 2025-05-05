package data

import android.util.Log
import dev.magus.database.model.Contact
import dev.magus.database.model.Meeting
import dev.magus.database.model.Tag
import dev.magus.database.model.toContact
import dev.magus.database.model.toDto
import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query
import io.realm.kotlin.ext.toRealmList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.mongodb.kbson.ObjectId
import java.lang.IllegalArgumentException

class MongoRepositoryImpl(val realm: Realm) : MongoRepository {
    override fun getAllContacts(): Flow<List<Contact>> {
        return realm.query<Contact>().asFlow().map { it.list }
    }

    override fun filterContacts(tag: Tag): Flow<List<Contact>> {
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

    override fun getContactFlow(id: ObjectId): Flow<Contact?> {
        return realm.query<Contact>("_id == $0", id).asFlow().map { results ->
            results.list.firstOrNull()
        }
    }

    override fun getAllMeetings(): Flow<List<Meeting>> {
        return realm.query<Meeting>().asFlow().map { it.list }
    }

    override fun filterMeetings(contact: Contact): Flow<List<Meeting>> {
        TODO("Not yet implemented")
    }

    override fun findMeeting(id: ObjectId): Meeting? {
        return realm.query<Meeting>(query = "_id = $0", id).first().find()
    }

    override suspend fun insertMeeting(meeting: Meeting) {
        realm.write { copyToRealm(meeting) }
    }

    override suspend fun deleteMeeting(id: ObjectId) {
        realm.write {
            val meeting = query<Meeting>(query = "_id == $0", id).first().find()
            try {
                meeting?.let {
                    delete(it)
                }
            } catch (e: IllegalArgumentException){
                Log.d("MongoRepositoryImpl", "${e.message}")
            }
        }
    }

    override fun getMeetingFlow(id: ObjectId): Flow<Meeting?> {
        return realm.query<Meeting>("_id == $0", id).asFlow().map { results ->
            results.list.firstOrNull()
        }
    }

    override suspend fun updateMeeting(meeting: Meeting) {
        realm.write {
            val queriedMeeting = query<Meeting>(query = "_id == $0", meeting._id).first().find()
            Log.d("MongoRepositoryImpl", "Realm is writing to queries meeting: $queriedMeeting")
            queriedMeeting?.apply {
                timestamp = meeting.timestamp
                description = meeting.description
                contactsIds = meeting.contactsIds
                topics = meeting.topics
            }
            Log.d("MongoRepositoryImpl", "Realm wrote to queries meeting, now it is: $queriedMeeting")
        }
    }
}