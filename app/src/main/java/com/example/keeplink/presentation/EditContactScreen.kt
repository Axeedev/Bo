package com.example.keeplink.presentation

import android.annotation.SuppressLint
import android.graphics.drawable.PaintDrawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ButtonColors
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ExposedDropdownMenuBox
import androidx.compose.material.ExposedDropdownMenuDefaults
import androidx.compose.material.ExtendedFloatingActionButton
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.R
import com.example.keeplink.ui.theme.KeepLinkAppTheme

@Composable
fun EditContactScreen(navController: NavController) {
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    TextButton(
                        onClick = {},
                        modifier = Modifier.padding(end = 10.dp)
                    ) {
                        Text("Закрыть")
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Text("Редактировать контакт", textAlign = TextAlign.Center)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                )
                {
                    TextButton(
                        onClick = {},
                        Modifier.padding(start = 10.dp)

                    ) {
                        Text("Сохранить")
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
            var text by remember { mutableStateOf("") }
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 5.dp, end = 5.dp),

                value = text,
                onValueChange = { text = it },
                label = { Text("Имя:") },
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color.White
                )
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 5.dp, end = 5.dp),
                value = text,
                onValueChange = { text = it },
                label = { Text("Фамилия:") },
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color.White
                )
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 5.dp, end = 5.dp),
                value = text,
                onValueChange = { text = it },
                label = { Text("Отчество") },
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color.White
                )
            )
            Spacer(Modifier.padding(all = 5.dp))
            Text("Дата рождения", modifier = Modifier.padding(start = 7.dp), color = Color.Gray)
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 5.dp, end = 5.dp),
                value = text,
                onValueChange = { text = it },
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color.White
                )
            )
            Spacer(Modifier.padding(all = 5.dp))
            Text("Внешние особенности", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 5.dp, end = 5.dp),
                value = text,
                label = { Text("Как узнать этого человека") },
                onValueChange = { text = it },
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color.White
                )
            )
            Spacer(Modifier.padding(all = 5.dp))
            Text("Контекст знакомства", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 5.dp, end = 5.dp),
                value = text,
                label = { Text("Где познакомились") },
                onValueChange = { text = it },
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color.White
                )
            )
            Spacer(Modifier.padding(all = 5.dp))
            Text("Номер телефона", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 5.dp, end = 5.dp),
                value = text,
                onValueChange = { text = it },
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color.White
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = ImageVector.vectorResource(id = R.drawable.telegram_svgrepo_com), contentDescription = "Null",
                    modifier = Modifier.size(60.dp))

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth()
                        .padding(start = 5.dp, end = 15.dp),
                    value = text,
                    label = { Text("Тег в Telegram") },
                    onValueChange = { text = it },
                    colors = TextFieldDefaults.textFieldColors(
                        backgroundColor = Color.White
                    )
                )
            }
            Spacer(Modifier.padding(all = 5.dp))
            Text("Профессия", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 5.dp, end = 5.dp),
                value = text,
                onValueChange = { text = it },
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color.White
                )
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 5.dp, end = 15.dp),
                value = text,
                label = { Text("Заметка...") },
                onValueChange = { text = it },
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color.White
                )
            )
        }
    }
}

@Preview
@Composable
fun Test() {
    KeepLinkAppTheme {
        val navController = rememberNavController()
        EditContactScreen(navController)
    }
}
//@OptIn(ExperimentalMaterialApi::class)
//@Composable
//fun LongBasicDropdownMenu() {
//    var expanded by remember { mutableStateOf(false) }
//    val menuItemData = listOf("Сад", "Огород")
//    var selected by remember { mutableStateOf(false) }
//
//
//    Box(
//        modifier = Modifier
//            .padding(8.dp)
//            .fillMaxWidth()
//    ) {
//        DropdownMenu(
//            ) {
//            TextField(
//                readOnly = true,
//                value = selected,
//                onValueChange = { },
//                label = { Text("Label") },
//                trailingIcon = {
//                    ExposedDropdownMenuDefaults.TrailingIcon(
//                        expanded = expanded
//                    )
//                },
//                colors = ExposedDropdownMenuDefaults.textFieldColors()
//            )
//        }
//    }
//}

@Composable
fun ExtendedExample(onClick: () -> Unit) {
    androidx.compose.material3.ExtendedFloatingActionButton(
        onClick = { onClick() },
        icon = { Icon(Icons.Filled.Edit, "Extended floating action button.") },
        text = { androidx.compose.material3.Text(text = "Extended FAB") },
    )
}