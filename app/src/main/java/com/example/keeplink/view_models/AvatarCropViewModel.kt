package com.example.keeplink.view_models

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.image.cropview.ImageCrop
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class AvatarCropViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val applicationContext: Context,
) : ViewModel() {
    private val avatarImageURI: String? = savedStateHandle.get<String>("avatarImageURI")
    private var imageCrop: ImageCrop? = null

    private val _navigationEvent = MutableSharedFlow<NavigationEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    sealed class NavigationEvent {
        object BitmapConversionSuccess : NavigationEvent()
        object NavigateBack : NavigationEvent()
    }

    private suspend fun uriToBitmap(context: Context, uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        return@withContext try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext null
            BitmapFactory.decodeStream(inputStream)
        } catch (e: Exception) {
            Log.e("AvatarCropViewModel", "Exception while converting URI to Bitmap, message: ${e.message}")
            null
        }
    }

    fun processImage(uri: Uri) {
        viewModelScope.launch {
            val bitmap = uriToBitmap(applicationContext, uri)
            if (bitmap != null) {
                imageCrop = ImageCrop(bitmap)
                _navigationEvent.emit(NavigationEvent.BitmapConversionSuccess)
            } else {
                _navigationEvent.emit(NavigationEvent.NavigateBack)
                Log.e("AddContactViewModel", "Failed to get bitmap of loaded image, bitmap is null.")
            }
        }
    }
}