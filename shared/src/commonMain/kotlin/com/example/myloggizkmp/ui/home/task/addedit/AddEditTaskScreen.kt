package com.example.myloggizkmp.ui.home.task.addedit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myloggizkmp.core.i18n.LocalStrings
import com.example.myloggizkmp.core.navigation.LocalNavigator
import com.example.myloggizkmp.ui.components.AppTextField
import com.example.myloggizkmp.ui.components.PrimaryButton
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTaskScreen(vm: AddEditTaskViewModel) {
    val strings = LocalStrings.current
    val navigator = LocalNavigator.current
    val state by vm.state.collectAsState()

    LaunchedEffect(vm.navigateBack) {
        vm.navigateBack.collectLatest { navigator.goBack() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditMode) strings.editTask else strings.addTask) },
                navigationIcon = {
                    TextButton(onClick = { navigator.goBack() }) { Text("‹  ${strings.back}") }
                },
                actions = {
                    TextButton(onClick = { vm.dispatch(AddEditTaskIntent.Save) }, enabled = !state.isSaving) {
                        Text(if (state.isSaving) strings.loading else strings.save)
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(4.dp))

            AppTextField(
                value = state.name,
                onValueChange = { vm.dispatch(AddEditTaskIntent.UpdateName(it)) },
                label = strings.taskName,
                errorText = state.nameError,
                modifier = Modifier.fillMaxWidth(),
            )

            AppTextField(
                value = state.description,
                onValueChange = { vm.dispatch(AddEditTaskIntent.UpdateDescription(it)) },
                label = strings.description,
                modifier = Modifier.fillMaxWidth(),
            )

            // Categories multi-select
            if (state.availableCategories.isNotEmpty()) {
                Text(strings.category, style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.availableCategories.forEach { category ->
                        FilterChip(
                            selected = category.id in state.selectedCategoryIds,
                            onClick = { vm.dispatch(AddEditTaskIntent.ToggleCategory(category.id)) },
                            label = { Text("${category.iconThumbnail} ${category.name}") },
                        )
                    }
                }
            }

            // Reminder
            AppTextField(
                value = state.reminderText,
                onValueChange = { vm.dispatch(AddEditTaskIntent.UpdateReminderText(it)) },
                label = strings.reminder,
                modifier = Modifier.fillMaxWidth(),
            )

            // Notify before
            Text(strings.notifyBefore, style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    null to "None",
                    5 to strings.notifyBefore5,
                    10 to strings.notifyBefore10,
                    15 to strings.notifyBefore15,
                    30 to strings.notifyBefore30,
                    60 to strings.notifyBefore60,
                    120 to strings.notifyBefore120,
                ).forEach { (minutes, label) ->
                    FilterChip(
                        selected = state.notifyMinutesBefore == minutes,
                        onClick = { vm.dispatch(AddEditTaskIntent.SetNotifyMinutes(minutes)) },
                        label = { Text(label) },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = if (state.isSaving) strings.loading else strings.save,
                onClick = { vm.dispatch(AddEditTaskIntent.Save) },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
