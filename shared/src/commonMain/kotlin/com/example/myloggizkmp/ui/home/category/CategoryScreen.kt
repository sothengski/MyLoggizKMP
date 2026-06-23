package com.example.myloggizkmp.ui.home.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myloggizkmp.core.i18n.LocalStrings
import com.example.myloggizkmp.core.navigation.LocalNavigator
import com.example.myloggizkmp.core.navigation.Screen
import com.example.myloggizkmp.core.responsive.AdaptiveLayout
import com.example.myloggizkmp.domain.model.Category
import com.example.myloggizkmp.ui.components.AppSearchBar
import com.example.myloggizkmp.ui.components.ConfirmDeleteDialog
import com.example.myloggizkmp.ui.components.EmojiCard
import com.example.myloggizkmp.ui.components.EmptyStateView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(vm: CategoryViewModel) {
    val strings = LocalStrings.current
    val navigator = LocalNavigator.current
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(strings.category) })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navigator.navigateTo(Screen.AddEditCategory()) }) {
                Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Sticky search bar
            AppSearchBar(
                query = state.searchQuery,
                onQueryChange = { vm.dispatch(CategoryIntent.UpdateSearch(it)) },
                placeholder = strings.searchCategories,
            )

            when {
                state.isLoading -> Box(Modifier.fillMaxSize()) {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }
                state.filteredCategories.isEmpty() -> EmptyStateView(
                    message = if (state.searchQuery.isNotBlank()) strings.noResults else strings.noCategories,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> AdaptiveLayout(
                    compact  = { CategoryGrid(state.filteredCategories, columns = 2, navigator, vm) },
                    medium   = { CategoryGrid(state.filteredCategories, columns = 3, navigator, vm) },
                    expanded = { CategoryGrid(state.filteredCategories, columns = 4, navigator, vm) },
                )
            }
        }
    }

    if (state.showDeleteDialog) {
        ConfirmDeleteDialog(
            title = strings.deleteCategory,
            onConfirm = { vm.dispatch(CategoryIntent.ConfirmDelete) },
            onDismiss = { vm.dispatch(CategoryIntent.DismissDeleteDialog) },
        )
    }
}

@Composable
private fun CategoryGrid(
    categories: List<Category>,
    columns: Int,
    navigator: com.example.myloggizkmp.core.navigation.AppNavigator,
    vm: CategoryViewModel,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(categories, key = { it.id }) { category ->
            EmojiCard(
                emoji = category.iconThumbnail,
                label = category.name,
                colorHex = category.color,
                onClick = { navigator.navigateTo(Screen.CategoryDetail(category.id)) },
                onLongPress = { vm.dispatch(CategoryIntent.RequestDelete(category.id)) },
            )
        }
    }
}
