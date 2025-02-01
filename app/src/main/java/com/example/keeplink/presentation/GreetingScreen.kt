package com.example.keeplink.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.R
import com.example.keeplink.Screen
import com.example.keeplink.ui.theme.KeepLinkAppTheme

@Composable
fun GreetingScreen(navController: NavController) {
    Scaffold(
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
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun GreetingScreenPreview() {
    KeepLinkAppTheme {
        GreetingScreen(rememberNavController())
    }
}
