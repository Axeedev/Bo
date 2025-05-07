package sync


data class ModelMetadata(
    val id: String,
    var clientEditTimestamp: Long? = null,
    var serverEditTimestamp: Long? = null,
)
