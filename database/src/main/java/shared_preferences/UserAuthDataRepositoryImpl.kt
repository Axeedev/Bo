package shared_preferences

import android.content.SharedPreferences
import androidx.core.content.edit
import javax.inject.Inject

class UserAuthDataRepositoryImpl @Inject constructor(
    private val sharedPreferences: SharedPreferences,
) : UserAuthDataRepository {

    override fun getUserId(): String? {
        return sharedPreferences.getString(TokensKeys.USER_ID, null)
    }

    override fun getAccessToken(): String? {
        return sharedPreferences.getString(TokensKeys.KEY_ACCESS_TOKEN, null)
    }

    override fun getRefreshToken(): String? {
        return sharedPreferences.getString(TokensKeys.KEY_REFRESH_TOKEN, null)
    }

    override fun getAccessTokenExpiration(): Long {
        return sharedPreferences.getLong(TokensKeys.KEY_ACCESS_TOKEN_EXPIRATION, 0L)
    }

    override fun getRefreshTokenExpiration(): Long {
        return sharedPreferences.getLong(TokensKeys.KEY_REFRESH_TOKEN_EXPIRATION, 0L)
    }

    override fun setUserId(userId: String) {
        sharedPreferences.edit {
            putString(TokensKeys.USER_ID, userId)
        }
    }

    override fun setAccessToken(accessToken: String) {
        sharedPreferences.edit {
            putString(TokensKeys.KEY_ACCESS_TOKEN, accessToken)
        }
    }

    override fun setRefreshToken(refreshToken: String) {
        sharedPreferences.edit {
            putString(TokensKeys.KEY_REFRESH_TOKEN, refreshToken)
        }
    }

    override fun setAccessTokenExpiration(expirationTimestamp: Long) {
        sharedPreferences.edit {
            putLong(TokensKeys.KEY_ACCESS_TOKEN_EXPIRATION, expirationTimestamp)
        }
    }

    override fun setRefreshTokenExpiration(expirationTimestamp: Long) {
        sharedPreferences.edit {
            putLong(TokensKeys.KEY_REFRESH_TOKEN_EXPIRATION, expirationTimestamp)
        }
    }

    override fun deleteUserId() {
        sharedPreferences.edit {
            remove(TokensKeys.USER_ID)
        }
    }

    override fun deleteAccessToken() {
        sharedPreferences.edit {
            remove(TokensKeys.KEY_ACCESS_TOKEN)
        }
    }

    override fun deleteRefreshToken() {
        sharedPreferences.edit {
            remove(TokensKeys.KEY_REFRESH_TOKEN)
        }
    }

    override fun deleteAccessTokenExpiration() {
        sharedPreferences.edit {
            remove(TokensKeys.KEY_ACCESS_TOKEN_EXPIRATION)
        }
    }

    override fun deleteRefreshTokenExpiration() {
        sharedPreferences.edit {
            remove(TokensKeys.KEY_REFRESH_TOKEN_EXPIRATION)
        }
    }
}