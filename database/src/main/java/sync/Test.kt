package sync

import android.content.SharedPreferences
import data.MongoRepository
import javax.inject.Inject

class Test @Inject constructor(
    val api: SyncApi,
    preferences: SharedPreferences,
    mongoRepositoryImpl: MongoRepository
){
    val repository = SyncRepositoryImpl(api, preferences, mongoRepositoryImpl)

}