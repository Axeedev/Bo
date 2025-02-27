package com.example.keeplink

import android.util.Log
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.keeplink.presentation.contact.AddContactScreen
import com.example.keeplink.presentation.contact.ContactInfoScreen
import com.example.keeplink.presentation.AvatarCropScreen
import com.example.keeplink.presentation.contact.ContactsListScreen
import com.example.keeplink.presentation.contact.EditContactScreen
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.example.keeplink.presentation.auth.NewUserRegistrationScreen
import com.example.keeplink.presentation.auth.PhoneNumberScreen
import com.example.keeplink.presentation.auth.WelcomeBackScreen
import com.example.keeplink.presentation.auth.WelcomeScreen
import com.example.keeplink.view_models.AuthViewModel

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val systemUiController = rememberSystemUiController()
    val isSystemInDarkTheme = isSystemInDarkTheme()
    val authViewModel: AuthViewModel = hiltViewModel()
    Log.d("Navigation", "isSystemInDarkTheme: $isSystemInDarkTheme")

    NavHost(
        navController = navController,
        startDestination = Screen.WelcomeScreen.route
    ) {
        composable(route = Screen.ContactsListScreen.route) {
            ContactsListScreen(
                navController = navController,
                systemUiController = systemUiController,
                isSystemInDarkTheme = isSystemInDarkTheme
            )
        }
        composable(route = Screen.AddContactScreen.route) {
            AddContactScreen(
                navController = navController,
                systemUiController = systemUiController,
                isSystemInDarkTheme = isSystemInDarkTheme
            )
        }
        composable(route = Screen.WelcomeScreen.route) {
            WelcomeScreen(
                navController = navController,
                viewModel = authViewModel
            )
        }
        composable(route = Screen.PhoneNumberScreen.route) {
            PhoneNumberScreen(
                navController = navController,
                viewModel = authViewModel
            )
        }
        composable(route = Screen.WelcomeBackScreen.route+"/{phone_number}" ) {
            val num = it.arguments?.getString("phone_number") ?: ""
            WelcomeBackScreen(
                navController = navController,
                viewModel = authViewModel
            )
        }

        composable(route = Screen.NewUserRegistrationScreen.route) {
            NewUserRegistrationScreen(
                navController = navController,
                viewModel = authViewModel
            )
        }

        composable(route = Screen.ContactInfoScreen.route + "?contactIdHexString={contactIdHexString}",
            arguments = listOf(
                navArgument("contactIdHexString") {
                    type = NavType.StringType
                    nullable = false
                }
            )
        ) {
            ContactInfoScreen(navController = navController)
        }
        composable(
            route = Screen.EditContactScreen.route + "?contactIdHexString={contactIdHexString}",
            arguments = listOf(
                navArgument("contactIdHexString") {
                    type = NavType.StringType
                    nullable = false
                },
            )
        ) {
            EditContactScreen(
                navController = navController,
                systemUiController = systemUiController,
                isSystemInDarkTheme = isSystemInDarkTheme
            )
        }
        composable(
            route = Screen.AvatarCropScreen.route + "?avatarImageUri={avatarImageUri}",
            arguments = listOf(
                navArgument("avatarImageUri") {
                    type = NavType.StringType
                    nullable = false
                },
            )
        ) {
            AvatarCropScreen(
                navController = navController,
                systemUiController = systemUiController,
                isSystemInDarkTheme = isSystemInDarkTheme
            )
        }
    }
}
