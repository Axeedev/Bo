package com.example.keeplink.util

sealed class AuthUiEvent {
    data class PhoneNumberChanged(val value: String): AuthUiEvent()
    data object CheckPhoneNumber: AuthUiEvent()

    data class SignUpPasswordChanged(val value: String): AuthUiEvent()
    data class SignUpUsernameChanged(val value: String): AuthUiEvent()
    data object SignUp: AuthUiEvent()

    data class SignInPasswordChanged(val value: String): AuthUiEvent()
    data object SignIn: AuthUiEvent()
}