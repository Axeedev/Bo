package com.example.keeplink

sealed class Screen(val route: String) {
    private data object AvatarCropScreen : Screen(AVATAR_CROP_SCREEN_ROUTE)
    private data object ContactsListScreen : Screen(CONTACTS_LIST_SCREEN_ROUTE)
    private data object AddContactScreen : Screen(ADD_CONTACT_SCREEN_ROUTE)
    private data object EditContactScreen : Screen(EDIT_CONTACT_SCREEN_ROUTE)
    private data object ContactInfoScreen : Screen(CONTACT_INFO_SCREEN_ROUTE)
    private data object WelcomeScreen : Screen(WELCOME_SCREEN_ROUTE)
    private data object PhoneNumberScreen : Screen(PHONE_NUMBER_SCREEN_ROUTE)
    private data object WelcomeBackScreen : Screen(WELCOME_BACK_SCREEN_ROUTE)
    private data object NewUserRegistrationScreen : Screen(NEW_USER_REGISTRATION_SCREEN_ROUTE)
    private data object SplashScreen : Screen(SPLASH_SCREEN_ROUTE)

    companion object {
        const val CONTACTS_LIST_SCREEN_ROUTE = "contacts_list_screen"
        const val ADD_CONTACT_SCREEN_ROUTE = "add_contact_screen"
        const val EDIT_CONTACT_SCREEN_ROUTE = "edit_contact_screen"
        const val CONTACT_INFO_SCREEN_ROUTE = "contact_info_screen"
        const val WELCOME_SCREEN_ROUTE = "welcome_screen"
        const val PHONE_NUMBER_SCREEN_ROUTE = "phone_number_screen"
        const val WELCOME_BACK_SCREEN_ROUTE = "welcome_back_screen"
        const val NEW_USER_REGISTRATION_SCREEN_ROUTE = "new_user_registration_screen"
        const val AVATAR_CROP_SCREEN_ROUTE = "avatar_crop_screen"
        const val SPLASH_SCREEN_ROUTE = "splash_screen"
    }
}
