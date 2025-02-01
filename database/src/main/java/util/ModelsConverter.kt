package util

//import dev.magus.database.model.Contact
//import dev.magus.database.model.Date
//import dev.magus.database.model.Email
//import dev.magus.database.model.PhoneNumber
//import dev.magus.database.model.PlaceOfMeeting
//import dev.magus.database.model.Profession
//import dev.magus.database.model.SocialNetwork
//import dev.magus.database.model.SocialNetworkType
//import dev.magus.database.model.Tag
//import di.DatabaseModule
//
//fun Contact.toUiModel(): com.example.keeplink.model.Contact {
//    return com.example.keeplink.model.Contact(
//        name = this.name,
//        surname = this.surname,
//        patronymic = this.patronymic,
//        photoPath = this.photoPath,
//        placeOfMeeting = this.placeOfMeeting?.toUiModel(),
//        tags = DatabaseModule.provideRealm().copyFromRealm(tags).map { it.toUiModel() },
//        numbers = DatabaseModule.provideRealm().copyFromRealm(numbers).map { it.toUiModel() },
//        dates = DatabaseModule.provideRealm().copyFromRealm(dates).map { it.toUiModel() },
//        socialNetworks = DatabaseModule.provideRealm().copyFromRealm(socialNetworks).map { it.toUiModel() },
//        professions = DatabaseModule.provideRealm().copyFromRealm(professions).map { it.toUiModel() },
//        emails = DatabaseModule.provideRealm().copyFromRealm(emails).map { it.toUiModel() },
//        appearance = this.appearance,
//        contextOfMeeting = this.contextOfMeeting,
//        city = this.city,
//        street = this.street,
//        building = this.building,
//        flat = this.flat,
//        otherNotes = this.otherNotes,
//        site = this.site
//    )
//}
//
//fun PlaceOfMeeting.toUiModel(): com.example.keeplink.model.PlaceOfMeeting {
//    return com.example.keeplink.model.PlaceOfMeeting(
//        name = this.name
//    )
//}
//
//fun Tag.toUiModel(): com.example.keeplink.model.Tag {
//    return com.example.keeplink.model.Tag(
//        name = this.name
//    )
//}
//
//fun PhoneNumber.toUiModel(): com.example.keeplink.model.PhoneNumber {
//    return com.example.keeplink.model.PhoneNumber(
//        type = this.type,
//        number = this.number
//    )
//}
//
//fun Date.toUiModel(): com.example.keeplink.model.Date {
//    return com.example.keeplink.model.Date(
//        type = this.type,
//        date = this.date
//    )
//}
//
//fun SocialNetwork.toUiModel(): com.example.keeplink.model.SocialNetwork {
//    return com.example.keeplink.model.SocialNetwork(
//        link = this.link,
//        socialNetworkTypeKotlin = this.socialNetworkTypeKotlin.toUiModel()
//    )
//}
//
//fun SocialNetworkType.toUiModel(): com.example.keeplink.model.SocialNetworkType {
//    return com.example.keeplink.model.SocialNetworkType.valueOf(this.name)
//}
//
//fun Profession.toUiModel(): com.example.keeplink.model.Profession {
//    return com.example.keeplink.model.Profession(
//        profession = this.profession,
//        workplace = this.workplace,
//        position = this.position
//    )
//}
//
//fun Email.toUiModel(): com.example.keeplink.model.Email {
//    return com.example.keeplink.model.Email(
//        email = this.email
//    )
//}
