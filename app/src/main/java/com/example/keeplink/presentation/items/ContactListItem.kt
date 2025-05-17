package com.example.keeplink.presentation.items

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.keeplink.R
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import com.example.keeplink.ui.theme.fontFamily
import org.mongodb.kbson.ObjectId

@Composable
fun ContactListItem(
    contactId: ObjectId,
    profilePhotoPath: String,
    name: String,
    surname: String,
    patronymic: String,
    onContactInfoClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(percent = 20),
        modifier = modifier
            .fillMaxWidth()
            .padding(all = 10.dp)
            .clickable {
                onContactInfoClicked()
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(100.dp)
                    .padding(4.dp)
            ) {
                Image(
                    painter = if (profilePhotoPath.isNotEmpty()) {
                        rememberAsyncImagePainter(model = profilePhotoPath)
                    } else {
                        painterResource(R.drawable.ic_person_light)
                    },
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .background(Color.LightGray), // Добавляем фон для заполнения пустых мест
                )

            }

            Spacer(modifier = Modifier.padding(start = 8.dp))

            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start,
                modifier = Modifier.fillMaxWidth()
            ) {
                val text = when {
                    "$name $surname $patronymic".length >= 19 -> {
                        ("$name $surname $patronymic".subSequence(
                            startIndex = 0,
                            endIndex = 18
                        ).toString() + "...")
                    }
                    else -> {
                        "$name $surname $patronymic"
                    }
                }
                Text(
                    text = text,
                    fontSize = 26.sp,
                    modifier = Modifier.padding(4.dp),
                    fontFamily = fontFamily
                )


            }
        }
    }
}

@Preview
@Composable
fun ContactsListItemPreview() {
    KeepLinkAppTheme {
        ContactListItem(
            contactId = ObjectId(),
            profilePhotoPath = "",
            name ="Ivan",
            surname = "f",
            patronymic = "f",
            onContactInfoClicked = {Log.i("ContactListItem", "Contact info clicked")}
        )
    }
}
