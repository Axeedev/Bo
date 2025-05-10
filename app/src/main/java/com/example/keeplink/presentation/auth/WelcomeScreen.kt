package com.example.keeplink.presentation.auth

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import com.example.keeplink.ui.theme.fontFamily
import com.example.keeplink.view_models.AuthViewModel
import com.google.accompanist.systemuicontroller.SystemUiController
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun WelcomeScreen(
    navController: NavController = rememberNavController(),
    systemUiController: SystemUiController = rememberSystemUiController(),
    viewModel: AuthViewModel
) {
    systemUiController.setSystemBarsColor(
        color = Color.Black,
        darkIcons = false
    )

    val context = LocalContext.current
    LaunchedEffect(viewModel, context) {
        viewModel.authResults.collect { result ->
            when(result) {
                is AuthResult.Authorized -> {
                    navController.navigate(Screen.MAIN_SCREEN_ROUTE)
                }
                is AuthResult.Unauthorized -> {
                    viewModel.clearData()
                    Toast.makeText(
                        context,
                        "You are not authorized",
                        Toast.LENGTH_LONG
                    ).show() // todo make some popup showing that unknown auth error occurred
                }
                is AuthResult.UnknownError -> {
                    Toast.makeText(
                        context,
                        "An unknown auth error occurred",
                        Toast.LENGTH_LONG
                    ).show() // todo make some popup showing that unknown auth error occurred
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Image(
            painter = painterResource(id = R.drawable.w_s),
            contentDescription = "Background Image",
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxWidth()
                .height(700.dp)
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.8f),
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.8f)
                            )
                        ),
                        blendMode = BlendMode.Darken
                    )
                }
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.bond_saver_transparent),
                contentDescription = "null",
                Modifier.size(128.dp)
            )
            Text(
                text = "BondSaver",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 50.sp,
                fontFamily = fontFamily
            )
            Spacer(Modifier.height(15.dp))
            Text(
                text = "Нетворкинг - это просто",
                color = Color("#B5B5B5".toColorInt()),
                fontSize = 18.sp
            )
            Spacer(Modifier.height(30.dp))
            Button(
                onClick = {navController.navigate(Screen.PHONE_NUMBER_SCREEN_ROUTE)},
                colors = ButtonDefaults.buttonColors(backgroundColor = Color("#363636".toColorInt())),
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 30.dp, end = 30.dp)
                    .height(50.dp)
            ) { Text("Продолжить с email", color = Color.White) }
            Spacer(Modifier.height(50.dp))
            Row (Modifier.fillMaxWidth()){
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color.Transparent),
                    modifier = Modifier.weight(0.5f),
                ) {
                    Text(
                        "Политика конфиденциальности",
                        color = Color("#414141".toColorInt()),
                        fontSize = 8.sp
                    )
                }
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color.Transparent),
                    modifier = Modifier.weight(0.5f)
                ) {
                    Text(
                        "Пользовательское соглашение",
                        color = Color("#414141".toColorInt()),
                        fontSize = 9.sp
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview2() {
    KeepLinkAppTheme { WelcomeScreen(rememberNavController(), rememberSystemUiController(), hiltViewModel()) }

}
