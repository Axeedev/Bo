package data

import android.util.Log
import dev.magus.database.model.Contact
import dev.magus.database.model.Meeting
import dev.magus.database.model.Tag
import io.realm.kotlin.Realm
import io.realm.kotlin.UpdatePolicy
import io.realm.kotlin.ext.isFrozen
import io.realm.kotlin.ext.query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.mongodb.kbson.ObjectId
import shared_preferences.UserAuthDataRepository
import java.lang.IllegalArgumentException

private const val TAG = "MongoRepositoryImpl"

class MongoRepositoryImpl(
    val realm: Realm,
    private val userAuthDataRepository: UserAuthDataRepository,
) : MongoRepository {
    override fun getAllContacts(): Flow<List<Contact>> {
        return realm.query<Contact>().asFlow().map { it.list }
    }

    override fun filterContacts(tag: Tag): Flow<List<Contact>> {
        TODO("Not yet implemented")
    }

    override fun findContact(id: ObjectId): Contact? {
        return realm.query<Contact>(query = "_id = $0", id).first().find()
    }

    override suspend fun insertContact(contact: Contact, clientEditTimestamp: Long) {
        Log.i(TAG, "Realm is writing new contact: $contact")
        try {
            realm.write {
                copyToRealm(
                    Contact().apply {
                        this._id = contact._id
                        this.name = contact.name
                        this.surname = contact.surname
                        this.patronymic = contact.patronymic
                        this.photoPath = contact.photoPath
                        this.placeOfMeeting = contact.placeOfMeeting
                        this.tags = contact.tags
                        this.telephones = contact.telephones
                        this.dates = contact.dates
                        this.socialNetworks = contact.socialNetworks
                        this.professions = contact.professions
                        this.emails = contact.emails
                        this.appearance = contact.appearance
                        this.contextOfMeeting = contact.contextOfMeeting
                        this.city = contact.city
                        this.street = contact.street
                        this.house = contact.house
                        this.flat = contact.flat
                        this.notes = contact.notes
                        this.site = contact.site
                        this.serverEditTimestamp = contact.serverEditTimestamp
                        this.clientEditTimestamp = clientEditTimestamp
                        this.deletionTimestamp = contact.deletionTimestamp
                        this.ownerId = contact.ownerId
                    }
                )
                Log.i(TAG, "Realm finished writing new contact: $contact")
            }
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "Tried to add duplicate contact into db, cancelling insertion. Details: $e")
        }
    }

    override suspend fun updateContact(contact: Contact, clientEditTimestamp: Long) {
        Log.i("MongoRepositoryImpl", "updateContact() fun called with contact $contact.")
        realm.write {
            val queriedContact = query<Contact>(query = "_id == $0", contact._id).first().find()
            Log.i("MongoRepositoryImpl", "Realm is writing to queries contact: $queriedContact")
            queriedContact?.apply {
                this.name = contact.name
                this.surname = contact.surname
                this.patronymic = contact.patronymic
                this.photoPath = contact.photoPath
                this.placeOfMeeting = contact.placeOfMeeting
                this.tags = contact.tags
                this.telephones = contact.telephones
                this.dates = contact.dates
                this.socialNetworks = contact.socialNetworks
                this.professions = contact.professions
                this.emails = contact.emails
                this.appearance = contact.appearance
                this.contextOfMeeting = contact.contextOfMeeting
                this.city = contact.city
                this.street = contact.street
                this.house = contact.house
                this.flat = contact.flat
                this.notes = contact.notes
                this.site = contact.site
                this.serverEditTimestamp = contact.serverEditTimestamp
                this.clientEditTimestamp = clientEditTimestamp
                this.deletionTimestamp = contact.deletionTimestamp
            }
            Log.i("MongoRepositoryImpl", "Realm wrote to queries contact, now it is: $queriedContact")
        }
    }

    override suspend fun archiveContact(id: ObjectId, deletionTimestamp: Long) {
        realm.write {
            val queriedContact = query<Contact>(query = "_id == $0", id).first().find()
            Log.i("MongoRepositoryImpl", "Realm is archiving contact: $queriedContact")
            val currentTimeMillis = System.currentTimeMillis()
            queriedContact?.apply {
                this.clientEditTimestamp = currentTimeMillis
                this.deletionTimestamp = deletionTimestamp
            }
            Log.i("MongoRepositoryImpl", "Realm is archiving contact, now it is: $queriedContact")
        }
    }

    override suspend fun deleteContact(id: ObjectId) {
        realm.write {
            val contact = query<Contact>(query = "_id == $0", id).first().find()
            Log.i("MongoRepositoryImpl", "Found contact: $contact")
            try {
                contact?.let {
                    delete(it)
                }
            } catch (e: IllegalArgumentException){
                Log.i("MongoRepositoryImpl", "${e.message}")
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

    override suspend fun insertMeeting(meeting: Meeting, clientEditTimestamp: Long) {
        try {
            realm.write {
                copyToRealm(Meeting().apply {
                    this._id = meeting._id
                    this.clientEditTimestamp = clientEditTimestamp
                    this.serverEditTimestamp = meeting.serverEditTimestamp
                    this.deletionTimestamp = meeting.deletionTimestamp
                    this.timestamp = meeting.timestamp
                    this.description = meeting.description
                    this.contactsIds = meeting.contactsIds
                    this.topics = meeting.topics
                    this.ownerId = meeting.ownerId
                })
            }
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "Tried to add duplicate meeting into db, cancelling insertion. Details: $e")
        }
    }

    override suspend fun archiveMeeting(id: ObjectId, deletionTimestamp: Long) {
        realm.write {
            val queriedMeeting = query<Meeting>(query = "_id == $0", id).first().find()
            queriedMeeting?.apply {
                this.clientEditTimestamp = clientEditTimestamp
                this.serverEditTimestamp = queriedMeeting.serverEditTimestamp
                this.deletionTimestamp = deletionTimestamp
                this.timestamp = queriedMeeting.timestamp
                this.description = queriedMeeting.description
                this.contactsIds = queriedMeeting.contactsIds
                this.topics = queriedMeeting.topics
            }
        }
    }

    override suspend fun deleteMeeting(id: ObjectId) {
        realm.write {
            val meeting = query<Meeting>(query = "_id == $0", id).first().find()
            try {
                meeting?.let {
                    delete(it)
                }
            } catch (e: IllegalArgumentException){
                Log.i("MongoRepositoryImpl", "${e.message}")
            }
        }
    }

    override fun getMeetingFlow(id: ObjectId): Flow<Meeting?> {
        return realm.query<Meeting>("_id == $0", id).asFlow().map { results ->
            results.list.firstOrNull()
        }
    }

    override suspend fun updateContactsOwnerId() {
        withContext(Dispatchers.IO) {
            realm.write {
                Log.i(TAG, "Inside write transaction for updateContactsOwnerId")
                val userId = userAuthDataRepository.getUserId()
                if (userId == null) {
                    Log.e(TAG, "User id is null, skipping update")
                    return@write
                }
                val allContacts = realm.query<Contact>().find()
                Log.i(TAG, "Found ${allContacts.size} contacts")
                allContacts.forEach { contact ->
                    Log.i(TAG, "Updating contact with ID: ${contact._id}, isFrozen: ${contact.isFrozen()}")
                    val latestContact = findLatest(contact)
                    latestContact?.ownerId = userId
                }
            }
        }
    }

    override suspend fun updateMeetingsOwnerId() {
        withContext(Dispatchers.IO) {
            realm.write {
                Log.i(TAG, "Inside write transaction for updateMeetingsOwnerId")
                val userId = userAuthDataRepository.getUserId()
                if (userId == null) {
                    Log.e(TAG, "User id is null, skipping update")
                    return@write
                }
                val allMeetings = realm.query<Meeting>().find()
                Log.i(TAG, "Found ${allMeetings.size} meetings")
                allMeetings.forEach { meeting ->
                    Log.i(TAG, "Updating meeting with ID: ${meeting._id}, isFrozen: ${meeting.isFrozen()}")
                    val latestMeeting = findLatest(meeting) // Refresh to the latest version
                    latestMeeting?.ownerId = userId // Modify the latest version
                }
            }
        }
    }

    override suspend fun updateMeeting(meeting: Meeting, clientEditTimestamp: Long) {
        realm.write {
            val queriedMeeting = query<Meeting>(query = "_id == $0", meeting._id).first().find()
            Log.i("MongoRepositoryImpl", "Realm is writing to queries meeting: $queriedMeeting")
            queriedMeeting?.apply {
                this.clientEditTimestamp = clientEditTimestamp
                this.serverEditTimestamp = meeting.serverEditTimestamp
                this.deletionTimestamp = meeting.deletionTimestamp
                this.timestamp = meeting.timestamp
                this.description = meeting.description
                this.contactsIds = meeting.contactsIds
                this.topics = meeting.topics
            }
            Log.i("MongoRepositoryImpl", "Realm wrote to queries meeting, now it is: $queriedMeeting")
        }
    }

    override suspend fun clearAllData() {
        if (realm.isClosed() == true) {
            Log.e(TAG, "Fatal: realm is closed")
        } else {
            Log.i(TAG, "Realm is not closed, all ok")
        }
        val allContacts = getAllContacts().first().forEach {
            deleteContact(it._id)
        }
        val allMeetings = getAllMeetings().first().forEach {
            deleteMeeting(it._id)
        }
    }
}