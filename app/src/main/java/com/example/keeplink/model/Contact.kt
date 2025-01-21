package com.example.keeplink.model

import io.realm.kotlin.ext.realmListOf
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.Ignore
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

class Contact(
): RealmObject{
    @PrimaryKey
    var id: ObjectId = ObjectId()
    var name: String? = null
    var surname: String? = null
    var patronymic: String? = null
    var photoPath: String = "@drawable/ic_person_light"
    @Ignore var placeOfMeeting: PlaceOfMeeting? = null
    @Ignore var tags: List<Tag> = realmListOf()
    @Ignore var numbers: List<PhoneNumber> = realmListOf()
    @Ignore var dates: List<Date> = realmListOf()
    @Ignore var socialNetworks: List<SocialNetwork> = realmListOf()
    @Ignore var professions: List<Profession> = realmListOf()
    @Ignore var emails: List<Email> = realmListOf()
    var appearance: String? = null
    var contextOfMeeting: String? = null
    var city: String? = null
    var street: String? = null
    var building: String? = null
    var flat: String? = null
    var otherNotes: String? = null
    var site: String? = null
}



