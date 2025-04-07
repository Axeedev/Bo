package dev.magus.database.model

import io.realm.kotlin.ext.realmListOf
import io.realm.kotlin.types.RealmInstant
import io.realm.kotlin.types.RealmList
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.Ignore
import kotlinx.datetime.Instant
import org.mongodb.kbson.ObjectId
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class Meeting(

) : RealmObject {
    var _id: ObjectId = ObjectId()
    private var _timestamp: RealmInstant = RealmInstant.from(0, 0)

    @Ignore
    var timestamp: Instant
        get() {
            return _timestamp.toInstant()
        }
        set(value) {
            _timestamp = value.toRealmInstant()
        }

    private var durationMillis: Long? = null

    @Ignore
    var duration: Duration?
        get() = durationMillis?.milliseconds
        set(value) { durationMillis = value?.inWholeMilliseconds }

    private var meetingStatus: String? = null

    @Ignore
    var meetingStatusKotlin: MeetingStatus?
        get() {
            val meetingStatusSnapshot = meetingStatus
            return if (meetingStatusSnapshot != null) {
                MeetingStatus.valueOf(meetingStatusSnapshot)
            } else {
                null
            }
        }
        set(value) { meetingStatus = value?.name }

    var description : String? = null
    var contactsIds : RealmList<ObjectId> = realmListOf()
}

fun RealmInstant.toInstant(): Instant {
    val sec: Long = this.epochSeconds
    val nano: Int = this.nanosecondsOfSecond
    return if (sec >= 0) {
        Instant.fromEpochSeconds(sec, nano.toLong())
    } else {
        Instant.fromEpochSeconds(sec - 1, 1_000_000 + nano.toLong())
    }
}

fun Instant.toRealmInstant(): RealmInstant {
    val sec: Long = this.epochSeconds
    val nano: Int = this.nanosecondsOfSecond
    return if (sec >= 0) {
        RealmInstant.from(sec, nano)
    } else {
        RealmInstant.from(sec + 1, -1_000_000 + nano)
    }
}
