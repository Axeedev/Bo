package dev.magus.database.model

import io.realm.kotlin.types.EmbeddedRealmObject

class PhoneNumber(

) : EmbeddedRealmObject {
    var type: String? = null
    var number: String? = null
}

class PhoneNumberDto(

) {
    var type: String? = null
    var number: String? = null
}

