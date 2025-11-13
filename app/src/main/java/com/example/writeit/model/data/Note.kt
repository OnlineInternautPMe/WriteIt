package com.example.writeit.model.data

import com.example.writeit.model.util.CipherUtil
import kotlinx.serialization.Serializable

@Serializable
data class Note(
    val fileName: String,
    val title: String,
    val content: String,
    val isCiphered: Boolean
) {
    companion object {
        fun getEncryptedNote(note: Note): Note {
            return if(note.isCiphered) note else note.copy(
                title = CipherUtil.encrypt(note.title.toByteArray()) ?: "",
                content = CipherUtil.encrypt(note.content.toByteArray()) ?: "",
                isCiphered = true
            )
        }

        fun getDecryptedNote(note: Note): Note {
            return if(!note.isCiphered) note else note.copy(
                title = String(CipherUtil.decrypt(note.title) ?: ByteArray(0)),
                content = String(CipherUtil.decrypt(note.content) ?: ByteArray(0)),
                isCiphered = false
            )
        }
    }
}