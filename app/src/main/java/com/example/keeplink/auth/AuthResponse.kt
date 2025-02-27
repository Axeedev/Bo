package com.example.keeplink.auth

data class AuthResponse(
    val accessToken: String,
    val accessTokenDuration: Long,
    val tokenType: String,
)
