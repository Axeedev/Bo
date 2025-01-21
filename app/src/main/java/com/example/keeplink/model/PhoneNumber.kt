package com.example.keeplink.model

import io.realm.kotlin.types.EmbeddedRealmObject

class PhoneNumber(

) : EmbeddedRealmObject {
    var type: String? = null
    var number: String? = null
}