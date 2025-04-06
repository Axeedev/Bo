package com.example.keeplink.presentation.meetings

import android.util.Log
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.Screen
import com.example.keeplink.model.MeetingStatusUI
import com.example.keeplink.model.MeetingUI
import com.example.keeplink.presentation.items.MeetingItem
import com.example.keeplink.view_models.meeting.MeetingListViewModel
import kotlinx.datetime.Instant

@Composable
fun MeetingsScreen(
    navController: NavController = rememberNavController(),
    modifier: Modifier = Modifier,
) {
    val viewModel: MeetingListViewModel = hiltViewModel()
    val meetings by viewModel.data

    MeetingsList(
        meetings = listOf(
            MeetingUI(
                timestamp = Instant.fromEpochMilliseconds(System.currentTimeMillis()),
                description = "Test1 description",
                status = MeetingStatusUI.IN_PROGRESS,
            ),
            MeetingUI(
                timestamp = Instant.fromEpochMilliseconds(System.currentTimeMillis()),
                description = "Test2 description",
                status = MeetingStatusUI.PLANNED,
            ),
            MeetingUI(
                timestamp = Instant.fromEpochMilliseconds(System.currentTimeMillis()),
                description = "Test3 description",
                status = MeetingStatusUI.PLANNED,
            ),
        ),
        navController = navController,
    )
}

@Composable
fun MeetingsList(
    meetings: List<MeetingUI>,
    navController: NavController = rememberNavController(),
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier) {
        itemsIndexed(items = meetings) { _, meeting ->
            if (meeting._id == null) {
                Log.e("MeetingList", "Got contact with _id null")
            } else {
                MeetingItem(meeting=meeting)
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
    SmallFloatingActionButton(
        onClick = { navController.navigate(Screen.ADD_CONTACT_SCREEN_ROUTE) },
        modifier = modifier
    ) {
        Icon(Icons.Filled.Add, contentDescription = "Add contact")
    }
}
