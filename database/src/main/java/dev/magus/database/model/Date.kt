package dev.magus.database.model

import io.realm.kotlin.types.EmbeddedRealmObject
import kotlinx.datetime.Instant

class Date(

) : EmbeddedRealmObject {
    var type: String? = null
    var date: Instant? = null
}