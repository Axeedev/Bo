package sync

import dev.magus.database.model.Contact
import dev.magus.database.model.ContactDto
import dev.magus.database.model.Meeting
import dev.magus.database.model.MeetingDto

data class SyncRequest(
    val contactUpdatesFromClient: List<ContactDto> = emptyList(),
    val contactUpdatesFromServer: List<ContactsIdToSever> = emptyList(),
    val meetingUpdatesFromClient: List<MeetingDto> = emptyList(),
    val meetingUpdatesFromServer: List<ContactsIdToSever> = emptyList()
)