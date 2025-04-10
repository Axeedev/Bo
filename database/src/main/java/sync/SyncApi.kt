package sync

import dev.magus.database.model.Contact
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface SyncApi {

    @POST("/api/contact/synchronize")
    suspend fun sendContacts(
        @Body request: SyncRequest
    ) : Response<SyncResponse?>


}