package com.example.keeplink.auth

data class SignUpRequest(
    val phoneNumber: String,
    val password: String,
    val username: String,
)
