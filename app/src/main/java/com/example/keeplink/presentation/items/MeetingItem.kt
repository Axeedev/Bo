package com.example.keeplink.presentation.items

import android.util.Log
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
import androidx.compose.material.ExperimentalMaterialApi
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
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

fun formatInstantToDate(
    instant: Instant,
    timeZone: TimeZone = TimeZone.currentSystemDefault()
): String {
    // Convert Instant to LocalDateTime in the given time zone, then get LocalDate
    val localDate = instant.toLocalDateTime(timeZone).date

    // Extract day, month, and year
    val day = localDate.dayOfMonth.toString().padStart(2, '0')
    val month = localDate.monthNumber.toString().padStart(2, '0')
    val year = localDate.year.toString().padStart(4, '0')

    // Format as DD.MM.YYYY
    return "$day.$month.$year"
}

fun formatInstantToTime(
    instant: Instant,
    timeZone: TimeZone = TimeZone.currentSystemDefault()
): String {
    // Convert Instant to LocalDateTime in the given time zone
    val localDateTime = instant.toLocalDateTime(timeZone)

    // Extract hours and minutes
    val hours = localDateTime.hour.toString().padStart(2, '0')
    val minutes = localDateTime.minute.toString().padStart(2, '0')

    // Format as HH:MM (24-hour format)
    return "$hours:$minutes"
}


@OptIn(ExperimentalMaterialApi::class)
@Composable
fun MeetingItem(
    meeting: MeetingUI,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Log.i("MeetingItem", "Got meeting $meeting")

    Surface(
        elevation = 4.dp,
        shape = RoundedCornerShape(percent = 20),
//        border = BorderStroke(0.1.dp, Color.Black),
        color = Color("#FFFFFF".toColorInt()),
        onClick = onClick,
        modifier = Modifier
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 16.dp
            )
            .fillMaxWidth()
    ) {
        val background = when (meeting.status) {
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
        val textColor = when (meeting.status) {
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
        Column(
            modifier = Modifier.padding(all = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(shape = CircleShape)
                        .background(background)


                )
                Spacer(Modifier.size(10.dp))
                Text(text = meeting.status?.title ?: "", color = textColor)
            }
            Text(
                text = formatInstantToDate(meeting.timestamp ?: Instant.DISTANT_PAST),
                fontWeight = FontWeight.Bold
            )

            val topics = meeting.topics.map { it.name.value }.joinToString(separator = "\n")
            Text(
                text = if (topics.length > 0) { topics } else { "Нет тем для разговора" }
            )
        }
    }
}

@Preview
@Composable
fun PreviewMeetingItem() {
    KeepLinkAppTheme {
        Column(Modifier
            .fillMaxSize()
            .background(Color.White)) {
            MeetingItem(
                meeting = MeetingUI().apply {
                    description = "Нет запланированных тем для обсуждения"
                    timestamp =
                        kotlinx.datetime.Instant.fromEpochMilliseconds(System.currentTimeMillis())
                    status = MeetingStatusUI.IN_PROGRESS
                },
                onClick = {}
            )
            MeetingItem(
                meeting = MeetingUI().apply {
                    description = "Нет запланированных тем для обсуждения"
                    timestamp =
                        kotlinx.datetime.Instant.fromEpochMilliseconds(System.currentTimeMillis())
                    status = MeetingStatusUI.OVER
                },
                onClick = {}
            )
            MeetingItem(
                meeting = MeetingUI().apply {
                    description = "Нет запланированных тем для обсуждения"
                    timestamp =
                        kotlinx.datetime.Instant.fromEpochMilliseconds(System.currentTimeMillis())
                    status = MeetingStatusUI.PLANNED
                },
                onClick = {}
            )
        }

    }
}