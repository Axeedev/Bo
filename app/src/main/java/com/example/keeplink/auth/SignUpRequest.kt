package com.example.keeplink.auth

data class SignUpRequest(
    val email: String,
    val password: String,
    val username: String,
)
