package com.example.todoapp.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TodoRepository(private val todoDao: TodoDao) {
    suspend fun insertTodo(todo: TodoEntity): Long {
        return todoDao.insert(todo)
    }

    suspend fun updateTodo(todo: TodoEntity) {
        todoDao.update(todo)
    }

    suspend fun deleteTodo(todo: TodoEntity) {
        todoDao.delete(todo)
    }

    suspend fun getPendingTodos(): List<TodoEntity> {
        return todoDao.getPendingTodos()
    }

    suspend fun getCompletedTodos(): List<TodoEntity> {
        return todoDao.getCompletedTodos()
    }

    suspend fun toggleTodoCompletion(todo: TodoEntity) {
        val updatedTodo = todo.copy(
            completed = !todo.completed,
            updated_at = System.currentTimeMillis(),
            completed_at = if (!todo.completed) System.currentTimeMillis() else null
        )
        todoDao.update(updatedTodo)
    }
}
