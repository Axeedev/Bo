package com.example.keeplink.presentation

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.Icon
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.presentation.contact.ContactsListScreen
import com.example.keeplink.presentation.meetings.MeetingsScreen
import com.example.keeplink.presentation.notifications.NotificationsScreen
import com.example.keeplink.presentation.settings.SettingsScreen
import com.example.keeplink.ui.theme.purple
import com.example.keeplink.util.setSystemBarsColor
import com.example.keeplink.view_models.MainScreenViewModel
import com.google.accompanist.systemuicontroller.SystemUiController
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun MainScreen(
    navController: NavController = rememberNavController(),
    systemUiController: SystemUiController = rememberSystemUiController(),
    isSystemInDarkTheme: Boolean = false,
    viewModel: MainScreenViewModel = hiltViewModel()
) {
    setSystemBarsColor(systemUiController, isSystemInDarkTheme)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        bottomBar = {
            val items = listOf("Contacts", "Meetings", "Notifications", "Settings")
            val selectedIcons = listOf(Icons.Filled.People, Icons.Filled.CalendarToday, Icons.Filled.Notifications, Icons.Filled.Settings)
            val unselectedIcons =
                listOf(Icons.Outlined.People, Icons.Outlined.CalendarToday, Icons.Outlined.Notifications, Icons.Outlined.Settings)

            Log.d("MainScreen", "Navbar init")
            NavigationBar {
                items.forEachIndexed { index, item ->
                    val fontSize = if (item != "Notifications") {
                        16.sp
                    } else {
                        14.sp
                    }
                    NavigationBarItem(
                        icon = {
                            Icon(
                                if (viewModel.selectedScreen == index) selectedIcons[index] else unselectedIcons[index],
                                contentDescription = item
                            )
                        },
                        label = {
                            Text(text=item, fontSize=fontSize)
                        },
                        selected = viewModel.selectedScreen == index,
                        onClick = {
                            viewModel.selectedScreen = index
                        },
                        alwaysShowLabel = false
                    )
                }
            }
        },
        topBar = {
            TopAppBar (
                title = { Text("BondSaver") },
                backgroundColor = purple,
                contentColor = Color.White
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
        ) {
            when (viewModel.selectedScreen) {
                0 -> ContactsListScreen(
                    modifier = Modifier.fillMaxSize(),
                    navController = navController,
                )
                1 -> MeetingsScreen(
                    modifier = Modifier.fillMaxSize(),
                    navController = navController,
                )
                2 -> NotificationsScreen(
                    modifier = Modifier.fillMaxSize(),
                    navController = navController,
                )
                3 -> SettingsScreen(
                    modifier = Modifier.fillMaxSize(),
                    navController = navController,
                )
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun MainScreenPreview() {
    MainScreen()
}
