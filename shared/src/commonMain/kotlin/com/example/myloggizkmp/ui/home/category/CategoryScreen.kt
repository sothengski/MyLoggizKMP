package com.example.myloggizkmp.ui.home.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myloggizkmp.core.responsive.AdaptiveLayout
import com.example.myloggizkmp.di.AppModule
import com.example.myloggizkmp.ui.components.EmojiCard

@Composable
fun CategoryScreen() {
    val vm = remember { AppModule.categoryViewModel() }
    val state by vm.state.collectAsState()

    if (state.isLoading) {
        Box(Modifier.fillMaxSize()) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
        return
    }

    AdaptiveLayout(
        compact  = { CategoryGrid(state = state, columns = 2, onSelect = { vm.dispatch(CategoryIntent.Select(it)) }) },
        medium   = { CategoryGrid(state = state, columns = 3, onSelect = { vm.dispatch(CategoryIntent.Select(it)) }) },
        expanded = { CategoryGrid(state = state, columns = 4, onSelect = { vm.dispatch(CategoryIntent.Select(it)) }) },
    )
}

@Composable
private fun CategoryGrid(
    state: CategoryState,
    columns: Int,
    onSelect: (Int) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(state.categories, key = { it.id }) { category ->
            EmojiCard(
                emoji    = category.emoji,
                label    = category.name,
                selected = category.id == state.selectedId,
                onClick  = { onSelect(category.id) },
            )
        }
    }
}
