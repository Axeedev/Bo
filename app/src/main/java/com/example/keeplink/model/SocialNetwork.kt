package com.example.keeplink.model

import io.realm.kotlin.types.EmbeddedRealmObject
import io.realm.kotlin.types.annotations.Ignore

class SocialNetwork(

) : EmbeddedRealmObject {
    var link: String? = null
    @Ignore var type: Types? = null
}