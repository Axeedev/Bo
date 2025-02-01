package com.example.keeplink.model

class Contact(
    var _id: Int? = null,
    var name: String? = null,
    var surname: String? = null,
    var patronymic: String? = null,
    var photoPath: String = "@drawable/ic_person_light",
    var placeOfMeeting: PlaceOfMeeting? = null,
    var tags: List<Tag> = listOf(),
    var numbers: List<PhoneNumber> = listOf(),
    var dates: List<Date> = listOf(),
    var socialNetworks: List<SocialNetwork> = listOf(),
    var professions: List<Profession> = listOf(),
    var emails: List<Email> = listOf(),
    var appearance: String? = null,
    var contextOfMeeting: String? = null,
    var city: String? = null,
    var street: String? = null,
    var building: String? = null,
    var flat: String? = null,
    var otherNotes: String? = null,
    var site: String? = null,
)



