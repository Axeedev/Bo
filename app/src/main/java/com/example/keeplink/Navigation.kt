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
import com.example.keeplink.presentation.ContactInfoScreen
import com.example.keeplink.presentation.ContactsListScreen
import com.example.keeplink.presentation.EditContactScreen
import com.example.keeplink.presentation.GreetingScreen
import com.example.keeplink.presentation.NewUserRegistrationScreen
import com.example.keeplink.presentation.PhoneNumberScreen
import com.example.keeplink.presentation.WelcomeBackScreen
import com.example.keeplink.presentation.WelcomeScreen
import kotlinx.serialization.Serializable
import org.mongodb.kbson.ObjectId

@Composable
fun Navigation() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.WelcomeScreen.route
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
        composable(route = Screen.WelcomeScreen.route) {
            WelcomeScreen(navController)
        }

        composable(route = Screen.PhoneNumberScreen.route) {
            PhoneNumberScreen(navController)
        }

        composable(route = Screen.WelcomeBackScreen.route+"/{phone_number}" ) {
            val num = it.arguments?.getString("phone_number") ?: ""
            WelcomeBackScreen(navController, num)
        }

        composable(route = Screen.NewUserRegistrationScreen.route+ "/{phone_number}") {
            val num = it.arguments?.getString("phone_number")?: ""
            NewUserRegistrationScreen(navController, num)
        }

        composable(route = Screen.ContactInfoScreen.route + "/{contactId}",
            arguments = listOf(
                navArgument("contactId") {
                    type = NavType.StringType
                    nullable = false
                }
            )
        ) {
            val contactIdString = remember {
                val contactIdString = it.arguments?.getString("contactId")
                requireNotNull(contactIdString) {
                    "ContactId can not be null, got ${
                        it.arguments?.getString(
                            "ContactId"
                        )
                    }"
                }
                contactIdString
            }

            val contactObjectID = ObjectId(hexString = contactIdString)

            ContactInfoScreen(navController = navController)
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
            val contactIdString = remember {
                val contactIdString = it.arguments?.getString("contactId")
                requireNotNull(contactIdString) {
                    "ContactId can not be null, got ${
                        it.arguments?.getString(
                            "ContactId"
                        )
                    }"
                }
                contactIdString
            }

            val contactObjectID = ObjectId(hexString = contactIdString)
            EditContactScreen(navController = navController)
        }
    }
}

@Serializable
data class ObjectIdWrapper(val objectIdString: String)
