package com.example.keeplink.presentation

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.presentation.contact.CancelTopBarButton
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import com.example.keeplink.ui.theme.purple
import com.example.keeplink.util.saveBitmap
import com.example.keeplink.util.setSystemBarsColor
import com.example.keeplink.view_models.contact.AvatarCropViewModel
import com.google.accompanist.systemuicontroller.SystemUiController
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.image.cropview.CropType
import com.image.cropview.ImageCrop

@Composable
fun TestScreen() {
    var text by remember { mutableStateOf("Hello") }
    Text(text = text)
    text = "World"
}

@Composable
fun AvatarCropScreen(
    navController: NavController,
    systemUiController: SystemUiController,
    isSystemInDarkTheme: Boolean
) {
    val viewModel: AvatarCropViewModel = hiltViewModel()
    val context = LocalContext.current
    val imageCrop = remember { mutableStateOf<ImageCrop?>(null) }

    Scaffold(
        backgroundColor = Color.Black,
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )  {
            LaunchedEffect(Unit) {
                viewModel.loadImageIntoUI()
            }
            SideEffect {
                systemUiController.setSystemBarsColor(
                    color = Color.Black,
                    darkIcons = false
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.3f),
                    contentAlignment = Alignment.Center
                ) {
                    CancelTopBarButton {
                        setSystemBarsColor(systemUiController, isSystemInDarkTheme)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.5f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        "Загрузка фото",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 19.sp,
                        color = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(0.3f),
                    contentAlignment = Alignment.Center
                ) {
                    SaveButton {
                        val imageLoaded = viewModel.imageLoadState is AvatarCropViewModel.ImageLoadState.Success
                        val imageCropSnapshot = imageCrop.value
                        if (imageLoaded && imageCropSnapshot != null) {
                            val croppedBitmap = imageCropSnapshot.onCrop()
                            val cachedBitmapUri = saveBitmap(
                                bitmap = croppedBitmap,
                                context = context,
                                viewModel = viewModel
                            )
                            if (cachedBitmapUri != null) {
                                Log.d("AvatarCropScreen", "Saving photoPath: ${cachedBitmapUri.toString()}")
                                Log.d("AvatarCropScreen", "PreviousBackStackEntry SavedStateHandle: ${navController.previousBackStackEntry?.savedStateHandle}")
                                navController.previousBackStackEntry?.savedStateHandle?.set(
                                    "photoPath",
                                    cachedBitmapUri.toString()
                                )
                                viewModel.saveUriToPrevScreen(cachedBitmapUri)
                            } else {
                                Log.e("AvatarCropScreen", "cachedBitmapUri is null")
                                Toast.makeText(context, "Ошибка при сохранении изображения", Toast.LENGTH_SHORT).show()
                            }
                            navController.popBackStack()
                        } else {
                            Log.e("AvatarCropScreen", "Image not loaded or imageCrop is null")
                            Toast.makeText(context, "Ошибка при обрезке изображения", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }

            when (viewModel.imageLoadState) {
                is AvatarCropViewModel.ImageLoadState.Loading -> {
                    Log.d("Composable", "Rendering Loading state")
                    CircularProgressIndicator()
                }
                is AvatarCropViewModel.ImageLoadState.Success -> {
                    val bitmap = (viewModel.imageLoadState as AvatarCropViewModel.ImageLoadState.Success).bitmap
                    Log.d("Composable", "Rendering Success state with bitmap: $bitmap")
                    imageCrop.value = ImageCrop(bitmap)
                    imageCrop.value?.ImageCropView(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxWidth()
                            .aspectRatio(bitmap.width.toFloat() / bitmap.height.toFloat()),
                        cropType = CropType.PROFILE_CIRCLE
                    )
                }
                is AvatarCropViewModel.ImageLoadState.Error -> {
                    Log.d("Composable", "Rendering Error state")
                    Toast.makeText(
                        context,
                        "Error getting an image",
                        Toast.LENGTH_SHORT
                    ).show()
                    navController.popBackStack()
                }
            }
        }
    }
}

@Composable
fun SaveButton(
    onClick: () -> Unit
) {
    var isClickable by remember { mutableStateOf(true) }
    TextButton(
        onClick = {
            if (isClickable) {
                isClickable = false
            }
            onClick()
        },
        modifier = Modifier.background(color = purple, shape = RoundedCornerShape(16.dp))
    ) {
        Text("Сохранить", color = Color.White)
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun AvatarCropScreenPreview() {
    KeepLinkAppTheme {
        AvatarCropScreen(
            rememberNavController(),
            rememberSystemUiController(),
            false
        )
    }
}

