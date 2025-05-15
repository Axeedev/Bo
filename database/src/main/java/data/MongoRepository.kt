package data

import dev.magus.database.model.Contact
import dev.magus.database.model.Meeting
import dev.magus.database.model.Tag
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import org.mongodb.kbson.ObjectId

interface MongoRepository {
    fun getAllContacts(): Flow<List<Contact>>
    fun filterContacts(tag: Tag): Flow<List<Contact>>
    fun findContact(id: ObjectId): Contact?
    suspend fun insertContact(contact: Contact, clientEditTimestamp: Long)
    suspend fun archiveContact(id: ObjectId, deletionTimestamp: Long)
    suspend fun deleteContact(id: ObjectId)
    suspend fun updateContact(contact: Contact, clientEditTimestamp: Long)
    fun getContactFlow(id: ObjectId): Flow<Contact?>

    fun getAllMeetings(): Flow<List<Meeting>>
    fun filterMeetings(contact: Contact): Flow<List<Meeting>>
    fun findMeeting(id: ObjectId): Meeting?
    suspend fun insertMeeting(meeting: Meeting, clientEditTimestamp: Long)
    suspend fun archiveMeeting(id: ObjectId, deletionTimestamp: Long)
    suspend fun deleteMeeting(id: ObjectId)
    suspend fun updateMeeting(meeting: Meeting, clientEditTimestamp: Long)
    fun getMeetingFlow(id: ObjectId): Flow<Meeting?>

    suspend fun updateContactsOwnerId()
    suspend fun updateMeetingsOwnerId()

    suspend fun clearAllData()
}