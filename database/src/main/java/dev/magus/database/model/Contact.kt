package dev.magus.database.model

import io.realm.kotlin.ext.realmListOf
import io.realm.kotlin.ext.toRealmList
import io.realm.kotlin.types.RealmList
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import kotlinx.datetime.Instant
import org.mongodb.kbson.ObjectId
import sync.ModelMetadata

class Contact : RealmObject {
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

fun ContactDto.toContact() = Contact(
).apply {
    _id = ObjectId(this@toContact.id)
    clientEditTimestamp = this@toContact.clientEditTimestamp
    serverEditTimestamp = this@toContact.serverEditTimestamp
    deletionTimestamp = this@toContact.deletionTimestamp
    name = this@toContact.name
    surname = this@toContact.surname
    patronymic = this@toContact.patronymic
    photoPath = this@toContact.photoPath ?: "@drawable/ic_person_light"
    placeOfMeeting = PlaceOfMeeting().apply { name = this@toContact.placeOfMeeting?.name }
    tags = this@toContact.tags.map {
        Tag().apply {
            name = it
        }
    }.toRealmList()
    telephones = this@toContact.telephones.map {
        PhoneNumber().apply {
            type = it.type
            number = it.number
        }
    }.toRealmList()
    dates = this@toContact.dates.map {
        Date().apply {
            type = it.type
            date = it.date
        }
    }.toRealmList()
    socialNetworks = (this@toContact.socialNetworks?.map {
        SocialNetwork().apply {
            link = it.link
        }
    } ?: listOf()).toRealmList()
    professions = (this@toContact.professions?.map {
        Profession().apply {
            profession = it.profession
            workplace = it.workplace
            position = it.position
        }
    } ?: listOf()).toRealmList()
    emails = (this@toContact.emails?.map {
        Email().apply {
            email = it.email
        }
    } ?: listOf()).toRealmList()

    appearance = this@toContact.appearance
    contextOfMeeting = this@toContact.contextOfMeeting
    city = this@toContact.city
    street = this@toContact.street
    house = this@toContact.house
    flat = this@toContact.flat
    notes = this@toContact.notes
    site = this@toContact.site
    ownerId = this@toContact.ownerId

}

fun Contact.toDto(): ContactDto = ContactDto(
    id = _id.toHexString(),
    name = name,
    surname = surname,
    patronymic = patronymic,
    photoPath = photoPath,
    placeOfMeeting = PlaceOfMeetingDto().apply { name = placeOfMeeting?.name ?: "" },
    tags = tags.map { it.name ?: "" },
    telephones = telephones.map {
        PhoneNumberDto().apply {
            type = it.type
            number = it.number
        }
    },
    dates = dates.map {
        val itDateSnapshot = it.date
        if (itDateSnapshot != null) {
            DateDto().apply {
                type = it.type
                date = it.date
            }
        } else {
            DateDto().apply {
                type = it.type
                date = it.date
            }
        }
    },
    socialNetworks = socialNetworks.map { SocialNetworkDto().apply {
        link = it.link
    } },
    professions = professions.map { ProfessionDto().apply {
        profession = it.profession
        position = it.position
        workplace = it.workplace
    }},
    emails = emails.map { EmailDto().apply {
        email = it.email
    } },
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

fun Contact.toModelMetadata(): ModelMetadata {
    return ModelMetadata(
        this@toModelMetadata._id.toHexString(),
        this@toModelMetadata.clientEditTimestamp,
        this@toModelMetadata.serverEditTimestamp,
    )
}
