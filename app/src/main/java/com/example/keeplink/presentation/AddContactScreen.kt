package com.example.keeplink.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.example.keeplink.R
import com.example.keeplink.Screen

@Composable
fun AddContactScreen(navController: NavController) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = { FloatingActionButton(onClick = {
            navController.navigate(Screen.ContactsListScreen.route)
        }) {
            Image(
                painter = painterResource(id = R.drawable.round_add_24),
                contentDescription = "Add"
            )
        } }
    ) { innerPadding ->
        Greeting(
            name = "Android",
            modifier = Modifier.padding(innerPadding)
        )
    }
}
