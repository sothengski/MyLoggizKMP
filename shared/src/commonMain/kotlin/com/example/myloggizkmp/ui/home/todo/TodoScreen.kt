package com.example.myloggizkmp.ui.home.todo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myloggizkmp.core.i18n.LocalStrings
import com.example.myloggizkmp.di.AppModule
import com.example.myloggizkmp.domain.model.Todo
import com.example.myloggizkmp.ui.components.AppTextField
import com.example.myloggizkmp.ui.components.EmptyStateView

@Composable
fun TodoScreen() {
    val strings = LocalStrings.current
    val vm = remember { AppModule.todoViewModel() }
    val state by vm.state.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            state.isLoading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            state.todos.isEmpty() -> {
                EmptyStateView(
                    message = strings.noTodos,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.todos, key = { it.id }) { todo ->
                        TodoCard(
                            todo = todo,
                            onToggle = { vm.dispatch(TodoIntent.Toggle(todo.id)) },
                            onDelete = { vm.dispatch(TodoIntent.Delete(todo.id)) },
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { vm.dispatch(TodoIntent.OpenAddDialog) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
        ) {
            Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }

    if (state.showAddDialog) {
        AlertDialog(
            onDismissRequest = { vm.dispatch(TodoIntent.CloseAddDialog) },
            title = { Text(strings.addTodo) },
            text = {
                AppTextField(
                    value = state.newTodoTitle,
                    onValueChange = { vm.dispatch(TodoIntent.UpdateTitle(it)) },
                    label = strings.todoInputHint,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.dispatch(TodoIntent.ConfirmAdd) }) {
                    Text(strings.add)
                }
            },
            dismissButton = {
                TextButton(onClick = { vm.dispatch(TodoIntent.CloseAddDialog) }) {
                    Text(strings.cancel)
                }
            },
        )
    }
}

@Composable
private fun TodoCard(
    todo: Todo,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = todo.isDone, onCheckedChange = { onToggle() })
            Spacer(Modifier.width(8.dp))
            Text(
                text = todo.title,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
                color = if (todo.isDone)
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                else
                    MaterialTheme.colorScheme.onSurface,
            )
            TextButton(onClick = onDelete) {
                Text("✕", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
