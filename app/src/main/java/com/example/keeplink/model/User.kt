package com.example.keeplink.model

import io.realm.kotlin.Realm
import io.realm.kotlin.types.RealmObject
import org.mongodb.kbson.ObjectId

class User(
) : RealmObject {

    var _id: ObjectId = ObjectId()
    var email: String = ""
    var passwordHash : ByteArray = byteArrayOf()

}