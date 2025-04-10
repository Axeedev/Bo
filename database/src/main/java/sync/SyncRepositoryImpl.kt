package sync

import android.content.SharedPreferences
import android.util.Log
import dev.magus.database.model.Contact
import retrofit2.HttpException
import retrofit2.Response
import java.util.prefs.Preferences

class SyncRepositoryImpl(
    private val api: SyncApi,
    private val preferences: SharedPreferences
) : SyncRepository {
    override suspend fun sendContacts(contacts: List<Contact>) : SyncResponse?{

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
                response.body()
            }
            else{
                null
            }
        }
        catch (exception:HttpException){
            Log.d(SYNC_IMPL_TAG, "caught: $exception")
            null
        }
        catch (exc: Exception){
            Log.d(SYNC_IMPL_TAG, "unknown error: $exc")
            null
        }



    }

    companion object{
        const val SYNC_IMPL_TAG = "SyncRepositoryImpl"
    }

}