package com.example.keeplink

sealed class Screen(val route: String) {
    data object GreetingScreen : Screen("greeting_screen")
    data object ContactsListScreen : Screen("contacts_list_screen")
    data object AddContactScreen : Screen("add_contact_screen")
    data object EditContactScreen : Screen("edit_contact_screen")
    data object ContactInfoScreen : Screen("contact_info_screen")
    data object WelcomeScreen : Screen("welcome_screen")
    data object PhoneNumberScreen : Screen("phone_number_screen")
    data object WelcomeBackScreen : Screen("welcome_back_screen")
    data object NewUserRegistrationScreen : Screen("new_user_registration_screen")
}
