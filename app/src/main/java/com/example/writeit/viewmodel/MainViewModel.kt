package com.example.writeit.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.writeit.model.data.Note
import com.example.writeit.model.util.CipherUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import kotlin.io.encoding.Base64
import kotlin.random.Random

data class MainViewModelState(
    val currentNote: Note? = null,
    val editingNote: Note? = null,
    val availableNotes: List<Note> = listOf()
)

class MainViewModel: ViewModel() {
    private val _enteredState = MutableStateFlow(false)
    val enteredState = _enteredState.asStateFlow()
    var cipheredStatus = false

    private val _uiState = MutableStateFlow(MainViewModelState())
    val uiState = _uiState.asStateFlow()

    private val backgroundCoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val mutex = Mutex()

    fun showHideActivitySurface(show: Boolean) {
        _enteredState.value = show
    }

    fun updateUiState(update: (MainViewModelState) -> MainViewModelState) {
        _uiState.update {
            update(it)
        }
    }

    fun updateMessagesList(context: Context) {
        val currentNotesList = mutableListOf<Note>()
        backgroundCoroutineScope.launch {
            mutex.withLock {
                cipheredStatus = false
                context.filesDir.listFiles()?.forEach { file ->
                    runCatching {
                        val noteObject = getDecryptedNote(Json.decodeFromString<Note>(file.readText()))
                        currentNotesList.add(noteObject)
                    }.onFailure {
                        System.err.println("updateMessagesList - Error: ${it.message}")
                    }
                }
                updateUiState { itState ->
                    itState.copy(availableNotes = currentNotesList)
                }
            }
        }
    }

    fun cipherAllData() {
        backgroundCoroutineScope.launch {
            mutex.withLock {
                if(!cipheredStatus) {
                    cipheredStatus = true
                    runCatching {
                        val cipheredAvailableNotes = mutableListOf<Note>()
                        uiState.value.availableNotes.forEach {
                            cipheredAvailableNotes.add(getEncryptedNote(it))
                        }
                        updateUiState { itState ->
                            itState.copy(
                                currentNote = itState.currentNote?.let { itNote -> getEncryptedNote(itNote) },
                                editingNote = itState.editingNote?.let { itNote -> getEncryptedNote(itNote) },
                                availableNotes = cipheredAvailableNotes.toList(),
                            )
                        }
                    }.onFailure {
                        updateUiState { itState ->
                            itState.copy(
                                currentNote = null,
                                editingNote = null,
                                availableNotes = listOf()
                            )
                        }
                    }
                }
            }
        }
    }

    fun decipherAllData() {
        backgroundCoroutineScope.launch {
            mutex.withLock {
                if(cipheredStatus) {
                    cipheredStatus = false
                    runCatching {
                        val decipheredAvailableNotes = mutableListOf<Note>()
                        uiState.value.availableNotes.forEach {
                            decipheredAvailableNotes.add(getDecryptedNote(it))
                        }
                        updateUiState { itState ->
                            itState.copy(
                                currentNote = itState.currentNote?.let { itNote -> getDecryptedNote(itNote) },
                                editingNote = itState.editingNote?.let { itNote -> getDecryptedNote(itNote) },
                                availableNotes = decipheredAvailableNotes.toList(),
                            )
                        }
                    }.onFailure {
                        updateUiState { itState ->
                            itState.copy(
                                currentNote = null,
                                editingNote = null,
                                availableNotes = listOf()
                            )
                        }
                    }
                }
            }
        }
    }

    fun saveCurrentNoteAsFile(context: Context, note: Note?) {
        backgroundCoroutineScope.launch {
            mutex.withLock {
                runCatching {
                    if(note == null) return@runCatching
                    val withFileNote = getEncryptedNote(note.copy(fileName = note.fileName.ifEmpty { "${Random.nextBytes(16).toHexString()}.txt" }))
                    val noteData = Json.encodeToString(Note.serializer(), withFileNote)
                    FileOutputStream(File(context.filesDir, withFileNote.fileName)).apply {
                        write(noteData.toByteArray())
                        close()
                    }
                }.onFailure {
                    System.err.println("saveNoteAsFile - Error: ${it.message}")
                }
                updateUiState { itState ->
                    itState.copy(currentNote = null)
                }
            }
        }
    }

    private fun getEncryptedNote(note: Note): Note {
        return if(note.isCiphered) note else note.copy(
            title = CipherUtil.encrypt(note.title.toByteArray()) ?: "",
            content = CipherUtil.encrypt(note.content.toByteArray()) ?: "",
            isCiphered = true
        )
    }

    private fun getDecryptedNote(note: Note): Note {
        return if(!note.isCiphered) note else note.copy(
            title = String(CipherUtil.decrypt(note.title) ?: ByteArray(0)),
            content = String(CipherUtil.decrypt(note.content) ?: ByteArray(0)),
            isCiphered = false
        )
    }

}