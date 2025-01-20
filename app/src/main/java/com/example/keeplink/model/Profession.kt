package com.example.keeplink.model

import io.realm.kotlin.types.EmbeddedRealmObject

class Profession(
    val profession: String? = null,
    val workplace: String? = null,
    val position: String? = null
) : EmbeddedRealmObject {
}