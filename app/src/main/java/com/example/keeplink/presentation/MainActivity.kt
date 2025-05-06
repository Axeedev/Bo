package com.example.keeplink.presentation

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.keeplink.Navigation
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import dagger.hilt.android.AndroidEntryPoint
import com.example.keeplink.R
import com.example.keeplink.ui.theme.DarkRed

@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            KeepLinkAppTheme (
                content = {
                    Navigation()
                    PermissionCheckDialog()
                }
            )
        }
    }
}

@Composable
fun PermissionCheckDialog() {
    var showPermissionDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        showPermissionDialog = !isGranted
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionStatus = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (permissionStatus != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    if (showPermissionDialog) {
        PermissionRequestDialog(
            onDismissRequest =  {
                showPermissionDialog = false
            },
            onGrantClicked = {
                showPermissionDialog = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val shouldShowRationale = ActivityCompat.shouldShowRequestPermissionRationale(
                        context as Activity,
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                    if (shouldShowRationale) {
                        // Запрашиваем разрешение повторно
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        // Пользователь отклонил с "Не спрашивать снова" или это первый запрос
                        // Запускаем запрос, но если он не показывается, пользователь должен идти в настройки
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            },
            onOpenSettingsClicked = {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
                context.startActivity(intent)
                showPermissionDialog = false
            }
        )
    }
}

@Composable
fun PermissionRequestDialog(
    onDismissRequest: () -> Unit,
    onGrantClicked: () -> Unit,
    onOpenSettingsClicked: () -> Unit,
) {
    val context = LocalContext.current
    val shouldShowRationale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ActivityCompat.shouldShowRequestPermissionRationale(
            context as Activity,
            Manifest.permission.POST_NOTIFICATIONS
        )
    } else {
        false
    }

    AlertDialog(
        onDismissRequest = { onDismissRequest() },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_notifications_alert),
                    contentDescription = null,
                    tint = DarkRed,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.width(18.dp))
                Text("Без этого разрешения приложение может работать некорректно")
            }
        },
        text = {
            Text(
                "Приложению требуется разрешение на отправку уведомлений, " +
                "чтобы напоминать вам о встречах, контактах и других событиях."
            )
        },
        confirmButton = {
            Button(onClick = {
                if (shouldShowRationale) {
                    onGrantClicked()
                } else {
                    onOpenSettingsClicked()
                }
            }) {
                Text(if (shouldShowRationale) "Разрешить" else "Открыть настройки")
            }
        },
        dismissButton = {
            TextButton (onClick = onDismissRequest) {
                Text("Отклонить")
            }
        }
    )
}

@Preview
@Composable
fun PermissionRequestDialogPreview() {
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->

    }

    PermissionRequestDialog(
        {},
        {},
        {},
    )
}
