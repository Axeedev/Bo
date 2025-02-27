package com.example.keeplink.presentation.auth

import android.widget.Toast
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.example.keeplink.R
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.Screen
import com.example.keeplink.auth.AuthResult
import com.example.keeplink.util.AuthUiEvent
import com.example.keeplink.view_models.AuthViewModel


@Composable
fun PhoneNumberScreen(
    navController: NavController = rememberNavController(),
    viewModel: AuthViewModel = hiltViewModel()
) {
    var checkedState by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf("") }

    Scaffold(modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .systemBarsPadding()
    ) { innerPadding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        ) {
            LaunchedEffect(Unit) {
                viewModel.userCheckResults.collect { result ->
                    when (result) {
                        true -> {
                            navController.navigate(Screen.WELCOME_BACK_SCREEN_ROUTE)
                        }

                        false -> {
                            navController.navigate(Screen.NEW_USER_REGISTRATION_SCREEN_ROUTE)
                        }
                    }
                }
            }
            if (viewModel.state.isLoading) {
                CircularProgressIndicator()
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                verticalArrangement = Arrangement.Center,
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
                    text = "Введите ваш номер телефона",
                    color = Color("#B0B0B0".toColorInt()),
                    fontSize = 18.sp
                )
                Spacer(Modifier.height(15.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        viewModel.state = viewModel.state.copy(phoneNumber = it)
                    },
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
                            text = "+_(___) ___ - __ - __",
                            fontSize = 20.sp,
                            color = Color("#3A3A3A".toColorInt())
                        )
                    },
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
                        viewModel.onEvent(AuthUiEvent.CheckPhoneNumber)
                        if (checkedState) {
                            navController.navigate(Screen.NewUserRegistrationScreen.route + "/$phone")
                        } else {
                            navController.navigate(Screen.WelcomeBackScreen.route + "/$phone")
                        }
                    },
                    shape = RoundedCornerShape(percent = 50),
                    colors = androidx.compose.material.ButtonDefaults.buttonColors(backgroundColor = Color.White)
                ) {
                    Text("Продолжить", fontSize = 16.sp)
                }

                Checkbox(
                    checked = checkedState,
                    onCheckedChange = { checkedState = !checkedState },
                    enabled = true

                )

            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 10.dp)
            ) {
                BackButton(navController)
            }
        }
    }
}

@Composable
fun BackButton(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = { navController.popBackStack() },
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

@Composable
@Preview(showSystemUi = true)
fun PreviewPhone() {
    val viewModel: AuthViewModel = hiltViewModel()
    PhoneNumberScreen()
}

class RussianPhoneVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = if (text.text.length >= 11) text.text.substring(0..10) else text.text

        var out = if (trimmed.isNotEmpty()) "+7 (" else ""

        for (i in trimmed.indices) {
            if (i == 1) out += "(" // После +7
            if (i == 4) out += ") " // После кода региона
            if (i == 7) out += "-" // После первой тройки цифр
            if (i == 9) out += "-" // После второй двойки цифр
            out += trimmed[i]
        }
        return TransformedText(AnnotatedString(out), phoneNumberOffsetTranslator)
    }

    private val phoneNumberOffsetTranslator = object : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int =
            when (offset) {
                0 -> offset + 3 // +7 (
                in 1..3 -> offset + 4 // Код региона (XXX)
                in 4..6 -> offset + 6 // XXX-
                in 7..8 -> offset + 7 // XX-
                else -> offset + 8
            }

        override fun transformedToOriginal(offset: Int): Int =
            when (offset) {
                in 0..3 -> 0 // +7 (
                in 4..7 -> offset - 4 // Код региона
                in 8..10 -> offset - 6 // XXX-
                in 11..12 -> offset - 7 // XX-
                else -> offset - 8
            }
    }
}
