package com.example.keeplink.presentation.meetings

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.R
import com.example.keeplink.Screen
import com.example.keeplink.model.TopicUI
import com.example.keeplink.presentation.SaveButton
import com.example.keeplink.presentation.contact.CancelTopBarButton
import com.example.keeplink.presentation.items.formatInstantToDate
import com.example.keeplink.presentation.items.formatInstantToTime
import com.example.keeplink.util.setSystemBarsColor
import com.example.keeplink.view_models.meeting.MeetingInfoViewModel
import com.google.accompanist.systemuicontroller.SystemUiController
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.datetime.Instant

@Composable
fun MeetingInfoScreen(
    isSystemInDarkTheme: Boolean,
    navController: NavController = rememberNavController(),
    systemUiController: SystemUiController = rememberSystemUiController(),
) {
    setSystemBarsColor(systemUiController, isSystemInDarkTheme)

    val viewModel: MeetingInfoViewModel = hiltViewModel()

    Scaffold(Modifier.background(Color.White)) { innerPadding ->
        LazyColumn (
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxWidth()
//                .align(Alignment.TopCenter)
                .background(
                    color = Color.White,
                )
        ) {
            item {
                Box {
                    Column {
                        TopNavBar(
                            headerText = "Информация о встрече",
                            onSaveClicked = {
                                viewModel.updateMeetingInDatabase()
                                navController.popBackStack()
                            },
                            navController = navController,
                        )
                        Image(
                            painter = painterResource(R.drawable.meeting_bg),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                        )
                    }

                    BriefInfo(
                        instant = viewModel.timestamp.value ?: Instant.DISTANT_PAST,
                        membersAliases = listOf("я") + viewModel.getContactsAliases(),
                        onMeetingEditClicked = {
                            navController.navigate("${Screen.EDIT_MEETING_SCREEN_ROUTE}?meetingIdHexString=${viewModel.meetingIdHexString}")
                        },
                        modifier = Modifier
                            .padding(top = 200.dp)
                            .background(
                                color = Color.White,
                                shape = RoundedCornerShape(16.dp)
                            )
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.padding(top = 12.dp))
            }

            item {
                Text(
                    text = "Темы для обсуждения:",
                    fontSize = 28.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            itemsIndexed(items = viewModel.topics) { index, topic ->
                TopicItem(
                    topicUI = topic,
                    currentAnswer = viewModel.topics[index].answer.value ?: "",
                    onAnswerChanged = { newValue ->
                        viewModel.updateTopicAnswer(index, newValue)
                    }
                )
            }

            item {
                Button(
                    onClick = {
                        viewModel.updateMeetingInDatabase()
                        navController.popBackStack()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp)
                        .padding(horizontal = 8.dp)
                        .height(48.dp)
                ) {
                    Text("Сохранить встречу")
                }
            }

            item {
                Spacer(modifier = Modifier.padding(bottom = 18.dp))
            }
        }
    }
}

@Composable
fun TopNavBar(
    headerText: String,
    onSaveClicked: () -> Unit,
    navController: NavController = rememberNavController(),
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(Color.White)
    ) {
        Box(
            modifier = Modifier
                .weight(0.3f),
            contentAlignment = Alignment.Center
        ) {
            CancelTopBarButton {
                navController.popBackStack()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.5f),
            contentAlignment = Alignment.BottomCenter
        ) {
            Text(
                text = headerText,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
        }
        Box(
            modifier = Modifier
                .weight(0.3f),
            contentAlignment = Alignment.Center
        ) {
            SaveButton {
                onSaveClicked()
                navController.popBackStack()
            }
        }
    }
}

@Composable
fun TopicItem(
    topicUI: TopicUI,
    currentAnswer: String,
    onAnswerChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember { mutableStateOf(currentAnswer) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .background(Color.White)
                .padding(16.dp)
        ) {
            val topicNameText = if (topicUI.name.value.isNullOrEmpty()) {
                "Тема без названия"
            } else {
                topicUI.name.value
            }
            Text(
                text = topicNameText ?: "Тема без названия",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.Black
            )

            val topicDescriptionSnapshot: String? = topicUI.description.value
            if (topicDescriptionSnapshot != null) {
                Text(
                    text = topicDescriptionSnapshot,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.Black,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                    onAnswerChanged(it)
                },
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    color = Color.Black
                ),
                placeholder = {
                    Text(
                        text = "Напишите, что узнали об этом от собеседника, чтобы не забыть",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp
                        ),
                        color = Color.LightGray
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Gray,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun BriefInfo(
    instant: Instant,
    membersAliases: List<String>,
    onMeetingEditClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = 12.dp)) {
        Box(modifier = Modifier.wrapContentHeight(align = Alignment.CenterVertically)) {
            Text(
                text = "Встреча",
                fontSize = 36.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(all = 12.dp)
            )

            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit meeting icon",
                modifier = Modifier
                    .size(28.dp)
                    .align(Alignment.CenterEnd)
                    .clickable {
                        onMeetingEditClicked()
                    }
            )
        }

        HorizontalDivider(modifier = Modifier.padding(horizontal = 6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 12.dp, start = 10.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_calendar),
                contentDescription = null
            )
            Spacer(Modifier.padding(start = 4.dp))
            Text(text = formatInstantToDate(instant), fontSize = 18.sp)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 12.dp, start = 10.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_clock),
                contentDescription = null
            )
            Spacer(Modifier.padding(start = 4.dp))
            Text(text = formatInstantToTime(instant), fontSize = 18.sp)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 12.dp, bottom = 12.dp, start = 10.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_people),
                contentDescription = null
            )
            Spacer(Modifier.padding(start = 4.dp))
            Text(text = "Участники: ${membersAliases.joinToString(", ")}", fontSize = 18.sp)
        }
        HorizontalDivider(modifier = Modifier.padding(horizontal = 6.dp))
    }
}

@Preview(showSystemUi = true)
@Composable
fun MeetingInfoScreenPreview() {
    MeetingInfoScreen(
        false,
    )
}
