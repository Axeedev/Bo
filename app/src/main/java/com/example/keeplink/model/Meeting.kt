package com.example.keeplink.model

import java.time.Instant

class Meeting(

) {
    var _id: Int? = null
    var timestamp: Instant? = null
    var description : String? = null
    var contactsIds : List<Int> = listOf()
}
