import dev.magus.database.model.Contact
import sync.ContactsIdToSever

//fun test()
//{
//
//    val contactsToServer: MutableList<Contact> = contacts.toMutableList()
//    val contactsIdToServer: MutableList<ContactsIdToSever> = mutableListOf()
//    contacts.forEach {
//        it.serverEditTimestamp?.let { serverEditTime ->
//            it.clientEditTimestamp?.let { clientEditTime ->
//                if (clientEditTime < serverEditTime) {
//                    contactsToServer.add(it)
//                } else {
//                    contactsIdToServer.add(
//                        ContactsIdToSever(
//                            it._id,
//                            clientEditTime,
//                            serverEditTime
//                        )
//                    )
//                }
//            }
//        }
//    }
//    contactsToServer.forEach(::println)
//    contactsIdToServer.forEach(::println)
//}
//fun main() {
//    test()
//}