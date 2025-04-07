package com.example.keeplink

sealed class Screen {
    companion object {
        const val EDIT_MEETING_SCREEN_ROUTE = "edit_meeting_screen"
        const val MEETING_INFO_SCREEN_ROUTE = "meeting_info_screen"
        const val ADD_MEETING_SCREEN_ROUTE = "add_meeting_screen"
        const val MAIN_SCREEN_ROUTE = "main_screen"
        const val MEETINGS_SCREEN_ROUTE = "meetings_screen"
        const val SETTINGS_SCREEN_ROUTE = "settings_screen"
        const val NOTIFICATIONS_SCREEN_ROUTE = "notifications_screen"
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
