package sync

import android.content.SharedPreferences
import android.util.Log
import javax.inject.Inject

interface TokenProvider {
    fun getAccessToken(): String
}

class TokenProviderImpl @Inject constructor(
    private val sharedPreferences: SharedPreferences
) : TokenProvider {
    override fun getAccessToken(): String {
        Log.d("TOKEN_PROVIDER", sharedPreferences.getString("access_token","empty") ?:"empty token")
        return sharedPreferences.getString("access_token", "") ?: throw Exception("No preferences were given")
    }
}