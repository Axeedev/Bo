package com.example.keeplink.view_models.meeting

import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.keeplink.model.ContactUI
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
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.mongodb.kbson.ObjectId
import javax.inject.Inject
import kotlin.time.Duration

private const val MEETING_ADD_VIEW_MODEL_ALIAS = "MeetingAddViewModel"

@HiltViewModel
class MeetingAddViewModel @Inject constructor(
    private val repository: MongoRepository,
) : ViewModel() {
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
            if (contactsInvited) {
                repository.insertMeeting( meeting = Meeting().apply {
                        timestamp = selectedDateTime.toInstant(TimeZone.currentSystemDefault())
                        description = this@MeetingAddViewModel.description
                        topics = this@MeetingAddViewModel.topics.map { it.toRealmModel() }.toRealmList()
                        contactsIds = this@MeetingAddViewModel.contacts.value.map { it.toRealmModel()._id }.toRealmList()
                    }
                )
                success = true
            } else {
                success = false
            }
        }

        return success
    }
}