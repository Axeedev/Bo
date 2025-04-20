package dev.magus.database.model

data class ContactDto(
    val id: String,
    val clientEditTimestamp: Long?,
    val serverEditTimestamp: Long?,
    val deletionTimestamp: Long?,
    val name: String?,
    val surname: String?,
    val patronymic: String?,
    val photoPath: String?,
    val placeOfMeeting: String?,
    val tags: List<String> = emptyList(),
    val numbers: List<String> = emptyList(),
    val dates: List<String> = emptyList(),
    val socialNetworks: List<String> = emptyList(),
    val professions: List<String> = emptyList(),
    val emails: List<String> = emptyList(),
    val appearance: String?,
    val contextOfMeeting: String?,
    val city: String?,
    val street: String?,
    val building: String?,
    val flat: String?,
    val otherNotes: String?,
    val site: String?,
    val ownerId: String?
)
