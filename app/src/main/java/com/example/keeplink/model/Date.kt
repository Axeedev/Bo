package com.example.keeplink.model

import io.realm.kotlin.types.EmbeddedRealmObject

class Date(

) : EmbeddedRealmObject {
    var type: String? = null
    var date: String? = null
}