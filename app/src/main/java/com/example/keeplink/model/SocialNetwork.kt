package com.example.keeplink.model

import io.realm.kotlin.types.EmbeddedRealmObject

class SocialNetwork(
    val link: String? = null,
    val type: Types? = null
) : EmbeddedRealmObject {
}