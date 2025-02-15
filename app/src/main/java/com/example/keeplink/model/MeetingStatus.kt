package com.example.keeplink.model

enum class MeetingStatus(val title: String) {

    OVER(title = "Встреча закончилась"),
    PLANNED(title = "Запланировано"),
    JUST_NOW(title = "Сейчас")
}