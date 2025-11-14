package com.example.writeit.ui.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.writeit.R
import com.example.writeit.model.data.Note
import com.example.writeit.viewmodel.MainViewModel
import kotlin.math.min

@Composable
fun MainView(
    mainViewModel: MainViewModel,
    onClickNote: () -> Unit,
    onNewNote: () -> Unit
) {
    val context = LocalContext.current

    val uiState = mainViewModel.uiState.collectAsStateWithLifecycle().value
    val notesList = uiState.availableNotes

    var showAlertDialogDelete by rememberSaveable { mutableStateOf(false) }
    var showAlertDialogExport by rememberSaveable { mutableStateOf(false) }

    var zipPassword by remember { mutableStateOf("") }

    LaunchedEffect(null) {
        mainViewModel.updateMessagesList(context)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(6.dp),
        floatingActionButton = {
            Column(
                modifier = Modifier
                    .padding(10.dp)
            ) {
                Button(
                    modifier = Modifier
                        .size(48.dp),
                    onClick = {
                        onNewNote()
                    },
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors().copy(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Image(
                        modifier = Modifier
                            .size(42.dp),
                        painter = painterResource(R.drawable.plus_svgrepo_com),
                        contentDescription = null,
                        contentScale = ContentScale.Inside,
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
                    )
                }
                Spacer(modifier = Modifier.padding(vertical = 6.dp))
                Button(
                    modifier = Modifier
                        .size(48.dp),
                    onClick = {
                        showAlertDialogExport = true
                    },
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors().copy(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Image(
                        modifier = Modifier
                            .size(42.dp),
                        painter = painterResource(R.drawable.archive_svgrepo_com),
                        contentDescription = null,
                        contentScale = ContentScale.Inside,
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        },
        topBar = {

        }
    ) { innerPadding ->
        LazyVerticalGrid(
            modifier = Modifier
                .padding(innerPadding),
            columns = GridCells.Fixed(2)
        ) {
            itemsIndexed(notesList) { index, item ->
                Card(
                    modifier = Modifier
                        .padding(10.dp)
                        .fillMaxWidth()
                        .height(200.dp),
                    onClick = {
                        mainViewModel.updateUiState { itState ->
                            itState.copy(
                                currentNote = item,
                                editingNote = item
                            )
                        }
                        onClickNote()
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row (
                            modifier = Modifier
                                .weight(0.3f)
                                .fillMaxWidth()
                                .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                modifier = Modifier
                                    .weight(0.8f),
                                text = item.title
                            )
                            Box(
                                modifier = Modifier
                                    .weight(0.2f)
                                    .fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Button(
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .size(28.dp),
                                    contentPadding = PaddingValues(2.dp),
                                    onClick = {
                                        mainViewModel.updateUiState { itState ->
                                            itState.copy(editingNote = item)
                                        }
                                        showAlertDialogDelete = true
                                    }
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.times_svgrepo_com),
                                        contentDescription = null,
                                        contentScale = ContentScale.FillBounds,
                                        colorFilter = ColorFilter.tint(Color.White)
                                    )
                                }
                            }

                        }
                        HorizontalDivider(modifier = Modifier.padding(bottom = 4.dp))
                        Text(
                            modifier = Modifier
                                .weight(0.70f)
                                .fillMaxWidth()
                                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                            text = item.content.substring(0, min(item.content.length, 100))
                        )
                    }
                }
            }
        }
    }

    if(showAlertDialogDelete) {
        AlertDialog(
            onDismissRequest = {
                showAlertDialogDelete = false
            },
            title = {
                Text(
                    text = "Delete note"
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete this note?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAlertDialogDelete = false
                        mainViewModel.deleteNote(context)
                    }
                ) { Text("Accept") }
            },
            dismissButton = {
                Button(
                    onClick = {
                        showAlertDialogDelete = false
                    }
                ) { Text("Cancel") }
            }
        )
    } else if(showAlertDialogExport) {
        AlertDialog(
            onDismissRequest = {
                showAlertDialogExport = false
                zipPassword = ""
            },
            title = {
                Text(
                    text = "Import/Export ciphered zip"
                )
            },
            text = {
                TextField(
                    value = zipPassword,
                    onValueChange = {
                        zipPassword = it
                    },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAlertDialogExport = false
                        val password = zipPassword
                        zipPassword = ""
                        uiState.onSaveZip(password.toCharArray())
                    }
                ) { Text("Export") }
            },
            dismissButton = {
                Button(
                    onClick = {
                        showAlertDialogExport = false
                        val password = zipPassword
                        zipPassword = ""
                        uiState.onOpenZip(password.toCharArray())
                    }
                ) { Text("Import") }
            }
        )
    }
}