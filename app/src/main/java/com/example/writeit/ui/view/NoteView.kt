package com.example.writeit.ui.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.writeit.model.data.Note
import com.example.writeit.viewmodel.MainViewModel

private enum class AlertDialogState {
    NONE,
    CANCEL,
    SAVE
}

@Composable
fun NoteView(
    mainViewModel: MainViewModel,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val uiState = mainViewModel.uiState.collectAsStateWithLifecycle().value
    val currentNote = uiState.currentNote

    val editingTitle = uiState.editingTitle
    val editingContent = uiState.editingContent
    var alertDialogState by remember { mutableStateOf(AlertDialogState.NONE) }

    BackHandler { onBack() }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        bottomBar = {
            Row (
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Button(
                    onClick = {
                        /*if((currentNote?.title ?: "") == editingTitle && (currentNote?.content ?: "") == editingContent) {
                            onBack()
                        } else {
                            alertDialogState = AlertDialogState.CANCEL
                        }*/
                        onBack()
                    }
                ) { Text("Cancel") }
                Button(
                    onClick = {
                        /*if(editingTitle.isNotEmpty()) {
                            if((currentNote?.title ?: "") == editingTitle && (currentNote?.content ?: "") == editingContent) {
                                onBack()
                            } else {
                                alertDialogState = AlertDialogState.SAVE
                            }
                        }*/
                        mainViewModel.saveCurrentNoteAsFile(context, currentNote?.copy(title = editingTitle, content = editingContent))
                        onCancel()
                    }
                ) { Text("Save") }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = editingTitle,
                onValueChange = {
                    mainViewModel.updateUiState { itState -> itState.copy(editingTitle = it) }
                },
                maxLines = 1,
                placeholder = {
                    Text("Note title")
                }
            )
            Spacer(modifier = Modifier.padding(vertical = 16.dp))
            TextField(
                modifier = Modifier
                    .fillMaxSize(),
                value = editingContent,
                onValueChange = {
                    mainViewModel.updateUiState { itState -> itState.copy(editingContent = it) }
                },
                maxLines = 1,
                placeholder = {
                    Text("Note content")
                }
            )
        }
    }

    /*if(alertDialogState != AlertDialogState.NONE) {
        AlertDialog(
            onDismissRequest = {
                alertDialogState = AlertDialogState.NONE
            },
            title = {
                Text(
                    text = if(alertDialogState == AlertDialogState.SAVE) "Sure to save?" else "Changes not saved"
                )
            },
            text = {
                Text(
                    text = if(alertDialogState == AlertDialogState.SAVE) "Are you sure you want to save your changes?" else "Are you sure you want to discard this changes?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if(alertDialogState == AlertDialogState.SAVE) {
                            mainViewModel.saveCurrentNoteAsFile(context)
                        } else onCancel()
                    }
                ) { Text("Accept") }
            },
            dismissButton = {
                Button(
                    onClick = {
                        alertDialogState = AlertDialogState.NONE
                    }
                ) { Text("Cancel") }
            }
        )
    }*/
}