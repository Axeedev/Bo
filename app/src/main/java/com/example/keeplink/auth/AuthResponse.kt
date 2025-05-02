package com.example.keeplink.auth

data class AuthResponse(
    val accessToken: String,
    val accessTokenDuration: String,
    val tokenType: String,
    val userId: String
)
