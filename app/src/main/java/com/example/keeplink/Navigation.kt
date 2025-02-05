package com.example.keeplink

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.presentation.AddContactScreen
import com.example.keeplink.presentation.EditContactScreen
import com.example.keeplink.presentation.ContactsListScreen
import com.example.keeplink.presentation.GreetingScreen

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
        composable(route = Screen.EditContactScreen.route) {
            EditContactScreen(navController = navController)
        }
    }
}
