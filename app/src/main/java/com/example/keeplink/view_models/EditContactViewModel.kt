package com.example.keeplink.view_models

import android.net.Uri
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import dev.magus.database.model.Contact
import dev.magus.database.model.PhoneNumber
import dev.magus.database.model.Tag
import io.realm.kotlin.ext.realmListOf
import io.realm.kotlin.ext.toRealmList
import io.realm.kotlin.types.RealmList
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
    val contactIdHexString: String? = savedStateHandle.get<String>("contactId")
    val name = mutableStateOf("")
    val surname = mutableStateOf("")
    val patronymic = mutableStateOf("")
    val photoPath = mutableStateOf("")
    val placeOfMeetingUI: MutableState<PlaceOfMeetingUI> = mutableStateOf(PlaceOfMeetingUI())
    val numbers: MutableState<List<PhoneNumberUI>> = mutableStateOf(emptyList())
    val dates: MutableState<List<DateUI>> = mutableStateOf(emptyList())
    val socialNetworks: MutableState<List<SocialNetworkUI>> = mutableStateOf(emptyList())
    val professions: MutableState<List<ProfessionUI>> = mutableStateOf(emptyList())
    val emails: MutableState<List<EmailUI>> = mutableStateOf(emptyList())
    val appearance = mutableStateOf("")
    val contextOfMeeting = mutableStateOf("")
    val city = mutableStateOf("")
    val street = mutableStateOf("")
    val building = mutableStateOf("")
    val flat = mutableStateOf("")
    val site = mutableStateOf("")
    val otherNotes = mutableStateOf("")



    init {
        viewModelScope.launch {
            if (contactIdHexString != null) {
                val foundContact = repository.findContact(ObjectId(hexString = contactIdHexString))?.toUiModel()
                if (foundContact != null) {
                    this@EditContactViewModel.name.value = foundContact.name ?: ""
                    this@EditContactViewModel.surname.value = foundContact.surname ?: ""
                    this@EditContactViewModel.patronymic.value = foundContact.patronymic ?: ""
                    this@EditContactViewModel.photoPath.value = foundContact.photoPath ?: ""
                    this@EditContactViewModel.placeOfMeetingUI.value = foundContact.placeOfMeetingUI ?: PlaceOfMeetingUI()
                    this@EditContactViewModel.numbers.value = foundContact.numbers
                    this@EditContactViewModel.dates.value = foundContact.dateUIS
                    this@EditContactViewModel.socialNetworks.value = foundContact.socialNetworkUIS
                    this@EditContactViewModel.professions.value = foundContact.professionUIS
                    this@EditContactViewModel.emails.value = foundContact.emailUIS
                    this@EditContactViewModel.appearance.value = foundContact.appearance ?: ""
                    this@EditContactViewModel.contextOfMeeting.value = foundContact.contextOfMeeting ?: ""
                    this@EditContactViewModel.city.value = foundContact.city ?: ""
                    this@EditContactViewModel.street.value = foundContact.street ?: ""
                    this@EditContactViewModel.building.value = foundContact.building ?: ""
                    this@EditContactViewModel.flat.value = foundContact.flat ?: ""
                    this@EditContactViewModel.site.value = foundContact.site ?: ""
                    this@EditContactViewModel.otherNotes.value = foundContact.otherNotes ?: ""
                } else {
                    Log.e("EditContactViewModel", "Failed to find contact with id $contactIdHexString while loading edit screen.")
                }
            } else {
                Log.e("EditContactViewModel", "contactId string from savedStateHandle is null, can not load contact info.")
            }
            Log.d("EditContactViewModel", "Set up _id for viewModel contact is $contactIdHexString")
        }
    }

    fun updateName(name: String) {
        this.name.value = name
    }

    fun updateSurname(surname: String) {
        this.surname.value = surname
    }

    fun updatePatronymic(patronymic: String) {
        this.patronymic.value = patronymic
    }

    fun updatePhotoPath(photoPath: String)
    {
        Log.d("EditContactViewModel", photoPath)
        this.photoPath.value = photoPath
    }

    fun updatePlaceOfMeetingUI(placeOfMeetingUI: PlaceOfMeetingUI) {
        this.placeOfMeetingUI.value = placeOfMeetingUI
    }

    fun updateNumbers(numbers: List<PhoneNumberUI>) {
        this.numbers.value = numbers
    }

    fun updateDateUIS(dateUIS: List<DateUI>) {
        this.dates.value = dateUIS
    }

    fun updateSocialNetworkUIS(socialNetworkUIS: List<SocialNetworkUI>) {
        this.socialNetworks.value = socialNetworkUIS
    }

    fun updateProfessionUIS(professionUIS: List<ProfessionUI>) {
        this.professions.value = professionUIS
    }

    fun updateEmailUIS(emailUIS: List<EmailUI>) {
        this.emails.value = emailUIS
    }

    fun updateAppearance(appearance: String) {
        this.appearance.value = appearance
    }

    fun updateContextOfMeeting(contextOfMeeting: String) {
        this.contextOfMeeting.value = contextOfMeeting
    }

    fun updateCity(city: String) {
        this.city.value = city
    }

    fun updateStreet(street: String) {
        this.street.value = street
    }

    fun updateBuilding(building: String) {
        this.building.value = building
    }

    fun updateFlat(flat: String) {
        this.flat.value = flat
    }

    fun updateOtherNotes(otherNotes: String) {
        this.otherNotes.value = otherNotes
    }

    fun updateSite(site: String) {
        this.site.value = site
    }

    fun updateContactInDatabase(): Boolean {
        var success = false
        viewModelScope.launch {
            if (this@EditContactViewModel.name.value.isNotEmpty() || this@EditContactViewModel.surname.value.isNotEmpty() || this@EditContactViewModel.patronymic.value.isNotEmpty()) {
                val fixedContactId = this@EditContactViewModel.contactIdHexString
                if (fixedContactId == null) {
                    Log.e("EditContactViewModel", "Error: null value got in contactId field instead of ObjectID hex string")
                } else {
                    repository.updateContact(contact = Contact().apply {
                        _id = ObjectId(hexString = fixedContactId)
                        name = this@EditContactViewModel.name.value
                        surname = this@EditContactViewModel.surname.value
                        patronymic = this@EditContactViewModel.patronymic.value
                        photoPath = this@EditContactViewModel.photoPath.value
                        placeOfMeeting = this@EditContactViewModel.placeOfMeetingUI.value.toRealmModel()
                        numbers = this@EditContactViewModel.numbers.value.map { it.toRealmModel() }.toRealmList()
                        dates = this@EditContactViewModel.dates.value.map { it.toRealmModel() }.toRealmList()
                        socialNetworks = this@EditContactViewModel.socialNetworks.value.map { it.toRealmModel() }.toRealmList()
                        professions = this@EditContactViewModel.professions.value.map { it.toRealmModel() }.toRealmList()
                        emails = this@EditContactViewModel.emails.value.map { it.toRealmModel() }.toRealmList()
                        appearance = this@EditContactViewModel.appearance.value
                        contextOfMeeting = this@EditContactViewModel.contextOfMeeting.value
                        city = this@EditContactViewModel.city.value
                        street = this@EditContactViewModel.street.value
                        building = this@EditContactViewModel.building.value
                        flat = this@EditContactViewModel.flat.value
                        site = this@EditContactViewModel.site.value
                        otherNotes = this@EditContactViewModel.otherNotes.value
                    })
                }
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
            val fixedContactId = contactIdHexString
            if (fixedContactId != null) {
                Log.d("EditContactViewModel", "contactToDeleteId is not null, i.e. $fixedContactId")
                repository.deleteContact(id = ObjectId(hexString = fixedContactId))
                success = true
                Log.d("EditContactViewModel", "success in delete")
            } else {
                Log.d("EditContactViewModel", "contactToDeleteId is null, i.e. $fixedContactId")
                Log.d("EditContactViewModel", "failure in delete")
                success = false
            }
        }
        Log.d("EditContactViewModel", "Return $success")
        return success
    }
}
