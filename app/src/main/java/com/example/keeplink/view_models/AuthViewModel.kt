package com.example.keeplink.view_models

import android.util.Log
import androidx.compose.runtime.MutableState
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

    fun onEvent(event: AuthUiEvent) {
        when (event) {
            is AuthUiEvent.PhoneNumberChanged -> {
                state = state.copy(phoneNumber = event.value)
            }
            is AuthUiEvent.SignInPasswordChanged -> {
                state = state.copy(signInPassword = event.value)
            }
            is AuthUiEvent.SignIn -> {
                signIn()
            }
            is AuthUiEvent.SignUpPasswordChanged -> {
                state = state.copy(signUpPassword = event.value)
            }
            is AuthUiEvent.SignUpUsernameChanged -> {
                state = state.copy(signUpUsername = event.value)
            }
            is AuthUiEvent.SignUp -> {
                signUp()
            }
            is AuthUiEvent.CheckPhoneNumber -> {
                checkPhoneNumber()
            }
        }
    }

    private fun signUp() {
        viewModelScope.launch {
            state = state.copy(isLoading = true)
            Log.d("AuthViewModel", "Sign UP called")
            val result = repository.signUp(
                phoneNumber = state.phoneNumber,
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
                phoneNumber = state.phoneNumber,
                password = state.signInPassword
            )
            resultChannel.send(result)
            state = state.copy(isLoading = false)
        }
    }

    private fun authenticate() {
        Log.d(TAG, "Authenticate")
        viewModelScope.launch {
            state = state.copy(isLoading = true)
            val result = repository.authenticate()
            resultChannel.send(result)
            state = state.copy(isLoading = false)
        }
    }

    private fun checkPhoneNumber() {
        viewModelScope.launch {
            Log.d("AuthViewModel", "Started to check PhoneNumber")
            state = state.copy(isLoading = true)
            val result = repository.checkPhoneNumber(state.phoneNumber)
            isUserRegisteredChannel.send(result)
            state = state.copy(isLoading = false)
            Log.d("AuthViewModel", "Ended to check PhoneNumber, result is $isUserRegisteredChannel")
        }
    }
}