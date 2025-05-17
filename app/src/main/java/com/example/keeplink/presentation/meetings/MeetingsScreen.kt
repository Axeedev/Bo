package com.example.keeplink.presentation.meetings

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.Screen
import com.example.keeplink.model.MeetingStatusUI
import com.example.keeplink.model.MeetingUI
import com.example.keeplink.presentation.items.MeetingItem
import com.example.keeplink.view_models.meeting.MeetingListViewModel
import kotlinx.datetime.Instant
import org.mongodb.kbson.BsonObjectId

@Composable
fun MeetingsScreen(
    navController: NavController = rememberNavController(),
    modifier: Modifier = Modifier,
) {
    val viewModel: MeetingListViewModel = hiltViewModel()
    val meetings by viewModel.data

    Box(modifier = modifier.padding(top = 16.dp)) {
        MeetingsList(
            meetings = meetings,
            navController = navController,
        )

        AddMeetingFab(
            navController = navController,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

@Composable
fun MeetingsList(
    meetings: List<MeetingUI>,
    navController: NavController = rememberNavController(),
    modifier: Modifier = Modifier,
) {
    Log.i("MeetingList", "Got meetings: $meetings")
    LazyColumn(modifier = modifier) {
        itemsIndexed(items = meetings) { _, meeting ->
            if (meeting._id == null) {
                Log.e("MeetingList", "Got contact with _id null")
            } else {
                MeetingItem(
                    meeting=meeting,
                    onClick = {
                        val meetingId = meeting._id
                        if (meetingId != null) {
                            val meetingIdHexString = meetingId.toHexString()
                            navController.navigate("${Screen.MEETING_INFO_SCREEN_ROUTE}?meetingIdHexString=$meetingIdHexString")
                        }
                    }
                )
            }
        }
    }
}

@Preview(showSystemUi = true, )
@Composable
fun MeetingsScreenPreview() {
    MeetingsList(
        meetings = listOf(
            MeetingUI(
                timestamp = Instant.fromEpochMilliseconds(System.currentTimeMillis()),
                description = "Test description",
                status = MeetingStatusUI.PLANNED,
            )
        ),
    )
}

@Composable
fun AddMeetingFab(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    FloatingActionButton(
        onClick = { navController.navigate(Screen.ADD_MEETING_SCREEN_ROUTE) },
        modifier = modifier
    ) {
        Icon(Icons.Filled.Add, contentDescription = "Add meeting")
    }
}
