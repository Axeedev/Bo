package com.example.keeplink.presentation.contact

import android.annotation.SuppressLint
import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ExposedDropdownMenuBox
import androidx.compose.material.ExposedDropdownMenuDefaults
import androidx.compose.material.Icon
import androidx.compose.material.OutlinedButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.graphics.toColorInt
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.example.keeplink.R
import com.example.keeplink.Screen
import com.example.keeplink.model.EmailUI
import com.example.keeplink.model.PhoneNumberUI
import com.example.keeplink.model.ProfessionUI
import com.example.keeplink.model.SocialNetworkTypeUI
import com.example.keeplink.model.SocialNetworkUI
import com.example.keeplink.presentation.SaveButton
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import com.example.keeplink.util.setSystemBarsColor
import com.example.keeplink.view_models.contact.EditContactViewModel
import com.google.accompanist.systemuicontroller.SystemUiController
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val TAG = "ContactEditScreen"

@SuppressLint("RestrictedApi")
@Composable
fun EditContactScreen(
    navController: NavController,
    systemUiController: SystemUiController,
    isSystemInDarkTheme: Boolean
) {
    setSystemBarsColor(systemUiController, isSystemInDarkTheme)

    val viewModel: EditContactViewModel = hiltViewModel()
    val isLoading by viewModel.isLoading.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val photoPath by viewModel.photoPath.collectAsState()

    LaunchedEffect(Unit) {
        navController.currentBackStackEntry?.savedStateHandle?.getStateFlow<String?>("photoPath", null)?.collect { newPhotoPath ->
            if (newPhotoPath != null && newPhotoPath != photoPath) {
                Log.i(TAG, "Received new photoPath from NavBackStackEntry: $newPhotoPath")
                viewModel.updatePhotoPath(newPhotoPath)
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) { innerPadding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 8.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                val context = LocalContext.current
                val launcher = rememberLauncherForActivityResult(
                    ActivityResultContracts.PickVisualMedia()
                ) { uri ->
                    if (uri != null) {
                        navController.navigate(Screen.AVATAR_CROP_SCREEN_ROUTE + "?avatarImageUri=$uri")
                    }
                }
                var deleteButtonClicked = false

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(0.3f),
                        contentAlignment = Alignment.Center
                    ) {
                        CancelTopBarButton {
                            navController.popBackStack()
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.5f),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Text(
                            "Редактирование контакта",
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold, fontSize = 16.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.3f),
                        contentAlignment = Alignment.Center
                    ) {
                        SaveButton {
                            coroutineScope.launch {
                                val success = viewModel.updateContactInDatabase()
                                if (success) {
                                    navController.popBackStack()
                                    Toast.makeText(
                                        context,
                                        "Контакт успешно сохранён",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Не удалось сохранить контакт",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Log.i(TAG, "Rendering Image with photoPath: $photoPath")

                    Image(
                        painter = if (!photoPath.isNullOrEmpty()) {
                            rememberAsyncImagePainter(model = photoPath)
                        } else {
                            painterResource(R.drawable.ic_person)
                        },
                        modifier = Modifier
                            .size(50.dp)
                            .clip(shape = CircleShape),

                        contentScale = ContentScale.Crop,
                        contentDescription = "Add photo from gallery"
                    )
                    Spacer(Modifier.size(10.dp))


                    androidx.compose.material3.ExtendedFloatingActionButton(
                        onClick = {
                            if (ActivityCompat.shouldShowRequestPermissionRationale(
                                    context as Activity,
                                    android.Manifest.permission.READ_MEDIA_IMAGES
                                )
                            ) {
                                // Show rationale if needed
                            } else {

                                launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        },
                        icon = { Icon(Icons.Filled.Add, "Add photo.") },
                        text = { androidx.compose.material3.Text(text = "Add photo") },
                    )
                }

                EditMenuWithScrollStateSample()
                Log.i(
                    TAG,
                    "field 'name' is taking value '${viewModel.name.value}'"
                )
                EditCreateField(
                    label = "Имя",
                    value = viewModel.name.value,
                    onValueChange = {
                        viewModel.updateName(it)
//                    Log.i(CONTACT_EDIT_SCREEN_ALIAS, "field 'name' has changed, new value: '${viewModel.name.value}'")
                    }
                )
                EditCreateField(
                    label = "Фамилия",
                    value = viewModel.surname.value,
                    onValueChange = { viewModel.updateSurname(it) }
                )
                EditCreateField(
                    label = "Отчество",
                    value = viewModel.patronymic.value,
                    onValueChange = { viewModel.updatePatronymic(it) }
                )
                Spacer(Modifier.padding(all = 5.dp))
                Text(
                    "Внешние особенности",
                    modifier = Modifier.padding(start = 15.dp),
                    color = Color.Gray
                )
                EditCreateField(
                    label = "Как узнать этого человека",
                    value = viewModel.appearance.value,
                    onValueChange = { viewModel.updateAppearance(it) }
                )
                Spacer(Modifier.padding(all = 5.dp))
                Text(
                    "Контекст знакомства",
                    modifier = Modifier.padding(start = 15.dp),
                    color = Color.Gray
                )
                EditCreateField(
                    label = "Где познакомились",
                    value = viewModel.placeOfMeetingUI.value.name ?: "",
                    onValueChange = { viewModel.updateContextOfMeeting(it) }
                )
                Spacer(Modifier.padding(all = 5.dp))
                Text(
                    "Номер телефона",
                    modifier = Modifier.padding(start = 15.dp),
                    color = Color.Gray
                )
                EditCreateField(
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    value = viewModel.numbers.value.firstOrNull()?.number ?: "",
                    onValueChange = { viewModel.updateNumbers(listOf(PhoneNumberUI(number = it))) }
                )
                Spacer(Modifier.padding(all = 5.dp))
                Text("Email", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
                EditCreateField(
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    value = viewModel.emails.value.firstOrNull()?.email ?: "",
                    onValueChange = { viewModel.updateEmailUIS(listOf(EmailUI(email = it))) },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(id = R.drawable.telegram_svgrepo_com),
                        contentDescription = "Null",
                        modifier = Modifier.size(60.dp)
                    )
                    EditCreateField(
                        label = "Тег в Telegram",
                        value = viewModel.socialNetworks.value
                            .firstOrNull { it.socialNetworkTypeUIKotlin == SocialNetworkTypeUI.TELEGRAM }
                            ?.link ?: "",
                        onValueChange = {
                            viewModel.updateSocialNetworkUIS(
                                listOf(
                                    SocialNetworkUI(
                                        link = it,
                                        socialNetworkTypeUIKotlin = SocialNetworkTypeUI.TELEGRAM
                                    )
                                )
                            )
                        }
                    )
                }
                Spacer(Modifier.padding(all = 5.dp))
//            Text("Дата рождения", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
//            EditCreateField(
//                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
//                value = viewModel.dates.value.firstOrNull()?.date ?: "",
//                onValueChange = { viewModel.updateDateUIS(listOf(DateUI(date = it))) }
//            )
                // todo
                Spacer(Modifier.padding(all = 5.dp))
                Text("Профессия", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
                EditCreateField(
                    value = viewModel.professions.value.firstOrNull()?.profession ?: "",
                    onValueChange = { viewModel.updateProfessionUIS(listOf(ProfessionUI(profession = it))) }
                )
                Spacer(Modifier.padding(all = 5.dp))
                Text("Адрес", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
                Text("Город", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
                EditCreateField(
                    value = viewModel.city.value,
                    onValueChange = { viewModel.updateCity(it) },
                    placeHolder = {
                        Text("Город")
                    }
                )
                Spacer(Modifier.padding(all = 5.dp))
                Text("Улица", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
                EditCreateField(
                    value = viewModel.street.value,
                    onValueChange = { viewModel.updateStreet(it) },
                    placeHolder = {
                        Text("Улица")
                    }
                )
                Spacer(Modifier.padding(all = 5.dp))
                Text("Дом", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
                EditCreateField(
                    value = viewModel.building.value,
                    onValueChange = { viewModel.updateBuilding(it) },
                    placeHolder = {
                        Text("Дом")
                    }
                )
                Spacer(Modifier.padding(all = 5.dp))
                Text("Квартира", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
                EditCreateField(
                    value = viewModel.flat.value,
                    onValueChange = { viewModel.updateFlat(it) },
                    placeHolder = {
                        Text("Квартира")
                    }
                )
                Spacer(modifier = Modifier.size(5.dp))
                Text("Сайт", modifier = Modifier.padding(start = 15.dp), color = Color.Gray)
                EditCreateField(
                    value = viewModel.site.value,
                    onValueChange = { viewModel.updateSite(it) },
                    placeHolder = {
                        Text("Сайт")
                    }
                )
                Spacer(modifier = Modifier.size(5.dp))
                Text(
                    "Прочие заметки",
                    modifier = Modifier.padding(start = 15.dp),
                    color = Color.Gray
                )
                EditCreateField(
                    label = "Заметка...",
                    singleLine = false,
                    minLines = 5,
                    value = viewModel.otherNotes.value,
                    onValueChange = { viewModel.updateOtherNotes(it) }
                )
                Spacer(modifier = Modifier.size(5.dp))
                DeleteButton(
                    onClick = {
                        coroutineScope.launch {
                            if (!deleteButtonClicked) {
                                deleteButtonClicked = true
                                val sharedFlow = viewModel.deleteContact()
                                if (sharedFlow.first()) {
                                    Toast.makeText(
                                        context,
                                        "Successfully deleted a contact",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Failed to delete a contact",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    deleteButtonClicked = false
                                }
                                Log.i(
                                    TAG,
                                    "navController pop back stack. Nav controller stack is ${navController.currentBackStack.value}"
                                )
                                navController.popBackStack(
                                    route = Screen.MAIN_SCREEN_ROUTE,
                                    inclusive = false
                                )
                                Log.i(
                                    TAG,
                                    "navController pop back stack done. Nav controller stack is ${navController.currentBackStack.value}"
                                )
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.size(50.dp))
            }
        }
    }
}

@Composable
fun CancelTopBarButton(
    onClick: () -> Unit,
) {
    var isClickable by remember { mutableStateOf(true) }
    TextButton(
        onClick = {
            if (isClickable) {
                isClickable = false
                onClick()
            }
        },
    ) {
        Text("Отмена", color = Color("#A9A9A9".toColorInt()))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun EditMenuWithScrollStateSample() {
    var expanded by remember { mutableStateOf(false) }
    val positions = listOf("Garden", "Business", "Family")
    var position by remember { mutableStateOf(positions[0]) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        )

        {
            TextField(
                value = position,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 5.dp),
                colors = TextFieldDefaults.textFieldColors(backgroundColor = Color.White),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                shape = TextFieldDefaults.OutlinedTextFieldShape
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            )
            {
                positions.forEachIndexed { index, s ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(s) },
                        onClick = {
                            position = positions[index]
                            expanded = false
                        },
                        contentPadding = androidx.compose.material3.ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }

            }
        }
    }
}

@Composable
fun EditCreateField(
    label: String = "",
    value: String,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onValueChange: (String) -> Unit,
    placeHolder: @Composable () -> Unit = {},
) {
    var text by remember { mutableStateOf(value) }
    OutlinedTextField(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 5.dp, end = 5.dp),
        value = text,
        onValueChange = { newText ->
            text = newText
            onValueChange(newText)
        },
        label = { label },
        colors = TextFieldDefaults.textFieldColors(
            backgroundColor = Color.White
        ),
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        placeholder = placeHolder
    )
}

@Composable
fun DeleteButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val redDelete = Color(0xFFE57373) // A lighter, unsaturated red

    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth(),
        border = BorderStroke(1.dp, redDelete),
        colors = ButtonDefaults.outlinedButtonColors(
            backgroundColor = redDelete.copy(alpha = 0.2f), // Lighter fill
            contentColor = redDelete
        )
    ) {
        Icon(
            imageVector = Icons.Filled.Delete,
            contentDescription = "Delete",
            tint = redDelete
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = "Удалить", color = redDelete)
    }
}

@Preview(showBackground = true)
@Composable
fun DeleteButtonPreview() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DeleteButton(onClick = {})
    }
}

@Preview
@Composable
fun EditContactScreenPreview() {
    KeepLinkAppTheme {
        val navController = rememberNavController()
        val systemUiController = rememberSystemUiController()
        EditContactScreen(
            navController,
            systemUiController,
            false
        )
    }
}
