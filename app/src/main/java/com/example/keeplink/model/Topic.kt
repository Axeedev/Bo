package com.example.keeplink.model

import io.realm.kotlin.types.RealmObject

class Topic(
    val name : String? = null
) : RealmObject {
    var description : String = ""
}