package com.example.keeplink.view_models.meeting

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.keeplink.auth.TokensKeys
import com.example.keeplink.di.AppModule
import com.example.keeplink.model.ContactUI
import com.example.keeplink.model.TopicUI
import com.example.keeplink.util.toRealmModel
import com.example.keeplink.util.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import data.MongoRepository
import dev.magus.database.model.Meeting
import io.realm.kotlin.ext.toRealmList
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant
import sync.SyncRepository
import javax.inject.Inject

private const val TAG = "MeetingAddViewModel"

@HiltViewModel
class MeetingAddViewModel @Inject constructor(
    private val repository: MongoRepository,
    @ApplicationContext private val applicationContext: Context,
    private val syncRepository: SyncRepository,
) : ViewModel() {
    val preferences = applicationContext.getSharedPreferences(AppModule.SHARED_PREFERENCES_KEY, MODE_PRIVATE)

    var date by mutableStateOf(LocalDate.fromEpochDays(0))
    var time by mutableStateOf(LocalTime.fromMillisecondOfDay(0))
    val topics: SnapshotStateList<TopicUI> = mutableStateListOf(TopicUI())
    var contacts = mutableStateOf(emptyList<ContactUI>())
    var description by mutableStateOf("")
    val selectedContacts: MutableList<ContactUI> = mutableStateListOf<ContactUI>()

    init {
        viewModelScope.launch {
            repository.getAllContacts().collect { receivedContacts ->
                contacts.value = receivedContacts.map { contact ->
                    contact.toUiModel()
                }
            }
        }
    }

    fun updateDate(date: LocalDate) {
        this.date = date
    }

    fun updateTime(time: LocalTime) {
        this.time = time
    }

    fun updateTopicName(topicIndex: Int, name: String) {
        topics[topicIndex].name.value = name
    }

    fun updateTopicDescription(topicIndex: Int, description: String) {
        topics[topicIndex].description.value = description
    }

    fun insertMeetingInDatabase(): Boolean {
        var success = false
        viewModelScope.launch {
            val contactsInvited: Boolean = this@MeetingAddViewModel.contacts.value.isNotEmpty()
            val selectedDateTime = this@MeetingAddViewModel.date.atTime(this@MeetingAddViewModel.time)
            val ownerId = preferences.getString(TokensKeys.USER_ID, null)
            Log.d(TAG, "Got owner id $ownerId from preferences")
            if (contactsInvited && ownerId != null) {
                repository.insertMeeting(meeting = Meeting().apply {
                        timestamp = selectedDateTime.toInstant(TimeZone.currentSystemDefault())
                        description = this@MeetingAddViewModel.description
                        topics = this@MeetingAddViewModel.topics.map { it.toRealmModel() }.toRealmList()
                        contactsIds = this@MeetingAddViewModel.contacts.value.map { it.toRealmModel()._id }.toRealmList()
                        this.ownerId = ownerId
                    },
                    System.currentTimeMillis()
                )
                success = true
            } else {
                success = false
            }
            syncRepository.synchronize()
        }

        return success
    }
}