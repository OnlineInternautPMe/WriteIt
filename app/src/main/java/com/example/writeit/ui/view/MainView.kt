package com.example.writeit.ui.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.writeit.R
import com.example.writeit.model.data.Note

@Composable
fun MainView(
    onBack: () -> Unit,
    onClickNote: (Note) -> Unit,
    onNewNote: () -> Unit
) {
    BackHandler { onBack() }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(6.dp),
        floatingActionButton = {
            Button(
                modifier = Modifier
                    .padding(30.dp)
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
        },
        topBar = {

        }
    ) { innerPadding ->
        LazyVerticalGrid(
            modifier = Modifier
                .padding(innerPadding),
            columns = GridCells.Fixed(2)
        ) {
            itemsIndexed((1..10).map {
                Note("", "Tema $it", "Contenido")
            }) { index, item ->
                Card(
                    modifier = Modifier
                        .padding(10.dp)
                        .fillMaxWidth()
                        .height(200.dp),
                    onClick = {
                        onClickNote(item)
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
                            text = item.content
                        )
                    }
                }
            }
        }
    }
}