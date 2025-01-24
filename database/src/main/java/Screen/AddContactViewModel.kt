package Screen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import data.MongoRepository
import dev.magus.database.model.Contact
import dev.magus.database.model.Role
import kotlinx.coroutines.launch
import org.mongodb.kbson.ObjectId
import javax.inject.Inject


@HiltViewModel
class AddContactViewModel @Inject constructor(private val repository: MongoRepository): ViewModel() {
    var data = mutableStateOf(emptyList<Contact>())
    init {
        viewModelScope.launch {
            repository.getData().collect{
                data.value = it
            }
        }
    }
    fun insertContact(contact: Contact){
        viewModelScope.launch {
            repository.insertContact(contact = contact)
        }
    }
    fun updateContact(contact: Contact){
        viewModelScope.launch {
            repository.updateContact(contact = contact)
        }
    }
    fun deleteContact(id: ObjectId){
        viewModelScope.launch {
            repository.deleteContact(id)
        }
    }
    fun filterRoles(role: Role){

    }
}