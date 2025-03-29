package com.example.keeplink.presentation.meetings

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.util.setSystemBarsColor
import com.google.accompanist.systemuicontroller.SystemUiController
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun MeetingsScreen(
    navController: NavController = rememberNavController(),
) {
    val viewModel: MeetingsViewModel = hiltViewModel()
    val contacts by viewModel.data


}
