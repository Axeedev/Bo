package sync

import dev.magus.database.model.Contact
import retrofit2.Response

interface SyncRepository {

    suspend fun sendContacts(contacts: List<Contact>)

    suspend fun getContacts():Response<List<Contact>>
}