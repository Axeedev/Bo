package com.example.keeplink.model

import io.realm.kotlin.Realm
import io.realm.kotlin.types.RealmObject
import org.mongodb.kbson.ObjectId

class User(
    val _id: ObjectId = ObjectId()
) : RealmObject {
    var email: String = ""
    val passwordHash : ByteArray = byteArrayOf()

}