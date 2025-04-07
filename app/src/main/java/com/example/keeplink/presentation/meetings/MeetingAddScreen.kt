package com.example.keeplink.presentation.meetings

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.PeopleAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.model.TopicUI
import com.example.keeplink.presentation.SaveButton
import com.example.keeplink.presentation.contact.CancelTopBarButton
import com.example.keeplink.view_models.meeting.MeetingInfoAndEditViewModel
import java.util.Calendar

@Composable
fun MeetingAddScreen(
//    navController: NavController = rememberNavController(),
//    systemUiController: SystemUiController = rememberSystemUiController(),
//    isSystemInDarkTheme: Boolean = false,
    modifier: Modifier = Modifier
) {
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    val topics = remember { mutableStateListOf<TopicUI>(TopicUI()) } // Пример списка тем
    val context = LocalContext.current
//    val viewModel: MeetingInfoAndEditViewModel = hiltViewModel()
//    val navController: NavController = rememberNavController()

    val onAddTopic: () -> Unit = {}
    val onCreateMeeting: () -> Unit = {}

    var showDialog by remember { mutableStateOf(false) }
    val contacts = listOf("Александра М", "Валерия", "Ольга", "Анастасия", "Инна", "Олеся Козлова", "Арина Петрова")
    val selectedContacts = remember { mutableStateListOf<String>() }

    Scaffold { innerPadding ->
        if (showDialog) {
            SelectContactsDialog(
                contacts = contacts,
                selectedContacts = selectedContacts,
                onContactToggle = { contact ->
                    if (selectedContacts.contains(contact)) {
                        selectedContacts.remove(contact)
                    } else {
                        selectedContacts.add(contact)
                    }
                },
                onDismiss = { showDialog = false }
            )
        }

        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.3f),
                    contentAlignment = Alignment.Center
                ) {
                    CancelTopBarButton {
//                    navController.popBackStack()
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.5f),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    androidx.compose.material.Text(
                        "Добавление встречи",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold, fontSize = 16.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(0.3f),
                    contentAlignment = Alignment.Center
                ) {
                    SaveButton {
//                    viewModel.updateMeetingInDatabase()
//                    navController.popBackStack()
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp),
            ) {
                // Поле выбора контактов
                OutlinedTextField(
                    value = if (selectedContacts.isEmpty()) "" else selectedContacts.joinToString(", "),
                    onValueChange = {},
                    label = { Text("Выбрать контакты") },
                    readOnly = true,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.PeopleAlt,
                            contentDescription = "Выбрать контакты",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clickable { showDialog = true }
                )

                // Поле даты
                OutlinedTextField(
                    value = date,
                    onValueChange = {},
                    label = { Text("Дата встречи") },
                    readOnly = true,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Выбрать дату",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    shape = RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp, topStart = 12.dp, topEnd = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .clickable {
                            // Открытие DatePickerDialog
                            val calendar = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    date = "$day.${month + 1}.$year"
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                )

                // Поле времени
                OutlinedTextField(
                    value = time,
                    onValueChange = {},
                    label = { Text("Время встречи") },
                    readOnly = true,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Выбрать время",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            // Открытие TimePickerDialog
                            val calendar = Calendar.getInstance()
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    time = String.format("%02d:%02d", hour, minute)
                                },
                                calendar.get(Calendar.HOUR_OF_DAY),
                                calendar.get(Calendar.MINUTE),
                                true
                            ).show()
                        }
                )

                // Список тем обсуждения
                Text(
                    text = "Темы для обсуждения:",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 24.dp)
                )

                LazyColumn(modifier = Modifier.padding(top = 12.dp)) {
                    itemsIndexed(items = topics) { index, topic ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardColors(containerColor = Color.White, contentColor = Color.White, disabledContainerColor = Color.White, disabledContentColor = Color.White)
                        ) {
                            OutlinedTextField(
                                value = topic.name ?: "",
                                onValueChange = {topics[index].name = it},
                                label = { Text("Название темы") },
                                shape = RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp, topStart = 12.dp, topEnd = 12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, start = 12.dp, end = 12.dp)
                                    .clickable { showDialog = true }
                            )

                            OutlinedTextField(
                                value = topic.name ?: "",
                                onValueChange = {topics[index].name = it},
                                label = { Text("Описание темы") },
                                shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
                                minLines = 2,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, bottom = 16.dp, top = 6.dp)
                                    .clickable { showDialog = true }
                            )
                        }

                        Spacer(Modifier.padding(top = 8.dp))
                    }
                }

                // Кнопка "Добавить тему"
                TextButton(
                    onClick = onAddTopic,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Добавить тему")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Добавить тему")
                }

                // Кнопка "Добавить встречу"
                Button(
                    onClick = onCreateMeeting,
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
}

@Composable
fun SelectContactsDialog(
    contacts: List<String>,
    selectedContacts: List<String>,
    onContactToggle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Добавить встречу", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            LazyColumn {
                itemsIndexed(items = contacts) { _, contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onContactToggle(contact) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Аватар
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = contact.first().toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Имя контакта
                        Text(
                            text = contact,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )

                        // Чекбокс
                        Checkbox(
                            checked = selectedContacts.contains(contact),
                            onCheckedChange = { onContactToggle(contact) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Сохранить")
            }
        }
    )

}

@Preview(showSystemUi = true)
@Composable
fun MeetingAddScreenPreview() {
    MeetingAddScreen()
}
