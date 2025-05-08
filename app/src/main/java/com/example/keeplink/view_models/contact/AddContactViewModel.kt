package com.example.keeplink.view_models.contact

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.keeplink.auth.TokensKeys
import com.example.keeplink.di.AppModule
import com.example.keeplink.model.DateUI
import com.example.keeplink.model.EmailUI
import com.example.keeplink.model.PhoneNumberUI
import com.example.keeplink.model.PlaceOfMeetingUI
import com.example.keeplink.model.ProfessionUI
import com.example.keeplink.model.SocialNetworkUI
import com.example.keeplink.util.toRealmModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import data.MongoRepository
import dev.magus.database.model.Contact
import io.realm.kotlin.ext.toRealmList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.mongodb.kbson.ObjectId
import sync.SyncRepository
import java.io.File
import javax.inject.Inject

private const val TAG = "AddContactViewModel"

@HiltViewModel
class AddContactViewModel @Inject constructor(
    private val repository: MongoRepository,
    @ApplicationContext private val applicationContext: Context,
    private val syncRepository: SyncRepository,
): ViewModel() {
     val preferences = applicationContext.getSharedPreferences(AppModule.SHARED_PREFERENCES_KEY, MODE_PRIVATE)
// todo make prefs private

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

    fun updateName(name: String) {
        this.name.value = name
    }

    fun updateSurname(surname: String) {
        this.surname.value = surname
    }

    fun updatePatronymic(patronymic: String) {
        this.patronymic.value = patronymic
    }

    fun updatePhotoPath(newPhotoPath: String?) {
        Log.d(TAG, "Updating _photoPath to $newPhotoPath")
        _photoPath.value = newPhotoPath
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

    fun insertContact(): SharedFlow<Boolean> {
        val flow = MutableSharedFlow<Boolean>()
        Log.d(this.javaClass.name, "Insert contact block called, values: $name, $surname, $patronymic")
        viewModelScope.launch {
            if (name.value.isNotEmpty() || surname.value.isNotEmpty() || patronymic.value.isNotEmpty()) {
                val contactId = ObjectId()
                var finalPhotoPath = _photoPath.value
                if (finalPhotoPath != null) {
                    val file = File(finalPhotoPath.toUri().path)
                    if (file.parentFile == applicationContext.cacheDir) {
                        val photosDir = File(applicationContext.filesDir, "contactsPhotos")
                        if (!photosDir.exists()) {
                            photosDir.mkdir()
                        }
                        val permanentFile =
                            File(photosDir, "contact_${contactId.toHexString()}.jpeg")
                        withContext(Dispatchers.IO) {
                            file.copyTo(permanentFile, overwrite = true)
                            file.delete()
                        }
                        finalPhotoPath = permanentFile.absolutePath
                    }
                }
                val ownerId = preferences.getString(TokensKeys.USER_ID, null)
                Log.d(TAG, "Got owner id $ownerId")
                repository.insertContact(contact = Contact().apply {
                    _id = contactId
                    name = this@AddContactViewModel.name.value
                    surname = this@AddContactViewModel.surname.value
                    patronymic = this@AddContactViewModel.patronymic.value
                    photoPath = finalPhotoPath ?: ""
                    placeOfMeeting = this@AddContactViewModel.placeOfMeetingUI.value.toRealmModel()
                    telephones = this@AddContactViewModel.numbers.value
                        .map { it.toRealmModel() }
                        .toRealmList()
                    dates = this@AddContactViewModel.dates.value
                        .map { it.toRealmModel() }
                        .toRealmList()
                    socialNetworks = this@AddContactViewModel.socialNetworks.value
                        .map { it.toRealmModel() }
                        .toRealmList()
                    professions = this@AddContactViewModel.professions.value
                        .map { it.toRealmModel() }
                        .toRealmList()
                    emails = this@AddContactViewModel.emails.value
                        .map { it.toRealmModel() }
                        .toRealmList()
                    appearance = this@AddContactViewModel.appearance.value
                    contextOfMeeting = this@AddContactViewModel.contextOfMeeting.value
                    city = this@AddContactViewModel.city.value
                    street = this@AddContactViewModel.street.value
                    house = this@AddContactViewModel.building.value
                    flat = this@AddContactViewModel.flat.value
                    site = this@AddContactViewModel.site.value
                    notes = this@AddContactViewModel.otherNotes.value
                    clientEditTimestamp = System.currentTimeMillis()
                    this.ownerId = ownerId
                }, System.currentTimeMillis())
                flow.emit(true)
                syncRepository.synchronize()
                preferences.edit(commit = true) { putBoolean("new_user", false) }
            }
        }
        return flow
    }
}
