package dev.magus.database.model

import io.realm.kotlin.types.EmbeddedRealmObject
import io.realm.kotlin.types.annotations.Ignore

class SocialNetwork(

) : EmbeddedRealmObject {
    var link: String? = null
    private var socialNetworkTypeRealm: String = SocialNetworkType.TELEGRAM.name
    @Ignore
    var socialNetworkTypeKotlin: SocialNetworkType
        get() { return SocialNetworkType.valueOf(socialNetworkTypeRealm) }
        set(value) { socialNetworkTypeRealm = value.name }
}

class SocialNetworkDto{
    var link: String? = null
}
//fun SocialNetworkDto.toSocialNetwork(){
//
//}

fun SocialNetwork.toDto() = SocialNetworkDto().apply { link = this@toDto.link }