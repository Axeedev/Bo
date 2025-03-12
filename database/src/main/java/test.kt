import dev.magus.database.model.Contact
import sync.ContactsIdToSever

fun test()
{
    val contacts = listOf(
        Contact().apply {
            clientEditTimestamp = 30
            serverEditTimestamp = 50
        },
        Contact().apply {
            clientEditTimestamp = 50
            serverEditTimestamp = 30
        },
        Contact().apply {
            clientEditTimestamp = 50
            serverEditTimestamp = 50
        },
        Contact().apply {
            clientEditTimestamp = 100
            serverEditTimestamp = 50
        },
        Contact().apply {
            clientEditTimestamp = 30
            serverEditTimestamp = 500
        }
    )
    val contactsToServer: MutableList<Contact> = contacts.toMutableList()
    val contactsIdToServer: MutableList<ContactsIdToSever> = mutableListOf()
    contacts.forEach {
        it.serverEditTimestamp?.let { serverEditTime ->
            it.clientEditTimestamp?.let { clientEditTime ->
                if (clientEditTime < serverEditTime) {
                    contactsToServer.add(it)
                } else {
                    contactsIdToServer.add(
                        ContactsIdToSever(
                            it._id,
                            clientEditTime,
                            serverEditTime
                        )
                    )
                }
            }
        }
    }
    contactsToServer.forEach(::println)
    contactsIdToServer.forEach(::println)
}
fun main() {
    test()
}