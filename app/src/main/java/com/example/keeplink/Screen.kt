package com.example.keeplink

sealed class Screen(val route: String) {
    data object GreetingScreen : Screen("greeting_screen")
    data object ContactsListScreen : Screen("contacts_list_screen")
    data object AddContactScreen : Screen("add_contact_screen")
    data object EditContactScreen : Screen("edit_contact_screen")
    data object ContactInfoScreen : Screen("contact_info_screen")
}
