package com.example.keeplink.model

import io.realm.kotlin.types.RealmObject
import org.mongodb.kbson.ObjectId
import java.sql.Date

class Meeting(
    val _id: ObjectId = ObjectId(),
    val date: Date? = null
) : RealmObject {
    var description : String? = null
    val contactsIds : List<ObjectId> = emptyList()
}