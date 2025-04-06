package com.example.keeplink.presentation.notifications

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.accompanist.systemuicontroller.SystemUiController
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun NotificationsScreen(
    navController: NavController = rememberNavController(),
    modifier: Modifier = Modifier,
) {
    Text("Notifications")
}
