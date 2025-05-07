package sync

import dev.magus.database.model.ContactDto
import dev.magus.database.model.MeetingDto

data class SyncResponse(
    val contactsToUpdate: List<ContactDto> = emptyList(),
    val contactsUpdated: List<ModelMetadata> = emptyList(),
    val meetingsToUpdate: List<MeetingDto> = emptyList(),
    val meetingsUpdated: List<ModelMetadata> = emptyList()
)