package sync


data class ContactsIdToSever(
    val id: String,
    var clientEditTimestamp: Long? = null,
    var serverEditTimestamp: Long? = null
)