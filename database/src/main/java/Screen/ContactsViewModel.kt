package Screen

import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import data.MongoRepository
import dev.magus.database.model.Contact
import dev.magus.database.model.Role
import di.DatabaseModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.mongodb.kbson.ObjectId
import javax.inject.Inject


@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val repository: MongoRepository
) : ViewModel() {
    var data = mutableStateOf(emptyList<Contact>())

    init {
        Log.d(this.javaClass.name, "Update data, value was ${data.value}")
        viewModelScope.launch {
            Log.d(this.javaClass.name, "viewModel scope launched block")
            repository.getData().collect { contacts ->
                Log.d(this.javaClass.name, "Received contacts: $contacts")
                data.value = contacts
                Log.d(this.javaClass.name, "Received contacts: $contacts")
            }
            Log.d(this.javaClass.name, "Collected data: ${data.value}")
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