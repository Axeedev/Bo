package com.example.keeplink.model

import io.realm.kotlin.ext.realmListOf
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

open class Contact(
    val name: String,
    val surname: String? = null,
    val patronymic: String? = null,
):io.realm.RealmObject()  {

    val photoPath: String = "@drawable/ic_person_light"
    val placeOfMeeting: PlaceOfMeeting? = null
    val tags: List<Tag> = realmListOf()
    val numbers: List<PhoneNumber> = realmListOf()
    val dates: List<Date> = realmListOf()
    val socialNetworks: List<SocialNetwork> = realmListOf()
    val professions: List<Profession> = realmListOf()
    val emails: List<Email> = realmListOf()
    val appearance: String? = null
    val contextOfMeeting: String? = null
    val city: String? = null
    val street: String? = null
    val building: String? = null
    val flat: String? = null
    val otherNotes: String? = null
    val site: String? = null
}



