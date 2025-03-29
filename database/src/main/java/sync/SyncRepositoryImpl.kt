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
    override suspend fun sendContacts(contacts: List<Contact>){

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
        try {
            api.sendContacts(
                SyncRequest(
                    contacts = contactsToServer.toList(),
                    contactsIds = contactsIdToServer.toList()
                )
            )
            Log.d(SYNC_IMPL_TAG, "$contactsToServer\n$contactsIdToServer")
        }
        catch (exception:HttpException){
            Log.d(SYNC_IMPL_TAG, "caught: $exception")
        }
        catch (exc: Exception){
            Log.d(SYNC_IMPL_TAG, "unknown error: $exc")
        }



    }

    override suspend fun getContacts(): Response<List<Contact>> {
        return try {
            api.getContacts()
        }
        catch (exception:HttpException){
            api.getContacts()
        }
        finally {

        }
    }

    companion object{
        const val SYNC_IMPL_TAG = "SyncRepositoryImpl"
    }

}