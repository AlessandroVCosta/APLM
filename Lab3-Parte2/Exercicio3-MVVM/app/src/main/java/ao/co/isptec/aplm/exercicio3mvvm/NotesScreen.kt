
package ao.co.isptec.aplm.exercicio3mvvm

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun NotesScreen(
    notesViewModel: NotesViewModel = viewModel()
) {
    // Observar os estados disponibilizados pelo ViewModel
    val notes by notesViewModel.notes.collectAsStateWithLifecycle()
    val title by notesViewModel.title.collectAsStateWithLifecycle()
    val content by notesViewModel.content.collectAsStateWithLifecycle()

    // Identifica se estamos a criar ou editar uma nota
    var editingNoteId by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Minhas Notas",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        NoteInput(
            title = title,
            content = content,
            isEditing = editingNoteId != null,
            onTitleChange = {
                notesViewModel.updateTitle(it)
            },
            onContentChange = {
                notesViewModel.updateContent(it)
            },
            onSave = {
                val currentEditingId = editingNoteId

                if (currentEditingId == null) {
                    notesViewModel.saveNote()
                } else {
                    notesViewModel.editNote(
                        noteId = currentEditingId,
                        title = title,
                        content = content
                    )

                    notesViewModel.updateTitle("")
                    notesViewModel.updateContent("")
                    editingNoteId = null
                }
            },
            onCancel = {
                notesViewModel.updateTitle("")
                notesViewModel.updateContent("")
                editingNoteId = null
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Notas guardadas (${notes.size})",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (notes.isEmpty()) {
            Text(
                text = "Ainda não existem notas. Cria a tua primeira nota!"
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = notes,
                    key = { it.id }
                ) { note ->
                    NoteItem(
                        note = note,
                        onEdit = {
                            editingNoteId = note.id
                            notesViewModel.updateTitle(note.title)
                            notesViewModel.updateContent(note.content)
                        },
                        onDelete = {
                            notesViewModel.deleteNote(note.id)

                            if (editingNoteId == note.id) {
                                notesViewModel.updateTitle("")
                                notesViewModel.updateContent("")
                                editingNoteId = null
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun NoteInput(
    title: String,
    content: String,
    isEditing: Boolean,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("Título da nota") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = content,
            onValueChange = onContentChange,
            label = { Text("Conteúdo da nota") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onSave,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (isEditing) "Actualizar" else "Guardar nota")
            }

            if (isEditing) {
                OutlinedButton(
                    onClick = onCancel
                ) {
                    Text("Cancelar")
                }
            }
        }
    }
}

@Composable
fun NoteItem(
    note: Note,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(onClick = onEdit) {
                    Text("Editar")
                }

                TextButton(onClick = onDelete) {
                    Text("Eliminar")
                }
            }
        }
    }
}
