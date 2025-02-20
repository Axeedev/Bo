package com.example.keeplink.presentation

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Shapes
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.example.keeplink.R
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import com.example.keeplink.ui.theme.Purple80
import com.example.keeplink.ui.theme.fontFamily
import org.mongodb.kbson.ObjectId

@Composable
fun ContactListItem(
    contactId: ObjectId,
    name: String,
    surname: String,
    patronymic: String,
    onEditContactClicked: () -> Unit,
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
                .height(80.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(60.dp)
                    .padding(4.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_folder_light),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp)
                )

            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxSize()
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
                    fontSize = 19.sp,
                    modifier = Modifier.padding(4.dp),
                    fontFamily = fontFamily
                )

                Row(modifier = Modifier.padding(end = 6.dp)) {
                    IconButton(
                        onClick = {},
                        modifier = Modifier
                            .background(
                                color = Color("#FAF0E6".toColorInt()),
                                shape = RoundedCornerShape(percent = 25)
                            )
                            .size(35.dp)
                            .padding(5.dp)

                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.baseline_phone_24),
                            contentDescription = "Call a contact"
                        )
                    }

                    Spacer(modifier = Modifier.padding(4.dp))

                    IconButton(
                        onClick = { onEditContactClicked() },
                        modifier = Modifier
                            .background(
                                color = Color("#FAF0E6".toColorInt()),
                                shape = RoundedCornerShape(percent = 25)
                            )
                            .size(35.dp)
                            .padding(5.dp)

                    ) {
                        Icon(
                            Icons.Outlined.Edit,
                            contentDescription = "Edit contact"
                        )
                    }
                    Spacer(modifier = Modifier.padding(4.dp))
                    IconButton(
                        onClick = { onContactInfoClicked() },
                        modifier = Modifier
                            .background(
                                color = Color("#FAF0E6".toColorInt()),
                                shape = RoundedCornerShape(percent = 25)
                            )
                            .size(35.dp)
                            .padding(5.dp)

                    ) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = "Info contact"
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun ContactsListItemPreview() {
    KeepLinkAppTheme {
        ContactListItem(
            ObjectId(),
            "Ivan",
            "f",
            "f",
            onEditContactClicked = {
                Log.v("ContactListItem", "Edit icon clicked")
            },
            onContactInfoClicked = {Log.d("ContactListItem", "Contact info clicked")}
        )
    }
}
