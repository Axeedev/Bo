package dev.magus.database.model

import io.realm.kotlin.ext.realmListOf
import io.realm.kotlin.types.RealmList
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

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
    var ownerId: String? = null

    override fun toString(): String {
        return "Contact(_id=$_id, name=$name, surname=$surname, patronymic=$patronymic, photoPath='$photoPath', placeOfMeeting=$placeOfMeeting, tags=$tags, numbers=$telephones, dates=$dates, socialNetworks=$socialNetworks, professions=$professions, emails=$emails, appearance=$appearance, contextOfMeeting=$contextOfMeeting, city=$city, street=$street, building=$house, flat=$flat, otherNotes=$notes, site=$site, owner=$ownerId, clientEditTimestamp=$clientEditTimestamp, serverEditTimestamp=$serverEditTimestamp, deletionTimestamp=$deletionTimestamp)"
    }
}

fun Contact.toDto(): ContactDto = ContactDto(
    id = _id.toHexString(),
    name = name,
    surname = surname,
    patronymic = patronymic,
    photoPath = photoPath,
    placeOfMeeting = placeOfMeeting,
    tags = tags.map { it.name ?: "" },
    telephones = telephones.map { it.number ?: "" },
    dates = dates.map { it.toString() },
    socialNetworks = socialNetworks.map { it.link ?: "" },
    professions = professions.map { it.profession ?: "" },
    emails = emails.map { it.email ?: "" },
    appearance = appearance,
    contextOfMeeting = contextOfMeeting,
    city = city,
    street = street,
    house = house,
    flat = flat,
    notes = notes,
    site = site,
    ownerId = ownerId,
    clientEditTimestamp = clientEditTimestamp,
    serverEditTimestamp = serverEditTimestamp,
    deletionTimestamp = deletionTimestamp
)



