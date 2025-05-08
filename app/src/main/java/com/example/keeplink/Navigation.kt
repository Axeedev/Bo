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
import com.example.keeplink.presentation.auth.SplashScreen
import com.example.keeplink.presentation.auth.WelcomeBackScreen
import com.example.keeplink.presentation.auth.WelcomeScreen
import com.example.keeplink.presentation.MainScreen
import com.example.keeplink.presentation.meetings.MeetingAddScreen
import com.example.keeplink.presentation.meetings.MeetingEditScreen
import com.example.keeplink.presentation.meetings.MeetingInfoScreen
import com.example.keeplink.presentation.meetings.MeetingsScreen
import com.example.keeplink.presentation.notifications.NotificationsScreen
import com.example.keeplink.presentation.settings.SettingsScreen
import com.example.keeplink.util.AuthState
import com.example.keeplink.view_models.AuthViewModel
import com.example.keeplink.view_models.MainScreenViewModel
import kotlinx.coroutines.flow.flowOf

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val systemUiController = rememberSystemUiController()
    val isSystemInDarkTheme = isSystemInDarkTheme()
    var authViewModel: AuthViewModel = hiltViewModel()
    val mainScreenViewModel: MainScreenViewModel = hiltViewModel()
    Log.d("Navigation", "isSystemInDarkTheme: $isSystemInDarkTheme")

    NavHost(
        navController = navController,
        startDestination = Screen.SPLASH_SCREEN_ROUTE
    ) {
        composable(route = Screen.SPLASH_SCREEN_ROUTE) {
            SplashScreen(
                navController = navController,
                authViewModel = authViewModel
            )
        }

        composable(route = Screen.MAIN_SCREEN_ROUTE) {
            MainScreen(
                navController = navController,
                systemUiController = systemUiController,
                isSystemInDarkTheme = isSystemInDarkTheme,
                viewModel = mainScreenViewModel,
            )
        }

        composable(route = Screen.CONTACTS_LIST_SCREEN_ROUTE) {
            ContactsListScreen(
                navController = navController,
            )
        }

        composable(route = Screen.MEETINGS_SCREEN_ROUTE) {
            MeetingsScreen(
                navController = navController,
            )
        }

        composable(route = Screen.NOTIFICATIONS_SCREEN_ROUTE) {
            NotificationsScreen(
                navController = navController,
            )
        }

        composable(route = Screen.SETTINGS_SCREEN_ROUTE) {
            SettingsScreen(
                navController = navController,
            )
        }

        composable(route = Screen.WELCOME_SCREEN_ROUTE) {
            authViewModel = hiltViewModel()
            WelcomeScreen(
                navController = navController,
                systemUiController = systemUiController,
                viewModel = authViewModel,
            )
        }

        composable(route = Screen.PHONE_NUMBER_SCREEN_ROUTE) {
            PhoneNumberScreen(
                navController = navController,
                viewModel = authViewModel,
            )
        }

        composable(route = Screen.WELCOME_BACK_SCREEN_ROUTE) {
            WelcomeBackScreen(
                navController = navController,
                viewModel = authViewModel,
            )
        }

        composable(route = Screen.NEW_USER_REGISTRATION_SCREEN_ROUTE) {
            NewUserRegistrationScreen(
                navController = navController,
                viewModel = authViewModel,
            )
        }

        composable(route = Screen.ADD_CONTACT_SCREEN_ROUTE) {
            AddContactScreen(
                navController = navController,
                systemUiController = systemUiController,
                isSystemInDarkTheme = isSystemInDarkTheme,
            )
        }

        composable(route = Screen.CONTACT_INFO_SCREEN_ROUTE + "?contactIdHexString={contactIdHexString}",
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
            route = Screen.EDIT_CONTACT_SCREEN_ROUTE + "?contactIdHexString={contactIdHexString}",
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
                isSystemInDarkTheme = isSystemInDarkTheme,
            )
        }

        composable(
            route = Screen.AVATAR_CROP_SCREEN_ROUTE
                    + "?avatarImageUri={avatarImageUri}",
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
                isSystemInDarkTheme = isSystemInDarkTheme,
            )
        }

        composable(
            route = Screen.MEETING_INFO_SCREEN_ROUTE + "?meetingIdHexString={meetingIdHexString}",
            arguments = listOf(
                navArgument("meetingIdHexString") {
                    type = NavType.StringType
                    nullable = false
                }
            )
        ) {
            MeetingInfoScreen(
                navController = navController,
                isSystemInDarkTheme = isSystemInDarkTheme,
                systemUiController = systemUiController,
            )
        }

        composable(route = Screen.ADD_MEETING_SCREEN_ROUTE) {
            MeetingAddScreen(
                navController = navController,
                systemUiController = systemUiController,
                isSystemInDarkTheme = isSystemInDarkTheme,
            )
        }

        composable(
            route = Screen.EDIT_MEETING_SCREEN_ROUTE + "?meetingIdHexString={meetingIdHexString}",
            arguments = listOf(
                navArgument("meetingIdHexString") {
                    type = NavType.StringType
                    nullable = false
                }
            )
        ) {
            MeetingEditScreen(
                navController = navController,
                systemUiController = systemUiController,
                isSystemInDarkTheme = isSystemInDarkTheme,
            )
        }
    }
}
