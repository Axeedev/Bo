package com.example.keeplink.model

import io.realm.kotlin.types.EmbeddedRealmObject


class Date(
    val type: String? = null,
    val date: String? = null,

) : EmbeddedRealmObject{
}