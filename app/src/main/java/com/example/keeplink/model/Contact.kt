package com.example.keeplink.model

data class Contact(
    val photoPath: String = "@drawable/ic_person_light",
    val name: String,
    val surname: String? = null,
    val patronymic: String? = null,
    val birthDay: Pair<Int, Int>? = null,
    val birthYear: Int? = null,
    val meetingGoal: String? = null,
    val otherNotes: String? = null,
)
