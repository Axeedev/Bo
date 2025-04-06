package dev.magus.database.model

enum class MeetingStatus(val title: String) {
    OVER(title = "Встреча закончилась"),
    PLANNED(title = "Запланировано"),
    IN_PROCESS(title = "Сейчас")
}