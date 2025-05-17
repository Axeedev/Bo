package sync

import android.util.Log
import data.MongoRepository
import dev.magus.database.model.ContactDto
import dev.magus.database.model.MeetingDto
import dev.magus.database.model.toContact
import dev.magus.database.model.toDto
import dev.magus.database.model.toModelMetadata
import dev.magus.database.model.toRealmModel
import kotlinx.coroutines.flow.first
import okio.EOFException
import retrofit2.HttpException

private const val TAG = "SyncRepositoryImpl"

class SyncRepositoryImpl(
    private val api: SyncApi,
    private val mongoRepositoryImpl: MongoRepository
) : SyncRepository {

    override suspend fun synchronize() : SyncResult<Unit>{
        Log.i(TAG, "get all contacts")
        val contactsFlow = mongoRepositoryImpl.getAllContacts()
        val meetingsFlow = mongoRepositoryImpl.getAllMeetings()

        val contactsToServer: MutableList<ContactDto> = mutableListOf()
        val contactsMetadataToServer: MutableList<ModelMetadata> = mutableListOf()
        Log.i(TAG, "init lists")
        val contacts = contactsFlow.first()
        Log.i(TAG, "Got contacts: $contacts")
        contacts.forEach {
            val clientEditTimestamp = it.clientEditTimestamp
            val serverEditTimestamp = it.serverEditTimestamp
            val deletionTimestamp = it.deletionTimestamp
            if (deletionTimestamp == null) {
                if (clientEditTimestamp != null) {
                    if (serverEditTimestamp == null || clientEditTimestamp > serverEditTimestamp) {
                        contactsToServer.add(it.toDto())
                    } else {
                        contactsMetadataToServer.add(it.toModelMetadata())
                    }
                } else {
                    Log.e(TAG, "Client edit timestamp is null, but is should not be null")
                    contactsMetadataToServer.add(it.toModelMetadata())
                }
            } else {
                if (serverEditTimestamp == null || deletionTimestamp > serverEditTimestamp) {
                    contactsToServer.add(it.toDto())
                } else {
                    contactsMetadataToServer.add(it.toModelMetadata())
                }
            }
        }


        val meetingsToServer: MutableList<MeetingDto> = mutableListOf()
        val meetingsMetadataToServer: MutableList<ModelMetadata> = mutableListOf()
        Log.i(TAG, "Lets collect meetings")
        val meetings = meetingsFlow.first()
        Log.i(TAG, "got meetings: $meetings")
        meetings.forEach {
            val clientEditTimestamp = it.clientEditTimestamp
            val serverEditTimestamp = it.serverEditTimestamp
            val deletionTimestamp = it.deletionTimestamp
            if (deletionTimestamp == null) {
                if (clientEditTimestamp != null) {
                    if (serverEditTimestamp == null || clientEditTimestamp > serverEditTimestamp) {
                        meetingsToServer.add(it.toDto())
                    } else {
                        meetingsMetadataToServer.add(it.toModelMetadata())
                    }
                } else {
                    Log.e(TAG, "Client edit timestamp is null, but is should not be null")
                    meetingsMetadataToServer.add(it.toModelMetadata())
                }
            } else {
                if (serverEditTimestamp == null || deletionTimestamp > serverEditTimestamp) {
                    meetingsToServer.add(it.toDto())
                } else {
                    meetingsMetadataToServer.add(it.toModelMetadata())
                }
            }
        }

        return try {
            Log.i(SYNC_IMPL_TAG, "not sent")
            Log.i(TAG, "List before sent of contacts: ${contactsToServer.toList()}")
            Log.i(TAG, "Build request is ${SyncRequest(
                contactUpdatesFromClient = contactsToServer.toList(),
                contactUpdatesFromServer = contactsMetadataToServer.toList(),
                meetingUpdatesFromClient = meetingsToServer.toList(),
                meetingUpdatesFromServer = meetingsMetadataToServer.toList(),
            )}")
            val response = api.sendContacts(
                SyncRequest(
                    contactUpdatesFromClient = contactsToServer.toList(),
                    contactUpdatesFromServer = contactsMetadataToServer.toList(),
                    meetingUpdatesFromClient = meetingsToServer.toList(),
                    meetingUpdatesFromServer = meetingsMetadataToServer.toList(),
                )
            )
            Log.i(TAG, "Got response, code: ${response.code()}")

            if (response.isSuccessful){
                Log.i(SYNC_IMPL_TAG, "Got response ${response.body().toString()}")
                val contactsToUpdate = response.body()?.contactsToUpdate ?: listOf()
                val meetingsToUpdate = response.body()?.meetingsToUpdate ?: listOf()
                Log.i(SYNC_IMPL_TAG, "got following contacts: " + contactsToUpdate.joinToString(", "))
                Log.i(SYNC_IMPL_TAG, "got following meetings: " + meetingsToUpdate.joinToString(", "))

                contactsToUpdate.forEach {
                    val mongoContact = mongoRepositoryImpl.findContact(it.toContact()._id)
                    if (mongoContact == null) {
                        Log.i(SYNC_IMPL_TAG, "Got new contact: $it")
                        mongoRepositoryImpl.insertContact(it.toContact(), it.updatedAtServer ?: System.currentTimeMillis())
                    } else {
                        Log.i(SYNC_IMPL_TAG, "Updating contact to new: $it")
                        mongoRepositoryImpl.updateContact(it.toContact(), it.updatedAtServer ?: System.currentTimeMillis())
                    }
                    Log.i(SYNC_IMPL_TAG, "Finished processing contact $it")
                }

                meetingsToUpdate.forEach {
                    val mongoMeeting = mongoRepositoryImpl.findMeeting(it.toRealmModel()._id)
                    if (mongoMeeting == null) {
                        Log.i(SYNC_IMPL_TAG, "Got new meeting: $it")
                        mongoRepositoryImpl.insertMeeting(it.toRealmModel(), it.updatedAtServer ?: System.currentTimeMillis())
                    } else {
                        Log.i(SYNC_IMPL_TAG, "Updating contact to new: $it")
                        mongoRepositoryImpl.updateMeeting(it.toRealmModel(), it.updatedAtServer ?: System.currentTimeMillis())
                    }
                }

                SyncResult.Success()
            } else {
                Log.i(SYNC_IMPL_TAG, response.code().toString())
                if (response.code() == 403) {
                    Log.i(TAG, "Unauthorized status error received, updating contacts owner id")
                    mongoRepositoryImpl.updateContactsOwnerId()
                    mongoRepositoryImpl.updateMeetingsOwnerId()
                } else {
                    Log.i(TAG, "Unknown status error received: ${response.code()}")
                }
                SyncResult.Failure()
            }
        }
        catch (exception:HttpException){
            Log.i(SYNC_IMPL_TAG, "caught: $exception")
            SyncResult.Failure()
        }
        catch (exc: EOFException){
            Log.i(SYNC_IMPL_TAG, "unknown error: $exc")
            SyncResult.Failure()
        }

    }

    companion object{
        const val SYNC_IMPL_TAG = "SyncRepositoryImpl"
    }

}