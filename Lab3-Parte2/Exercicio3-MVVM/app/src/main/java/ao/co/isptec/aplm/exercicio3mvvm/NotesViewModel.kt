
package ao.co.isptec.aplm.exercicio3mvvm

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NotesViewModel : ViewModel() {

    private val repository = NoteRepository()

    // Lista de notas disponibilizada à interface
    val notes: StateFlow<List<Note>> = repository.notes

    // Estado do campo de título
    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    // Estado do campo de conteúdo
    private val _content = MutableStateFlow("")
    val content: StateFlow<String> = _content.asStateFlow()

    // Actualizar o título
    fun updateTitle(newTitle: String) {
        _title.value = newTitle
    }

    // Actualizar o conteúdo
    fun updateContent(newContent: String) {
        _content.value = newContent
    }

    // Guardar uma nova nota
    fun saveNote() {
        val currentTitle = _title.value.trim()
        val currentContent = _content.value.trim()

        if (currentTitle.isBlank() || currentContent.isBlank()) {
            return
        }

        repository.addNote(
            title = currentTitle,
            content = currentContent
        )

        clearFields()
    }

    // Actualizar uma nota existente
    fun editNote(
        noteId: Int,
        title: String,
        content: String
    ) {
        if (title.isBlank() || content.isBlank()) {
            return
        }

        repository.updateNote(
            noteId = noteId,
            title = title.trim(),
            content = content.trim()
        )
    }

    // Eliminar uma nota
    fun deleteNote(noteId: Int) {
        repository.deleteNote(noteId)
    }

    // Limpar os campos
    private fun clearFields() {
        _title.value = ""
        _content.value = ""
    }
}
