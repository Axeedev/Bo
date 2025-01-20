package com.example.keeplink.model

import io.realm.kotlin.ext.realmListOf
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

class Contact(
    var name: String? = null,
    var surname: String? = null,
    var patronymic: String? = null,
): RealmObject {
    @PrimaryKey
    var id: ObjectId = ObjectId()
    var photoPath: String = "@drawable/ic_person_light"
    var placeOfMeeting: PlaceOfMeeting? = null
    var tags: List<Tag> = realmListOf()
    var numbers: List<PhoneNumber> = realmListOf()
    var dates: List<Date> = realmListOf()
    var socialNetworks: List<SocialNetwork> = realmListOf()
    var professions: List<Profession> = realmListOf()
    var emails: List<Email> = realmListOf()
    var appearance: String? = null
    var contextOfMeeting: String? = null
    var city: String? = null
    var street: String? = null
    var building: String? = null
    var flat: String? = null
    var otherNotes: String? = null
    var site: String? = null
}



