package com.example.keeplink.model

import org.mongodb.kbson.ObjectId

class ContactUI(
    var _id: ObjectId? = null,
    var name: String? = null,
    var surname: String? = null,
    var patronymic: String? = null,
    var photoPath: String = "@drawable/ic_person_light",
    var placeOfMeetingUI: PlaceOfMeetingUI? = null,
    var tagUIS: List<TagUI> = listOf(),
    var numbers: List<PhoneNumberUI> = listOf(),
    var dateUIS: List<DateUI> = listOf(),
    var socialNetworkUIS: List<SocialNetworkUI> = listOf(),
    var professionUIS: List<ProfessionUI> = listOf(),
    var emailUIS: List<EmailUI> = listOf(),
    var appearance: String? = null,
    var contextOfMeeting: String? = null,
    var city: String? = null,
    var street: String? = null,
    var building: String? = null,
    var flat: String? = null,
    var otherNotes: String? = null,
    var site: String? = null,
)



