package Screen

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import data.MongoRepository
import dev.magus.database.model.Contact
import dev.magus.database.model.Role
import dev.magus.database.model.Tag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.mongodb.kbson.ObjectId
import javax.inject.Inject


@HiltViewModel
class AddContactViewModel @Inject constructor(
    private val repository: MongoRepository
): ViewModel() {
    var objectId = mutableStateOf("")
    var name = mutableStateOf("")
    var surname = mutableStateOf("")
    var patronymic = mutableStateOf("")
    var data = mutableStateOf(emptyList<Contact>())
    var tag = mutableStateOf(Tag().apply {
        name = "all"
    })
    var filtered = mutableStateOf(false)

    init {
        Log.d(this.javaClass.name, "Init block called")
        viewModelScope.launch {
            repository.getData().collect{
                data.value = it
            }
        }
    }

    fun updateName(name: String) {
        this.name.value = name
    }

    fun updateObjectId(id: String) {
        this.objectId.value = id
    }

    fun insertContact() {
        Log.d(this.javaClass.name, "Insert contact block called, values: $name, $surname, $patronymic")
        viewModelScope.launch {
            if (name.value.isNotEmpty() || surname.value.isNotEmpty() || patronymic.value.isNotEmpty()) {
                repository.insertContact(contact = Contact().apply {
                    name = this@AddContactViewModel.name.value
                    surname = this@AddContactViewModel.surname.value
                    patronymic = this@AddContactViewModel.patronymic.value
                })
            }
        }
    }

    fun updateContact(){
        viewModelScope.launch {
            if (objectId.value.isNotEmpty()) {
                repository.updateContact(contact = Contact().apply {
                    _id = ObjectId(hexString = this@AddContactViewModel.objectId.value)
                    name = this@AddContactViewModel.name.value
                    surname = this@AddContactViewModel.surname.value
                    patronymic = this@AddContactViewModel.patronymic.value
                })
            }
        }
    }

    fun deleteContact(){
        viewModelScope.launch {
            if (objectId.value.isNotEmpty()) {
                repository.deleteContact(id = ObjectId(hexString = objectId.value))
            }
        }
    }

    fun filterRoles() {
        viewModelScope.launch(Dispatchers.IO) {
            if (filtered.value) {
                repository.getData().collect {
                    filtered.value = false
                    name.value = ""
                    data.value = it
                }
            } else {
                repository.filterData(tag = tag.value).collect {
                    filtered.value = true
                    data.value = it
                }
            }
        }
    }
}
