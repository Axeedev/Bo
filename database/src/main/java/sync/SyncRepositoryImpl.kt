package sync

import android.content.SharedPreferences
import android.util.Log
import dev.magus.database.model.Contact
import dev.magus.database.model.ContactDto
import dev.magus.database.model.Meeting
import dev.magus.database.model.MeetingDto
import dev.magus.database.model.toDto
import okio.EOFException
import retrofit2.HttpException

class SyncRepositoryImpl(
    private val api: SyncApi,
    private val preferences: SharedPreferences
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
            Log.d(SYNC_IMPL_TAG, "sent")
            if (response.isSuccessful){
                Log.d(SYNC_IMPL_TAG, response.body().toString())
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