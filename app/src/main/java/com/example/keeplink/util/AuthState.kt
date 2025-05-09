package com.example.keeplink.util

data class AuthState(
    val isLoading: Boolean = false,
    var email: String = "",
    val signUpPassword: String = "",
    val signUpUsername: String = "",
    val signInPassword: String = "",
)
