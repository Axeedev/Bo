package com.example.keeplink.auth

sealed class IsUserRegisteredResult<T>(val data: T? = null) {
    class IsRegistered<T>: IsUserRegisteredResult<T>()
    class IsNotRegistered<T>: IsUserRegisteredResult<T>()
    class UnknownError<T>: IsUserRegisteredResult<T>()
}