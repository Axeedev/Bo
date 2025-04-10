package dev.magus.database.model

import io.realm.kotlin.types.RealmObject

class Topic(
) : RealmObject {
    var description : String = ""
    var name : String? = null
    var answer: String? = null

    override fun toString(): String {
        return "Topic(description='$description', name=$name, answer=$answer)"
    }
}