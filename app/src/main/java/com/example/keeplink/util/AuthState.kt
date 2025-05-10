package com.example.keeplink.util

data class AuthState(
    val isLoading: Boolean = false,
    val email: String = "",
    val name: String = "",
    val signUpPassword: String = "",
    val signUpConfirmPassword: String = "",
    val signUpUsername: String = "",
    val signInPassword: String = "",
    val error: String = ""
)
