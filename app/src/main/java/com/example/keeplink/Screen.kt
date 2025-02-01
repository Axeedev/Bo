package com.example.keeplink

sealed class Screen(val route: String) {
    object GreetingScreen : Screen("greeting_screen")
    object ContactsListScreen : Screen("contacts_list_screen")
    object AddContactScreen : Screen("add_contact_screen")
    object EditContactScreen : Screen("add_contact_screen")
}
