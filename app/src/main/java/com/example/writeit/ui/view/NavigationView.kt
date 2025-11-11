package com.example.writeit.ui.view

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.writeit.model.data.Note
import kotlinx.serialization.json.Json

enum class NavigationViews {
    MAIN,
    NOTE
}

@Composable
fun NavigationView() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = NavigationViews.MAIN.name
    ) {
        composable(NavigationViews.MAIN.name) {
            MainView(
                onClickNote = {
                    val noteJson = Json.encodeToString(it)
                    val route = "${NavigationViews.NOTE.name}/{note}".replace(
                        oldValue = "{note}",
                        newValue = noteJson
                    )
                    navController.navigate(route)
                },
                onNewNote = {
                    navController.navigate(NavigationViews.NOTE.name)
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable("${NavigationViews.NOTE.name}/{note}") { navBackStackEntry ->
            navBackStackEntry.arguments?.getString("note")?.let { noteJson ->
                val note = Json.decodeFromString<Note>(noteJson)
                NoteView(
                    note = note,
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable(NavigationViews.NOTE.name) {
            NoteView(
                note = null,
                onBack = { navController.popBackStack() }
            )
        }
    }
}