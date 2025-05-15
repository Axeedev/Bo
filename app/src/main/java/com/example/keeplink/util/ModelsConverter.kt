package com.example.keeplink.util

import androidx.compose.runtime.mutableStateOf
import com.example.keeplink.model.ContactUI
import com.example.keeplink.model.DateUI
import com.example.keeplink.model.EmailUI
import com.example.keeplink.model.MeetingStatusUI
import com.example.keeplink.model.MeetingUI
import com.example.keeplink.model.PhoneNumberUI
import com.example.keeplink.model.PlaceOfMeetingUI
import com.example.keeplink.model.ProfessionUI
import com.example.keeplink.model.SocialNetworkTypeUI
import com.example.keeplink.model.SocialNetworkUI
import com.example.keeplink.model.TagUI
import com.example.keeplink.model.TopicUI
import dev.magus.database.model.Contact
import dev.magus.database.model.Date
import dev.magus.database.model.Email
import dev.magus.database.model.Meeting
import dev.magus.database.model.MeetingStatus
import dev.magus.database.model.PhoneNumber
import dev.magus.database.model.PlaceOfMeeting
import dev.magus.database.model.Profession
import dev.magus.database.model.SocialNetwork
import dev.magus.database.model.SocialNetworkType
import dev.magus.database.model.Tag
import dev.magus.database.model.Topic
import di.DatabaseModule
import io.realm.kotlin.ext.toRealmList
import kotlinx.datetime.Instant
import java.lang.IllegalStateException

fun Meeting.toUiModel(): MeetingUI {
    return MeetingUI(
        _id = this._id,
        timestamp = this.timestamp,
        description = this.description,
        status = this.meetingStatusKotlin.toUiModel(),
        topics = this.topics.toList().map { it.toUiModel() },
        contactsIds = this.contactsIds.toList(),
    )
}

fun Topic.toUiModel(): TopicUI {
    return TopicUI().apply {
        this.name = mutableStateOf(this@toUiModel.name)
        this.description = mutableStateOf(this@toUiModel.description)
        this.answer = mutableStateOf(this@toUiModel.answer)
        this.isGenerated = mutableStateOf(this@toUiModel.isGenerated)
    }
}

fun MeetingStatus.toUiModel(): MeetingStatusUI {
    return when(this) {
        MeetingStatus.IN_PROCESS -> MeetingStatusUI.IN_PROGRESS
        MeetingStatus.OVER -> MeetingStatusUI.OVER
        MeetingStatus.PLANNED -> MeetingStatusUI.PLANNED
    }
}

fun Contact.toUiModel(): ContactUI {
    return ContactUI(
        _id = _id,
        name = this@toUiModel.name,
        surname = this@toUiModel.surname,
        patronymic = this@toUiModel.patronymic,
        photoPath = this@toUiModel.photoPath,
        placeOfMeetingUI = this@toUiModel.placeOfMeeting?.toUiModel(),
        tagUIS = DatabaseModule.provideRealm().copyFromRealm(tags).map { it.toUiModel() },
        numbers = DatabaseModule.provideRealm().copyFromRealm(telephones).map { it.toUiModel() },
        dateUIS = DatabaseModule.provideRealm().copyFromRealm(dates).map { it.toUiModel() },
        socialNetworkUIS = DatabaseModule.provideRealm().copyFromRealm(socialNetworks).map { it.toUiModel() },
        professionUIS = DatabaseModule.provideRealm().copyFromRealm(professions).map { it.toUiModel() },
        emailUIS = DatabaseModule.provideRealm().copyFromRealm(emails).map { it.toUiModel() },
        appearance = this@toUiModel.appearance,
        contextOfMeeting = this@toUiModel.contextOfMeeting,
        city = this@toUiModel.city,
        street = this@toUiModel.street,
        building = this@toUiModel.house,
        flat = this@toUiModel.flat,
        otherNotes = this@toUiModel.notes,
        site = this@toUiModel.site
    )
}

fun PlaceOfMeeting.toUiModel(): PlaceOfMeetingUI {
    return PlaceOfMeetingUI(
        name = this@toUiModel.name
    )
}

fun Tag.toUiModel(): TagUI {
    return TagUI(
        name = this@toUiModel.name
    )
}

fun PhoneNumber.toUiModel(): PhoneNumberUI {
    return PhoneNumberUI(
        type = this@toUiModel.type,
        number = this@toUiModel.number
    )
}

fun Date.toUiModel(): DateUI {
    val dboDateSnapshot = this@toUiModel.date
    return DateUI(
        type = this@toUiModel.type,
        date = if (dboDateSnapshot != null) Instant.fromEpochMilliseconds(dboDateSnapshot) else null,
    )
}

fun SocialNetwork.toUiModel(): SocialNetworkUI {
    return SocialNetworkUI(
        link = this@toUiModel.link,
        socialNetworkTypeUIKotlin = this@toUiModel.socialNetworkTypeKotlin.toUiModel()
    )
}

