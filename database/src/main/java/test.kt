//import io.realm.DynamicRealm
//import io.realm.kotlin.migration.RealmMigration
//
//class RealmMigrationImpl : io.realm.RealmMigration{
//    override fun migrate(realm: DynamicRealm, oldVersion: Long, newVersion: Long) {
//        val schema = realm.schema
//
//        if (oldVersion == 0L) {
//            val dateSchema = schema.get("Date")
//            dateSchema?.let {
//                it.removeField("date")
//                it.addField("date", Int::class.javaPrimitiveType!!)
//            }
//
//            val snSchema = schema.get("SocialNetwork")
//            snSchema?.removeField("socialNetworkTypeRealm")
//            snSchema?.addField("socialNetworkType", String::class.java)
//
//            val topicSchema = schema.get("Topic")
//            topicSchema?.addField("answer", String::class.java)
//
//        }
//    }
//}