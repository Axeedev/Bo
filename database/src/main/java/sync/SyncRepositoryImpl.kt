package sync

import android.content.SharedPreferences
import android.util.Log
import dev.magus.database.model.Contact
import dev.magus.database.model.Meeting
import retrofit2.HttpException

class SyncRepositoryImpl(
    private val api: SyncApi,
    private val preferences: SharedPreferences
) : SyncRepository {
    override suspend fun sendContacts(
        contacts: List<Contact>,
        contactUpdatesFromServer: List<ContactsIdToSever>,
        meetingUpdatesFromClient: List<Meeting>,
        meetingUpdatesFromServer: List<ContactsIdToSever>
    ) : SyncResult<Unit>{

        val contactsToServer: MutableList<Contact> = contacts.toMutableList()
        val contactsIdToServer: MutableList<ContactsIdToSever> = mutableListOf()
        contacts.forEach {
            it.serverEditTimestamp?.let { serverEditTime ->
                it.clientEditTimestamp?.let { clientEditTime ->
                    if (clientEditTime < serverEditTime) {
                        contactsToServer.add(it)
                    } else {
                        contactsIdToServer.add(
                            ContactsIdToSever(
                                it._id,
                                clientEditTime,
                                serverEditTime
                            )
                        )
                    }
                }
            }
        }
        return try {
            val response = api.sendContacts(
                SyncRequest(
                    contactUpdatesFromClient = contactsToServer.toList(),
                    contactUpdatesFromServer = contactsIdToServer.toList()
                )
            )
            if (response.isSuccessful){
                SyncResult.Success()
            }
            else{
                SyncResult.Failure()
            }
        }
        catch (exception:HttpException){
            Log.d(SYNC_IMPL_TAG, "caught: $exception")
            SyncResult.Failure()
        }
        catch (exc: Exception){
            Log.d(SYNC_IMPL_TAG, "unknown error: $exc")
            SyncResult.Failure()
        }



    }

    companion object{
        const val SYNC_IMPL_TAG = "SyncRepositoryImpl"
    }

}