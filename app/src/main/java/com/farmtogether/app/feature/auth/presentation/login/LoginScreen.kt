package com.farmtogether.app.feature.auth.presentation.login

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.BuildConfig
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AppTextField
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.ui.theme.FarmTogetherTheme
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.feature.auth.presentation.components.AuthFooter
import com.farmtogether.app.core.ui.scene.LanguagePill
import com.farmtogether.app.core.ui.scene.SceneFormScaffold

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) onLoginSuccess()
    }

    LoginContent(
        state = state,
        onPhoneChange = viewModel::onPhoneChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLoginClick = viewModel::login,
        onNavigateToRegister = onNavigateToRegister,
        onBackClick = onBackClick
    )
}

@Composable
private fun LoginContent(
    state: LoginUiState,
    onPhoneChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onBackClick: () -> Unit
) {
    SceneFormScaffold(
        title = LanguageManager.getString("Welcome back", "សូមស្វាគមន៍ត្រឡប់មកវិញ"),
        subtitle = LanguageManager.getString("Your farm is waiting for you", "កសិដ្ឋានរបស់អ្នកកំពុងរង់ចាំ"),
        sunHeight = 0.6f,
        onBackClick = onBackClick,
        trailing = { LanguagePill() }
    ) {
        state.formError?.let {
            FormError(message = it.text)
            Spacer(modifier = Modifier.height(20.dp))
        }

        AppTextField(
            label = LanguageManager.getString("Phone number", "លេខទូរស័ព្ទ"),
            value = state.phone,
            onValueChange = onPhoneChange,
            icon = R.drawable.ic_phone,
            placeholder = "012 345 678",
            error = state.phoneError?.text,
            enabled = !state.isLoading,
            keyboardType = KeyboardType.Phone,
            autofill = ContentType.PhoneNumber
        )
        Spacer(modifier = Modifier.height(16.dp))
        AppTextField(
            label = LanguageManager.getString("Password", "ពាក្យសម្ងាត់"),
            value = state.password,
            onValueChange = onPasswordChange,
            icon = R.drawable.ic_lock,
            error = state.passwordError?.text,
            enabled = !state.isLoading,
            isPassword = true,
            autofill = ContentType.Password,
            onDone = onLoginClick
        )

        Spacer(modifier = Modifier.height(28.dp))
        PrimaryButton(
            text = LanguageManager.getString("Log in", "ចូលប្រើប្រាស់"),
            onClick = onLoginClick,
            isLoading = state.isLoading
        )

        // Fills in the account from the Postman collection's "Register" request
        if (BuildConfig.DEBUG) {
            TextButton(
                onClick = {
                    onPhoneChange("012 345 678")
                    onPasswordChange("password123")
                    onLoginClick()
                },
                enabled = !state.isLoading,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(LanguageManager.getString("Demo account (debug only)", "គណនីសាកល្បង (debug)"))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        AuthFooter(
            question = LanguageManager.getString("New here?", "មិនទាន់មានគណនី?"),
            action = LanguageManager.getString("Create an account", "បង្កើតគណនី"),
            onClick = onNavigateToRegister,
            enabled = !state.isLoading
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    FarmTogetherTheme {
        LoginContent(
            state = LoginUiState(phone = "012 345 678", formError = UiText("Wrong phone number or password.", "")),
            onPhoneChange = {},
            onPasswordChange = {},
            onLoginClick = {},
            onNavigateToRegister = {},
            onBackClick = {}
        )
    }
}
