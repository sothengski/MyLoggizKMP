package com.example.myloggizkmp.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.myloggizkmp.core.i18n.LocalStrings
import com.example.myloggizkmp.core.navigation.HomeTab
import com.example.myloggizkmp.core.navigation.LocalNavigator
import com.example.myloggizkmp.core.navigation.Screen
import com.example.myloggizkmp.core.navigation.bottomNavItems
import com.example.myloggizkmp.ui.components.AppTopBar
import com.example.myloggizkmp.ui.home.category.CategoryScreen
import com.example.myloggizkmp.ui.home.settings.SettingScreen
import com.example.myloggizkmp.ui.home.todo.TodoScreen

@Composable
fun HomeScreen(initialTab: HomeTab = HomeTab.Todo) {
    val navigator = LocalNavigator.current
    val strings = LocalStrings.current
    var currentTab by rememberSaveable { mutableStateOf(initialTab) }

    val title = when (currentTab) {
        HomeTab.Todo -> strings.todoTitle
        HomeTab.Category -> strings.categoryTitle
        HomeTab.Settings -> strings.settingsTitle
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = title,
                extraActions = {
                    TextButton(onClick = { navigator.navigateAndClear(Screen.Login) }) {
                        Text(strings.logout, color = MaterialTheme.colorScheme.error)
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentTab == item.tab,
                        onClick = { currentTab = item.tab },
                        icon = { item.iconContent(currentTab == item.tab) },
                        label = { Text(item.label(strings)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (currentTab) {
                HomeTab.Todo -> TodoScreen()
                HomeTab.Category -> CategoryScreen()
                HomeTab.Settings -> SettingScreen()
            }
        }
    }
}
