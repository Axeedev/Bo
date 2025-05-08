package com.example.keeplink.view_models.meeting

import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.keeplink.model.TopicUI
import com.example.keeplink.util.convertContactToAlias
import com.example.keeplink.util.toRealmModel
import com.example.keeplink.util.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import data.MongoRepository
import dev.magus.database.model.Meeting
import io.realm.kotlin.ext.toRealmList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.mongodb.kbson.ObjectId
import javax.inject.Inject

private const val MEETING_INFO_VIEW_MODEL_ALIAS = "MeetingInfoViewModel"

@HiltViewModel
class MeetingInfoViewModel @Inject constructor(
    private val repository: MongoRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    val meetingIdHexString: String? = savedStateHandle.get<String>("meetingIdHexString")
    val timestamp: MutableState<Instant?> = mutableStateOf(null)
    val topics: SnapshotStateList<TopicUI> = mutableStateListOf<TopicUI>()
    val description: MutableState<String> = mutableStateOf("")
    val contactsIds: MutableList<ObjectId> = mutableListOf()

    init {
        Log.d(MEETING_INFO_VIEW_MODEL_ALIAS, "MeetingInfoViewModel init called with meetingId: $meetingIdHexString")
        if (meetingIdHexString != null) {
            viewModelScope.launch {
                repository.getMeetingFlow(ObjectId(meetingIdHexString)).collect { meeting ->
                    if (meeting != null) {
                        Log.d(MEETING_INFO_VIEW_MODEL_ALIAS, "Flow updated meeting: $meeting")
                        timestamp.value = meeting.timestamp
                        topics.clear()
                        topics.addAll(meeting.topics.map { it.toUiModel() })
                        description.value = meeting.description ?: ""
                        contactsIds.clear()
                        contactsIds.addAll(meeting.contactsIds)
                    } else {
                        Log.e(MEETING_INFO_VIEW_MODEL_ALIAS, "Flow returned null meeting for id $meetingIdHexString")
                    }
                }
            }
        } else {
            Log.e(MEETING_INFO_VIEW_MODEL_ALIAS, "meetingIdHexString is null, cannot load meeting info.")
        }
    }

    fun getContactsAliases(): List<String> {
        val result = mutableListOf<String>()
        for (contactId in contactsIds) {
            val foundContact = repository.findContact(contactId)
            if (foundContact != null) {
                result.add(convertContactToAlias(foundContact.toUiModel()))
            }
        }
        return result.toList()
    }

    fun updateTimestamp(timestamp: Instant) {
        this.timestamp.value = timestamp
    }

    fun updateTopicAnswer(topicIndex: Int, answer: String) {
        topics[topicIndex].answer.value = answer
    }

    fun updateTopicName(previousTopicName: String, topicName: String) {
        topics.firstOrNull { it.name.value == previousTopicName }
            ?.name?.value = topicName
    }

    fun updateTopicName(topicIndex: Int, name: String) {
        topics[topicIndex].name.value = name
    }

    fun updateTopicDescription(topicName: String, description: String) {
        topics.firstOrNull { it.name.value == topicName }
            ?.description?.value = description
    }

    fun updateTopicDescription(topicIndex: Int, description: String) {
        topics[topicIndex].description.value = description
    }

    fun updateTopicAnswer(topicName: String, answer: String) {
        topics.firstOrNull { it.name.value == topicName }
            ?.answer?.value = answer
    }

    fun updateDescription(description: String) {
        this.description.value = description
    }

    fun addContactToMeeting(contactId: ObjectId) {
        contactsIds.add(contactId)
    }

    fun removeContactFromMeeting(contactId: ObjectId) {
        if (!contactsIds.remove(contactId)) {
            Log.w(
                MEETING_INFO_VIEW_MODEL_ALIAS,
                "Failed to remove contact from meeting: no such contact found."
            )
        }
    }

    fun updateMeetingInDatabase(): Boolean {
        var success = false
        viewModelScope.launch {
            val timestampSnapshot = this@MeetingInfoViewModel.timestamp.value
            val contactsInvited: Boolean = this@MeetingInfoViewModel.contactsIds.isNotEmpty()
            if (timestampSnapshot != null && contactsInvited) {
                val fixedMeetingId = this@MeetingInfoViewModel.meetingIdHexString
                if (fixedMeetingId == null) {
                    Log.e(
                        MEETING_INFO_VIEW_MODEL_ALIAS,
                        "Error: null value got in contactId field instead of ObjectID hex string"
                    )
                } else {
                    Log.d(MEETING_INFO_VIEW_MODEL_ALIAS, "Update meeting to be: ${
                        Meeting().apply {
                            _id = ObjectId(hexString = fixedMeetingId)
                            timestamp = timestampSnapshot
                            description = this@MeetingInfoViewModel.description.value
                            topics = this@MeetingInfoViewModel.topics.map { it.toRealmModel() }.toRealmList()
                            contactsIds = this@MeetingInfoViewModel.contactsIds.toRealmList()
                        }
                    }")
                    repository.updateMeeting(meeting = Meeting().apply {
                            _id = ObjectId(hexString = fixedMeetingId)
                            timestamp = timestampSnapshot
                            description = this@MeetingInfoViewModel.description.value
                            topics = this@MeetingInfoViewModel.topics.map { it.toRealmModel() }.toRealmList()
                            contactsIds = this@MeetingInfoViewModel.contactsIds.toRealmList()
                        },
                        System.currentTimeMillis()
                    )
                }
                success = true
            } else {
                success = false
            }
        }

        return success
    }

    fun deleteMeeting(): Boolean {
        Log.d(MEETING_INFO_VIEW_MODEL_ALIAS, "deleteMeeting() started")
        var success = false
        runBlocking {
            if (meetingIdHexString != null) {
                repository.deleteMeeting(id = ObjectId(hexString = meetingIdHexString))
                success = true
            } else {
                success = false
            }
        }
        Log.d(MEETING_INFO_VIEW_MODEL_ALIAS, "Return $success")
        return success
    }
}