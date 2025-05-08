package sync

interface SyncRepository {

    suspend fun synchronize(): SyncResult<Unit>
}