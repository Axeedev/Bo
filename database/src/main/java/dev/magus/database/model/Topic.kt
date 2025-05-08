package dev.magus.database.model

import io.realm.kotlin.types.RealmObject

class Topic(
) : RealmObject {
    var name : String? = null
    var description : String = ""
    var answer: String? = null
    var contactId: String? = null

    override fun toString(): String {
        return "Topic(name=$name, description='$description', answer=$answer, contactId=$contactId)"
    }
}