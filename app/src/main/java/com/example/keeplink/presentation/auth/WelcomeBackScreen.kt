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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.TextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.R
import com.example.keeplink.Screen
import com.example.keeplink.auth.AuthResult
import com.example.keeplink.auth.IsUserRegisteredResult
import com.example.keeplink.auth.UnauthorizedReason
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import com.example.keeplink.util.AuthUiEvent
import com.example.keeplink.util.isInternetAvailable
import com.example.keeplink.view_models.AuthViewModel


@Composable
fun WelcomeBackScreen(
    navController: NavController,
    viewModel: AuthViewModel
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var backgroundAlpha by remember { mutableStateOf(1.0f) }
    var showNoInternetDialog by remember { mutableStateOf(false) }
    var password by remember{ mutableStateOf("") }
    var loginButtonClicked by remember { mutableStateOf<Boolean>(false) }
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
        LaunchedEffect(Unit) {
            viewModel.authResults.collect { result ->
                when (result) {
                    is AuthResult.Authorized -> {
                        navController.navigate(Screen.MAIN_SCREEN_ROUTE) {
                            popUpTo(0) {
                                inclusive = true
                            }
                        }
                        errorMessage = null
                    }
                    is AuthResult.Unauthorized -> {
                        errorMessage = when (result.reason) {
                            UnauthorizedReason.WRONG_PASSWORD -> {
                                "Неверный пароль. Попробуйте снова."
                            }

                            UnauthorizedReason.SERVER_ERROR -> {
                                "Ошибка авторизации." // #todo исправить
                            }

                            UnauthorizedReason.NETWORK_ERROR -> {
                                "Ошибка сети, проверьте соединение."
                            }

                            UnauthorizedReason.NOT_AUTHENTICATED -> {
                                null
                            }
                        }
                    }
                    is AuthResult.UnknownError -> {
                        errorMessage = "Неизвестная ошибка. Попробуйте позже."
                    }
                }
            }
        }

        Box(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        ) {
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
                    text = viewModel.state.phoneNumber,
                    color = Color("#B0B0B0".toColorInt()),
                    fontSize = 18.sp
                )
                Spacer(Modifier.height(15.dp))
                Text(
                    text = "С возвращением!",
                    color = Color("#B0B0B0".toColorInt()),
                    fontSize = 18.sp
                )
                Text(
                    text = "Введите ваш пароль",
                    color = Color("#B0B0B0".toColorInt()),
                    fontSize = 18.sp
                )
                Spacer(Modifier.height(15.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        viewModel.state = viewModel.state.copy(signInPassword = it)
                    },
                    modifier = Modifier.border(
                        border = BorderStroke(
                            0.5.dp,
                            color = Color.White
                        ),
                        shape = RoundedCornerShape(percent = 20)
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    visualTransformation = PasswordVisualTransformation(),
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = 25.dp),
                    onClick = {
                        if (!loginButtonClicked) {
                            loginButtonClicked = true
                            if (!isInternetAvailable(context)) {
                                showNoInternetDialog = true
                                loginButtonClicked = false
                            } else {
                                viewModel.onEvent(AuthUiEvent.SignIn)
                                loginButtonClicked = false
                            }
                        } else {
                            loginButtonClicked = false
                        }
                    },
                    shape = RoundedCornerShape(percent = 50),
                    colors = androidx.compose.material.ButtonDefaults.buttonColors(backgroundColor = Color.White)
                )
                {
                    Text("Продолжить", fontSize = 16.sp)
                }

            }

            Box(modifier = Modifier.align(Alignment.TopStart).padding(top = 10.dp)) {
                BackButton(
                    navController = navController,
                    modifier = Modifier.padding(
                        top = 15.dp,
                        start = 15.dp
                    )
                )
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

@Composable
@Preview
fun PreviewWelcomeBack() {
    KeepLinkAppTheme { WelcomeBackScreen(rememberNavController(), hiltViewModel()) }
}