package sync

import dev.magus.database.model.Contact
import dev.magus.database.model.Meeting

data class SyncRequest(
    val contactUpdatesFromClient: List<Contact> = emptyList(),
    val contactUpdatesFromServer: List<ContactsIdToSever> = emptyList(),
    val meetingUpdatesFromClient: List<Meeting> = emptyList(),
    val meetingUpdatesFromServer: List<ContactsIdToSever> = emptyList()
)