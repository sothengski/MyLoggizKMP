package com.example.myloggizkmp.core.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.myloggizkmp.core.i18n.AppStrings

enum class HomeTab { Task, Category, Settings }

data class BottomNavItem(
    val tab: HomeTab,
    val iconContent: @Composable (selected: Boolean) -> Unit,
    val label: (AppStrings) -> String,
)

val bottomNavItems = listOf(
    BottomNavItem(
        tab = HomeTab.Task,
        iconContent = { selected ->
            Text("✓", fontSize = 20.sp, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal)
        },
        label = { it.tasks },
    ),
    BottomNavItem(
        tab = HomeTab.Category,
        iconContent = { selected ->
            Text("☰", fontSize = 20.sp, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal)
        },
        label = { it.category },
    ),
    BottomNavItem(
        tab = HomeTab.Settings,
        iconContent = { selected ->
            Text("⚙", fontSize = 20.sp, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal)
        },
        label = { it.settings },
    ),
)
