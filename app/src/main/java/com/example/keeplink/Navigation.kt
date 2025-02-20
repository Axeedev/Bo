package com.example.keeplink

import android.util.Log
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.keeplink.presentation.AddContactScreen
import com.example.keeplink.presentation.AvatarCropScreen
import com.example.keeplink.presentation.ContactsListScreen
import com.example.keeplink.presentation.EditContactScreen
import com.example.keeplink.presentation.GreetingScreen
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val systemUiController = rememberSystemUiController()
    val isSystemInDarkTheme = isSystemInDarkTheme()
    Log.d("Navigation", "isSystemInDarkTheme: $isSystemInDarkTheme")

    NavHost(
        navController = navController,
        startDestination = Screen.GreetingScreen.route
    ) {
        composable(route = Screen.GreetingScreen.route) {
            GreetingScreen(
                navController = navController,
                systemUiController = systemUiController,
                isSystemInDarkTheme = isSystemInDarkTheme
            )
        }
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
                navArgument("avatarImageURI") {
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
