package sync

import dev.magus.database.model.ContactDto
import dev.magus.database.model.MeetingDto

data class SyncRequest(
    val contactUpdatesFromClient: List<ContactDto> = emptyList(),
    val contactUpdatesFromServer: List<ModelMetadata> = emptyList(),
    val meetingUpdatesFromClient: List<MeetingDto> = emptyList(),
    val meetingUpdatesFromServer: List<ModelMetadata> = emptyList()
)