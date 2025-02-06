package com.example.keeplink.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.R
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import org.mongodb.kbson.ObjectId

@Composable
fun EditContactScreen(navController: NavController, contactId: ObjectId) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) { innerPadding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())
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
            ){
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
            EditCreateField("Имя")
            EditCreateField("Фамилия")
            EditCreateField("Отчество")
            Spacer(Modifier.padding(all = 5.dp))
            Text("Дата рождения", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
            EditCreateField(
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                )
            ){
                Text("01.01.2000")
            }
            Spacer(Modifier.padding(all = 5.dp))
            Text("Внешние особенности", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
            EditCreateField("Как узнать этого человека")
            Spacer(Modifier.padding(all = 5.dp))
            Text("Контекст знакомства", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
            EditCreateField("Где познакомились")
            Spacer(Modifier.padding(all = 5.dp))
            Text("Номер телефона", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
            EditCreateField(
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                )
            ){
                Text("80001234567")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = ImageVector.vectorResource(id = R.drawable.telegram_svgrepo_com), contentDescription = "Null",
                    modifier = Modifier.size(60.dp))

                EditCreateField("Тег в Telegram"){
                    Text("@telegram")
                }
            }
            Spacer(Modifier.padding(all = 5.dp))
            Text("Профессия", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
            EditCreateField()
            Spacer(modifier = Modifier.size(5.dp))
            EditCreateField("Заметка...", minLines = 5)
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
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    placeHolder: @Composable () -> Unit = {}
){
    var text by remember { mutableStateOf("") }
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth()
            .padding(start = 5.dp, end = 5.dp),
        value = text,
        onValueChange = { text = it },
        label = { Text(label) },
        colors = TextFieldDefaults.textFieldColors(
            backgroundColor = Color.White
        ),
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        placeholder = placeHolder
    )
}

@Preview
@Composable
fun TestEdit() {
    KeepLinkAppTheme {
        val navController = rememberNavController()
        EditContactScreen(navController, ObjectId())
    }
}
