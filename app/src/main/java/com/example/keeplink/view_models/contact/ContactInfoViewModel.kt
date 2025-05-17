package com.example.keeplink.view_models.contact

import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.keeplink.model.DateUI
import com.example.keeplink.model.EmailUI
import com.example.keeplink.model.MeetingUI
import com.example.keeplink.model.PhoneNumberUI
import com.example.keeplink.model.PlaceOfMeetingUI
import com.example.keeplink.model.ProfessionUI
import com.example.keeplink.model.SocialNetworkUI
import com.example.keeplink.util.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import data.MongoRepository
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.mongodb.kbson.ObjectId
import javax.inject.Inject

private const val CONTACT_INFO_VIEW_MODEL_ALIAS = "ContactInfoViewModel"

@HiltViewModel
class ContactInfoViewModel @Inject constructor(
    private val repository: MongoRepository,
    savedStateHandle: SavedStateHandle,
): ViewModel() {
    val contactIdHexString: String? = savedStateHandle.get<String>("contactIdHexString")
    val photoPath = mutableStateOf("")
    val name = mutableStateOf("")
    val surname = mutableStateOf("")
    val patronymic = mutableStateOf("")
    val placeOfMeetingUI: MutableState<PlaceOfMeetingUI> = mutableStateOf(PlaceOfMeetingUI())
    val telephones: MutableState<List<PhoneNumberUI>> = mutableStateOf(emptyList())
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

    val meetings: MutableState<List<MeetingUI>> = mutableStateOf(emptyList())

    init {
        if (contactIdHexString != null) {
            viewModelScope.launch {
                repository.getContactFlow(id = ObjectId(contactIdHexString)).collect { contact ->
                    if (contact != null) {
                        name.value = contact.name ?: ""
                        surname.value = contact.surname ?: ""
                        patronymic.value = contact.patronymic ?: ""
                        photoPath.value = contact.photoPath
                        placeOfMeetingUI.value = contact.placeOfMeeting?.toUiModel() ?: PlaceOfMeetingUI()
                        telephones.value = contact.telephones.toList().map { it.toUiModel() }
                        dates.value = contact.dates.toList().map { it.toUiModel() }
                        socialNetworks.value = contact.socialNetworks.toList().map { it.toUiModel() }
                        professions.value = contact.professions.toList().map { it.toUiModel() }
                        emails.value = contact.emails.toList().map { it.toUiModel() }
                        appearance.value = contact.appearance ?: ""
                        contextOfMeeting.value = contact.contextOfMeeting ?: ""
                        city.value = contact.city ?: ""
                        street.value = contact.street ?: ""
                        building.value = contact.house ?: ""
                        flat.value = contact.flat ?: ""
                        site.value = contact.site ?: ""
                        otherNotes.value = contact.notes ?: ""
                    } else {
                        Log.e(CONTACT_INFO_VIEW_MODEL_ALIAS, "Flow returned null contact for id $contactIdHexString")
                    }
                }
            }
            viewModelScope.launch {
                repository.getAllMeetings().collect { meetings ->
                    this@ContactInfoViewModel.meetings.value = meetings
                        .filter {
                            contactIdHexString in it.contactsIds.toList().map { it.toHexString() }
                        }
                        .filter { it.deletionTimestamp == 0L || it.deletionTimestamp == null }
                        .map {
                            it.toUiModel()
                        }
                }
            }
            Log.i(CONTACT_INFO_VIEW_MODEL_ALIAS, "Set up _id for viewModel contact is $contactIdHexString")
        } else {
            Log.e(CONTACT_INFO_VIEW_MODEL_ALIAS, "contactId string from savedStateHandle is null, can not load contact info.")
        }
    }

    fun deleteContact(): Boolean {
        Log.i(CONTACT_INFO_VIEW_MODEL_ALIAS, "deleteContact() started")
        var success = false
        runBlocking {
            val fixedContactId = contactIdHexString
            if (fixedContactId != null) {
                Log.i(CONTACT_INFO_VIEW_MODEL_ALIAS, "contactToDeleteId is not null, i.e. $fixedContactId")
                repository.deleteContact(id = ObjectId(hexString = fixedContactId))
                success = true
                Log.i(CONTACT_INFO_VIEW_MODEL_ALIAS, "success in delete")
            } else {
                Log.i(CONTACT_INFO_VIEW_MODEL_ALIAS, "contactToDeleteId is null, i.e. $fixedContactId")
                Log.i(CONTACT_INFO_VIEW_MODEL_ALIAS, "failure in delete")
                success = false
            }
        }
        Log.i(CONTACT_INFO_VIEW_MODEL_ALIAS, "Return $success")
        return success
    }
}
