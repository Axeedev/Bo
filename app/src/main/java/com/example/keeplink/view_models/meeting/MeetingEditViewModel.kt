package com.example.keeplink.view_models.meeting

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.keeplink.model.ContactUI
import com.example.keeplink.model.TopicUI
import com.example.keeplink.util.convertContactToAlias
import com.example.keeplink.util.toRealmModel
import com.example.keeplink.util.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import data.MongoRepository
import dev.magus.database.model.Meeting
import io.realm.kotlin.ext.toRealmList
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.mongodb.kbson.ObjectId
import javax.inject.Inject

private const val MEETING_EDIT_VIEW_MODEL_ALIAS = "MeetingEditViewModel"

@HiltViewModel
class MeetingEditViewModel @Inject constructor(
    private val repository: MongoRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    val meetingIdHexString: String? = savedStateHandle.get<String>("meetingIdHexString")
    var date by mutableStateOf(LocalDate.fromEpochDays(0))
    var time by mutableStateOf(LocalTime.fromMillisecondOfDay(0))
    var topics = mutableStateListOf(TopicUI())
    var contacts = mutableStateOf(emptyList<ContactUI>())
    var description by mutableStateOf("")
    val selectedContacts: MutableList<ContactUI> = mutableStateListOf<ContactUI>()

    init {
        viewModelScope.launch {
            loadMeetingData(this@MeetingEditViewModel.meetingIdHexString)
            collectContacts()
        }
    }

    private suspend fun collectContacts() {
        repository.getAllContacts().collect { receivedContacts ->
            contacts.value = receivedContacts.map { contact ->
                contact.toUiModel()
            }
        }
    }

    private fun loadMeetingData(meetingIdHexString: String?) {
        if (meetingIdHexString != null) {
            val meeting: Meeting? = repository.findMeeting(id = ObjectId(meetingIdHexString))
            if (meeting == null) {
                Log.e(MEETING_EDIT_VIEW_MODEL_ALIAS, "failed to find meeting with id meetingIdHexString.")
                return
            }
            this@MeetingEditViewModel.date = meeting.timestamp.toLocalDateTime(TimeZone.currentSystemDefault()).date
            this@MeetingEditViewModel.time = meeting.timestamp.toLocalDateTime(TimeZone.currentSystemDefault()).time
            this@MeetingEditViewModel.topics = mutableStateListOf(*meeting.topics.toList().map { it.toUiModel() }.toTypedArray())
            this@MeetingEditViewModel.description = meeting.description ?: ""
            this@MeetingEditViewModel.selectedContacts.addAll(
                meeting.contactsIds
                    .map { contactId ->
                        repository.findContact(contactId)?.toUiModel()
                    }
                    .filterNotNull()
            )
        } else {
            Log.e(MEETING_EDIT_VIEW_MODEL_ALIAS, "meetingIdHexString from savedStateHandle is null, can not load meeting info.")
        }
    }

    fun addBlankTopic() {
        this.topics.add(TopicUI())
        Log.d(MEETING_EDIT_VIEW_MODEL_ALIAS, "Added blank topic, topics: ${topics}")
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

    fun updateMeetingInDatabase(onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val contactsInvited: Boolean = this@MeetingEditViewModel.contacts.value.isNotEmpty()
            val selectedDateTime = this@MeetingEditViewModel.date.atTime(this@MeetingEditViewModel.time)
            if (contactsInvited && this@MeetingEditViewModel.meetingIdHexString != null) {
                Log.d(MEETING_EDIT_VIEW_MODEL_ALIAS, "Update meeting with id ${this@MeetingEditViewModel.meetingIdHexString} to be ${Meeting().apply {
                    _id = ObjectId(this@MeetingEditViewModel.meetingIdHexString)
                    timestamp = selectedDateTime.toInstant(TimeZone.currentSystemDefault())
                    description = this@MeetingEditViewModel.description
                    topics = this@MeetingEditViewModel.topics.map { it.toRealmModel() }.toRealmList()
                    contactsIds = this@MeetingEditViewModel.contacts.value.map { it.toRealmModel()._id }.toRealmList()
                }}")
                repository.updateMeeting(meeting = Meeting().apply {
                    _id = ObjectId(this@MeetingEditViewModel.meetingIdHexString)
                    timestamp = selectedDateTime.toInstant(TimeZone.currentSystemDefault())
                    description = this@MeetingEditViewModel.description
                    topics = this@MeetingEditViewModel.topics.map { it.toRealmModel() }.toRealmList()
                    contactsIds = this@MeetingEditViewModel.contacts.value.map { it.toRealmModel()._id }.toRealmList()
                }, System.currentTimeMillis())
                onSuccess() // Вызываем callback после успешного обновления
            } else {
                Log.w(MEETING_EDIT_VIEW_MODEL_ALIAS, "Update failed: contacts empty or meetingIdHexString is null")
            }
        }
    }
}