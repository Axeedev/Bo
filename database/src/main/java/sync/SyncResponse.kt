package sync

import dev.magus.database.model.Contact
import dev.magus.database.model.ContactDto
import dev.magus.database.model.Meeting
import dev.magus.database.model.MeetingDto

data class SyncResponse(
    val contactsToUpdate: List<ContactDto> = emptyList(),
    val contactsUpdated: List<ContactsIdToSever> = emptyList(),
    val meetingsToUpdate: List<MeetingDto> = emptyList(),
    val meetingsUpdated: List<ContactsIdToSever> = emptyList()
)