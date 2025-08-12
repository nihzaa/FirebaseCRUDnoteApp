package com.example.firebasecrudnoteapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.firebasecrudnoteapp.data.NotesRepository
import com.example.firebasecrudnoteapp.model.Note
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    repository: NotesRepository,
    noteId: String,
    onSaved: () -> Unit,
    onDeleted: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isNew = noteId == "new"

    LaunchedEffect(noteId) {
        if (!isNew) {
            val note = repository.getNoteById(noteId)
            note?.let {
                title = it.title
                content = it.content
            }
        } else {
            title = ""
            content = ""
        }
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text(if (isNew) "New Note" else "Edit Note") })
    }, floatingActionButton = {
        Row {
            if (!isNew) {
                FloatingActionButton(onClick = {
                    scope.launch {
                        repository.deleteNote(noteId)
                        onDeleted()
                    }
                }) { Text("Del") }
                Spacer(modifier = Modifier.width(8.dp))
            }
            FloatingActionButton(onClick = {
                scope.launch {
                    val note = Note(
                        id = if (isNew) "" else noteId,
                        title = title,
                        content = content,
                        timestamp = System.currentTimeMillis()
                    )
                    if (isNew) repository.addNote(note) else repository.updateNote(note)
                    onSaved()
                }
            }) { Text("Save") }
        }
    }) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Content") }, modifier = Modifier.fillMaxWidth(), maxLines = 10)
        }
    }
}