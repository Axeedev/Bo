package com.example.keeplink.auth

sealed class AuthResult<T>(val data: T? = null) {
    class Authorized<T>(data: T? = null) : AuthResult<T>(data)
    class Unauthorized<T>(val reason: UnauthorizedReason): AuthResult<T>()
    class UnknownError<T>: AuthResult<T>()
}

enum class UnauthorizedReason {
    NOT_AUTHENTICATED,
    NETWORK_ERROR,
    WRONG_PASSWORD,
    SERVER_ERROR,
}
