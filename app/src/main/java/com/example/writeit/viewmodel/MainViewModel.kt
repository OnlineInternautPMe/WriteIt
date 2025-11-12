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
    val availableNotes: List<Note> = listOf(),
    val editingTitle: String = "",
    val editingContent: String = ""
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
                                availableNotes = cipheredAvailableNotes.toList(),
                                editingTitle = CipherUtil.encrypt(itState.editingTitle.toByteArray()) ?: "",
                                editingContent = CipherUtil.encrypt(itState.editingContent.toByteArray()) ?: ""
                            )
                        }
                    }.onFailure {
                        updateUiState { itState ->
                            itState.copy(
                                currentNote = null,
                                availableNotes = listOf(),
                                editingTitle = "",
                                editingContent = ""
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
                                availableNotes = decipheredAvailableNotes.toList(),
                                editingTitle = String(CipherUtil.decrypt(itState.editingTitle) ?: ByteArray(0)),
                                editingContent = String(CipherUtil.decrypt(itState.editingContent) ?: ByteArray(0))
                            )
                        }
                    }.onFailure {
                        updateUiState { itState ->
                            itState.copy(
                                currentNote = null,
                                availableNotes = listOf(),
                                editingTitle = "",
                                editingContent = ""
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
                    if (note == null) return@runCatching
                    val withFileNote = getEncryptedNote(note.copy(fileName = note.fileName.ifEmpty { "${Random.nextBytes(16).toHexString()}.txt" }))
                    val noteData = Json.encodeToString(withFileNote)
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
        return note.copy(
            title = CipherUtil.encrypt(note.title.toByteArray()) ?: "",
            content = CipherUtil.encrypt(note.content.toByteArray()) ?: ""
        )
    }

    private fun getDecryptedNote(note: Note): Note {
        return note.copy(
            title = String(CipherUtil.decrypt(note.title) ?: ByteArray(0)),
            content = String(CipherUtil.decrypt(note.content) ?: ByteArray(0))
        )
    }

}