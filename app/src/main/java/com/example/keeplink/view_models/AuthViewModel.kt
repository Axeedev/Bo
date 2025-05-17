package com.example.keeplink.view_models

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.keeplink.auth.AuthRepository
import com.example.keeplink.auth.AuthResult
import com.example.keeplink.auth.IsUserRegisteredResult
import com.example.keeplink.util.AuthState
import com.example.keeplink.util.AuthUiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import data.MongoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val TAG = "AuthViewModel"

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val mongoRepository: MongoRepository,
): ViewModel() {
    var state by mutableStateOf(AuthState())

    private val resultChannel = Channel<AuthResult<Unit>>()
    val authResults = resultChannel.receiveAsFlow()

    private val isUserRegisteredChannel = Channel<IsUserRegisteredResult<Unit>?>()
    val userCheckResults = isUserRegisteredChannel.receiveAsFlow()

    init {
        authenticate()
    }

    fun clearData() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                mongoRepository.clearAllData()
            }
        }
    }

    fun clearErrors() {
        onEvent(AuthUiEvent.ErrorChanged(""))
    }

    fun onEvent(event: AuthUiEvent) {
        when (event) {
            is AuthUiEvent.EmailChanged -> {
                state = state.copy(email = event.value)
            }
            is AuthUiEvent.SignInPasswordChanged -> {
                state = state.copy(signInPassword = event.value)
            }
            is AuthUiEvent.SignIn -> {
                clearErrors()
                signIn()
            }
            is AuthUiEvent.SignUpPasswordChanged -> {
                state = state.copy(signUpPassword = event.value)
            }
            is AuthUiEvent.SignUpUsernameChanged -> {
                state = state.copy(signUpUsername = event.value)
            }
            is AuthUiEvent.SignUp -> {
                clearErrors()
                if (state.signUpPassword == state.signUpConfirmPassword) {
                    signUp()
                } else {
                    state = state.copy(error = "Пароли не совпадают")
                }
            }
            is AuthUiEvent.CheckEmail -> {
                if (!isValidEmail(state.email)) {
                    state = state.copy(error = "Некорректный формат email")
                } else {
                    checkEmailExistence()
                    clearErrors()
                }
            }
            is AuthUiEvent.ErrorChanged -> {
                state = state.copy(error = event.error)
            }
            is AuthUiEvent.SignUpConfirmPasswordChanged -> {
                state = state.copy(signUpConfirmPassword = event.value)
            }
            is AuthUiEvent.NameChanged -> {
                state = state.copy(name = event.value)
            }
        }
    }

    private fun signUp() {
        viewModelScope.launch {
            state = state.copy(isLoading = true)
            Log.i("AuthViewModel", "Sign UP called")
            val result = repository.signUp(
                email = state.email,
                password = state.signUpPassword,
                username = state.signUpUsername
            )
            resultChannel.send(result)
            state = state.copy(isLoading = false)
        }
    }

    private fun signIn() {
        viewModelScope.launch {
            state = state.copy(isLoading = true)
            val result = repository.signIn(
                email = state.email,
                password = state.signInPassword
            )
            resultChannel.send(result)
            state = state.copy(isLoading = false)
        }
    }

    private fun authenticate() {
        Log.i(TAG, "Authenticate")
        viewModelScope.launch {
            state = state.copy(isLoading = true)
            val result = repository.authenticate()
            resultChannel.send(result)
            state = state.copy(isLoading = false)
        }
    }

    private fun checkEmailExistence() {
        viewModelScope.launch {
            Log.i("AuthViewModel", "Started to check email")
            state = state.copy(isLoading = true)
            val result = repository.checkPhoneNumber(state.email)
            isUserRegisteredChannel.send(result)
            state = state.copy(isLoading = false)
            Log.i("AuthViewModel", "Ended to check email, result is $isUserRegisteredChannel")
        }
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = """^[A-Za-z0-9](?:[A-Za-z0-9._%+-]*[A-Za-z0-9])?@[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\.[A-Za-z]{2,}$""".toRegex()
        return email.matches(emailRegex)
    }
}