package sync

import android.content.SharedPreferences
import javax.inject.Inject

class Test @Inject constructor(
    val api: SyncApi,
    preferences: SharedPreferences
){
    val repository = SyncRepositoryImpl(api, preferences)
}