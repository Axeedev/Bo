package com.example.keeplink.presentation.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material3.LoadingIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.keeplink.R
import com.example.keeplink.Screen
import com.example.keeplink.auth.AuthResult
import com.example.keeplink.view_models.AuthViewModel

@Composable
fun SplashScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    LaunchedEffect(Unit) {
        authViewModel.authResults.collect { result ->
            when (result) {
                is AuthResult.Authorized -> {
                    navController.navigate(Screen.CONTACTS_LIST_SCREEN_ROUTE) {
                        popUpTo(Screen.SPLASH_SCREEN_ROUTE) { inclusive = true }
                    }
                }
                else -> {
                    navController.navigate(Screen.WELCOME_SCREEN_ROUTE) {
                        popUpTo(Screen.SPLASH_SCREEN_ROUTE) { inclusive = true }
                    }
                }
            }
        }
    }

    SplashScreenContent()
}

@Composable
fun SplashScreenContent() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.logo_keeplink_transparent_bg),
            contentDescription = "KeepLink logo"
        )
        Spacer(modifier = Modifier.padding(vertical = 50.dp))
        CircularProgressIndicator()
    }
}

@Preview
@Composable
fun SplashScreenPreview() {
    SplashScreenContent()
}
