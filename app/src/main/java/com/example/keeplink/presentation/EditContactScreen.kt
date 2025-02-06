package com.example.keeplink.presentation

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ExposedDropdownMenuBox
import androidx.compose.material.ExposedDropdownMenuDefaults
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.R
import com.example.keeplink.model.DateUI
import com.example.keeplink.model.PhoneNumberUI
import com.example.keeplink.model.ProfessionUI
import com.example.keeplink.model.SocialNetworkTypeUI
import com.example.keeplink.model.SocialNetworkUI
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import com.example.keeplink.view_models.EditContactViewModel
import org.mongodb.kbson.ObjectId

@Composable
fun EditContactScreen(navController: NavController) {
    val viewModel: EditContactViewModel = hiltViewModel()
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) { innerPadding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 8.dp)
            .verticalScroll(rememberScrollState())
        ) {
            var deleteButtonClicked = false

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.3f),
                    contentAlignment = Alignment.Center
                ) {
                    CancelTopBarButton(navController = navController)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.5f),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Text("Редактирование контакта",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }
                Box(
                    modifier = Modifier
                        .weight(0.3f),
                    contentAlignment = Alignment.Center
                ) {
                    var isClickable by remember { mutableStateOf(true) }
                    TextButton(
                        onClick = {
                            if (isClickable) {
                                isClickable = false
                                viewModel.updateContactInDatabase()
                                navController.popBackStack()
                            }
                        },

                        ) {
                        Text("Сохранить", color = Color("#00BFFF".toColorInt()))
                    }
                }
            }
            Row (
                modifier = Modifier.fillMaxWidth()
                    .padding(all = 10.dp)
            ) {
                FloatingActionButton(
                    onClick = {},
                    backgroundColor = Color.White,
                    contentColor = Color.Black
                ){
                }
                Spacer(Modifier.size(10.dp))
                androidx.compose.material3.ExtendedFloatingActionButton(
                    onClick = { },
                    icon = { Icon(Icons.Filled.Add, "Add photo.") },
                    text = { androidx.compose.material3.Text(text = "Add photo") },
                )
            }
            EditMenuWithScrollStateSample()
            EditCreateField(
                label = "Имя",
                value = viewModel.contact.value.name ?: "",
                onValueChange = { viewModel.updateName(it) }
            )
            EditCreateField(
                label = "Фамилия",
                value = viewModel.contact.value.surname ?: "",
                onValueChange = { viewModel.updateSurname(it) }
            )
            EditCreateField(
                label = "Отчество",
                value = viewModel.contact.value.patronymic ?: "",
                onValueChange = { viewModel.updatePatronymic(it) }
            )
            Spacer(Modifier.padding(all = 5.dp))
            Text("Дата рождения", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
            EditCreateField(
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                value = viewModel.contact.value.dateUIS.firstOrNull()?.date ?: "",
                onValueChange = { viewModel.updateDateUIS(listOf(DateUI(date = it))) }
            )
            Spacer(Modifier.padding(all = 5.dp))
            Text("Внешние особенности", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
            EditCreateField(
                label = "Как узнать этого человека",
                value = viewModel.contact.value.appearance ?: "",
                onValueChange = { viewModel.updateAppearance(it) }
            )
            Spacer(Modifier.padding(all = 5.dp))
            Text("Контекст знакомства", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
            EditCreateField(
                label = "Где познакомились",
                value = viewModel.contact.value.placeOfMeetingUI?.name ?: "",
                onValueChange = { viewModel.updateContextOfMeeting(it) }
            )
            Spacer(Modifier.padding(all = 5.dp))
            Text("Номер телефона", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
            EditCreateField(
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                value = viewModel.contact.value.numbers.firstOrNull()?.number ?: "",
                onValueChange = { viewModel.updateNumbers(listOf(PhoneNumberUI(number = it))) }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = ImageVector.vectorResource(id = R.drawable.telegram_svgrepo_com), contentDescription = "Null",
                    modifier = Modifier.size(60.dp))
                EditCreateField(
                    label = "Тег в Telegram",
                    value = viewModel.contact.value.socialNetworkUIS
                        .firstOrNull { it.socialNetworkTypeUIKotlin == SocialNetworkTypeUI.TELEGRAM }
                        ?.link ?: "",
                    onValueChange = { viewModel.updateSocialNetworkUIS(listOf(SocialNetworkUI(link = it, socialNetworkTypeUIKotlin = SocialNetworkTypeUI.TELEGRAM))) }
                )
            }
            Spacer(Modifier.padding(all = 5.dp))
            Text("Профессия", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
            EditCreateField(
                value = viewModel.contact.value.professionUIS.firstOrNull()?.profession ?: "",
                onValueChange = { viewModel.updateProfessionUIS(listOf(ProfessionUI(profession = it))) }
            )
            Spacer(modifier = Modifier.size(5.dp))
            EditCreateField(
                label = "Заметка...",
                singleLine = false,
                value = viewModel.contact.value.otherNotes ?: "",
                onValueChange = { viewModel.updateOtherNotes(it) }
            )
            Spacer(modifier = Modifier.size(5.dp))
            DeleteButton(
                onClick = {
                    if (!deleteButtonClicked) {
                        deleteButtonClicked = true
                        if (viewModel.deleteContact()) {
                            navController.popBackStack()
                            Toast.makeText(context, "Successfully deleted a contact", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Failed to delete a contact", Toast.LENGTH_SHORT).show()
                            deleteButtonClicked = false
                        }

                    }
                }
            )
            Spacer(modifier = Modifier.size(50.dp))
        }
    }
}

@Composable
fun CancelTopBarButton(navController: NavController) {
    var isClickable by remember { mutableStateOf(true) }
    TextButton(
        onClick = {
            if (isClickable) {
                isClickable = false
                navController.popBackStack()
            }
        },
    ) {
        Text("Закрыть", color = Color("#A9A9A9".toColorInt()))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun EditMenuWithScrollStateSample() {
    var expanded by remember { mutableStateOf(false) }
    val positions = listOf("Garden", "Business", "Family")
    var position by remember { mutableStateOf(positions[0]) }
    Column(modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = {expanded = !expanded}
        )

        {
            TextField(
                value = position,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth()
                    .padding(all = 5.dp),
                colors = TextFieldDefaults.textFieldColors(backgroundColor = Color.White),
                trailingIcon = {ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)},
                shape = TextFieldDefaults.OutlinedTextFieldShape
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = {expanded = false}
            )
            {
                positions.forEachIndexed{index, s ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(s) },
                        onClick = {
                            position = positions[index]
                            expanded = false
                        },
                        contentPadding = androidx.compose.material3.ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }

            }
        }
    }
}

@Composable
fun EditCreateField(
    label: String = "",
    value: String,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onValueChange: (String) -> Unit,
    placeHolder: @Composable () -> Unit = {},
){
    var text by remember { mutableStateOf(value) }
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth()
            .padding(start = 5.dp, end = 5.dp),
        value = text,
        onValueChange = { newText ->
            text = newText
            onValueChange(newText)
        },
        label = { label },
        colors = TextFieldDefaults.textFieldColors(
            backgroundColor = Color.White
        ),
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        placeholder = placeHolder
    )
}

@Composable
fun DeleteButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val redDelete = Color(0xFFE57373) // A lighter, unsaturated red

    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth(),
        border = BorderStroke(1.dp, redDelete),
        colors = ButtonDefaults.outlinedButtonColors(
            backgroundColor = redDelete.copy(alpha = 0.2f), // Lighter fill
            contentColor = redDelete
        )
    ) {
        Icon(
            imageVector = Icons.Filled.Delete,
            contentDescription = "Delete",
            tint = redDelete
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = "Delete", color = redDelete)
    }
}

@Preview(showBackground = true)
@Composable
fun DeleteButtonPreview() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DeleteButton(onClick = {})
    }
}

@Preview
@Composable
fun EditContactScreenPreview() {
    KeepLinkAppTheme {
        val navController = rememberNavController()
        EditContactScreen(navController)
    }
}
