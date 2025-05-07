package dev.magus.database.model

import sync.ModelMetadata

data class ContactDto(
    val id: String,
    val clientEditTimestamp: Long?,
    val serverEditTimestamp: Long?,
    var deletionTimestamp: Long?,
    val name: String?,
    val surname: String?,
    val patronymic: String?,
    val photoPath: String?,
    val placeOfMeeting: PlaceOfMeetingDto?,
    val tags: List<String> = emptyList(),
    val telephones: List<PhoneNumberDto> = emptyList(),
    val dates: List<DateDto> = emptyList(),
    val socialNetworks: List<SocialNetworkDto>? = emptyList(),
    val professions: List<ProfessionDto>? = emptyList(),
    val emails: List<EmailDto>? = emptyList(),
    val appearance: String?,
    val contextOfMeeting: String?,
    val city: String?,
    val street: String?,
    val house: String?,
    val flat: String?,
    val notes: String?,
    val site: String?,
    val ownerId: String?
)

/*
class Contact: RealmObject {
    @PrimaryKey
    var _id: ObjectId = ObjectId()
    var clientEditTimestamp: Long? = null
    var serverEditTimestamp: Long? = null
    var deletionTimestamp: Long? = null
    var name: String? = null
    var surname: String? = null
    var patronymic: String? = null
    var photoPath: String = "@drawable/ic_person_light"
    var placeOfMeeting: PlaceOfMeeting? = null
    var tags: RealmList<Tag> = realmListOf()
    var telephones: RealmList<PhoneNumber> = realmListOf()
    var dates: RealmList<Date> = realmListOf()
    var socialNetworks: RealmList<SocialNetwork> = realmListOf()
    var professions: RealmList<Profession> = realmListOf()
    var emails: RealmList<Email> = realmListOf()
    var appearance: String? = null
    var contextOfMeeting: String? = null
    var city: String? = null
    var street: String? = null
    var house: String? = null
    var flat: String? = null
    var notes: String? = null
    var site: String? = null
    var ownerId: User? = null
 */
