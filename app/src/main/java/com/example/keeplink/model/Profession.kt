package com.example.keeplink.model

import io.realm.kotlin.types.EmbeddedRealmObject

class Profession(

) : EmbeddedRealmObject {
    var profession: String? = null
    var workplace: String? = null
    var position: String? = null
}