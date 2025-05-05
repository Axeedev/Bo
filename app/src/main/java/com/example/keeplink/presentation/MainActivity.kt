package com.example.keeplink.presentation

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.keeplink.Navigation
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import dagger.hilt.android.AndroidEntryPoint
import data.MongoRepository
import data.MongoRepositoryImpl
import dev.magus.database.model.Contact
import dev.magus.database.model.ContactDto
import dev.magus.database.model.PlaceOfMeeting
import dev.magus.database.model.toDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import sync.SyncResult
import sync.Test
import java.util.concurrent.Executors
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            KeepLinkAppTheme (
                content = {
                    Navigation()

                }

            )
        }
    }
}
