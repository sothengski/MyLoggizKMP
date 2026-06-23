package com.example.myloggizkmp.ui.auth.signup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import com.example.myloggizkmp.ui.components.PrimaryButton
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen() {
    val navigator = LocalNavigator.current
    val strings = LocalStrings.current
    val vm = remember { AppModule.signupViewModel() }
    val state by vm.state.collectAsState()

    LaunchedEffect(vm.signupSuccess) {
        vm.signupSuccess.collectLatest { navigator.navigateAndClear(Screen.Home) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.createAccount) },
                navigationIcon = {
                    TextButton(onClick = { navigator.goBack() }) { Text("‹  ${strings.back}") }
                },
            )
        },
    ) { padding ->
        AdaptiveLayout(
            compact = {
                SignupForm(
                    state = state,
                    dispatch = vm::dispatch,
                    onLogin = { navigator.goBack() },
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
                    SignupForm(
                        state = state,
                        dispatch = vm::dispatch,
                        onLogin = { navigator.goBack() },
                        modifier = Modifier.widthIn(max = 480.dp),
                    )
                }
            },
        )
    }
}

@Composable
private fun SignupForm(
    state: SignupState,
    dispatch: (SignupIntent) -> Unit,
    onLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = strings.createAccount,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(32.dp))
        AppTextField(
            value = state.name,
            onValueChange = { dispatch(SignupIntent.UpdateName(it)) },
            label = strings.name,
            errorText = state.nameError,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        AppTextField(
            value = state.email,
            onValueChange = { dispatch(SignupIntent.UpdateEmail(it)) },
            label = strings.email,
            keyboardType = KeyboardType.Email,
            errorText = state.emailError,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        AppTextField(
            value = state.password,
            onValueChange = { dispatch(SignupIntent.UpdatePassword(it)) },
            label = strings.password,
            isPassword = true,
            errorText = state.passwordError,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        AppTextField(
            value = state.confirmPassword,
            onValueChange = { dispatch(SignupIntent.UpdateConfirmPassword(it)) },
            label = strings.confirmPassword,
            isPassword = true,
            errorText = state.confirmPasswordError,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(28.dp))
        PrimaryButton(
            text = if (state.isLoading) strings.loading else strings.signUp,
            onClick = { dispatch(SignupIntent.Submit) },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        )
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onLogin) {
            Text(strings.alreadyHaveAccount)
        }
    }
}
