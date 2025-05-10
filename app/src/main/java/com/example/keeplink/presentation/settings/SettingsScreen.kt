package com.example.keeplink.presentation.settings

import android.content.Context
import androidx.compose.material.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.Screen
import shared_preferences.TokensKeys
import com.example.keeplink.di.AppModule
import com.example.keeplink.view_models.SettingsViewModel
import com.example.keeplink.view_models.contact.ContactsViewModel
import com.google.accompanist.systemuicontroller.SystemUiController
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val settingsViewModel: SettingsViewModel = hiltViewModel()

    Button(
        onClick = {
            settingsViewModel.deleteAuthInfo()
            settingsViewModel.clearLocalData()
            navController.navigate(Screen.WELCOME_SCREEN_ROUTE) {
                popUpTo(Screen.CONTACTS_LIST_SCREEN_ROUTE) {
                    inclusive = true
                }
            }
        }
    ) {
        androidx.compose.material.Text("Logout")
    }
}
