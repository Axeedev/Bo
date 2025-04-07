package com.example.keeplink.view_models.meeting

import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.keeplink.model.DateUI
import com.example.keeplink.model.EmailUI
import com.example.keeplink.model.MeetingStatusUI
import com.example.keeplink.model.PhoneNumberUI
import com.example.keeplink.model.PlaceOfMeetingUI
import com.example.keeplink.model.ProfessionUI
import com.example.keeplink.model.SocialNetworkUI
import com.example.keeplink.model.TopicUI
import com.example.keeplink.util.toRealmModel
import com.example.keeplink.util.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import data.MongoRepository
import dev.magus.database.model.Contact
import dev.magus.database.model.Meeting
import dev.magus.database.model.MeetingStatus
import io.realm.kotlin.ext.toRealmList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.Instant
import org.mongodb.kbson.ObjectId
import javax.inject.Inject
import kotlin.time.Duration

const val MEETING_INFO_AND_EDIT_VIEW_MODEL_ALIAS = "MeetingInfoAndEditViewModel"

@HiltViewModel
class MeetingInfoAndEditViewModel @Inject constructor(
    private val repository: MongoRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    val meetingIdHexString: String? = savedStateHandle.get<String>("meetingIdHexString")
    val timestamp: MutableState<Instant?> = mutableStateOf(null)
    val duration: MutableState<Duration> = mutableStateOf(Duration.ZERO)
    val topics: MutableList<TopicUI> = mutableListOf()
    val description: MutableState<String> = mutableStateOf("")
    val contactsIds: MutableList<ObjectId> = mutableListOf()

    init {
        viewModelScope.launch {
            if (meetingIdHexString != null) {
                val foundMeeting = repository.findMeeting(ObjectId(hexString = meetingIdHexString))?.toUiModel()
                if (foundMeeting != null) {
                    this@MeetingInfoAndEditViewModel.timestamp.value = foundMeeting.timestamp
                    this@MeetingInfoAndEditViewModel.description.value = foundMeeting.description ?: ""
                    this@MeetingInfoAndEditViewModel.contactsIds.addAll(foundMeeting.contactsIds)
                    this@MeetingInfoAndEditViewModel.topics.addAll(foundMeeting.topics)
                    this@MeetingInfoAndEditViewModel.duration.value = foundMeeting.duration ?: Duration.ZERO
                } else {
                    Log.e(MEETING_INFO_AND_EDIT_VIEW_MODEL_ALIAS, "Failed to find ьууештп with id $meetingIdHexString.")
                }
            } else {
                Log.e(MEETING_INFO_AND_EDIT_VIEW_MODEL_ALIAS, "meetingIdHexString from savedStateHandle is null, can not load meeting info.")
            }
        }
    }

    fun updateTimestamp(timestamp: Instant) {
        this.timestamp.value = timestamp
    }

    fun updateTopicAnswer(topicIndex: Int, answer: String) {
        topics[topicIndex].answer = answer
    }

    fun updateTopicName(previousTopicName: String, topicName: String) {
        topics.firstOrNull { it.name == previousTopicName }
            ?.name = topicName
    }

    fun updateTopicName(topicIndex: Int, name: String) {
        topics[topicIndex].name = name
    }

    fun updateTopicDescription(topicName: String, description: String) {
        topics.firstOrNull { it.name == topicName }
            ?.description = description
    }

    fun updateTopicDescription(topicIndex: Int, description: String) {
        topics[topicIndex].description = description
    }

    fun updateTopicAnswer(topicName: String, answer: String) {
        topics.firstOrNull { it.name == topicName }
            ?.answer = answer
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
                MEETING_INFO_AND_EDIT_VIEW_MODEL_ALIAS,
                "Failed to remove contact from meeting: no such contact found."
            )
        }
    }

    fun updateMeetingInDatavase(): Boolean {
        var success = false
        viewModelScope.launch {
            val timestampSnapshot = this@MeetingInfoAndEditViewModel.timestamp.value
            val contactsInvited: Boolean = this@MeetingInfoAndEditViewModel.contactsIds.isNotEmpty()
            val durationSet: Boolean = this@MeetingInfoAndEditViewModel.duration.value.isPositive()
            val currentTime = System.currentTimeMillis()
            if (timestampSnapshot != null && contactsInvited) {
                val isMeetingInFuture = timestampSnapshot.toEpochMilliseconds() > currentTime
                val isMeetingOver = timestampSnapshot.toEpochMilliseconds() + duration.value.inWholeMilliseconds > currentTime
                var meetingStatus: MeetingStatus = if (isMeetingInFuture) {
                    MeetingStatus.PLANNED
                } else {
                    if (isMeetingOver) {
                        MeetingStatus.OVER
                    } else {
                        MeetingStatus.IN_PROCESS
                    }
                }
                val fixedMeetingId = this@MeetingInfoAndEditViewModel.meetingIdHexString
                if (fixedMeetingId == null) {
                    Log.e(
                        MEETING_INFO_AND_EDIT_VIEW_MODEL_ALIAS,
                        "Error: null value got in contactId field instead of ObjectID hex string"
                    )
                } else {
                    repository.updateMeeting( meeting = Meeting().apply {
                            _id = ObjectId(hexString = fixedMeetingId)
                            timestamp = timestampSnapshot
                            meetingStatusKotlin = meetingStatus
                            description = this@MeetingInfoAndEditViewModel.description.value
                            contactsIds = this@MeetingInfoAndEditViewModel.contactsIds.toRealmList()
                        }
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
        Log.d(MEETING_INFO_AND_EDIT_VIEW_MODEL_ALIAS, "deleteMeeting() started")
        var success = false
        runBlocking {
            if (meetingIdHexString != null) {
                repository.deleteMeeting(id = ObjectId(hexString = meetingIdHexString))
                success = true
            } else {
                success = false
            }
        }
        Log.d(MEETING_INFO_AND_EDIT_VIEW_MODEL_ALIAS, "Return $success")
        return success
    }
}