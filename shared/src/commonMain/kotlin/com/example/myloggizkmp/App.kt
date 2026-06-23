package com.example.myloggizkmp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.example.myloggizkmp.core.AppState
import com.example.myloggizkmp.core.LocalAppState
import com.example.myloggizkmp.core.i18n.LocalStrings
import com.example.myloggizkmp.core.i18n.toStrings
import com.example.myloggizkmp.core.navigation.AppNavigator
import com.example.myloggizkmp.core.navigation.LocalNavigator
import com.example.myloggizkmp.core.navigation.Screen
import com.example.myloggizkmp.core.theme.AppTheme
import com.example.myloggizkmp.di.AppModule
import com.example.myloggizkmp.ui.auth.LoginScreen
import com.example.myloggizkmp.ui.auth.forgot.ForgotPasswordScreen
import com.example.myloggizkmp.ui.auth.signup.SignupScreen
import com.example.myloggizkmp.ui.home.HomeScreen
import com.example.myloggizkmp.ui.home.category.addedit.AddEditCategoryScreen
import com.example.myloggizkmp.ui.home.category.detail.CategoryDetailScreen
import com.example.myloggizkmp.ui.home.task.addedit.AddEditTaskScreen
import com.example.myloggizkmp.ui.home.task.detail.TaskDetailScreen
import com.example.myloggizkmp.ui.splash.SplashScreen

@Composable
fun App(initialScreen: Screen = Screen.Splash) {
    val appState = remember { AppState() }
    val navigator = remember { AppNavigator(initialScreen) }

    AppTheme(themeMode = appState.themeMode) {
        CompositionLocalProvider(
            LocalAppState provides appState,
            LocalNavigator provides navigator,
            LocalStrings provides appState.language.toStrings(),
        ) {
            when (val screen = navigator.currentScreen) {
                Screen.Splash         -> SplashScreen()
                Screen.Login          -> LoginScreen()
                Screen.Signup         -> SignupScreen()
                Screen.ForgotPassword -> ForgotPasswordScreen()
                Screen.Home           -> HomeScreen()

                is Screen.TaskDetail ->
                    TaskDetailScreen(
                        vm = remember(screen.taskId) { AppModule.taskDetailViewModel(screen.taskId) }
                    )

                is Screen.AddEditTask ->
                    AddEditTaskScreen(
                        vm = remember(screen.taskId) { AppModule.addEditTaskViewModel(screen.taskId) }
                    )

                is Screen.CategoryDetail ->
                    CategoryDetailScreen(
                        vm = remember(screen.categoryId) { AppModule.categoryDetailViewModel(screen.categoryId) }
                    )

                is Screen.AddEditCategory ->
                    AddEditCategoryScreen(
                        vm = remember(screen.categoryId) { AppModule.addEditCategoryViewModel(screen.categoryId) }
                    )
            }
        }
    }
}
