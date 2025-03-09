package sync

import data.MongoRepositoryImpl
import dev.magus.database.model.Contact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import retrofit2.HttpException
import retrofit2.Response

class SyncRepositoryImpl(
    private val api: SyncApi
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
        }
        catch (exception:HttpException){

        }



    }

    override suspend fun getContacts(): Response<List<Contact>> {
        return try {
            api.getContacts()
        }
        catch (exception:HttpException){

        }
        finally {

        }
    }


}