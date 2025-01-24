package data

import dev.magus.database.model.Contact
import dev.magus.database.model.Role
import kotlinx.coroutines.flow.Flow
import org.mongodb.kbson.ObjectId

interface MongoRepository {
    fun getData(): Flow<List<Contact>>
    fun filterData(role: Role):Flow<List<Contact>>
    suspend fun insertContact(contact: Contact)
    suspend fun deleteContact(id: ObjectId)
    suspend fun updateContact(contact: Contact)
}