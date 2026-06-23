package com.example.myloggizkmp.core.navigation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.myloggizkmp.core.i18n.AppStrings

enum class HomeTab { Todo, Category, Settings }

data class BottomNavItem(
    // Composable lambda instead of ImageVector — no icons module needed
    val iconContent: @Composable (selected: Boolean) -> Unit,
    val tab: HomeTab,
    val label: (AppStrings) -> String,
)

val bottomNavItems = listOf(
    BottomNavItem(
        tab = HomeTab.Todo,
        iconContent = { selected ->
            Text(
                text = "✓",
                fontSize = 20.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal,
            )
        },
        label = { it.todo },
    ),
    BottomNavItem(
        tab = HomeTab.Category,
        iconContent = { selected ->
            Text(
                text = "☰",
                fontSize = 20.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal,
            )
        },
        label = { it.category },
    ),
    BottomNavItem(
        tab = HomeTab.Settings,
        iconContent = { selected ->
            Text(
                text = "⚙",
                fontSize = 20.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal,
            )
        },
        label = { it.settings },
    ),
)
