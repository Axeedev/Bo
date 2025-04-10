package com.example.keeplink.presentation.meetings

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.util.Log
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.PeopleAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.model.ContactUI
import com.example.keeplink.model.TopicUI
import com.example.keeplink.presentation.SaveButton
import com.example.keeplink.presentation.contact.CancelTopBarButton
import com.example.keeplink.util.convertContactToAlias
import com.example.keeplink.util.setSystemBarsColor
import com.example.keeplink.util.toRealmModel
import com.example.keeplink.view_models.meeting.MEETING_ADD_VIEW_MODEL_ALIAS
import com.example.keeplink.view_models.meeting.MeetingAddViewModel
import com.google.accompanist.systemuicontroller.SystemUiController
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import dev.magus.database.model.Contact
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant
import java.util.Calendar

@SuppressLint("RestrictedApi")
@Composable
fun MeetingAddScreen(
    navController: NavController = rememberNavController(),
    systemUiController: SystemUiController = rememberSystemUiController(),
    isSystemInDarkTheme: Boolean = false,
    modifier: Modifier = Modifier
) {
    setSystemBarsColor(systemUiController, isSystemInDarkTheme)
    val context = LocalContext.current

    var showDialog by remember { mutableStateOf(false) }
    val viewModel: MeetingAddViewModel = hiltViewModel()

    Scaffold(
        modifier = Modifier.background(Color.White),
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(innerPadding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(0.3f),
                        contentAlignment = Alignment.Center
                    ) {
                        CancelTopBarButton {
                            Log.d("MeetingAddScreen", "was" + navController.currentBackStack.value.toString())
                            navController.popBackStack()
                            Log.d("MeetingAddScreen", "now" + navController.currentBackStack.value.toString())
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
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    }
                    Box(
                        modifier = Modifier.weight(0.3f),
                        contentAlignment = Alignment.Center
                    ) {
                        SaveButton {
                            viewModel.insertMeetingInDatabase()
                            navController.popBackStack()
                        }
                    }
                }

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
                            selectedTime = if (viewModel.time != LocalTime.fromMillisecondOfDay(0)) {
                                formatLocalTime(viewModel.time)
                            } else {
                                "Выберите время"
                            },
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
                                    Log.d(MEETING_ADD_VIEW_MODEL_ALIAS, "changed topics to ${viewModel.topics}")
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
                                    Log.d(MEETING_ADD_VIEW_MODEL_ALIAS, "changed topics to ${viewModel.topics}")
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
                            onClick = { viewModel.topics.add(TopicUI()) },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Добавить тему")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Добавить тему")
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                viewModel.insertMeetingInDatabase()
                                navController.popBackStack()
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
                    selectedContacts = viewModel.selectedContacts.toList(),
                    onContactToggle = { contact: ContactUI ->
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

@Composable
fun SelectContactsDialog(
    contacts: List<ContactUI>,
    selectedContacts: List<ContactUI>,
    onContactToggle: (ContactUI) -> Unit,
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
                                    color = Color.White,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = convertContactToAlias(contact).first().toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Имя контакта
                        Text(
                            text = convertContactToAlias(contact),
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
                Text("Сохранить")
            }
        },
    )
}

@Composable
fun ContactSelectionButton(
    selectedContacts: List<ContactUI>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = Color.White
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline))
        ) {
            Row(
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PeopleAlt,
                    contentDescription = "Выбрать контакты",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.padding(start = 8.dp))

                // Отображение выбранных контактов или плейсхолдера
                if (selectedContacts.isEmpty()) {
                    Text(
                        text = "Выбрать контакты",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),

                        )
                } else {
                    Text(
                        text = selectedContacts.joinToString(", ") {
                            convertContactToAlias(it)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

fun createInstant(year: Int, month: Int, day: Int): Instant {
    // Step 1: Create a LocalDate from year, month, and day
    val localDate = LocalDate(year, month, day)

    // Step 2: Convert to LocalDateTime (using midnight as default time)
    val localDateTime = localDate.atTime(0, 0) // 00:00 (midnight)

    // Step 3: Convert to Instant using the user's current system time zone
    val userTimeZone = TimeZone.currentSystemDefault()
    return localDateTime.toInstant(userTimeZone)
}

@Composable
fun DateSelectionField(
    selectedDate: String,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                // Открытие DatePickerDialog
                val calendar = Calendar.getInstance()
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        onDateSelected(LocalDate(year, month + 1, day))
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            },
        shape = RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp, topStart = 12.dp, topEnd = 12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = "Выбрать дату",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = if (selectedDate.isEmpty()) "Дата встречи" else selectedDate,
                style = MaterialTheme.typography.bodyLarge,
                color = if (selectedDate.isEmpty()) {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

@Composable
fun TimeSelectionField(
    selectedTime: String,
    onTimeSelected: (LocalTime) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                // Открытие TimePickerDialog
                val calendar = Calendar.getInstance()
                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        onTimeSelected(LocalTime(hour, minute))
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = "Выбрать время",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = if (selectedTime.isEmpty()) "Время встречи" else selectedTime,
                style = MaterialTheme.typography.bodyLarge,
                color = if (selectedTime.isEmpty()) {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

fun formatLocalTime(localTime: LocalTime): String {
    // Ensure two digits for hours and minutes
    val hours = localTime.hour.toString().padStart(2, '0')
    val minutes = localTime.minute.toString().padStart(2, '0')
    return "$hours:$minutes"
}

fun formatLocalDate(localDate: LocalDate): String {
    // Ensure two digits for day and month, four digits for year
    val day = localDate.dayOfMonth.toString().padStart(2, '0')
    val month = localDate.monthNumber.toString().padStart(2, '0')
    val year = localDate.year.toString().padStart(4, '0')
    return "$day.$month.$year"
}

@Preview(showSystemUi = true)
@Composable
fun MeetingAddScreenPreview() {
    MeetingAddScreen()
}
