package com.example.keeplink.util

import com.example.keeplink.model.ContactUI
import dev.magus.database.model.Contact

fun convertContactToAlias(contact: ContactUI?): String {
    return when {
        contact == null -> "Неизвестный контакт"
        !contact.name.isNullOrBlank() && !contact.surname.isNullOrBlank() -> "${contact.name} ${contact.surname}"
        contact.name.isNullOrBlank() && contact.surname.isNullOrBlank() -> "Неизвестный контакт"
        contact.name.isNullOrBlank() && !contact.surname.isNullOrBlank() -> contact.surname ?: "Неизвестный контакт"
        !contact.name.isNullOrBlank() && contact.surname.isNullOrBlank() -> contact.name ?: "Неизвестный контакт"
        else -> "Неизвестный контакт"
    }
}
