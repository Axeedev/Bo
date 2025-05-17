package com.example.keeplink.view_models.meeting

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.keeplink.ai.GenerateTopicsWorker
import com.example.keeplink.ai.AiRepository
import com.example.keeplink.model.ContactUI
import com.example.keeplink.model.TopicUI
import com.example.keeplink.util.toRealmModel
import com.example.keeplink.util.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import data.MongoRepository
import dev.magus.database.model.Meeting
import io.realm.kotlin.ext.toRealmList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.mongodb.kbson.ObjectId
import sync.SyncRepository
import javax.inject.Inject

private const val TAG = "MeetingEditViewModel"

@HiltViewModel
class MeetingEditViewModel @Inject constructor(
    private val repository: MongoRepository,
    private val syncRepositoryImpl: SyncRepository,
    private val aiRepository: AiRepository,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    val meetingIdHexString: String? = savedStateHandle.get<String>("meetingIdHexString")
    var date by mutableStateOf(LocalDate.fromEpochDays(0))
    var time by mutableStateOf(LocalTime.fromMillisecondOfDay(0))
    var topics = mutableStateListOf(TopicUI())
    var contacts = mutableStateOf(emptyList<ContactUI>())
    var description by mutableStateOf("")
    val selectedContacts: MutableList<ContactUI> = mutableStateListOf<ContactUI>()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val workManager = WorkManager.getInstance(context)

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
                Log.e(TAG, "failed to find meeting with id meetingIdHexString.")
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
            Log.e(TAG, "meetingIdHexString from savedStateHandle is null, can not load meeting info.")
        }
    }

    fun addBlankTopic() {
        this.topics.add(TopicUI())
        Log.d(TAG, "Added blank topic, topics: ${topics}")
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
                Log.d(TAG, "Update meeting with id ${this@MeetingEditViewModel.meetingIdHexString} to be ${Meeting().apply {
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
                onSuccess()
            } else {
                Log.w(TAG, "Update failed: contacts empty or meetingIdHexString is null")
            }
        }
    }

    fun deleteMeetingFromDatabase(onSuccess: () -> Unit = {}) {
        var success = false
        viewModelScope.launch(Dispatchers.IO) {
            val fixedMeetingId = meetingIdHexString
            var job: Job
            if (fixedMeetingId != null) {
                job = launch { repository.archiveMeeting(ObjectId(meetingIdHexString), System.currentTimeMillis()) }
                success = true
                Log.d(TAG, "success in delete")
                onSuccess()
            } else {
                Log.d(TAG, "contactToDeleteId is null, i.e. $fixedMeetingId")
                Log.d(TAG, "failure in delete")
                success = false
                return@launch
            }
            job.join()
            syncRepositoryImpl.synchronize()
        }
    }

    fun generateTopics(): Boolean {
        if (this.meetingIdHexString != null) {
            viewModelScope.launch(Dispatchers.IO) {
                val inputData = Data.Builder()
                    .putString(GenerateTopicsWorker.KEY_MEETING_ID, meetingIdHexString)
                    .build()

                val constraints = Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()

                val workRequest = OneTimeWorkRequestBuilder<GenerateTopicsWorker>()
                    .setInputData(inputData)
                    .setConstraints(constraints)
                    .build()

                Log.d("MeetingEditViewModel", "Enqueuing work with WorkManager: $workManager")
                workManager.enqueueUniqueWork(
                    uniqueWorkName = "generate_topics${meetingIdHexString}",
                    existingWorkPolicy = ExistingWorkPolicy.KEEP,
                    request = workRequest
                )

                withContext(Dispatchers.Main) {
                    workManager.getWorkInfoByIdLiveData(workRequest.id)
                        .observeForever { workInfo ->
                            if (workInfo?.state == WorkInfo.State.FAILED) {
                                val error = workInfo.outputData.getString(
                                    GenerateTopicsWorker.KEY_ERROR_MESSAGE
                                )
                                _errorMessage.value = error
                            }
                        }
                }
            }
            return true
        } else {
            return false
        }
    }
}