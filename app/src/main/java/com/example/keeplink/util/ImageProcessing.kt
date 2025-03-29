package com.example.keeplink.util

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import com.example.keeplink.view_models.contact.AvatarCropViewModel
import java.io.File
import java.io.FileOutputStream

const val COMPRESSED_IMAGE_TARGET_WIDTH = 640
const val COMPRESSED_IMAGE_TARGET_HEIGHT = 640
const val COMPRESSED_IMAGE_QUALITY = 90
const val OUTPUT_FILE_NAME = "cached_avatar.jpeg"

fun saveBitmap(
    bitmap: Bitmap,
    context: Context,
    viewModel: AvatarCropViewModel
): Uri? {
    val resizedBitmap = Bitmap.createScaledBitmap(
        bitmap,
        COMPRESSED_IMAGE_TARGET_WIDTH,
        COMPRESSED_IMAGE_TARGET_HEIGHT,
        true
    )

    val outputFile = File(context.cacheDir, OUTPUT_FILE_NAME)

    return try {
        FileOutputStream(outputFile).use { outputStream ->
            resizedBitmap.compress(
                Bitmap.CompressFormat.JPEG,
                COMPRESSED_IMAGE_QUALITY,
                outputStream
            )
        }
        Uri.fromFile(outputFile)
    } catch (e: Exception) {
        Log.e("AvatarCropScreen", "Exception in cacheBitmap fun: ${e.message}")
        viewModel.imageLoadState = AvatarCropViewModel.ImageLoadState.Error
        null
    }
}
