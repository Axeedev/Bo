package com.example.keeplink.presentation.contact

import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Button
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.Screen
import com.example.keeplink.auth.TokensKeys
import com.example.keeplink.di.AppModule
import com.example.keeplink.model.ContactUI
import com.example.keeplink.presentation.items.ContactListItem
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import com.example.keeplink.ui.theme.purple
import com.example.keeplink.util.setSystemBarsColor
import com.example.keeplink.view_models.ContactsViewModel
import com.google.accompanist.systemuicontroller.SystemUiController
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun ContactsListScreen(
    navController: NavController = rememberNavController(),
    systemUiController: SystemUiController = rememberSystemUiController(),
    isSystemInDarkTheme: Boolean = false,
) {
    setSystemBarsColor(systemUiController, isSystemInDarkTheme)

    val viewModel: ContactsViewModel = hiltViewModel()
    val contacts by viewModel.data

    val context = LocalContext.current
    val sharedPreferences = remember {
        context.getSharedPreferences(AppModule.SHARED_PREFERENCES_KEY, Context.MODE_PRIVATE)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        floatingActionButton = {
            Fab(navController)
        },
        floatingActionButtonPosition = androidx.compose.material.FabPosition.End,
        bottomBar = {
            NavigationBarWithOnlySelectedLabelsSample(navController) // Pass navController here
        },
        topBar = {
            TopAppBar (
                title = { Text("KeepLink") },
                backgroundColor = purple,
                contentColor = Color.White
            )
        }
    ) { innerPadding ->
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MenuRolesContactsList()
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
                Text("Logout")
            }
            SearchBarContact()
            Spacer(modifier = Modifier.padding(vertical = 4.dp))
            ContactsList(
                contacts = contacts,
                navController = navController,
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            )
        }
    }
}

@Composable
fun ContactsList(contacts: List<ContactUI>, navController: NavController, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier) {
        item {
            Divider(
                color = Color.Black.copy(alpha = 0.2f),
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        itemsIndexed(items = contacts) { index, contact ->
            if (contact._id == null) {
                Log.e("ContactList", "Got contact with _id null")
            } else {
                ContactListItem(
                    contactId = contact._id ?: org.mongodb.kbson.ObjectId(),
                    name = contact.name ?: "",
                    surname = contact.surname ?: "",
                    patronymic = contact.patronymic ?: "",
                    onContactInfoClicked = {
                        val contactId = contact._id
                        Log.d(
                            "ContactInfoScreen",
                            "Passed route ${Screen.CONTACT_INFO_SCREEN_ROUTE} + /${contactId?.toHexString()}, actual objectId is ${contact._id}"
                        )
                        if (contactId != null) {
                            val contactIdHexString = contactId.toHexString()
                            navController.navigate("${Screen.CONTACT_INFO_SCREEN_ROUTE}?contactIdHexString=${contactIdHexString}")
                        }
                    }
                )
                Divider(
                    color = Color.Black.copy(alpha = 0.2f),
                    modifier = Modifier.padding(horizontal = 8.dp)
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
fun ContactsListScreenPreview() {
    ContactsListScreen()
}

@Composable
fun NavigationBarWithOnlySelectedLabelsSample(navController: NavController) { // Added navController parameter
    var selectedItem by remember { mutableIntStateOf(0) }
    val items = listOf("Contacts", "Meetings", "Notifications", "Settings")
    val selectedIcons = listOf(Icons.Filled.People, Icons.Filled.CalendarToday, Icons.Filled.Notifications, Icons.Filled.Settings)
    val unselectedIcons =
        listOf(Icons.Outlined.People, Icons.Outlined.CalendarToday, Icons.Outlined.Notifications, Icons.Outlined.Settings)

    NavigationBar {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                icon = {
                    Icon(
                        if (selectedItem == index) selectedIcons[index] else unselectedIcons[index],
                        contentDescription = item
                    )
                },
                label = { Text(item) },
                selected = selectedItem == index,
                onClick = {
                    selectedItem = index
                    // Implement navigation logic here
                    when (index) {
                        0 -> navController.navigate(Screen.NOTIFICATIONS_SCREEN_ROUTE)
                        1 -> navController.navigate(Screen.MEETINGS_SCREEN_ROUTE)
                        2 -> navController.navigate(Screen.NOTIFICATIONS_SCREEN_ROUTE)
                        3 -> navController.navigate(Screen.SETTINGS_SCREEN_ROUTE)
                    }
                },
                alwaysShowLabel = false
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBarContact() {
    var active by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    androidx.compose.material3.SearchBar(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 8.dp)
            .size(50.dp),
        query = text,
        onQueryChange = {

        },
        shadowElevation = 5.dp,
        onSearch = {},
        active = active,
        onActiveChange = {},
        placeholder = { Text("Найти...") },
        leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = "Search")  }
    ) {

    }

}

@Composable
fun MenuRolesContactsList(){
    var expanded by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 8.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "Open roles")
            androidx.compose.material3.DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Business") },
                    onClick = {expanded = false}
                )
                DropdownMenuItem(
                    text = { Text("Family") },
                    onClick = {expanded = false}
                )
                DropdownMenuItem(
                    text = { Text("Gardening") },
                    onClick = {expanded = false}
                )
                DropdownMenuItem(
                    text = { Text("Colleague") },
                    onClick = {expanded = false}
                )
            }
        }
    }
}

@Composable
fun Fab(navController: NavController){
    SmallFloatingActionButton(
        onClick = { navController.navigate(Screen.ADD_CONTACT_SCREEN_ROUTE) }
    ) {
        Icon(Icons.Filled.Add, contentDescription = "Add contact")
    }
}