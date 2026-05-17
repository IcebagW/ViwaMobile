package com.viwa.mobile.ui.screens.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.viwa.mobile.data.local.AppDatabase
import com.viwa.mobile.data.local.entity.TodoEntity
import com.viwa.mobile.data.repository.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TodoUiState(
    val todos: List<TodoEntity> = emptyList(),
    val isAdding: Boolean = false,
    val editingId: Long? = null,
    val editTitle: String = "",
    val editNote: String = "",
    val editPriority: Int = 0,
    val editDueDate: Long? = null,
    val filterCompleted: Boolean? = null // null=全部, false=未完成, true=已完成
)

class TodoViewModel(database: AppDatabase) : ViewModel() {
    private val repository = TodoRepository(database)
    private val _uiState = MutableStateFlow(TodoUiState())
    val uiState: StateFlow<TodoUiState> = _uiState.asStateFlow()

    init {
        loadTodos()
    }

    private fun loadTodos() {
        viewModelScope.launch {
            repository.getAllTodos().collect { list ->
                _uiState.value = _uiState.value.copy(todos = list)
            }
        }
    }

    fun startAdd() {
        _uiState.value = _uiState.value.copy(
            isAdding = true,
            editingId = null,
            editTitle = "",
            editNote = "",
            editPriority = 0,
            editDueDate = null
        )
    }

    fun startEdit(todo: TodoEntity) {
        _uiState.value = _uiState.value.copy(
            isAdding = true,
            editingId = todo.id,
            editTitle = todo.title,
            editNote = todo.note ?: "",
            editPriority = todo.priority,
            editDueDate = todo.dueDate
        )
    }

    fun cancelEdit() {
        _uiState.value = _uiState.value.copy(
            isAdding = false,
            editingId = null,
            editTitle = "",
            editNote = "",
            editPriority = 0,
            editDueDate = null
        )
    }

    fun updateEditTitle(v: String) { _uiState.value = _uiState.value.copy(editTitle = v) }
    fun updateEditNote(v: String) { _uiState.value = _uiState.value.copy(editNote = v) }
    fun updateEditPriority(p: Int) { _uiState.value = _uiState.value.copy(editPriority = p) }
    fun updateEditDueDate(d: Long?) { _uiState.value = _uiState.value.copy(editDueDate = d) }

    fun saveTodo() {
        viewModelScope.launch {
            val s = _uiState.value
            if (s.editTitle.isBlank()) return@launch
            val todo = TodoEntity(
                id = s.editingId ?: 0,
                title = s.editTitle.trim(),
                note = s.editNote.trim().ifBlank { null },
                priority = s.editPriority,
                dueDate = s.editDueDate
            )
            if (s.editingId != null) {
                repository.update(todo)
            } else {
                repository.insert(todo)
            }
            cancelEdit()
        }
    }

    fun toggleComplete(todo: TodoEntity) {
        viewModelScope.launch { repository.toggleComplete(todo.id) }
    }

    fun deleteTodo(id: Long) {
        viewModelScope.launch { repository.deleteById(id) }
    }

    fun setFilter(completed: Boolean?) {
        _uiState.value = _uiState.value.copy(filterCompleted = completed)
    }

    class Factory(private val database: AppDatabase) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TodoViewModel(database) as T
        }
    }
}
