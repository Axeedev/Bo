package dev.magus.database.model

import io.realm.kotlin.types.EmbeddedRealmObject
import io.realm.kotlin.types.RealmInstant
import io.realm.kotlin.types.annotations.Ignore
import kotlinx.datetime.Instant

class Date : EmbeddedRealmObject {
    var type: String? = null
    var date: String? = null
}
class DateDto  {
    var type: String? = null
    private var date: RealmInstant? = RealmInstant.from(0, 0)
    @Ignore
    var kotlinDate: Instant?
        get() {
            return date?.toInstant()
        }
        set(value) {
            date = value?.toRealmInstant()
        }
}