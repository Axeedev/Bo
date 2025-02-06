package data

import android.util.Log
import dev.magus.database.model.Contact
import dev.magus.database.model.Tag
import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.map
import org.mongodb.kbson.ObjectId
import java.lang.IllegalArgumentException

class MongoRepositoryImpl(val realm: Realm) : MongoRepository {
    override fun getData(): Flow<List<Contact>> {
        Log.d(this.javaClass.name, "getData() called")
        Log.d(this.javaClass.name, "getData() got ${realm.query<Contact>().asFlow().map { it.list }.javaClass}")
        return realm.query<Contact>().asFlow().map { it.list }
    }

    override fun filterData(tag: Tag): Flow<List<Contact>> {
        TODO("Not yet implemented")
    }

    override fun findContact(id: ObjectId): Contact? {
        return realm.query<Contact>(query = "_id = $0", id).first().find()
    }

    override suspend fun insertContact(contact: Contact) {
        realm.write { copyToRealm(contact) }
    }

    override suspend fun updateContact(contact: Contact) {
        realm.write {
            val queriedContact = query<Contact>(query = "_id == $0", contact._id).first().find()
            queriedContact?.name = contact.name
        }
    }

    override suspend fun deleteContact(id: ObjectId) {
        realm.write {
            val contact = query<Contact>(query = "_id == $0", id).first().find()
            try {
                contact?.let {
                    delete(it)
                }
            } catch (e: IllegalArgumentException){
                Log.d("MongoRepositoryImpl", "${e.message}")
            }
        }
    }
}