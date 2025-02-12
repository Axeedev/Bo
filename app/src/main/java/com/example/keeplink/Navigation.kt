package com.example.keeplink

import android.util.Log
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
import kotlinx.serialization.Serializable

@Composable
fun Navigation() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.GreetingScreen.route
    ) {
        composable(route = Screen.GreetingScreen.route) {
            GreetingScreen(navController = navController)
        }
        composable(route = Screen.ContactsListScreen.route) {
            ContactsListScreen(navController = navController)
        }
        composable(route = Screen.AddContactScreen.route) {
            AddContactScreen(navController = navController)
        }
        composable(
            route = Screen.EditContactScreen.route + "/{avatarImageURI}",
            arguments = listOf(
                navArgument("avatarImageURI") {
                    type = NavType.StringType
                    nullable = false
                }
            )
        ) {
            AvatarCropScreen(navController = navController)
        }
        composable(
            route = Screen.EditContactScreen.route + "/{contactId}",
            arguments = listOf(
                navArgument("contactId") {
                    type = NavType.StringType
                    nullable = false
                }
            )
        ) {
            EditContactScreen(navController = navController)
        }
    }
}

@Serializable
data class ObjectIdWrapper(val objectIdString: String)
