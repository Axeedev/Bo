package dev.magus.database.model

import io.realm.kotlin.types.EmbeddedRealmObject
import io.realm.kotlin.types.RealmInstant
import io.realm.kotlin.types.annotations.Ignore
import kotlinx.datetime.Instant

class Date : EmbeddedRealmObject {
    var type: String? = null
    var date: Long? = null
}

class DateDto  {
    var type: String? = null
    var date: Long? = null
}