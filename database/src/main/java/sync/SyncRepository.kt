package sync

import dev.magus.database.model.Contact
import dev.magus.database.model.ContactDto
import dev.magus.database.model.Meeting
import dev.magus.database.model.MeetingDto

interface SyncRepository {

    suspend fun sendContacts(
        contacts: List<ContactDto> = emptyList(),
        contactUpdatesFromServer: List<ContactsIdToSever> = emptyList(),
        meetingUpdatesFromClient: List<MeetingDto> = emptyList(),
        meetingUpdatesFromServer: List<ContactsIdToSever> = emptyList()
    ): SyncResult<Unit>
}