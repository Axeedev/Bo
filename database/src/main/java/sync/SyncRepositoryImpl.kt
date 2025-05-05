package sync

import android.content.SharedPreferences
import android.util.Log
import data.MongoRepository
import dev.magus.database.model.ContactDto
import dev.magus.database.model.MeetingDto
import dev.magus.database.model.toContact
import okio.EOFException
import retrofit2.HttpException

class SyncRepositoryImpl(
    private val api: SyncApi,
    private val preferences: SharedPreferences,
    private val mongoRepositoryImpl: MongoRepository
) : SyncRepository {
    override suspend fun sendContacts(
        contacts: List<ContactDto>,
        contactUpdatesFromServer: List<ContactsIdToSever>,
        meetingUpdatesFromClient: List<MeetingDto>,
        meetingUpdatesFromServer: List<ContactsIdToSever>
    ) : SyncResult<Unit>{

        val contactsToServer: MutableList<ContactDto> = mutableListOf<ContactDto>().apply {
            contacts.forEach{
                add(it)
            }
        }
        val contactsIdToServer: MutableList<ContactsIdToSever> = mutableListOf()
        contacts.forEach {
            Log.d(SYNC_IMPL_TAG, contacts.joinToString(", "))
            it.serverEditTimestamp?.let { serverEditTime ->
                it.clientEditTimestamp?.let { clientEditTime ->
                    if (clientEditTime < serverEditTime) {
                        contactsToServer.add(it)
                    } else {
                        contactsIdToServer.add(
                            ContactsIdToSever(
                                it.id,
                                clientEditTime,
                                serverEditTime
                            )
                        )
                    }
                }
            }
        }
        return try {
            Log.d(SYNC_IMPL_TAG, "not sent")
            val response = api.sendContacts(
                SyncRequest(
                    contactUpdatesFromClient = contactsToServer.toList(),
                    contactUpdatesFromServer = contactsIdToServer.toList()
                )
            )

            Log.d(SYNC_IMPL_TAG, "sent: ${contacts.joinToString(", ")}")
            if (response.isSuccessful){
                Log.d(SYNC_IMPL_TAG, response.body().toString())
                val contacts = response.body()?.contactsToUpdate ?: listOf()
                Log.d("got following contacts:", contacts.joinToString(", "))
                contacts.forEach {
                    val mongoContact = mongoRepositoryImpl.findContact(it.toContact()._id)
                    if (mongoContact == null){
                        Log.d(SYNC_IMPL_TAG, "Got null contact: $it")
                        mongoRepositoryImpl.insertContact(it.toContact())
                    }
                    else {
                        mongoRepositoryImpl.updateContact(it.toContact())
                    }
                    Log.d(SYNC_IMPL_TAG, it.toString())
                }

                SyncResult.Success()

            }
            else{
                Log.d(SYNC_IMPL_TAG, response.code().toString())
                SyncResult.Failure()
            }
        }
        catch (exception:HttpException){
            Log.d(SYNC_IMPL_TAG, "caught: $exception")
            SyncResult.Failure()
        }
        catch (exc: EOFException){
            Log.d(SYNC_IMPL_TAG, "unknown error: $exc")
            SyncResult.Failure()
        }



    }

    companion object{
        const val SYNC_IMPL_TAG = "SyncRepositoryImpl"
    }

}