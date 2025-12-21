package com.example.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.room.Room
import com.example.todoapp.data.AppDatabase
import com.example.todoapp.data.TodoEntity
import com.example.todoapp.data.TodoRepository
import com.example.todoapp.ui.screens.AddEditTodoSheet
import com.example.todoapp.ui.screens.TodoListScreen
import com.example.todoapp.ui.theme.TODOAppTheme

class MainActivity : ComponentActivity() {
    private lateinit var database: AppDatabase
    private lateinit var repository: TodoRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize database
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "todo_app_db"
        ).build()
        
        repository = TodoRepository(database.todoDao())
        
        enableEdgeToEdge()
        setContent {
            TODOAppTheme {
                TodoApp(repository = repository)
            }
        }
    }
}

@Composable
fun TodoApp(repository: TodoRepository) {
    var showAddEditSheet by remember { mutableStateOf(false) }
    var editingTodo by remember { mutableStateOf<TodoEntity?>(null) }
    var refreshKey by remember { mutableStateOf(0) }

    TodoListScreen(
        repository = repository,
        refreshKey = refreshKey,
        onShowAddEditSheet = { todo ->
            editingTodo = todo
            showAddEditSheet = true
        }
    )

    if (showAddEditSheet) {
        AddEditTodoSheet(
            repository = repository,
            todo = editingTodo,
            onDismiss = {
                showAddEditSheet = false
                editingTodo = null
            },
            onSuccess = {
                showAddEditSheet = false
                editingTodo = null
                refreshKey++ // Trigger refresh
            }
        )
    }
}