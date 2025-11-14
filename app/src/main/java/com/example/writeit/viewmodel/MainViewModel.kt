package com.example.writeit.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.writeit.model.data.Note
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
import java.security.SecureRandom
import kotlin.random.Random

data class MainViewModelState(
    val currentNote: Note? = null,
    val editingNote: Note? = null,
    val availableNotes: List<Note> = listOf(),
    val onSaveZip: (CharArray) -> Unit = {},
    val onOpenZip: (CharArray) -> Unit = {}
)

class MainViewModel: ViewModel() {
    private val _enteredState = MutableStateFlow(false)
    val enteredState = _enteredState.asStateFlow()
    var cipheredStatus = false

    private val _uiState = MutableStateFlow(MainViewModelState())
    val uiState = _uiState.asStateFlow()

    private val backgroundCoroutineScope = CoroutineScope(Dispatchers.IO)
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
                        if(file.name == "profileInstalled") return@forEach
                        val noteObject = Note.getDecryptedNote(Json.decodeFromString<Note>(file.readText()))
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
                            cipheredAvailableNotes.add(Note.getEncryptedNote(it))
                        }
                        updateUiState { itState ->
                            itState.copy(
                                currentNote = itState.currentNote?.let { itNote -> Note.getEncryptedNote(itNote) },
                                editingNote = itState.editingNote?.let { itNote -> Note.getEncryptedNote(itNote) },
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
                            decipheredAvailableNotes.add(Note.getDecryptedNote(it))
                        }
                        updateUiState { itState ->
                            itState.copy(
                                currentNote = itState.currentNote?.let { itNote -> Note.getDecryptedNote(itNote) },
                                editingNote = itState.editingNote?.let { itNote -> Note.getDecryptedNote(itNote) },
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

    fun deleteNote(context: Context) {
        backgroundCoroutineScope.launch {
            mutex.withLock {
                runCatching {
                    val note = _uiState.value.editingNote
                    if(note == null) return@runCatching
                    File(context.filesDir, note.fileName).delete()
                    updateUiState { itState ->
                        itState.copy(availableNotes = itState.availableNotes.toMutableList().apply { removeIf { it.fileName == note.fileName } }.toList())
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
                    val randomFileName = ByteArray(32)
                    SecureRandom.getInstanceStrong().nextBytes(randomFileName)
                    while(File("${randomFileName.toHexString()}.json").exists()) {
                        SecureRandom.getInstanceStrong().nextBytes(randomFileName)
                    }
                    val withFileNote = Note.getEncryptedNote(note.copy(fileName = note.fileName.ifEmpty { "${randomFileName.toHexString()}.json" }))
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
}