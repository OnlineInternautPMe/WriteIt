package com.example.writeit.model.data

import kotlinx.serialization.Serializable

@Serializable
data class Note(
    val fileName: String,
    val title: String,
    val content: String,
    val isCiphered: Boolean
)