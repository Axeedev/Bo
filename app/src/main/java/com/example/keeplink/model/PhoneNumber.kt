package com.example.keeplink.model

import io.realm.kotlin.types.EmbeddedRealmObject

class PhoneNumber(
    val type: String? = null,
    val number: String? = null
) : EmbeddedRealmObject {
}