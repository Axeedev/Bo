package com.example.keeplink.view_models.contact

import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.keeplink.model.DateUI
import com.example.keeplink.model.EmailUI
import com.example.keeplink.model.PhoneNumberUI
import com.example.keeplink.model.PlaceOfMeetingUI
import com.example.keeplink.model.ProfessionUI
import com.example.keeplink.model.SocialNetworkUI
import com.example.keeplink.util.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import data.MongoRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.mongodb.kbson.ObjectId
import javax.inject.Inject

@HiltViewModel
class ContactInfoViewModel @Inject constructor(
    private val repository: MongoRepository,
    savedStateHandle: SavedStateHandle,
): ViewModel() {
    val contactIdHexString: String? = savedStateHandle.get<String>("contactIdHexString")
    val name = mutableStateOf("")
    val surname = mutableStateOf("")
    val patronymic = mutableStateOf("")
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

    private val _photoPath = savedStateHandle.getStateFlow<String?>("photoPath", null)

    init {
        viewModelScope.launch {
            if (contactIdHexString != null) {
                val foundContact = repository.findContact(ObjectId(hexString = contactIdHexString))?.toUiModel()
                if (foundContact != null) {
                    this@ContactInfoViewModel.name.value = foundContact.name ?: ""
                    this@ContactInfoViewModel.surname.value = foundContact.surname ?: ""
                    this@ContactInfoViewModel.patronymic.value = foundContact.patronymic ?: ""
                    this@ContactInfoViewModel.placeOfMeetingUI.value = foundContact.placeOfMeetingUI ?: PlaceOfMeetingUI()
                    this@ContactInfoViewModel.numbers.value = foundContact.numbers
                    this@ContactInfoViewModel.dates.value = foundContact.dateUIS
                    this@ContactInfoViewModel.socialNetworks.value = foundContact.socialNetworkUIS
                    this@ContactInfoViewModel.professions.value = foundContact.professionUIS
                    this@ContactInfoViewModel.emails.value = foundContact.emailUIS
                    this@ContactInfoViewModel.appearance.value = foundContact.appearance ?: ""
                    this@ContactInfoViewModel.contextOfMeeting.value = foundContact.contextOfMeeting ?: ""
                    this@ContactInfoViewModel.city.value = foundContact.city ?: ""
                    this@ContactInfoViewModel.street.value = foundContact.street ?: ""
                    this@ContactInfoViewModel.building.value = foundContact.building ?: ""
                    this@ContactInfoViewModel.flat.value = foundContact.flat ?: ""
                    this@ContactInfoViewModel.site.value = foundContact.site ?: ""
                    this@ContactInfoViewModel.otherNotes.value = foundContact.otherNotes ?: ""
                } else {
                    Log.e("EditContactViewModel", "Failed to find contact with id $contactIdHexString while loading edit screen.")
                }
            } else {
                Log.e("EditContactViewModel", "contactId string from savedStateHandle is null, can not load contact info.")
            }
            Log.d("EditContactViewModel", "Set up _id for viewModel contact is $contactIdHexString")
        }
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
