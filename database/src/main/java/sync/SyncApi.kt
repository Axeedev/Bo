package sync

import dev.magus.database.model.Contact
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface SyncApi {

    @POST("/api/sync/send")
    suspend fun sendContacts(
        @Body request: SyncRequest
    )

    @GET("/api/sync/response")
    suspend fun getContacts(): Response<List<Contact>>


}