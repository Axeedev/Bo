package com.example.keeplink.auth

interface AuthRepository {
    suspend fun signUp(
        email: String,
        password: String,
        username: String
    ): AuthResult<Unit>

    suspend fun signIn(
        email: String,
        password: String
    ): AuthResult<Unit>

    suspend fun authenticate(): AuthResult<Unit>

    suspend fun checkPhoneNumber(phoneNumber: String): IsUserRegisteredResult<Unit>
}