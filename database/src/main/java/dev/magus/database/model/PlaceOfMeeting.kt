package dev.magus.database.model

import io.realm.kotlin.types.EmbeddedRealmObject

class PlaceOfMeeting(

) : EmbeddedRealmObject {
    var name: String? = null
}
class PlaceOfMeetingDto(

) {
    var name: String? = null
}