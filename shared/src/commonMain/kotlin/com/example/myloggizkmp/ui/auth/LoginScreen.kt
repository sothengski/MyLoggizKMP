package com.example.myloggizkmp.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myloggizkmp.core.i18n.LocalStrings
import com.example.myloggizkmp.core.navigation.LocalNavigator
import com.example.myloggizkmp.core.navigation.Screen
import com.example.myloggizkmp.core.responsive.AdaptiveLayout
import com.example.myloggizkmp.di.AppModule
import com.example.myloggizkmp.ui.components.AppTextField
import com.example.myloggizkmp.ui.components.AppTopBar
import com.example.myloggizkmp.ui.components.PrimaryButton
import kotlinx.coroutines.flow.collectLatest

@Composable
fun LoginScreen() {
    val navigator = LocalNavigator.current
    val strings = LocalStrings.current
    val vm = remember { AppModule.loginViewModel() }
    val state by vm.state.collectAsState()

    LaunchedEffect(vm.loginSuccess) {
        vm.loginSuccess.collectLatest { navigator.navigateAndClear(Screen.Home) }
    }

    Scaffold(
        topBar = { AppTopBar(title = strings.appName) },
    ) { padding ->
        AdaptiveLayout(
            compact = {
                LoginForm(
                    state = state,
                    onEmailChange = { vm.dispatch(LoginIntent.UpdateEmail(it)) },
                    onPasswordChange = { vm.dispatch(LoginIntent.UpdatePassword(it)) },
                    onSignIn = { vm.dispatch(LoginIntent.Submit) },
                    onForgotPassword = { navigator.navigateTo(Screen.ForgotPassword) },
                    onSignUp = { navigator.navigateTo(Screen.Signup) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 24.dp),
                )
            },
            expanded = {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    LoginForm(
                        state = state,
                        onEmailChange = { vm.dispatch(LoginIntent.UpdateEmail(it)) },
                        onPasswordChange = { vm.dispatch(LoginIntent.UpdatePassword(it)) },
                        onSignIn = { vm.dispatch(LoginIntent.Submit) },
                        onForgotPassword = { navigator.navigateTo(Screen.ForgotPassword) },
                        onSignUp = { navigator.navigateTo(Screen.Signup) },
                        modifier = Modifier.widthIn(max = 480.dp),
                    )
                }
            },
        )
    }
}

@Composable
private fun LoginForm(
    state: LoginState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignIn: () -> Unit,
    onForgotPassword: () -> Unit,
    onSignUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(strings.welcome, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        Text(strings.appName, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
        Spacer(Modifier.height(40.dp))

        AppTextField(
            value = state.email,
            onValueChange = onEmailChange,
            label = strings.email,
            keyboardType = KeyboardType.Email,
            modifier = Modifier.fillMaxWidth(),
            errorText = when (state.emailError) {
                LoginFieldError.Required -> strings.errorEmailRequired
                null -> null
                else -> null
            },
        )
        Spacer(Modifier.height(12.dp))
        AppTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = strings.password,
            keyboardType = KeyboardType.Password,
            isPassword = true,
            modifier = Modifier.fillMaxWidth(),
            errorText = when (state.passwordError) {
                LoginFieldError.PasswordTooShort -> strings.errorPasswordTooShort
                null -> null
                else -> null
            },
        )
        TextButton(onClick = onForgotPassword, modifier = Modifier.align(Alignment.End)) {
            Text(strings.forgotPassword, style = MaterialTheme.typography.labelMedium)
        }
        Spacer(Modifier.height(20.dp))
        PrimaryButton(
            text = if (state.isLoading) strings.loading else strings.signIn,
            onClick = onSignIn,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        )
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onSignUp) {
            Text(strings.dontHaveAccount, style = MaterialTheme.typography.labelMedium)
        }
    }
}
