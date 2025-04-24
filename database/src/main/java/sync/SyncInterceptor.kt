package sync

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class SyncInterceptor @Inject constructor(
    private val tokenProvider: TokenProvider
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = tokenProvider.getAccessToken()

        Log.d("SyncInterceptor", "Got token $token")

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
