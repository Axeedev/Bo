package shared_preferences

interface UserAuthDataRepository {
    fun getUserId(): String?
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun getAccessTokenExpiration(): Long
    fun getRefreshTokenExpiration(): Long

    fun setUserId(userId: String)
    fun setAccessToken(accessToken: String)
    fun setRefreshToken(refreshToken: String)
    fun setAccessTokenExpiration(expirationTimestamp: Long)
    fun setRefreshTokenExpiration(expirationTimestamp: Long)

    fun deleteUserId()
    fun deleteAccessToken()
    fun deleteRefreshToken()
    fun deleteAccessTokenExpiration()
    fun deleteRefreshTokenExpiration()
}