package com.example.keeplink.presentation.auth


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.R
import com.example.keeplink.Screen
import com.example.keeplink.ui.theme.KeepLinkAppTheme


@Composable
fun NewUserRegistrationScreen(
    navController: NavController,
    num: String
) {

    var phone by remember { mutableStateOf(num) }
    var password by remember { mutableStateOf("") }
    var passwordAgain by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }

    val button =  @Composable{Button(
        onClick = {navController.popBackStack()},
        colors = androidx.compose.material.ButtonDefaults.buttonColors(backgroundColor = Color.Transparent)
    ) {
        Text(
            text = "‹ Вернуться назад",
            color = Color.White,
            fontWeight = FontWeight.ExtraLight,
            fontSize = 17.sp
        )
    }
    }
    Box(Modifier.fillMaxSize()) {
        Box {
            button()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(R.drawable.icon_app),
                contentDescription = "App icon"
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = "FlowLink",
                color = Color.White,
                fontSize = 40.sp
            )
            Spacer(Modifier.height(15.dp))
            Text(
                text = "Давайте знакомиться!",
                color = Color("#B0B0B0".toColorInt()),
                fontSize = 18.sp
            )
            Spacer(Modifier.height(15.dp))
            OutlinedTextField(
                value = formatRussianPhoneNumber(num),
                onValueChange = {phone = it},
                modifier = Modifier.border(
                    border = BorderStroke(
                        0.5.dp,
                        color = Color.White
                    ),
                    shape = RoundedCornerShape(percent = 20)
                ),
//                visualTransformation = RussianPhoneVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                placeholder = {
                    Text(
                        text = "",
                        fontSize = 20.sp,
                        color = Color("#3A3A3A".toColorInt())
                    )
                },
                textStyle = TextStyle(color = Color.White),
                singleLine = true,
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color("#181818".toColorInt()),
                    textColor = Color.White
                )
            )
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = password,
                onValueChange = {password = it},
                modifier = Modifier.border(
                    border = BorderStroke(
                        0.5.dp,
                        color = Color.White
                    ),
                    shape = RoundedCornerShape(percent = 20)
                ),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                placeholder = {
                    Text(
                        text = "Пароль",
                        fontSize = 20.sp,
                        color = Color("#3A3A3A".toColorInt())
                    )
                },
                textStyle = TextStyle(color = Color.White),
                singleLine = true,
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color("#181818".toColorInt()),
                    textColor = Color.White
                )
            )
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = passwordAgain,
                onValueChange = {passwordAgain = it},
                modifier = Modifier.border(
                    border = BorderStroke(
                        0.5.dp,
                        color = Color.White
                    ),
                    shape = RoundedCornerShape(percent = 20)
                ),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                placeholder = {
                    Text(
                        text = "Пароль ещё раз",
                        fontSize = 20.sp,
                        color = Color("#3A3A3A".toColorInt())
                    )
                },
                textStyle = TextStyle(color = Color.White),
                singleLine = true,
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color("#181818".toColorInt()),
                    textColor = Color.White
                )
            )
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = name,
                onValueChange = {name = it},
                modifier = Modifier.border(
                    border = BorderStroke(
                        0.5.dp,
                        color = Color.White
                    ),
                    shape = RoundedCornerShape(percent = 20)
                ),
//                visualTransformation = RussianPhoneVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                placeholder = {
                    Text(
                        text = "Как вас зовут?",
                        fontSize = 20.sp,
                        color = Color("#3A3A3A".toColorInt())
                    )
                },
                textStyle = TextStyle(color = Color.White),
                singleLine = true,
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color("#181818".toColorInt()),
                    textColor = Color.White
                )
            )
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 25.dp),
                onClick = {
                    navController.navigate(Screen.CONTACTS_LIST_SCREEN_ROUTE)
                },
                shape = RoundedCornerShape(percent = 50),
                colors = androidx.compose.material.ButtonDefaults.buttonColors(backgroundColor = Color.White)
            )
            {
                Text("Создать аккаунт", fontSize = 16.sp)
            }
            Spacer(Modifier.height(50.dp))

        }

        Box (modifier = Modifier.align(Alignment.TopStart).padding(top = 10.dp)){
            button()
        }
    }


}

@Composable
@Preview
fun PreviewRegistration() {
    KeepLinkAppTheme { NewUserRegistrationScreen(rememberNavController(), "1234567") }
}

