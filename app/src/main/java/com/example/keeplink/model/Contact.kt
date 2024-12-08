package com.example.keeplink.model

data class Contact(
    val photoPath: String,
    val name: String,
    val surname: String,
    val patronymic: String,
    val birthDay: Pair<Int, Int>,
    val birthYear: Int,
    val meetingGoal: String,
    val otherNotes: String,
)
