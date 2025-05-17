package sync

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response
import shared_preferences.UserAuthDataRepository
import javax.inject.Inject

class SyncInterceptor @Inject constructor(
    private val userAuthDataRepository: UserAuthDataRepository
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = userAuthDataRepository.getAccessToken()

        Log.i("SyncInterceptor", "Got token $token")

        val newRequest = if (token != null) {
            original.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }

        return chain.proceed(newRequest)
    }
}
