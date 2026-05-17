package com.viwa.mobile.data.repository

import com.viwa.mobile.data.local.AppDatabase
import com.viwa.mobile.data.local.entity.TodoEntity
import kotlinx.coroutines.flow.Flow

class TodoRepository(private val database: AppDatabase) {
    private val dao = database.todoDao()

    fun getAllTodos(): Flow<List<TodoEntity>> = dao.getAllTodos()

    fun getActiveTodos(limit: Int = 5): Flow<List<TodoEntity>> = dao.getActiveTodos(limit)

    suspend fun getById(id: Long): TodoEntity? = dao.getById(id)

    suspend fun insert(todo: TodoEntity): Long = dao.insert(todo)

    suspend fun update(todo: TodoEntity) = dao.update(todo)

    suspend fun toggleComplete(id: Long) {
        val todo = dao.getById(id) ?: return
        dao.update(
            todo.copy(
                isCompleted = !todo.isCompleted,
                completedAt = if (!todo.isCompleted) System.currentTimeMillis() else null
            )
        )
    }

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun count(): Int = dao.count()

    suspend fun completedCount(): Int = dao.completedCount()
}
