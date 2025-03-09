package sync

import dev.magus.database.model.Contact

data class SyncRequest(
    val contacts: List<Contact>,
    val contactsIds: List<ContactsIdToSever>
)
