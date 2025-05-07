package com.example.keeplink.view_models.contact

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import data.MongoRepository
import com.example.keeplink.model.ContactUI
import com.example.keeplink.model.TagUI
import com.example.keeplink.util.toRealmModel
import com.example.keeplink.util.toUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.mongodb.kbson.ObjectId
import javax.inject.Inject


@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val repository: MongoRepository,
) : ViewModel() {
    var data = mutableStateOf(emptyList<ContactUI>())
    var filtered = mutableStateOf(false)
    var tag = mutableStateOf(TagUI("All"))

    init {
        Log.d(this.javaClass.name, "Update data, value was ${data.value}")
        viewModelScope.launch {
            Log.d(this.javaClass.name, "viewModel scope launched block")
            repository.getAllContacts().collect { contacts ->
                Log.d(this.javaClass.name, "Received contacts: $contacts")
                data.value = contacts.filter {
                    it.deletionTimestamp == null || it.deletionTimestamp == 0L
                }.map { contact ->
                    contact.toUiModel()
                }
                Log.d(this.javaClass.name, "Received contacts: $contacts")
            }
            Log.d(this.javaClass.name, "Collected data: ${data.value}")
        }
    }


    fun insertContact(contactUI: ContactUI){
        viewModelScope.launch {
            repository.insertContact(contact = contactUI.toRealmModel())
        }
    }

    fun updateContact(contactUI: ContactUI){
        viewModelScope.launch {
            repository.updateContact(contact = contactUI.toRealmModel())
        }
    }

    fun deleteContact(id: ObjectId){
        viewModelScope.launch {
            repository.deleteContact(id)
        }
    }

    fun filterRoles() {
        viewModelScope.launch(Dispatchers.IO) {
            if (filtered.value) {
                repository.getAllContacts().collect { contacts ->
                    filtered.value = false
                    data.value = contacts.map { it.toUiModel() }
                }
            } else {
                repository.filterContacts(tag = tag.value.toRealmModel()).collect { contacts ->
                    filtered.value = true
                    data.value = contacts.map { it.toUiModel() }
                }
            }
        }
    }
}