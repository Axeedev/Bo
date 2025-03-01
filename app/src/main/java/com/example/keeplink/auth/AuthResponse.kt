package com.example.keeplink.auth

data class AuthResponse(
    val accessToken: String,
    val accessTokenDuration: Long,
    val refreshToken: String, // todo to be removed soon
    val refreshTokenDuration: Long,
    val tokenType: String,
)
