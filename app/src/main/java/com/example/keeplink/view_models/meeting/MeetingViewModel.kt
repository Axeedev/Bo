package com.example.keeplink.view_models.meeting

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.keeplink.model.ContactUI
import com.example.keeplink.model.MeetingUI
import com.example.keeplink.util.toRealmModel
import com.example.keeplink.util.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import data.MongoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.mongodb.kbson.ObjectId
import javax.inject.Inject

@HiltViewModel
class MeetingViewModel @Inject constructor(
    private val repository: MongoRepository
) : ViewModel() {
    var data = mutableStateOf(emptyList<MeetingUI>())

    init {
        viewModelScope.launch {
            repository.getAllMeetings().collect { meetings ->
                data.value = meetings.map { meeting ->
                    meeting.toUiModel()
                }
                Log.d(this.javaClass.name, "Received meetings: $meetings")
            }
            Log.d(this.javaClass.name, "Collected data: ${data.value}")
        }
    }

    fun insertMeeting(meetingUI: MeetingUI){
        viewModelScope.launch {
            repository.insertMeeting(meeting = meetingUI.toRealmModel())
        }
    }

    fun updateContact(meetingUI: MeetingUI){
        viewModelScope.launch {
            repository.updateMeeting(meeting = meetingUI.toRealmModel())
        }
    }

    fun deleteMeeting(id: ObjectId){
        viewModelScope.launch {
            repository.deleteContact(id)
        }
    }
}