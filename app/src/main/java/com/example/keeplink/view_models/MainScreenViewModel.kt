package com.example.keeplink.view_models

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class MainScreenViewModel: ViewModel() {
    var selectedScreen by mutableIntStateOf(0)

}