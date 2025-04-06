package com.example.keeplink.presentation.items

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.example.keeplink.model.MeetingStatusUI
import com.example.keeplink.model.MeetingUI
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import com.example.keeplink.ui.theme.purpleDark


@Composable
fun MeetingItem(
    modifier: Modifier = Modifier,
    meeting: MeetingUI
){
    Surface(
        modifier = Modifier
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 16.dp
            )
            .fillMaxWidth(),
        elevation = 4.dp,
        shape = RoundedCornerShape(percent = 20),
//        border = BorderStroke(0.1.dp, Color.Black),
        color = Color("#FFFFFF".toColorInt())

    )
    {
        val background = when(meeting.status){
            MeetingStatusUI.OVER -> {
                Color("#D3D3D3".toColorInt())
            }
            MeetingStatusUI.PLANNED -> {
                Color("#E6E6FA".toColorInt())
            }
            MeetingStatusUI.IN_PROGRESS -> {
                Color("#98FB98".toColorInt())
            }

            null -> {
                throw Exception("Wrong status")
            }
        }
        val textColor = when(meeting.status) {
            MeetingStatusUI.OVER -> {
                Color("#a7a7a7".toColorInt())
            }
            MeetingStatusUI.PLANNED -> {
                purpleDark
            }
            MeetingStatusUI.IN_PROGRESS -> {
                Color("#32CD32".toColorInt())
            }

            null -> {
                throw Exception("Wrong status")
            }
        }
        Column (
            modifier = Modifier.padding(all = 20.dp)
        ){
            Row (
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ){
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(shape = CircleShape)
                        .background(background)


                )
                Spacer(Modifier.size(10.dp))
                Text( text = meeting.status?.title?:"", color = textColor)
            }
            Text(
                text = "27 февраля 2025 12:00",
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "\u2022 ${meeting.description}"?:throw Exception("wrong description"),
            )

        }
    }
}

@Preview
@Composable
fun PreviewMeetingItem(){
    KeepLinkAppTheme {
        Column  (Modifier.fillMaxSize().background(Color.White)){
            MeetingItem(
            meeting = MeetingUI().apply {
                description = "Нет запланированных тем для обсуждения"
                timestamp = kotlinx.datetime.Instant.fromEpochMilliseconds(System.currentTimeMillis())
                status = MeetingStatusUI.IN_PROGRESS
            }
        )
            MeetingItem(
            meeting = MeetingUI().apply {
                description = "Нет запланированных тем для обсуждения"
                timestamp = kotlinx.datetime.Instant.fromEpochMilliseconds(System.currentTimeMillis())
                status = MeetingStatusUI.OVER
            }
        )
            MeetingItem(
            meeting = MeetingUI().apply {
                description = "Нет запланированных тем для обсуждения"
                timestamp = kotlinx.datetime.Instant.fromEpochMilliseconds(System.currentTimeMillis())
                status = MeetingStatusUI.PLANNED
            }
        )
        }

    }
}