fun SocialNetworkType.toUiModel(): SocialNetworkTypeUI {
    return SocialNetworkTypeUI.valueOf(this@toUiModel.name)
}

fun Profession.toUiModel(): ProfessionUI {
    return ProfessionUI(
        profession = this@toUiModel.profession,
        workplace = this@toUiModel.workplace,
        position = this@toUiModel.position
    )
}

fun Email.toUiModel(): EmailUI {
    return EmailUI(
        email = this@toUiModel.email
    )
}

fun MeetingUI.toRealmModel(): Meeting {
    val meetingId = this@toRealmModel._id
    val meetingDate = this@toRealmModel.timestamp
    if (meetingId == null || meetingDate == null) {
        if (meetingId == null) {
            throw IllegalStateException("Method .toRealmModel() was called on meeting with _id value of null, meeting: $this")
        } else {
            throw IllegalStateException("Method .toRealmModel() was called on meeting with datetime value of null, meeting: $this")
        }
    } else {
        return Meeting().apply {
            _id = meetingId
            timestamp = meetingDate
            description = this@toRealmModel.description
            topics = this@toRealmModel.topics.map { it.toRealmModel() }.toRealmList()
            contactsIds.addAll(this@toRealmModel.contactsIds)
        }
    }
}

fun TopicUI.toRealmModel(): Topic {
    return Topic().apply {
        this.name = this@toRealmModel.name.value ?: ""
        this.description = this@toRealmModel.description.value ?: ""
        this.answer = this@toRealmModel.answer.value ?: ""
        this.isGenerated = this@toRealmModel.isGenerated.value
    }
}

fun MeetingStatusUI.toRealmModel(): MeetingStatus {
    return when(this) {
        MeetingStatusUI.IN_PROGRESS -> MeetingStatus.IN_PROCESS
        MeetingStatusUI.OVER -> MeetingStatus.OVER
        MeetingStatusUI.PLANNED -> MeetingStatus.PLANNED
    }
}

fun ContactUI.toRealmModel(): Contact {
    val contactId = this@toRealmModel._id
    if (contactId == null) {
        throw IllegalStateException("Method .toRealmModel() was called on contact with _id value of null, contact: $this")
    } else {
        return Contact().apply {
            _id = contactId
            name = this@toRealmModel.name
            surname = this@toRealmModel.surname
            patronymic = this@toRealmModel.patronymic
            photoPath = this@toRealmModel.photoPath
            placeOfMeeting = this@toRealmModel.placeOfMeetingUI?.toRealmModel()
            tags.addAll(this@toRealmModel.tagUIS.map { it.toRealmModel() })
            telephones.addAll(this@toRealmModel.numbers.map { it.toRealmModel() })
            dates.addAll(this@toRealmModel.dateUIS.map { it.toRealmModel() })
            socialNetworks.addAll(this@toRealmModel.socialNetworkUIS.map { it.toRealmModel() })
            professions.addAll(this@toRealmModel.professionUIS.map { it.toRealmModel() })
            emails.addAll(this@toRealmModel.emailUIS.map { it.toRealmModel() })
            appearance = this@toRealmModel.appearance
            contextOfMeeting = this@toRealmModel.contextOfMeeting
            city = this@toRealmModel.city
            street = this@toRealmModel.street
            house = this@toRealmModel.building
            flat = this@toRealmModel.flat
            notes = this@toRealmModel.otherNotes
            site = this@toRealmModel.site
        }
    }
}

fun PlaceOfMeetingUI.toRealmModel(): PlaceOfMeeting {
    return PlaceOfMeeting().apply {
        name = this@toRealmModel.name
    }
}

fun TagUI.toRealmModel(): Tag {
    return Tag().apply {
        name = this@toRealmModel.name
    }
}

fun PhoneNumberUI.toRealmModel(): PhoneNumber {
    return PhoneNumber().apply {
        type = this@toRealmModel.type
        number = this@toRealmModel.number
    }
}

fun DateUI.toRealmModel(): Date {
    return Date().apply {
        type = this@toRealmModel.type
        this.date = this@toRealmModel.date?.toEpochMilliseconds()
    }
}

fun SocialNetworkUI.toRealmModel(): SocialNetwork {
    return SocialNetwork().apply {
        link = this@toRealmModel.link
        socialNetworkTypeKotlin = this@toRealmModel.socialNetworkTypeUIKotlin.toRealmModel()
    }
}

fun SocialNetworkTypeUI.toRealmModel(): SocialNetworkType {
    return SocialNetworkType.valueOf(this.name)
}

fun ProfessionUI.toRealmModel(): Profession {
    return Profession().apply {
        profession = this@toRealmModel.profession
        workplace = this@toRealmModel.workplace
        position = this@toRealmModel.position
    }
}

fun EmailUI.toRealmModel(): Email {
    return Email().apply {
        email = this@toRealmModel.email
    }
}

