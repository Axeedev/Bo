package com.example.keeplink.model

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.Ignore
import org.mongodb.kbson.ObjectId
import java.sql.Date

class Meeting(

) : RealmObject {
    var _id: ObjectId = ObjectId()
    @Ignore var date: Date? = null
    var description : String? = null
    @Ignore val contactsIds : List<ObjectId> = emptyList()
}