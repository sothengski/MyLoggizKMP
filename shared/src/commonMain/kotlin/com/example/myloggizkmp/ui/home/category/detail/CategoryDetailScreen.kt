package com.example.myloggizkmp.ui.home.category.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myloggizkmp.core.i18n.LocalStrings
import com.example.myloggizkmp.core.navigation.LocalNavigator
import com.example.myloggizkmp.core.navigation.Screen
import com.example.myloggizkmp.ui.components.ConfirmDeleteDialog
import com.example.myloggizkmp.ui.components.parseHexColor
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(vm: CategoryDetailViewModel) {
    val strings = LocalStrings.current
    val navigator = LocalNavigator.current
    val state by vm.state.collectAsState()

    LaunchedEffect(vm.navigateBack) {
        vm.navigateBack.collectLatest { navigator.goBack() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.categoryDetail) },
                navigationIcon = {
                    TextButton(onClick = { navigator.goBack() }) { Text("‹  ${strings.back}") }
                },
                actions = {
                    state.category?.let { cat ->
                        TextButton(onClick = { navigator.navigateTo(Screen.AddEditCategory(cat.id)) }) {
                            Text("✏  ${strings.edit}")
                        }
                        TextButton(onClick = { vm.dispatch(CategoryDetailIntent.ShowDeleteDialog) }) {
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
            state.category == null -> Box(Modifier.fillMaxSize()) {
                Text("Category not found", Modifier.align(Alignment.Center))
            }
            else -> {
                val cat = state.category!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(32.dp))

                    // Color circle with icon
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(cat.color).copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(cat.iconThumbnail, fontSize = 40.sp)
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(cat.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(cat.color)),
                    )

                    if (cat.description.isNotBlank()) {
                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        Spacer(Modifier.height(16.dp))
                        Text(
                            cat.description,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        )
                    }
                }
            }
        }
    }

    if (state.showDeleteDialog) {
        ConfirmDeleteDialog(
            title = strings.deleteCategory,
            onConfirm = { vm.dispatch(CategoryDetailIntent.ConfirmDelete) },
            onDismiss = { vm.dispatch(CategoryDetailIntent.DismissDeleteDialog) },
        )
    }
}
