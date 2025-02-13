package com.example.keeplink.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.House
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.PeopleAlt
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.Web
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.keeplink.Screen
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import com.example.keeplink.ui.theme.fontFamily
import com.example.keeplink.view_models.EditContactViewModel

@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun ContactInfoScreen(navController: NavController) {
    val viewModel: EditContactViewModel = hiltViewModel()
    val context = LocalContext.current
    var isClickable by remember { mutableStateOf(true) }

    val numbers = StringBuilder().apply { viewModel.numbers.value.forEach {this.append(it)} }.toString().split(" ")

    val name = if (viewModel.name.value == ""){
        "Имя"
    } else {viewModel.name.value}
    val surname = if (viewModel.name.value == ""){
        "Имя"
    } else {viewModel.surname.value}

    val contextOfMeeting = viewModel.contextOfMeeting.value
    val appearance = viewModel.appearance.value
    val place = viewModel.placeOfMeetingUI.value.toString()
    val date = viewModel.dates.value.toString()
    val phoneNumber = if (numbers.isEmpty()) "Phone number" else numbers.toString()//TODO переделать
    val socialNetwork = viewModel.socialNetworks.value.toString()
    val email = viewModel.emails.value.toString()
    val city = viewModel.city.value
    val street = viewModel.street.value
    val building = viewModel.building.value
    val site = viewModel.site.value
    val professions = viewModel.professions.value.toString()
    val notes = viewModel.otherNotes.value


    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopAppBar(
            title = { Text("") },
            navigationIcon = {
                IconButton(
                    onClick = {
                        if (isClickable) {
                            isClickable = false
                        }
                        navController.popBackStack()
                    }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = {
                        navController.navigate(Screen.EditContactScreen.route)
                    }
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "edit")
                }
            }
        )
        Column (
            modifier = Modifier.fillMaxWidth(),

            ){
            Row (
                modifier = Modifier.padding(all = 10.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ){ Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(CircleShape)
                    .background(Color("#00FA9A".toColorInt())), // Зеленый цвет круга
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Б",
                    fontSize = 60.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

            }
                Spacer(modifier = Modifier.width(16.dp))
                Column(
                    horizontalAlignment = Alignment.Start,
                ) { Text(text = name,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fontFamily,
                    fontSize = 24.sp)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(text = surname,
                        fontWeight = FontWeight.Normal,
                        fontFamily = fontFamily,
                        fontSize = 24.sp)
                    Spacer(modifier = Modifier.size(3.dp))

                }

            }

            Surface(
                modifier = Modifier.padding(all = 10.dp),
                shape = RoundedCornerShape(percent = 10)


            )
            {
                Column (
                    modifier = Modifier.fillMaxWidth()
                        .background(Color("#F0F8FF".toColorInt()))
                        .padding(all = 10.dp)

                )
                {
                    Text(text = "О контакте Name",
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(all = 5.dp))
                    ContactInfoItem(icon = Icons.Outlined.PersonOutline, text = appearance, subtext = "Внешние особенности")
                    Divider()
                    Spacer(Modifier.size(15.dp))
                    ContactInfoItem(icon = Icons.Outlined.Coffee, text = contextOfMeeting, subtext = "Контекст знакомства")
                    Divider()
                    Spacer(Modifier.size(15.dp))
                    ContactInfoItem(icon = Icons.Outlined.Place, text = place, subtext = "Место знакомства")
                    Divider()
                    ContactInfoItem(icon = Icons.Outlined.DateRange, text = date, subtext = "Дата")

                    Spacer(Modifier.size(5.dp))

                }
            }
            Surface(
                modifier = Modifier.padding(all = 10.dp),
                shape = RoundedCornerShape(percent = 10)
            )
            {
                Column (
                    modifier = Modifier.fillMaxWidth()
                        .background(Color("#F0F8FF".toColorInt()))
                        .padding(all = 10.dp)

                )
                {
                    Text(text = "Контактная информация",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(all = 5.dp))
                    ContactInfoItem(
                        icon = Icons.Outlined.Phone,
                        text = "Номер телефона",
                        subtext = "Номер телефона"
                    )
                    Divider()
                    Spacer(Modifier.size(15.dp))
                    ContactInfoItem(icon = Icons.Outlined.PeopleAlt, text = socialNetwork, subtext = "Соцсеть")
                    Divider()
                    Spacer(Modifier.size(15.dp))
                    ContactInfoItem(icon = Icons.Outlined.Mail, text = email, subtext = "Email")
                    Divider()
                    ContactInfoItem(icon = Icons.Outlined.House, text = "$city $street $building", subtext = "Город, улица, дом")
                    Divider()
                    ContactInfoItem(icon = Icons.Outlined.Web, text = site, subtext = "Сайт")
                    Spacer(Modifier.size(5.dp))
                }
            }
            Surface(
                modifier = Modifier.padding(all = 10.dp),
                shape = RoundedCornerShape(percent = 10)
            )
            {
                Column (
                    modifier = Modifier.fillMaxWidth()
                        .background(Color("#F0F8FF".toColorInt()))
                        .padding(all = 10.dp)
                )
                {
                    Text(text = "Дополнительная информация",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(all = 5.dp))
                    ContactInfoItem(icon = Icons.Outlined.Work, text = professions, subtext = "Профессия")
                    Divider()
                    Spacer(Modifier.size(15.dp))
                    ContactInfoItem(icon = Icons.Outlined.Tag, text = "Теги", subtext = "Теги")
                    Divider()
                    Spacer(Modifier.size(15.dp))
                    ContactInfoItem(icon = Icons.Outlined.Info, text = notes, subtext = "Примечания")
                }
            }
        }

    }
}


@Composable
fun ContactInfoItem(icon: ImageVector, text: String, subtext: String){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ){
        Icon(imageVector = icon, contentDescription =  null)
        Spacer(Modifier.width(16.dp))
        Column (
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f)
        ){
            Text(text)
            Text(subtext, color = Color.Gray)

        }
    }

}

@Preview
@Composable
fun Preview() {
    KeepLinkAppTheme {
        ContactInfoScreen(rememberNavController())
    }
}