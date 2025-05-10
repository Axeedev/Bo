package com.example.keeplink.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import data.MongoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import shared_preferences.UserAuthDataRepository
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userAuthDataRepository: UserAuthDataRepository,
    private val mongoRepository: MongoRepository,
): ViewModel() {
    fun deleteAuthInfo() {
        userAuthDataRepository.deleteUserId()
        userAuthDataRepository.deleteAccessToken()
        userAuthDataRepository.deleteRefreshToken()
        userAuthDataRepository.deleteAccessTokenExpiration()
        userAuthDataRepository.deleteRefreshTokenExpiration()
    }

    fun clearLocalData() {
        viewModelScope.launch(Dispatchers.IO) {
            mongoRepository.clearAllData()
        }
    }
}