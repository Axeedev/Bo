package dev.magus.database.model

import io.realm.kotlin.types.RealmObject

class Topic(
) : RealmObject {
    var description : String = ""

    var name : String? = null
}