package data

import android.util.Log
import dev.magus.database.model.Contact
import dev.magus.database.model.Role
import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.mongodb.kbson.ObjectId

class MongoRepImpl(val realm: Realm) : MongoRepository {
    override fun getData(): Flow<List<Contact>> {
        return realm.query<Contact>().asFlow().map { it.list }
    }

    override fun filterData(role: Role): Flow<List<Contact>> {
        TODO("Not yet implemented")
    }

    override suspend fun insertContact(contact: Contact) {
        realm.write { copyToRealm(contact) }
    }

    override suspend fun deleteContact(id: ObjectId) {
        realm.write {
            val contact = query<Contact>(query = "_id == $0", id).first().find()
            try {
                contact?.let {
                    delete(it)
                }
            }
            catch (e: Exception){
                Log.d("MongoRepositoryImpl", "${e.message}")
            }
        }
    }

    override suspend fun updateContact(contact: Contact) {
        realm.write {
            val queriedContact = query<Contact>(query = "_id == $0",contact._id).first().find()
            queriedContact?.name = contact.name
        }
    }
}