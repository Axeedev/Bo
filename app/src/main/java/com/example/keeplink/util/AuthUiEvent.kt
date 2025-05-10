package com.example.keeplink.util

sealed class AuthUiEvent {
    data class EmailChanged(val value: String): AuthUiEvent()
    data object CheckEmail: AuthUiEvent()

    data class NameChanged(val value: String): AuthUiEvent()

    data class SignUpPasswordChanged(val value: String): AuthUiEvent()
    data class SignUpConfirmPasswordChanged(val value: String): AuthUiEvent()
    data class SignUpUsernameChanged(val value: String): AuthUiEvent()
    data object SignUp: AuthUiEvent()

    data class SignInPasswordChanged(val value: String): AuthUiEvent()
    data object SignIn: AuthUiEvent()

    data class ErrorChanged(val error: String): AuthUiEvent()
}