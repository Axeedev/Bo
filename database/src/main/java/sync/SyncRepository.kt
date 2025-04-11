package sync

import dev.magus.database.model.Contact
import dev.magus.database.model.Meeting

interface SyncRepository {

    suspend fun sendContacts(
        contacts: List<Contact> = emptyList(),
        contactUpdatesFromServer: List<ContactsIdToSever> = emptyList(),
        meetingUpdatesFromClient: List<Meeting> = emptyList(),
        meetingUpdatesFromServer: List<ContactsIdToSever> = emptyList()
    ): SyncResult<Unit>
}