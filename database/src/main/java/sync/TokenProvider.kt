package sync

import android.content.SharedPreferences
import javax.inject.Inject

interface TokenProvider {
    fun getAccessToken(): String
}

class TokenProviderImpl @Inject constructor(
    private val sharedPreferences: SharedPreferences
) : TokenProvider {
    override fun getAccessToken(): String {
        return sharedPreferences.getString("access_token", "") ?: throw Exception("No preferences were given")
    }
}