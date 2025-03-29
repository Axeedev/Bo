package com.example.keeplink.presentation.auth

import android.util.Log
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Surface
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SignalWifiConnectedNoInternet4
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.example.keeplink.R
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.Screen
import com.example.keeplink.auth.IsUserRegisteredResult
import com.example.keeplink.util.AuthUiEvent
import com.example.keeplink.util.isInternetAvailable
import com.example.keeplink.view_models.AuthViewModel


@Composable
fun PhoneNumberScreen(
    navController: NavController = rememberNavController(),
    viewModel: AuthViewModel = hiltViewModel()
) {
    var phone by remember { mutableStateOf("") }
    var backgroundAlpha by remember { mutableStateOf(1.0f) }
    var showNoInternetDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    if (showNoInternetDialog) {
        NoInternetDialog(
            onDismiss = { showNoInternetDialog = false }
        )
    }

    Scaffold(modifier = Modifier
        .fillMaxSize()
        .background(Color.Black)
        .alpha(backgroundAlpha)
        .systemBarsPadding()
    ) { innerPadding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        ) {
            LaunchedEffect(Unit) {
                viewModel.userCheckResults.collect { result ->
                    when (result) {
                        is IsUserRegisteredResult.IsRegistered -> {
                            navController.navigate(Screen.WELCOME_BACK_SCREEN_ROUTE)
                            errorMessage = null
                            Log.d("PhoneNumberScreen", "Exists: true")
                        }
                        is IsUserRegisteredResult.IsNotRegistered -> {
                            navController.navigate(Screen.NEW_USER_REGISTRATION_SCREEN_ROUTE)
                            errorMessage = null
                            Log.d("PhoneNumberScreen", "Exists: false")
                        }
                        is IsUserRegisteredResult.UnknownError -> {
                            errorMessage = "Ошибка при подключении к серверу. Повторите попытку позже."
                        }
                        null -> {
                            errorMessage = null
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_keeplink_transparent_bg),
                    contentDescription = "App icon"
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "KeepLink",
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

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = Color.Red,
                        modifier = Modifier.padding(horizontal = 32.dp).padding(top = 8.dp)
                    )
                    Spacer(Modifier.padding(bottom = 10.dp))
                } else {
                    Spacer(Modifier.padding(bottom = 25.dp))
                }

                Button(
                    modifier = Modifier.fillMaxWidth().padding(0.dp),
                    onClick = {
                        if (!isInternetAvailable(context)) {
                            showNoInternetDialog = true
                        } else {
                            viewModel.onEvent(AuthUiEvent.CheckPhoneNumber)
                        }
                    },
                    shape = RoundedCornerShape(percent = 50),
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color.White)
                ) {
                    Text("Продолжить", fontSize = 16.sp)
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 10.dp)
            ) {
                BackButton(navController)
            }

            if (viewModel.state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                )

                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(48.dp)
                )
                Log.d("PhoneNumberScreen", "is loading")
            } else {
                backgroundAlpha = 1f
            }
        }
    }
}

@Preview
@Composable
fun PreviewLoading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Preview
@Composable
fun NoInternetDialog(
    iconVector: ImageVector = Icons.Default.SignalWifiConnectedNoInternet4,
    headerMessage: String = stringResource(R.string.no_internet_message),
    adviceMessage: String = stringResource(R.string.no_internet_advice),
    onDismiss: () -> Unit = {}
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .width(280.dp)
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colors.surface,
            elevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = "Warning",
                    tint = MaterialTheme.colors.error,
                    modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = headerMessage,
                    style = MaterialTheme.typography.h6.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colors.onSurface // Цвет текста из темы
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = adviceMessage,
                    style = MaterialTheme.typography.body1,
                    color = MaterialTheme.colors.onSurface.copy(alpha = 0.8f), // Полупрозрачный текст
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = MaterialTheme.colors.primary,
                        contentColor = MaterialTheme.colors.onPrimary
                    )
                ) {
                    Text(text = "OK", color = Color.White)
                }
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
