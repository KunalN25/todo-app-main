package com.example.todoapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.TodoEntity
import com.example.todoapp.data.TodoRepository
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close

@Composable
fun AddEditTodoSheet(
    repository: TodoRepository,
    todo: TodoEntity?,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    var titleText by remember { mutableStateOf(todo?.title ?: "") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    val maxLength = 50
    val isError = titleText.length > maxLength
    val errorMessage = if (isError) "Maximum 50 characters allowed" else null

    LaunchedEffect(todo) {
        titleText = todo?.title ?: ""
    }

    fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (todo == null) "Add Todo" else "Edit Todo",
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close"
                    )
                }
            }

            OutlinedTextField(
                value = titleText,
                onValueChange = { 
                    if (it.length <= maxLength) {
                        titleText = it
                    }
                },
                label = { Text("Todo Title") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 1,
                maxLines = 10,
                isError = isError,
                supportingText = {
                    if (isError) {
                        Text(
                            text = errorMessage ?: "",
                            color = androidx.compose.material3.MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text("${titleText.length}/$maxLength")
                    }
                },
                colors = TextFieldDefaults.colors(
                    errorIndicatorColor = androidx.compose.material3.MaterialTheme.colorScheme.error,
                    errorLabelColor = androidx.compose.material3.MaterialTheme.colorScheme.error,
                    errorSupportingTextColor = androidx.compose.material3.MaterialTheme.colorScheme.error
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = {
                    if (titleText.isBlank()) {
                        showToast("Title cannot be empty")
                        return@Button
                    }

                    if (isError) {
                        showToast("Title cannot exceed 50 characters")
                        return@Button
                    }

                    scope.launch {
                        try {
                            if (todo == null) {
                                // Add new todo
                                val newTodo = TodoEntity(
                                    title = titleText.trim(),
                                    description = null,
                                    completed = false,
                                    created_at = System.currentTimeMillis(),
                                    updated_at = System.currentTimeMillis(),
                                    completed_at = null
                                )
                                repository.insertTodo(newTodo)
                                showToast("Todo created successfully")
                            } else {
                                // Update existing todo
                                val updatedTodo = todo.copy(
                                    title = titleText.trim(),
                                    updated_at = System.currentTimeMillis()
                                )
                                repository.updateTodo(updatedTodo)
                                showToast("Todo updated successfully")
                            }
                            onSuccess()
                            onDismiss()
                        } catch (e: Exception) {
                            showToast("Error: ${e.message}")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 16.dp),
                enabled = titleText.isNotBlank() && !isError
            ) {
                Text(
                    text = if (todo == null) "Create" else "Update",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

