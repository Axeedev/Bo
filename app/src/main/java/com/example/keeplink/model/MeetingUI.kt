package com.example.keeplink.model

import org.mongodb.kbson.ObjectId
import kotlinx.datetime.Instant

class MeetingUI(
    var _id: ObjectId? = null,
    var timestamp: Instant? = null,
    var description : String? = null,
    var status: MeetingStatusUI? = null,
    var contactsIds : List<ObjectId> = listOf(),
)
