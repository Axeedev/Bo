package com.example.keeplink.view_models.contact

import android.content.Context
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
import com.example.keeplink.util.toRealmModel
import com.example.keeplink.util.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import data.MongoRepository
import dev.magus.database.model.Contact
import io.realm.kotlin.ext.toRealmList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import androidx.core.net.toUri
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.mongodb.kbson.ObjectId
import sync.SyncRepository

private const val TAG = "EditContactViewModel"

@HiltViewModel
class EditContactViewModel @Inject constructor(
    private val repository: MongoRepository,
    private val savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
    private val syncRepositoryImpl: SyncRepository,
    private val mongoRepositoryImpl: MongoRepository,
) : ViewModel() {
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

    private val _photoPath = MutableStateFlow<String?>(null)
    val photoPath: StateFlow<String?> = _photoPath
        get() {
            Log.i(TAG, "photoPath getter called, result: '${field.value}'")
            return field
        }

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        Log.i(TAG, "$TAG's savedStateHandle is $savedStateHandle")

        if (contactIdHexString != null) {
            viewModelScope.launch {
                repository.getContactFlow(id = ObjectId(contactIdHexString)).collect { contact ->
                    if (contact != null) {
                        Log.i(TAG, "Loaded contact $contact")
                        name.value = contact.name ?: ""
                        surname.value = contact.surname ?: ""
                        patronymic.value = contact.patronymic ?: ""
                        _photoPath.value = contact.photoPath
                        placeOfMeetingUI.value = contact.placeOfMeeting?.toUiModel() ?: PlaceOfMeetingUI()
                        numbers.value = contact.telephones.toList().map { it.toUiModel() }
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
                        _isLoading.value = false
                    } else {
                        Log.e(TAG, "Flow returned null contact for id $contactIdHexString")
                        _isLoading.value = false
                    }
                }
            }
            Log.i("EditContactViewModel", "Set up _id for viewModel contact is $contactIdHexString")
        } else {
            Log.e("EditContactViewModel", "contactId string from savedStateHandle is null, can not load contact info.")
        }
    }

    fun updatePhotoPath(newPhotoPath: String?) {
        Log.i(TAG, "Updating _photoPath to $newPhotoPath")
        _photoPath.value = newPhotoPath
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

    suspend fun updateContactInDatabase(): Boolean {
        return try {
            if (name.value.isNotEmpty() || surname.value.isNotEmpty() || patronymic.value.isNotEmpty()) {
                val fixedContactId = contactIdHexString
                if (fixedContactId == null) {
                    Log.e(TAG, "Error: null value got in contactId field instead of ObjectID hex string")
                    false
                } else {
                    var finalPhotoPath = _photoPath.value
                    if (finalPhotoPath != null) {
                        val file = File(finalPhotoPath.toUri().path)
                        if (file.parentFile == context.cacheDir) {
                            val photosDir = File(context.filesDir, "contactsPhotos")
                            if (!photosDir.exists()) {
                                photosDir.mkdir()
                            }
                            val permanentFile = File(photosDir, "contact_${fixedContactId}.jpeg")
                            withContext(Dispatchers.IO) {
                                file.copyTo(permanentFile, overwrite = true)
                                file.delete()
                            }
                            finalPhotoPath = permanentFile.absolutePath
                        }
                    }
                    repository.updateContact(contact = Contact().apply {
                        _id = ObjectId(hexString = fixedContactId)
                        name = this@EditContactViewModel.name.value
                        surname = this@EditContactViewModel.surname.value
                        patronymic = this@EditContactViewModel.patronymic.value
                        photoPath = finalPhotoPath ?: ""
                        placeOfMeeting = this@EditContactViewModel.placeOfMeetingUI.value.toRealmModel()
                        telephones = this@EditContactViewModel.numbers.value.map { it.toRealmModel() }.toRealmList()
                        dates = this@EditContactViewModel.dates.value.map { it.toRealmModel() }.toRealmList()
                        socialNetworks = this@EditContactViewModel.socialNetworks.value.map { it.toRealmModel() }.toRealmList()
                        professions = this@EditContactViewModel.professions.value.map { it.toRealmModel() }.toRealmList()
                        emails = this@EditContactViewModel.emails.value.map { it.toRealmModel() }.toRealmList()
                        appearance = this@EditContactViewModel.appearance.value
                        contextOfMeeting = this@EditContactViewModel.contextOfMeeting.value
                        city = this@EditContactViewModel.city.value
                        street = this@EditContactViewModel.street.value
                        house = this@EditContactViewModel.building.value
                        flat = this@EditContactViewModel.flat.value
                        site = this@EditContactViewModel.site.value
                        notes = this@EditContactViewModel.otherNotes.value
                    }, System.currentTimeMillis())
                    true
                }
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update contact: ${e.message}", e)
            false
        }
    }

    fun deleteContact(): MutableSharedFlow<Boolean> {
        Log.i(TAG, "deleteContact() started")
        val sharedFlow = MutableSharedFlow<Boolean>()
        viewModelScope.launch(Dispatchers.IO) {
            val fixedContactId = contactIdHexString
            if (fixedContactId != null) {
                Log.i(TAG, "contactToDeleteId is not null, i.e. $fixedContactId")
                // Delete the contact's photo file if it exists
                val photoFile = File(context.filesDir, "contactsPhotos/contact_$fixedContactId.jpeg")
                withContext(Dispatchers.IO) {
                    if (photoFile.exists()) {
                        val deleted = photoFile.delete()
                        Log.i(TAG, "Photo file deletion for contact $fixedContactId: $deleted")
                    } else {
                        Log.i(TAG, "No photo file found for contact $fixedContactId")
                    }
                }
                var job = launch { repository.archiveContact(id = ObjectId(hexString = fixedContactId), System.currentTimeMillis()) }
                job.join()
                syncRepositoryImpl.synchronize()
                sharedFlow.emit(true)
                Log.i(TAG, "success in delete")
            } else {
                Log.i(TAG, "contactToDeleteId is null, i.e. $fixedContactId")
                Log.i(TAG, "failure in delete")
                sharedFlow.emit(false)
            }
        }
        return sharedFlow
    }
}