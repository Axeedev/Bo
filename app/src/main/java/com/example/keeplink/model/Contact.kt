package com.example.keeplink.model

import io.realm.kotlin.ext.realmListOf
import io.realm.kotlin.types.RealmList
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
    var placeOfMeeting: PlaceOfMeeting? = null
    var tags: RealmList<Tag> = realmListOf()
    var numbers: RealmList<PhoneNumber> = realmListOf()
    var dates: RealmList<Date> = realmListOf()
    var socialNetworks: RealmList<SocialNetwork> = realmListOf()
    var professions: RealmList<Profession> = realmListOf()
    var emails: RealmList<Email> = realmListOf()
    var appearance: String? = null
    var contextOfMeeting: String? = null
    var city: String? = null
    var street: String? = null
    var building: String? = null
    var flat: String? = null
    var otherNotes: String? = null
    var site: String? = null
}



