package dev.magus.database.model

import android.util.Log
import io.realm.kotlin.ext.realmListOf
import io.realm.kotlin.ext.toRealmList
import io.realm.kotlin.types.RealmInstant
import io.realm.kotlin.types.RealmList
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.Ignore
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.mongodb.kbson.ObjectId
import sync.ModelMetadata
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class Meeting(

) : RealmObject {
    var _id: ObjectId = ObjectId()
    var clientEditTimestamp: Long? = null
    var serverEditTimestamp: Long? = null
    var deletionTimestamp: Long? = null

    private var _timestamp: RealmInstant = RealmInstant.from(0, 0)

    @Ignore
    var timestamp: Instant
        get() {
            return _timestamp.toInstant()
        }
        set(value) {
            _timestamp = value.toRealmInstant()
        }

    @Ignore
    val meetingStatusKotlin: MeetingStatus
        get() {
            val currentDate = Instant.fromEpochMilliseconds(System.currentTimeMillis()).toLocalDateTime(
                TimeZone.currentSystemDefault())
            val isMeetingInFuture = timestamp.toLocalDateTime(TimeZone.currentSystemDefault()) > currentDate
            val isMeetingOver = timestamp.toLocalDateTime(TimeZone.currentSystemDefault()) < currentDate
            return if (isMeetingInFuture) {
                MeetingStatus.PLANNED
            } else {
                if (isMeetingOver) {
                    MeetingStatus.OVER
                } else {
                    MeetingStatus.IN_PROCESS
                }
            }
        }

    var topics: RealmList<Topic> = realmListOf()
    var description : String? = null
    var contactsIds : RealmList<ObjectId> = realmListOf()
    override fun toString(): String {
        return "Meeting(_id=$_id, topics=$topics, description=$description, contactsIds=$contactsIds, timestamp=$timestamp, meetingStatusKotlin=$meetingStatusKotlin)"
    }
}

data class MeetingDto(
    val id: String,
    val updatedAtClient: Long?,
    val updatedAtServer: Long?,
    val deletedAt: Long?,
    val timestamp: Long,
    val status: String?,
    val description: String?,
    val contactsIds: List<String>
)

fun MeetingDto.toRealmModel(): Meeting {
    return Meeting().apply {
        this._id = ObjectId(this@toRealmModel.id)
        this.clientEditTimestamp = this@toRealmModel.updatedAtClient
        this.serverEditTimestamp = this@toRealmModel.updatedAtServer
        this.deletionTimestamp = this@toRealmModel.deletedAt
        this.contactsIds = this@toRealmModel.contactsIds.map { ObjectId(it) }.toRealmList()
        this.description = this@toRealmModel.description
        this.timestamp = Instant.fromEpochSeconds(this@toRealmModel.timestamp)
    }
}

fun Meeting.toDto(): MeetingDto = MeetingDto(
    id = _id.toHexString(),
    updatedAtClient = this.clientEditTimestamp,
    updatedAtServer = this.serverEditTimestamp,
    deletedAt = this.deletionTimestamp,
    timestamp = timestamp.epochSeconds,
    status = meetingStatusKotlin.title,
    description = description,
    contactsIds = contactsIds.map { it.toHexString() }
)

fun Meeting.toModelMetadata(): ModelMetadata = ModelMetadata(
    id = this@toModelMetadata._id.toString(),
    clientEditTimestamp = this@toModelMetadata.clientEditTimestamp,
    serverEditTimestamp = this@toModelMetadata.serverEditTimestamp
)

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
