package dev.magus.database.model

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

class Tag : RealmObject {
    @PrimaryKey
    var name: String? = null
}