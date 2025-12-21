package com.example.todoapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.TodoEntity
import com.example.todoapp.data.TodoRepository
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(
    repository: TodoRepository,
    refreshKey: Int = 0,
    onShowAddEditSheet: (TodoEntity?) -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var pendingTodos by remember { mutableStateOf<List<TodoEntity>>(emptyList()) }
    var completedTodos by remember { mutableStateOf<List<TodoEntity>>(emptyList()) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun loadTodos() {
        scope.launch {
            try {
                pendingTodos = repository.getPendingTodos()
                completedTodos = repository.getCompletedTodos()
            } catch (e: Exception) {
                showToast("Error loading todos: ${e.message}")
            }
        }
    }

    LaunchedEffect(refreshKey) {
        loadTodos()
    }

    fun toggleTodoCompletion(todo: TodoEntity) {
        scope.launch {
            try {
                val wasCompleted = todo.completed
                repository.toggleTodoCompletion(todo)
                showToast("Todo moved to ${if (wasCompleted) "pending" else "completed"}")
                loadTodos()
            } catch (e: Exception) {
                showToast("Error updating todo: ${e.message}")
            }
        }
    }

    fun deleteTodo(todo: TodoEntity) {
        scope.launch {
            try {
                repository.deleteTodo(todo)
                showToast("Todo deleted successfully")
                loadTodos()
            } catch (e: Exception) {
                showToast("Error deleting todo: ${e.message}")
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Todos") },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onShowAddEditSheet(null) },
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Todo"
                )
            }
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Pending") }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Completed") }
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTabIndex) {
                     0 -> {
                        TodoList(
                            todos = pendingTodos,
                            onTodoClick = { onShowAddEditSheet(it) },
                            onCheckboxClick = { toggleTodoCompletion(it) },
                            onDeleteClick = { deleteTodo(it) },
                            isCompleted = false
                        )
                    }
                    1 -> {
                        TodoList(
                            todos = completedTodos,
                            onTodoClick = { onShowAddEditSheet(it) },
                            onCheckboxClick = { toggleTodoCompletion(it) },
                            onDeleteClick = { deleteTodo(it) },
                            isCompleted = true
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
fun TodoList(
    todos: List<TodoEntity>,
    onTodoClick: (TodoEntity) -> Unit,
    onCheckboxClick: (TodoEntity) -> Unit,
    onDeleteClick: (TodoEntity) -> Unit,
    isCompleted: Boolean
) {
    if (todos.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isCompleted) "No completed todos" else "No pending todos",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(todos) { todo ->
                TodoItem(
                    todo = todo,
                    isCompleted = isCompleted,
                    onTodoClick = { onTodoClick(todo) },
                    onCheckboxClick = { onCheckboxClick(todo) },
                    onDeleteClick = { onDeleteClick(todo) }
                )
            }
        }
    }
}

@Composable
fun TodoItem(
    todo: TodoEntity,
    isCompleted: Boolean,
    onTodoClick: () -> Unit,
    onCheckboxClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTodoClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = todo.title,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (isCompleted) TextDecoration.LineThrough else null,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.size(8.dp))
            // Tick/RotateLeft icon button - green when pending, black when completed
            IconButton(
                onClick = { onCheckboxClick() },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.AutoMirrored.Outlined.ArrowBack else Icons.Default.Check,
                    contentDescription = if (isCompleted) "Undo completion" else "Mark as complete",
                    modifier = Modifier.size(24.dp),
                    tint = if (isCompleted) Color.Black else Color(0xFF4CAF50) // Black when completed, green when pending
                )
            }
            // Delete icon button - only show for pending todos
            if (!isCompleted) {
                IconButton(
                    onClick = { onDeleteClick() },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f) // Muted color
                    )
                }
            }
        }
    }
}

