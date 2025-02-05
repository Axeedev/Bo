package data

import dev.magus.database.model.Contact
import dev.magus.database.model.Role
import dev.magus.database.model.Tag
import kotlinx.coroutines.flow.Flow
import org.mongodb.kbson.ObjectId

interface MongoRepository {
    fun getData(): Flow<List<Contact>>
    fun filterData(tag: Tag): Flow<List<Contact>>
    fun findContact(id: ObjectId): Contact?
    suspend fun insertContact(contact: Contact)
    suspend fun deleteContact(id: ObjectId)
    suspend fun updateContact(contact: Contact)
}