package com.example.writeit.ui.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.writeit.R
import com.example.writeit.viewmodel.MainViewModel
import kotlin.math.min

@Composable
fun MainView(
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
    onClickNote: () -> Unit,
    onNewNote: () -> Unit
) {
    val context = LocalContext.current

    val uiState = mainViewModel.uiState.collectAsStateWithLifecycle().value
    val notesList = uiState.availableNotes

    BackHandler { onBack() }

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
                    .padding(30.dp)
            ) {
                Button(
                    modifier = Modifier
                        .size(64.dp),
                    onClick = {
                        onNewNote()
                    },
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors().copy(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Image(
                        modifier = Modifier
                            .size(48.dp),
                        painter = painterResource(R.drawable.plus_svgrepo_com),
                        contentDescription = null,
                        contentScale = ContentScale.Inside,
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
                    )
                }
                Spacer(modifier = Modifier.padding(vertical = 12.dp))
                Button(
                    modifier = Modifier
                        .size(64.dp),
                    onClick = {
                        uiState.onSaveZip()
                    },
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors().copy(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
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
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                                .weight(0.2f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.title
                            )
                        }
                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                                .weight(0.8f),
                            text = item.content.substring(0, min(item.content.length, 100))
                        )
                    }
                }
            }
        }
    }
}