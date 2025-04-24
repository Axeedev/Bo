package com.example.keeplink.presentation

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.keeplink.Navigation
import com.example.keeplink.ui.theme.KeepLinkAppTheme
import dagger.hilt.android.AndroidEntryPoint
import dev.magus.database.model.Contact
import dev.magus.database.model.PlaceOfMeeting
import dev.magus.database.model.toDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import org.mongodb.kbson.ObjectId
import sync.SyncRepositoryImpl
import sync.SyncRequest
import sync.SyncResult
import sync.Test
import java.util.concurrent.Executors
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val dispatcher = Executors.newCachedThreadPool().asCoroutineDispatcher()
    private val scope = CoroutineScope(dispatcher)
    @Inject
    lateinit var test: Test

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val contacts = listOf(
            Contact().apply {
                clientEditTimestamp = 30
                serverEditTimestamp = 50
                this.name = "Yuriy"
                this.placeOfMeeting = PlaceOfMeeting().apply { this.name = "RIBALKA!" }
                this.ownerId = "680a7258c281e62f61b2c5ec"
            }.toDto(),
//            Contact().apply {
//                clientEditTimestamp = 50
//                serverEditTimestamp = 30
//            }.toDto(),
//            Contact().apply {
//                clientEditTimestamp = 50
//                serverEditTimestamp = 50
//            }.toDto(),
//            Contact().apply {
//                clientEditTimestamp = 100
//                serverEditTimestamp = 50
//            }.toDto(),
//            Contact().apply {
//                clientEditTimestamp = 30
//                serverEditTimestamp = 500
//            }.toDto()
        )
        Log.d("MainActivity", "$contacts")
        Log.d("MainActivity", "Request done!")
        if (getSharedPreferences("shared_preferences", MODE_PRIVATE).getString("access_token", null) != null) {
            scope.launch {
                Log.d("MainActivity", "In the scope!")
                val response: SyncResult<Unit> = test.repository.sendContacts(contacts = contacts)
                Log.d("MainActivity", "response: $response")
            }
        }

        setContent {
            KeepLinkAppTheme (
                content = {
                    Navigation()

                }

            )
        }
    }
}
