package dev.magus.database.model

import io.realm.kotlin.types.EmbeddedRealmObject

class Email (
) : EmbeddedRealmObject {
    var email: String? = null
}

class EmailDto (
) {
    var email: String? = null
}