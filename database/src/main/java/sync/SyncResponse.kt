package sync

import dev.magus.database.model.Contact

data class SyncResponse(
    val updatedContacts: List<Contact>
)
