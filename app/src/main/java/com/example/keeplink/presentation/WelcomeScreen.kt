package com.example.keeplink.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonColors
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.example.keeplink.R
import com.example.keeplink.ui.theme.fontFamily

@Composable
fun FadingEdgeScreen2() {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.w_s),
            contentDescription = "Background Image",
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent() // Рисуем оригинальный контент (изображение)

                    // Рисуем градиент поверх изображения
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.8f),
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.8f)
                            )
                        ),
                        blendMode = BlendMode.Darken // Используем режим смешивания, чтобы затемнить изображение
                    )
                },
            contentScale = ContentScale.Crop
        )

        // Содержимое поверх затемнения
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.asbsb),
                contentDescription = "null",
            )
            Text(
                text = "FlowLink",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 50.sp,
                fontFamily = fontFamily
            )
            Text(
                text = "Сделаем нетворкинг проще",
                color = Color("#B5B5B5".toColorInt()),
                fontSize = 18.sp
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(backgroundColor = Color("#1C1C1C".toColorInt())),
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 30.dp, end = 30.dp)
            ) { Text("Продолжить с номером телефона", color = Color.White) }
            Spacer(Modifier.height(15.dp))
            Row (Modifier.fillMaxWidth()){
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color.Transparent),
                    modifier = Modifier.weight(0.5f),
                ) {
                    Text(
                        "Политика конфиденциальности",
                        color = Color("#414141".toColorInt()),
                        fontSize = 8.sp
                    )
                }
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color.Transparent),
                    modifier = Modifier.weight(0.5f)
                ) {
                    Text(
                        "Пользовательское соглашение",
                        color = Color("#414141".toColorInt()),
                        fontSize = 9.sp
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview2() {
    FadingEdgeScreen2()
}
