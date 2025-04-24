package dev.magus.database.model

import io.realm.kotlin.types.EmbeddedRealmObject

class Profession(

) : EmbeddedRealmObject {
    var profession: String? = null
    var workplace: String? = null
    var position: String? = null
}
class ProfessionDto(

) {
    var profession: String? = null
    var workplace: String? = null
    var position: String? = null
}