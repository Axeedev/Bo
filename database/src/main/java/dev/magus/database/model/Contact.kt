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
    var owner: User? = null


    override fun toString(): String {
        return "Contact(_id=$_id, name=$name, surname=$surname, patronymic=$patronymic, photoPath='$photoPath', placeOfMeeting=$placeOfMeeting, tags=$tags, numbers=$numbers, dates=$dates, socialNetworks=$socialNetworks, professions=$professions, emails=$emails, appearance=$appearance, contextOfMeeting=$contextOfMeeting, city=$city, street=$street, building=$building, flat=$flat, otherNotes=$otherNotes, site=$site, owner=$owner, clientEditTimestamp=$clientEditTimestamp, serverEditTimestamp=$serverEditTimestamp, deletionTimestamp=$deletionTimestamp)"
    }

}
fun Contact.toDto(): ContactDto = ContactDto(
    id = _id.toHexString(),
    name = name,
    surname = surname,
    patronymic = patronymic,
    photoPath = photoPath,
    placeOfMeeting = placeOfMeeting?.name ?: "",
    tags = tags.map { it.name ?: "" },
    numbers = numbers.map { it.number ?: "" },
    dates = dates.map { it.toString() },
    socialNetworks = socialNetworks.map { it.link ?: "" },
    professions = professions.map { it.profession ?: "" },
    emails = emails.map { it.email ?: "" },
    appearance = appearance,
    contextOfMeeting = contextOfMeeting,
    city = city,
    street = street,
    building = building,
    flat = flat,
    otherNotes = otherNotes,
    site = site,
    ownerId = owner?._id?.toHexString(),
    clientEditTimestamp = clientEditTimestamp,
    serverEditTimestamp = serverEditTimestamp,
    deletionTimestamp = deletionTimestamp
)



