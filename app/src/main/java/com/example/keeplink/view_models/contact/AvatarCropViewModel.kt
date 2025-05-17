package com.example.keeplink.view_models.contact

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import androidx.core.net.toUri

private const val AVATAR_CROP_VIEW_MODEL_ALIAS = "AvatarCropViewModel"

@HiltViewModel
class AvatarCropViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val applicationContext: Context,
) : ViewModel() {
    val contactIdHexString: String? = savedStateHandle.get<String>("contactIdHexString")
    val imageUriString: String? = savedStateHandle.get<String>("avatarImageUri")
    var imageLoadState by mutableStateOf<ImageLoadState>(ImageLoadState.Loading)
    val savedStateHandleRef = savedStateHandle

    init {
        loadImageIntoUI()
        if (imageUriString == null) {
            imageLoadState = ImageLoadState.Error
            Log.e(AVATAR_CROP_VIEW_MODEL_ALIAS, "Error: imageUriString is null")
        }
    }

    fun saveUriToPrevScreen(uri: Uri) {
        Log.i(AVATAR_CROP_VIEW_MODEL_ALIAS, "setting $uri with key photoPath to savedStateHandle $savedStateHandleRef")
        savedStateHandleRef.set(
            "photoPath",
            uri.toString()
        )
    }

    sealed class ImageLoadState {
        object Loading : ImageLoadState()
        data class Success(val bitmap: Bitmap) : ImageLoadState()
        object Error : ImageLoadState()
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

    fun loadImageIntoUI() {
        viewModelScope.launch {
            if (imageUriString != null) {
                try {
                    val uri: Uri = imageUriString.toUri()
                    val bitmap = uriToBitmap(applicationContext, uri)
                    if (bitmap != null) {
                        imageLoadState = ImageLoadState.Success(bitmap)
                    } else {
                        imageLoadState = ImageLoadState.Error
                        Log.e("AvatarCropViewModel", "Failed to get bitmap, bitmap is null.")
                    }
                } catch (e: RuntimeException) {
                    Log.e("AvatarCropViewModel", "Error while parsing uri string arg: $e")
                    imageLoadState = ImageLoadState.Error
                }
            }
        }
    }
}
