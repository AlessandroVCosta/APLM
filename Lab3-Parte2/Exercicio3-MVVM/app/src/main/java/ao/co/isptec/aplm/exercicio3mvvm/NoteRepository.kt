
package ao.co.isptec.aplm.exercicio3mvvm

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NoteRepository {

    private val _notes = MutableStateFlow<List<Note>>(emptyList())

    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    private var nextId = 1

    fun addNote(title: String, content: String) {
        val newNote = Note(
            id = nextId++,
            title = title,
            content = content
        )

        _notes.value = _notes.value + newNote
    }

    fun deleteNote(noteId: Int) {
        _notes.value = _notes.value.filter { it.id != noteId }
    }

    fun updateNote(
        noteId: Int,
        title: String,
        content: String
    ) {
        _notes.value = _notes.value.map { note ->
            if (note.id == noteId) {
                note.copy(
                    title = title,
                    content = content
                )
            } else {
                note
            }
        }
    }
}
