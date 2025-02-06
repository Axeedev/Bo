package com.example.keeplink.view_models

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.keeplink.model.ContactUI
import com.example.keeplink.model.DateUI
import com.example.keeplink.model.EmailUI
import com.example.keeplink.model.PhoneNumberUI
import com.example.keeplink.model.PlaceOfMeetingUI
import com.example.keeplink.model.ProfessionUI
import com.example.keeplink.model.SocialNetworkUI
import com.example.keeplink.util.toRealmModel
import com.example.keeplink.util.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import data.MongoRepository
import dev.magus.database.model.Tag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.mongodb.kbson.ObjectId
import javax.inject.Inject

@HiltViewModel
class EditContactViewModel @Inject constructor(
    private val repository: MongoRepository,
    savedStateHandle: SavedStateHandle,
): ViewModel() {
    val contactId: String? = savedStateHandle.get<String>("contactId")
    var contact = mutableStateOf(ContactUI())

    init {
        viewModelScope.launch {
            if (contactId != null) {
                Log.d("EditContactViewModel", "Got non-null contactId with value $contactId, which in Object ID is ${ObjectId(hexString = contactId)}")
                val foundContact = repository.findContact(ObjectId(hexString = contactId))?.toUiModel()
                if (foundContact != null) {
                    contact.value.apply {
                        _id = foundContact._id
                        name = foundContact.name
                        surname = foundContact.surname
                        patronymic = foundContact.patronymic
                        photoPath = foundContact.photoPath
                        placeOfMeetingUI = foundContact.placeOfMeetingUI
                        tagUIS = foundContact.tagUIS
                        numbers = foundContact.numbers
                        dateUIS = foundContact.dateUIS
                        socialNetworkUIS = foundContact.socialNetworkUIS
                        professionUIS = foundContact.professionUIS
                        emailUIS = foundContact.emailUIS
                        appearance = foundContact.appearance
                        contextOfMeeting = foundContact.contextOfMeeting
                        city = foundContact.city
                        street = foundContact.street
                        building = foundContact.building
                        flat = foundContact.flat
                        otherNotes = foundContact.otherNotes
                        site = foundContact.site
                    }
                } else {
                    Log.e("EditContactViewModel", "Failed to find contact with id $contactId while loading edit screen.")
                }
            } else {
                Log.e("EditContactViewModel", "contactId string from savedStateHandle is null, can not load contact info.")
            }
            Log.d("EditContactViewModel", "Set up _id for viewModel contact is ${contact.value._id}")
        }
    }

    fun updateName(name: String) {
        this.contact.value.name = name
    }

    fun updateSurname(surname: String) {
        this.contact.value.surname = surname
    }

    fun updatePatronymic(patronymic: String) {
        this.contact.value.patronymic = patronymic
    }

    fun updatePhotoPath(photoPath: String) {
        this.contact.value.photoPath = photoPath
    }

    fun updatePlaceOfMeetingUI(placeOfMeetingUI: PlaceOfMeetingUI?) {
        this.contact.value.placeOfMeetingUI = placeOfMeetingUI
    }

    fun updateNumbers(numbers: List<PhoneNumberUI>) {
        this.contact.value.numbers = numbers
    }

    fun updateDateUIS(dateUIS: List<DateUI>) {
        this.contact.value.dateUIS = dateUIS
    }

    fun updateSocialNetworkUIS(socialNetworkUIS: List<SocialNetworkUI>) {
        this.contact.value.socialNetworkUIS = socialNetworkUIS
    }

    fun updateProfessionUIS(professionUIS: List<ProfessionUI>) {
        this.contact.value.professionUIS = professionUIS
    }

    fun updateEmailUIS(emailUIS: List<EmailUI>) {
        this.contact.value.emailUIS = emailUIS
    }

    fun updateAppearance(appearance: String?) {
        this.contact.value.appearance = appearance
    }

    fun updateContextOfMeeting(contextOfMeeting: String?) {
        this.contact.value.contextOfMeeting = contextOfMeeting
    }

    fun updateCity(city: String?) {
        this.contact.value.city = city
    }

    fun updateStreet(street: String?) {
        this.contact.value.street = street
    }

    fun updateBuilding(building: String?) {
        this.contact.value.building = building
    }

    fun updateFlat(flat: String?) {
        this.contact.value.flat = flat
    }

    fun updateOtherNotes(otherNotes: String?) {
        this.contact.value.otherNotes = otherNotes
    }

    fun updateSite(site: String?) {
        this.contact.value.site = site
    }

    fun updateContactInDatabase(): Boolean {
        var success = false
        viewModelScope.launch {
            if (this@EditContactViewModel.contact.value.name?.isNotEmpty() == true || this@EditContactViewModel.contact.value.surname?.isNotEmpty() == true || this@EditContactViewModel.contact.value.patronymic?.isNotEmpty() == true) {
                repository.updateContact(contact = this@EditContactViewModel.contact.value.toRealmModel())
                success = true
            } else {
                success = false
            }
        }
        return success
    }

    fun deleteContact(): Boolean {
        Log.d("EditContactViewModel", "deleteContact() started")
        var success = false
        runBlocking {
            val contactToDeleteId = contact.value._id
            Log.d("EditContactViewModel", "contactToDeleteId is $contactToDeleteId")
            Log.d("EditContactViewModel", "contact.value._id is ${contact.value._id}")
            if (contactToDeleteId != null) {
                Log.d("EditContactViewModel", "contactToDeleteId is not null, i.e. $contactToDeleteId")
                repository.deleteContact(id = contactToDeleteId)
                success = true
                Log.d("EditContactViewModel", "success in delete")
            } else {
                Log.d("EditContactViewModel", "contactToDeleteId is null, i.e. $contactToDeleteId")
                Log.d("EditContactViewModel", "failure in delete")
                success = false
            }
        }
        Log.d("EditContactViewModel", "Return $success")
        return success
    }
}
