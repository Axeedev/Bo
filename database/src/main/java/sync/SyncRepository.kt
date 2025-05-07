package sync

import dev.magus.database.model.ContactDto
import dev.magus.database.model.MeetingDto

interface SyncRepository {

    suspend fun sendContacts(): SyncResult<Unit>
}