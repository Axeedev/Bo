package dev.magus.database.model

import io.realm.kotlin.types.EmbeddedRealmObject

class Date : EmbeddedRealmObject {
    var type: String? = null
    var date: String? = null
}
class DateDto  {
    var type: String? = null
    var date: String? = null
}