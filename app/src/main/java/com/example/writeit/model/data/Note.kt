package com.example.writeit.model.data

import kotlinx.serialization.Serializable

@Serializable
data class Note(
    val fileRoute: String,
    val title: String,
    val content: String
)