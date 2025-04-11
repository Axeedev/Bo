package sync

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface SyncApi {

    @POST("/api/contact/synchronize")
    suspend fun sendContacts(
        @Body request: SyncRequest
    ) : Response<SyncResponse?>


}