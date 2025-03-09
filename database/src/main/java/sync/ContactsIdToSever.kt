package sync

import org.mongodb.kbson.ObjectId

data class ContactsIdToSever(
    val id: ObjectId,
    var clientEditTimestamp: Long? = null,
    var serverEditTimestamp: Long? = null
)