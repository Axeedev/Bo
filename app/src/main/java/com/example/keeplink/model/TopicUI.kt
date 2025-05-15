package com.example.keeplink.model

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf

class TopicUI(
) {
    var description : MutableState<String?> = mutableStateOf(null)
    var name : MutableState<String?> = mutableStateOf(null)
    var answer: MutableState<String?> = mutableStateOf(null)
    var isGenerated: MutableState<Boolean> = mutableStateOf(false)

    override fun toString(): String {
        return "TopicUI{name:${name.value}, description:${description.value}, answer:${answer.value}}"
    }
}