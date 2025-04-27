package com.example.keeplink.presentation.contact

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.material.Surface
import androidx.compose.material.Tab
import androidx.compose.material.TabRow
import androidx.compose.material.TabRowDefaults
import androidx.compose.material.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.example.keeplink.R
import com.example.keeplink.Screen
import com.example.keeplink.model.MeetingStatusUI
import com.example.keeplink.model.MeetingUI
import com.example.keeplink.presentation.items.MeetingItem
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import com.example.keeplink.ui.theme.LightGrey
import com.example.keeplink.ui.theme.fontFamily
import com.example.keeplink.util.setSystemBarsColor
import com.example.keeplink.view_models.contact.ContactInfoViewModel
import com.google.accompanist.systemuicontroller.SystemUiController
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactInfoScreen(
    navController: NavController = rememberNavController(),
    systemUiController: SystemUiController = rememberSystemUiController(),
    isSystemInDarkTheme: Boolean = false,
) {
    setSystemBarsColor(systemUiController, isSystemInDarkTheme)
    val viewModel: ContactInfoViewModel = hiltViewModel()
    val context = LocalContext.current
    var isClickable by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableStateOf("О контакте") }

    val numbers =
        StringBuilder().apply { viewModel.numbers.value.forEach { this.append(it) } }.toString()
            .split(" ")

    val name = if (viewModel.name.value == "") {
        "Имя"
    } else {
        viewModel.name.value
    }
    val surname = if (viewModel.name.value == "") {
        "Имя"
    } else {
        viewModel.surname.value
    }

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
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,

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
                        val contactIdHexString = viewModel.contactIdHexString
                        navController.navigate("${Screen.EDIT_CONTACT_SCREEN_ROUTE}?contactIdHexString=$contactIdHexString")
                    }
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "edit")
                }
            }
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(all = 10.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = if (viewModel.photoPath.value != "") {
                        rememberAsyncImagePainter(model = viewModel.photoPath.value)
                    } else {
                        painterResource(R.drawable.ic_person)
                    },
                    modifier = Modifier
                        .size(100.dp)
                        .padding(all = 10.dp)
                        .clip(shape = CircleShape),
                    contentDescription = "User's photo"
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(
                    horizontalAlignment = Alignment.Start,
                ) {
                    Text(
                        text = name,
                        fontWeight = FontWeight.Normal,
                        fontFamily = fontFamily,
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = surname,
                        fontWeight = FontWeight.Normal,
                        fontFamily = fontFamily,
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.size(3.dp))
                }
            }

            var selectedTabIndex by remember { mutableIntStateOf(0) }
            val tabItems = listOf(TabItem("О контакте"), TabItem("Встречи"))
            val pagerState = rememberPagerState { tabItems.size }
            TabRow(
                selectedTabIndex = if (selectedTab == "О контакте") 0 else 1,  // Индекс выбранной вкладки
                backgroundColor = Color.Transparent,
                contentColor = Color.Black,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        Modifier.tabIndicatorOffset(tabPositions[if (selectedTab == "О контакте") 0 else 1]),
                        color = Color("#800080".toColorInt())
                    )
                },
                divider = {}, // Убираем разделитель между вкладками
            ) {
                Tab(
                    selected = selectedTab == "О контакте",
                    onClick = { selectedTab = "О контакте" },
                    text = {
                        Text(
                            text = "О контакте",
                            color = if (selectedTab == "О контакте") Color.Black else Color.Gray,
                            fontSize = 16.sp,
                           )
                    },
                )
                Tab(
                    selected = selectedTab == "Встречи",
                    onClick = { selectedTab = "Встречи" },
                    text = {
                        Text(
                            text = "Встречи",
                            color = if (selectedTab == "Встречи") Color.Black else Color.Gray,
                            fontSize = 16.sp,
                        )
                    },
                )
            }
            val meetingList = listOf(
                MeetingUI().apply {
                    description = "Нет запланированных тем для обсуждения"
                    timestamp = kotlinx.datetime.Instant.fromEpochMilliseconds(System.currentTimeMillis())
                    status = MeetingStatusUI.IN_PROGRESS
                },
                MeetingUI().apply {
                    description = "Нет запланированных тем для обсуждения"
                    timestamp = kotlinx.datetime.Instant.fromEpochMilliseconds(System.currentTimeMillis())
                    status = MeetingStatusUI.OVER
                },
                MeetingUI().apply {
                    description = "Нет запланированных тем для обсуждения"
                    timestamp = kotlinx.datetime.Instant.fromEpochMilliseconds(System.currentTimeMillis())
                    status = MeetingStatusUI.PLANNED
                },
                MeetingUI().apply {
                    description = "Нет запланированных тем для обсуждения"
                    timestamp = kotlinx.datetime.Instant.fromEpochMilliseconds(System.currentTimeMillis())
                    status = MeetingStatusUI.PLANNED
                },
                MeetingUI().apply {
                    description = "Нет запланированных тем для обсуждения"
                    timestamp = kotlinx.datetime.Instant.fromEpochMilliseconds(System.currentTimeMillis())
                    status = MeetingStatusUI.PLANNED
                }
            )
            when (selectedTab) {
                "О контакте" -> ShowContactInfo(
                    contextOfMeeting = viewModel.contextOfMeeting.value,
                    appearance = viewModel.appearance.value,
                    place = viewModel.placeOfMeetingUI.value.name.toString(),
                    date = viewModel.dates.value.toString(),
                    phoneNumber = if (numbers.isEmpty()) "Phone number" else numbers.toString(),//TODO переделать
                    socialNetwork = viewModel.socialNetworks.value.toString(),
                    email = viewModel.emails.value.toString(),
                    city = viewModel.city.value,
                    street = viewModel.street.value,
                    building = viewModel.building.value,
                    site = viewModel.site.value,
                    professions = viewModel.professions.value.toString(),
                    notes = viewModel.otherNotes.value
                )
                "Встречи" -> ShowMeetingList(
                    meetings = meetingList,
                    navController = navController,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

    }
}


