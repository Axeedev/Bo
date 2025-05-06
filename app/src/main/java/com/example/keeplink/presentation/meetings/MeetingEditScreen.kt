package com.example.keeplink.presentation.meetings

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.R
import com.example.keeplink.Screen
import com.example.keeplink.util.setSystemBarsColor
import com.example.keeplink.view_models.meeting.MeetingEditViewModel
import com.google.accompanist.systemuicontroller.SystemUiController
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.datetime.LocalDate

@Composable
fun MeetingEditScreen(
    navController: NavController = rememberNavController(),
    systemUiController: SystemUiController = rememberSystemUiController(),
    isSystemInDarkTheme: Boolean = false,
    modifier: Modifier = Modifier
) {
    setSystemBarsColor(systemUiController, isSystemInDarkTheme)
    val context = LocalContext.current
    val isLoading =remember {   mutableStateOf(false)}
    var showDialog by remember { mutableStateOf(false) }
    val viewModel: MeetingEditViewModel = hiltViewModel()

    Scaffold(
        modifier = Modifier.background(Color.White),
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(innerPadding)
            ) {
                TopNavBar(
                    headerText = "Редактирование встречи",
                    onSaveClicked = {
                        viewModel.updateMeetingInDatabase {
                            Log.d("MeetingEditScreen", "Update successful")
                            val previousEntry = navController.previousBackStackEntry
                            if (previousEntry != null) {
                                Log.d("MeetingEditScreen", "Setting fromEditScreen=true for previous entry")
                                previousEntry.savedStateHandle.set("fromEditScreen", true)
                            } else {
                                Log.w("MeetingEditScreen", "No previous back stack entry found")
                            }
                            navController.popBackStack(
                                route = "${Screen.MEETING_INFO_SCREEN_ROUTE}?meetingIdHexString=${viewModel.meetingIdHexString}",
                                inclusive = false
                            )
                        }
                        Log.d("MeetingEditScreen", "Save clicked, updateMeetingInDatabase success")
                    },
                    navController = navController,
                )

                LazyColumn(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                        .padding(top = 16.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    item {
                        ContactSelectionButton(
                            selectedContacts = viewModel.selectedContacts.toList(),
                            onClick = { showDialog = true }
                        )
                        Spacer(Modifier.padding(12.dp))
                        DateSelectionField(
                            selectedDate = if (viewModel.date != LocalDate.fromEpochDays(0)) {
                                formatLocalDate(viewModel.date)
                            } else {
                                "Выберите дату"
                            },
                            onDateSelected = { viewModel.updateDate(it) },
                        )
                        Spacer(Modifier.padding(top = 4.dp))
                        TimeSelectionField(
                            selectedTime = formatLocalTime(viewModel.time),
                            onTimeSelected = { viewModel.updateTime(it) }
                        )
                    }

                    item {
                        Text(
                            text = "Темы для обсуждения:",
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 24.dp)
                        )
                        Spacer(modifier = Modifier.padding(top = 12.dp))
                    }

                    itemsIndexed(items = viewModel.topics) { index, _ ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            OutlinedTextField(
                                value = viewModel.topics[index].name.value ?: "",
                                onValueChange = { newValue ->
                                    viewModel.updateTopicName(index, newValue)
                                },
                                label = { Text("Название темы") },
                                shape = RoundedCornerShape(
                                    bottomStart = 6.dp,
                                    bottomEnd = 6.dp,
                                    topStart = 12.dp,
                                    topEnd = 12.dp
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, start = 12.dp, end = 12.dp)
                            )
                            OutlinedTextField(
                                value = viewModel.topics[index].description.value ?: "",
                                onValueChange = { newValue ->
                                    viewModel.updateTopicDescription(index, newValue)
                                },
                                label = { Text("Описание темы") },
                                shape = RoundedCornerShape(
                                    topStart = 6.dp,
                                    topEnd = 6.dp,
                                    bottomStart = 12.dp,
                                    bottomEnd = 12.dp
                                ),
                                minLines = 2,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, bottom = 16.dp, top = 6.dp)
                            )
                        }
                        Spacer(Modifier.padding(top = 8.dp))
                    }
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White,)
                        ) {

                            Row (
                                modifier = Modifier
                                    .padding(start = 16.dp, top = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ){
                                Icon(
                                    painterResource(R.drawable.ic_clock),
                                    contentDescription = "AI generated topic"
                                )
                                Text(
                                    text = "Сгенерированная ИИ тема",
                                    color = Color(0xFF0003A0)
                                )
                            }



                            OutlinedTextField(
                                value =  "",
                                onValueChange = {



                                },
                                label = { Text("Название темы") },
                                shape = RoundedCornerShape(
                                    bottomStart = 6.dp,
                                    bottomEnd = 6.dp,
                                    topStart = 12.dp,
                                    topEnd = 12.dp
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, start = 12.dp, end = 12.dp)
                            )
                            OutlinedTextField(
                                value =  "",
                                onValueChange = {



                                },
                                label = { Text("Описание темы") },
                                shape = RoundedCornerShape(
                                    topStart = 6.dp,
                                    topEnd = 6.dp,
                                    bottomStart = 12.dp,
                                    bottomEnd = 12.dp
                                ),
                                minLines = 2,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, bottom = 16.dp, top = 6.dp)
                            )
                        }
                        Spacer(Modifier.padding(top = 8.dp))

                    }
                    item {
                        TextButton(
                            onClick = { viewModel.addBlankTopic() },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Добавить тему")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Добавить тему")
                        }
                    }
                    item {
                        Button(
                            onClick = {isLoading.value = !isLoading.value},
                            enabled = !isLoading.value,
                            shape = RoundedCornerShape(12.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xF2EEE7FA),
                                contentColor = Color(0xFF5E35B1),
                                disabledContainerColor = Color(0xFFEDE7F6),
                                disabledContentColor = Color(0xFFB39DDB)
                            ),
                        ) {
                            if (isLoading.value) {
                                CircularProgressIndicator(
                                    color = Color(0xFF5E35B1),
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Генерируем темы...")
                            } else {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_clock),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = Color(0xFF5E35B1)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Сгенерировать темы")
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                viewModel.updateMeetingInDatabase {
                                    Log.d("MeetingEditScreen", "Update successful")
                                    val previousEntry = navController.previousBackStackEntry
                                    if (previousEntry != null) {
                                        Log.d("MeetingEditScreen", "Setting fromEditScreen=true for previous entry")
                                        previousEntry.savedStateHandle.set("fromEditScreen", true)
                                    } else {
                                        Log.w("MeetingEditScreen", "No previous back stack entry found")
                                    }
                                    navController.popBackStack(
                                        route = "${Screen.MEETING_INFO_SCREEN_ROUTE}?meetingIdHexString=${viewModel.meetingIdHexString}",
                                        inclusive = false
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 20.dp)
                                .height(48.dp)
                        ) {
                            Text("Сохранить встречу")
                        }
                    }
                }
            }

            if (showDialog) {
                SelectContactsDialog(
                    contacts = viewModel.contacts.value,
                    selectedContacts = viewModel.selectedContacts,
                    onContactToggle = { contact ->
                        if (viewModel.selectedContacts.contains(contact)) {
                            viewModel.selectedContacts.remove(contact)
                        } else {
                            viewModel.selectedContacts.add(contact)
                        }
                    },
                    onDismiss = { showDialog = false }
                )
            }
        }
    )
}

@Preview(showSystemUi = true)
@Composable
fun MeetingEditScreenPreview() {
    MeetingEditScreen()
}

