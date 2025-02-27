package com.example.keeplink.util

data class AuthState(
    val isLoading: Boolean = false,
    val phoneNumber: String = "",
    val signUpPassword: String = "",
    val signUpUserName: String = "",
    val signInPassword: String = "",
)