@Composable
fun ContactInfoItem(icon: ImageVector, text: String, subtext: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null)
        Spacer(Modifier.width(16.dp))
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f)
        ) {
            Text(text)
            Text(subtext, color = Color.Gray)

        }
    }

}

data class TabItem(
    val title: String,
//    val selectedItem: ImageVector ,
//    val unselectedItem: ImageVector
)

@Composable
fun ShowMeetingList(
    meetings: List<MeetingUI>,
    navController: NavController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        meetings.forEach {
            MeetingItem(
                meeting = it,
                onClick = {
                    val meetingId = it._id
                    if (meetingId != null) {
                        val meetingIdHexString = meetingId.toHexString()
                        navController.navigate("${Screen.MEETING_INFO_SCREEN_ROUTE}?meetingIdHexString=$meetingIdHexString")
                    }
                }
            )
        }
    }
}

@Composable
fun ShowContactInfo(
    contextOfMeeting: String,
    appearance: String,
    place: String,
    date: String,
    phoneNumber: String,
    socialNetwork: String,
    email: String,
    city: String,
    street: String,
    building: String,
    site: String,
    professions: String,
    notes: String
) {
    Column(Modifier.background(color = LightGrey)) {
        Surface(
            elevation = 1.dp,
            modifier = Modifier.padding(all = 10.dp),
            shape = RoundedCornerShape(percent = 10),
            color = Color("#FFFFFF".toColorInt()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 10.dp)
            ) {
                Text(
                    text = "О контакте",
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(all = 5.dp)
                )
                ContactInfoItem(
                    icon = Icons.Outlined.PersonOutline,
                    text = appearance,
                    subtext = "Внешние особенности"
                )
                Divider()
                Spacer(Modifier.size(15.dp))
                ContactInfoItem(
                    icon = Icons.Outlined.Coffee,
                    text = contextOfMeeting,
                    subtext = "Контекст знакомства"
                )
                Divider()
                Spacer(Modifier.size(15.dp))
                ContactInfoItem(
                    icon = Icons.Outlined.Place,
                    text = place,
                    subtext = "Место знакомства"
                )
                Divider()
                ContactInfoItem(
                    icon = Icons.Outlined.DateRange,
                    text = date,
                    subtext = "Дата"
                )

                Spacer(Modifier.size(5.dp))

            }
        }
        Surface(
            modifier = Modifier.padding(all = 10.dp),
            shape = RoundedCornerShape(percent = 10),
            elevation = 1.dp,
            color = Color("#FFFFFF".toColorInt())
        )
        {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 10.dp)
            )
            {
                Text(
                    text = "Контактная информация",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(all = 5.dp)
                )
                ContactInfoItem(
                    icon = Icons.Outlined.Phone,
                    text = "Номер телефона",
                    subtext = "Номер телефона"
                )
                Divider()
                Spacer(Modifier.size(15.dp))
                ContactInfoItem(
                    icon = Icons.Outlined.PeopleAlt,
                    text = socialNetwork,
                    subtext = "Соцсеть"
                )
                Divider()
                Spacer(Modifier.size(15.dp))
                ContactInfoItem(
                    icon = Icons.Outlined.Mail,
                    text = email,
                    subtext = "Email"
                )
                Divider()
                ContactInfoItem(
                    icon = Icons.Outlined.House,
                    text = "$city $street $building",
                    subtext = "Город, улица, дом"
                )
                Divider()
                ContactInfoItem(
                    icon = Icons.Outlined.Web,
                    text = site,
                    subtext = "Сайт"
                )
                Spacer(Modifier.size(5.dp))
            }
        }
        Surface(
            modifier = Modifier.padding(all = 10.dp),
            shape = RoundedCornerShape(percent = 10),
            elevation = 1.dp,
            color = Color("#FFFFFF".toColorInt())
        )
        {
            Column(
                modifier = Modifier
                    .fillMaxWidth()

                    .padding(all = 10.dp)
            )
            {
                Text(
                    text = "Дополнительная информация",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(all = 5.dp)
                )
                ContactInfoItem(
                    icon = Icons.Outlined.Work,
                    text = professions,
                    subtext = "Профессия"
                )
                Divider()
                Spacer(Modifier.size(15.dp))
                ContactInfoItem(
                    icon = Icons.Outlined.Tag,
                    text = "Теги",
                    subtext = "Теги"
                )
                Divider()
                Spacer(Modifier.size(15.dp))
                ContactInfoItem(
                    icon = Icons.Outlined.Info,
                    text = notes,
                    subtext = "Примечания"
                )

            }
        }
    }
}

@Preview
@Composable
fun Preview() {
    KeepLinkAppTheme {
        ContactInfoScreen()
    }
}