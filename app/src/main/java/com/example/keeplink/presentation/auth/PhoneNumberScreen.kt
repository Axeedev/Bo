package com.example.keeplink.presentation.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.example.keeplink.R
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.Screen


@Composable
fun PhoneNumberScreen(navController: NavController) {
    var checkedState by rememberSaveable { mutableStateOf(false) }
    var phone by rememberSaveable { mutableStateOf("") }

    val button = @Composable {
        Button(
            onClick = {navController.popBackStack()},
            colors = androidx.compose.material.ButtonDefaults.buttonColors(backgroundColor = Color.Transparent)
        ) {
            Text(
                text = "‹ Вернуться назад",
                color = Color.White,
                fontWeight = FontWeight.ExtraLight,
                fontSize = 17.sp
            )
        }
    }
    Box(Modifier.fillMaxSize()) {
        Box {
            button()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(R.drawable.icon_app),
                contentDescription = "App icon"
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = "FlowLink",
                color = Color.White,
                fontSize = 40.sp
            )
            Spacer(Modifier.height(15.dp))
            Text(
                text = "Введите ваш номер телефона",
                color = Color("#B0B0B0".toColorInt()),
                fontSize = 18.sp
            )
            Spacer(Modifier.height(15.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                modifier = Modifier.border(
                    border = BorderStroke(
                        0.5.dp,
                        color = Color.White
                    ),
                    shape = RoundedCornerShape(percent = 20)
                ),
                visualTransformation = RussianVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                placeholder = {
                    Text(
                        text = "+_(___) ___ - __ - __",
                        fontSize = 20.sp,
                        color = Color("#3A3A3A".toColorInt())
                    )
                },
                singleLine = true,
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = Color("#181818".toColorInt()),
                    textColor = Color.White
                )
            )
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 25.dp),
                onClick = {
                    if (checkedState) {
                        navController.navigate(Screen.NewUserRegistrationScreen.route + "/$phone")
                    } else {
                        navController.navigate(Screen.WelcomeBackScreen.route + "/$phone")
                    }
                },
                shape = RoundedCornerShape(percent = 50),
                colors = androidx.compose.material.ButtonDefaults.buttonColors(backgroundColor = Color.White)
            )
            {
                Text("Продолжить", fontSize = 16.sp)
            }

            Checkbox(
                checked = checkedState,
                onCheckedChange = { checkedState = !checkedState },
                enabled = true

            )

        }

        Box(modifier = Modifier
            .align(Alignment.TopStart)
            .padding(top = 10.dp)) {
            button()
        }
    }


}

@Composable
@Preview
fun PreviewPhone() {
    KeepLinkAppTheme { PhoneNumberScreen(navController = rememberNavController()) }
}

class RussianVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = if (text.text.length >= 11) text.text.substring(0..10) else text.text

        var out = if (trimmed.isNotEmpty()) "+7 (" else ""

        for (i in trimmed.indices) {
            if (i == 3) out += ") "
            if (i == 6) out += "-"
            if (i == 8) out += "-"
            out += trimmed[i]
        }
        return TransformedText(AnnotatedString(out), phoneNumberOffsetTranslator)
    }

    private val phoneNumberOffsetTranslator = object : OffsetMapping {

        override fun originalToTransformed(offset: Int): Int =
            when (offset) {
                0 -> offset
                in 1..3 -> offset + 3
                in 4..6 -> offset + 4
                in 7..8 -> offset + 5
                in 9..10 -> offset + 6
                else -> 0
            }

        override fun transformedToOriginal(offset: Int): Int =
            when (offset) {
                in 0.. 3 -> 0 // В пределах "+7 ("
                in 4 .. 6 -> offset - 4
                in 7..8 -> offset-7
                else -> offset - 8
            }
    }
}

