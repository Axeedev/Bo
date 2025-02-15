package com.example.keeplink.model

import java.time.Instant

class MeetingUI(

) {
    var _id: Int? = null
    var timestamp: Instant? = null
    var description : String? = null
    var status: MeetingStatus? = null
    var contactsIds : List<Int> = listOf()
}
