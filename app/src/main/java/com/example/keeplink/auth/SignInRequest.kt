package com.example.keeplink.auth

data class SignInRequest(
    val phoneNumber: String,
    val password: String,
)
