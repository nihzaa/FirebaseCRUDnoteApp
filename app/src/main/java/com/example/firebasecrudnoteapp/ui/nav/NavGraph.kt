package com.example.firebasecrudnoteapp.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.firebasecrudnoteapp.ui.screens.NoteEditorScreen
import com.example.firebasecrudnoteapp.ui.screens.NoteListScreen

object Destinations {
    const val LIST = "list"
    const val EDIT = "edit" // optional param: id
}

@Composable
fun AppNavGraph(repositoryProvider: () -> com.example.firebasecrudnoteapp.data.NotesRepository) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Destinations.LIST) {
        composable(Destinations.LIST) {
            NoteListScreen(
                repository = repositoryProvider(),
                onAdd = { navController.navigate("${Destinations.EDIT}/new") },
                onEdit = { id -> navController.navigate("${Destinations.EDIT}/$id") }
            )
        }
        composable("${Destinations.EDIT}/{noteId}") { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId") ?: "new"
            NoteEditorScreen(
                repository = repositoryProvider(),
                noteId = noteId,
                onSaved = { navController.popBackStack() },
                onDeleted = { navController.popBackStack() }
            )
        }
    }
}