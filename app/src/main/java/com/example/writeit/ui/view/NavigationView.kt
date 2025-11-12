package com.example.writeit.ui.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.writeit.model.data.Note
import com.example.writeit.viewmodel.MainViewModel
import kotlinx.serialization.json.Json

enum class NavigationViews {
    MAIN,
    NOTE
}

@Composable
fun NavigationView(
    mainViewModel: MainViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NavigationViews.MAIN.name
    ) {
        composable(NavigationViews.MAIN.name) {
            MainView(
                mainViewModel,
                onClickNote = {
                    /*val noteJson = Json.encodeToString(it)
                    val route = "${NavigationViews.NOTE.name}/{note}".replace(
                        oldValue = "{note}",
                        newValue = noteJson
                    )
                    navController.navigate(route)*/
                    mainViewModel.updateUiState { itState ->
                        itState.copy(availableNotes = listOf())
                    }
                    navController.navigate(NavigationViews.NOTE.name)
                },
                onNewNote = {
                    mainViewModel.updateUiState { itState ->
                        itState.copy(currentNote = Note("", "", ""), availableNotes = listOf(), editingTitle = "", editingContent = "")
                    }
                    navController.navigate(NavigationViews.NOTE.name)
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(NavigationViews.NOTE.name) {
            NoteView(
                mainViewModel,
                onCancel = {
                    mainViewModel.updateUiState { itState ->
                        itState.copy(availableNotes = listOf(), editingTitle = "", editingContent = "")
                    }
                    navController.popBackStack()
                },
                onSave = {
                    mainViewModel.updateUiState { itState ->
                        itState.copy(availableNotes = listOf(), editingTitle = "", editingContent = "")
                    }
                    navController.popBackStack()
                },
                onBack = {
                    mainViewModel.updateUiState { itState ->
                        itState.copy(availableNotes = listOf(), editingTitle = "", editingContent = "")
                    }
                    navController.popBackStack()
                }
            )
        }
        /*composable("${NavigationViews.NOTE.name}/{note}") { navBackStackEntry ->
            navBackStackEntry.arguments?.getString("note")?.let { noteJson ->
                val note = Json.decodeFromString<Note>(noteJson)
                NoteView(
                    mainViewModel,
                    note = note,
                    onBack = { navController.popBackStack() }
                )
            }
        }*/
    }
}