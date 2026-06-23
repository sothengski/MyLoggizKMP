package com.example.myloggizkmp.ui.home.task

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myloggizkmp.core.i18n.LocalStrings
import com.example.myloggizkmp.core.navigation.LocalNavigator
import com.example.myloggizkmp.core.navigation.Screen
import com.example.myloggizkmp.domain.model.Task
import com.example.myloggizkmp.ui.components.AppSearchBar
import com.example.myloggizkmp.ui.components.ConfirmDeleteDialog
import com.example.myloggizkmp.ui.components.EmptyStateView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(vm: TaskViewModel) {
    val strings = LocalStrings.current
    val navigator = LocalNavigator.current
    val state by vm.state.collectAsState()
    var taskToDelete by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.tasks) },
                actions = {
                    TextButton(onClick = { vm.dispatch(TaskIntent.ShowFilterDialog) }) {
                        Text("⊞  ${strings.filter}")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navigator.navigateTo(Screen.AddEditTask()) }) {
                Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Sticky: Category filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.isAllCategoriesSelected,
                    onClick = { vm.dispatch(TaskIntent.SelectAllCategories) },
                    label = { Text(if (state.isAllCategoriesSelected) "✓ ${strings.all}" else strings.all) },
                )
                state.categories.forEach { category ->
                    val selected = category.id in state.selectedCategoryIds
                    FilterChip(
                        selected = selected,
                        onClick = { vm.dispatch(TaskIntent.ToggleCategoryFilter(category.id)) },
                        label = { Text("${category.iconThumbnail} ${category.name}") },
                    )
                }
            }

            // Sticky: Search bar
            AppSearchBar(
                query = state.searchQuery,
                onQueryChange = { vm.dispatch(TaskIntent.UpdateSearch(it)) },
                placeholder = strings.searchTasks,
            )

            // Scrollable: Task list
            when {
                state.isLoading -> {
                    Box(Modifier.fillMaxSize()) {
                        CircularProgressIndicator(Modifier.align(Alignment.Center))
                    }
                }
                state.filteredTasks.isEmpty() -> {
                    EmptyStateView(
                        message = if (state.searchQuery.isNotBlank() || !state.isAllCategoriesSelected)
                            strings.noResults
                        else
                            strings.noTasks,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(state.filteredTasks, key = { it.id }) { task ->
                            TaskCard(
                                task = task,
                                categoryName = state.categories
                                    .filter { it.id in task.categoryIds }
                                    .joinToString { it.name },
                                onToggle = { vm.dispatch(TaskIntent.ToggleComplete(task.id)) },
                                onDelete = { taskToDelete = task.id },
                                onTap = { navigator.navigateTo(Screen.TaskDetail(task.id)) },
                            )
                        }
                    }
                }
            }
        }
    }

    // Filter dialog (centered popup)
    if (state.showFilterDialog) {
        AlertDialog(
            onDismissRequest = { vm.dispatch(TaskIntent.DismissFilterDialog) },
            title = { Text(strings.filter) },
            text = {
                Column {
                    listOf(
                        TaskStatusFilter.All       to strings.all,
                        TaskStatusFilter.Pending   to strings.pending,
                        TaskStatusFilter.Completed to strings.completed,
                    ).forEach { (filter, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            RadioButton(
                                selected = state.statusFilter == filter,
                                onClick = { vm.dispatch(TaskIntent.SetStatusFilter(filter)) },
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(label)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.dispatch(TaskIntent.DismissFilterDialog) }) {
                    Text(strings.done)
                }
            },
        )
    }

    // Confirm delete dialog
    taskToDelete?.let { id ->
        ConfirmDeleteDialog(
            onConfirm = {
                vm.dispatch(TaskIntent.DeleteTask(id))
                taskToDelete = null
            },
            onDismiss = { taskToDelete = null },
            title = strings.deleteTask,
        )
    }
}

@Composable
private fun TaskCard(
    task: Task,
    categoryName: String,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onTap: () -> Unit,
) {
    Card(onClick = onTap, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = task.isComplete, onCheckedChange = { onToggle() })
            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                Text(
                    text = task.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (task.isComplete) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (task.isComplete)
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    else
                        MaterialTheme.colorScheme.onSurface,
                )
                if (categoryName.isNotBlank()) {
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 1,
                    )
                }
            }
            TextButton(onClick = onDelete) {
                Text("✕", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
