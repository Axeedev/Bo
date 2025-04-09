package com.example.keeplink.model

import org.mongodb.kbson.ObjectId
import kotlinx.datetime.Instant
import kotlin.time.Duration

class MeetingUI(
    var _id: ObjectId? = null,
    var timestamp: Instant? = null,
    var description : String? = null,
    var status: MeetingStatusUI? = null,
    val topics: List<TopicUI> = listOf(),
    val contactsIds : List<ObjectId> = listOf(),
) {

    override fun toString(): String {
        return "MeetingUI(_id=$_id, timestamp=$timestamp, description=$description, status=$status, topics=$topics, contactsIds=$contactsIds)"
    }
}
