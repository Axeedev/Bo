package sync

sealed class SyncResult<T>{
    class Success<T>:SyncResult<T>()
    class Failure<T>:SyncResult<T>()
}