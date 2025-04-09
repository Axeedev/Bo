package com.example.keeplink.presentation.settings

import android.content.Context
import androidx.compose.material.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.Screen
import com.example.keeplink.auth.TokensKeys
import com.example.keeplink.di.AppModule
import com.google.accompanist.systemuicontroller.SystemUiController
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun SettingsScreen(
    navController: NavController = rememberNavController(),
    modifier: Modifier = Modifier,
) {

    val context = LocalContext.current
    val sharedPreferences = remember {
        context.getSharedPreferences(AppModule.SHARED_PREFERENCES_KEY, Context.MODE_PRIVATE)
    }

    Button(
        onClick = {
            sharedPreferences.edit()
                .remove(TokensKeys.KEY_ACCESS_TOKEN)
                .remove(TokensKeys.KEY_ACCESS_TOKEN_EXPIRATION)
                .remove(TokensKeys.KEY_REFRESH_TOKEN)
                .remove(TokensKeys.KEY_REFRESH_TOKEN_EXPIRATION)
                .apply()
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
