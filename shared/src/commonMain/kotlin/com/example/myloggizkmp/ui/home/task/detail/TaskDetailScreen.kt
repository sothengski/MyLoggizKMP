package com.example.myloggizkmp.ui.home.task.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myloggizkmp.core.i18n.LocalStrings
import com.example.myloggizkmp.core.navigation.LocalNavigator
import com.example.myloggizkmp.core.navigation.Screen
import com.example.myloggizkmp.ui.components.ConfirmDeleteDialog
import com.example.myloggizkmp.ui.components.PrimaryButton
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(vm: TaskDetailViewModel) {
    val strings = LocalStrings.current
    val navigator = LocalNavigator.current
    val state by vm.state.collectAsState()

    LaunchedEffect(vm.navigateBack) {
        vm.navigateBack.collectLatest { navigator.goBack() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.taskDetail) },
                navigationIcon = {
                    TextButton(onClick = { navigator.goBack() }) { Text("‹  ${strings.back}") }
                },
                actions = {
                    state.task?.let { task ->
                        TextButton(onClick = { navigator.navigateTo(Screen.AddEditTask(task.id)) }) {
                            Text("✏  ${strings.edit}")
                        }
                        TextButton(onClick = { vm.dispatch(TaskDetailIntent.ShowDeleteDialog) }) {
                            Text("🗑  ${strings.delete}", color = MaterialTheme.colorScheme.error)
                        }
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.isLoading -> Box(Modifier.fillMaxSize()) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
            state.task == null -> Box(Modifier.fillMaxSize()) {
                Text("Task not found", Modifier.align(Alignment.Center))
            }
            else -> {
                val task = state.task!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Spacer(Modifier.height(16.dp))

                    // Status badge
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (task.isComplete)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.secondaryContainer,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (task.isComplete) "✓  ${strings.completed}" else "○  ${strings.pending}",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (task.isComplete)
                                MaterialTheme.colorScheme.onPrimaryContainer
                            else
                                MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    Spacer(Modifier.height(20.dp))

                    Text(task.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

                    if (task.description.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(task.description, style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                    }

                    task.reminderDateTime?.let { ts ->
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "⏰  ${strings.reminder}: $ts",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }

                    Spacer(Modifier.height(32.dp))
                    PrimaryButton(
                        text = if (task.isComplete) strings.markPending else strings.markComplete,
                        onClick = { vm.dispatch(TaskDetailIntent.ToggleComplete) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    if (state.showDeleteDialog) {
        ConfirmDeleteDialog(
            title = strings.deleteTask,
            onConfirm = { vm.dispatch(TaskDetailIntent.ConfirmDelete) },
            onDismiss = { vm.dispatch(TaskDetailIntent.DismissDeleteDialog) },
        )
    }
}
