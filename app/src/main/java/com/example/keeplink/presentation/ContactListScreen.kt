package com.example.keeplink.presentation

import com.example.keeplink.view_models.ContactsViewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.R
import com.example.keeplink.Screen
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import com.example.keeplink.model.ContactUI

@Composable
fun ContactsListScreen(navController: NavController) {
    val viewModel: ContactsViewModel = hiltViewModel()
    val data by viewModel.data

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = { FloatingActionButton(onClick = {
            navController.navigate(Screen.AddContactScreen.route)
        }) {
            Image(
                painter = painterResource(id = R.drawable.round_add_24),
                contentDescription = "Add"
            )
        } }
    ) { innerPadding ->
        ContactsList(
            contactUIS = data,
            navController = navController,
            modifier = Modifier
                .statusBarsPadding()
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}

@Composable
fun ContactsList(contactUIS: List<ContactUI>, navController: NavController, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier) {
        items(items = contactUIS) { contact ->
            ContactListItem(
                name = contact.name ?: "",
                surname = contact.surname ?: "",
                patronymic = contact.patronymic ?: "",
                onEditContactClicked = {
                    navController.navigate(Screen.EditContactScreen)
                }
            )
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun ContactsListScreenPreview() {
    KeepLinkAppTheme {
        ContactsListScreen(rememberNavController())
    }
}
