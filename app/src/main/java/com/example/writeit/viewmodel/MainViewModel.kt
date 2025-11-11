package com.example.writeit.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.writeit.model.data.Note
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import kotlin.random.Random

data class MainViewModelState(
    val currentNote: Note? = null,
    val availableNotes: List<Note> = listOf()
)

class MainViewModel: ViewModel() {
    private val _enteredState = MutableStateFlow(false)
    val enteredState = _enteredState.asStateFlow()

    private val _uiState = MutableStateFlow(MainViewModelState())
    val uiState = _uiState.asStateFlow()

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
        viewModelScope.launch {
            context.filesDir.listFiles()?.forEach { file ->
                runCatching {
                    val noteObject = Json.decodeFromString<Note>(file.readText())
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

    fun saveCurrentNoteAsFile(context: Context, note: Note) {
        viewModelScope.launch {
            runCatching {
                val withFileNote = note.copy(fileName = note.fileName.ifEmpty { "${Random.nextBytes(16).toHexString()}.txt" })
                val noteData = Json.encodeToString(withFileNote)
                println("Node data: $noteData")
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