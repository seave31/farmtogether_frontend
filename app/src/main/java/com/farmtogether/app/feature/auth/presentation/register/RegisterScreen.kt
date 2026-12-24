package com.farmtogether.app.feature.auth.presentation.register

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AppTextField
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.ui.theme.FarmTogetherTheme
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.feature.auth.presentation.components.AuthFooter
import com.farmtogether.app.core.ui.scene.LanguagePill
import com.farmtogether.app.core.ui.scene.SceneFormScaffold

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isRegistered) {
        if (state.isRegistered) onRegisterSuccess()
    }

    val goBack = if (state.step == RegisterStep.PASSWORD) viewModel::backToDetails else onBackClick
    BackHandler(enabled = state.step == RegisterStep.PASSWORD) { viewModel.backToDetails() }

    RegisterContent(
        state = state,
        onFullNameChange = viewModel::onFullNameChange,
        onPhoneChange = viewModel::onPhoneChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onAgreedToTermsChange = viewModel::onAgreedToTermsChange,
        onContinueClick = viewModel::continueToPassword,
        onRegisterClick = viewModel::register,
        onNavigateToLogin = onNavigateToLogin,
        onBackClick = goBack
    )
}

@Composable
private fun RegisterContent(
    state: RegisterUiState,
    onFullNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onAgreedToTermsChange: (Boolean) -> Unit,
    onContinueClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onBackClick: () -> Unit
) {
    val isFirstStep = state.step == RegisterStep.DETAILS

    SceneFormScaffold(
        title = if (isFirstStep) {
            LanguageManager.getString("Let's get you started", "តោះចាប់ផ្តើម")
        } else {
            LanguageManager.getString("Protect your account", "ការពារគណនីរបស់អ្នក")
        },
        subtitle = if (isFirstStep) {
            LanguageManager.getString("Step 1 of 2: about you", "ជំហានទី ១ នៃ ២៖ អំពីអ្នក")
        } else {
            LanguageManager.getString("Step 2 of 2: choose a password", "ជំហានទី ២ នៃ ២៖ ជ្រើសពាក្យសម្ងាត់")
        },
        // The day moves on with each step
        sunHeight = if (isFirstStep) 0.6f else 1f,
        onBackClick = onBackClick,
        trailing = { LanguagePill() }
    ) {
        AnimatedContent(
            targetState = state.step,
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (slideInHorizontally { it / 4 * direction } + fadeIn())
                    .togetherWith(slideOutHorizontally { -it / 4 * direction } + fadeOut())
            },
            label = "registerStep"
        ) { step ->
            when (step) {
                RegisterStep.DETAILS -> DetailsFields(state, onFullNameChange, onPhoneChange, onEmailChange, onContinueClick)
                RegisterStep.PASSWORD ->
                    PasswordFields(state, onPasswordChange, onConfirmPasswordChange, onAgreedToTermsChange)
            }
        }

        state.formError?.let {
            Spacer(modifier = Modifier.height(16.dp))
            FormError(message = it.text)
        }

        Spacer(modifier = Modifier.height(24.dp))
        PrimaryButton(
            text = if (isFirstStep) {
                LanguageManager.getString("Continue", "បន្ត")
            } else {
                LanguageManager.getString("Create account", "បង្កើតគណនី")
            },
            onClick = if (isFirstStep) onContinueClick else onRegisterClick,
            isLoading = state.isLoading
        )
        Spacer(modifier = Modifier.height(8.dp))
        AuthFooter(
            question = LanguageManager.getString("Already have an account?", "មានគណនីរួចហើយ?"),
            action = LanguageManager.getString("Log in", "ចូលប្រើប្រាស់"),
            onClick = onNavigateToLogin,
            enabled = !state.isLoading
        )
    }
}

@Composable
private fun DetailsFields(
    state: RegisterUiState,
    onFullNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onContinueClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AppTextField(
            label = LanguageManager.getString("Full name", "ឈ្មោះពេញ"),
            value = state.fullName,
            onValueChange = onFullNameChange,
            icon = R.drawable.ic_person,
            placeholder = LanguageManager.getString("Sok Dara", "សុខ ដារ៉ា"),
            error = state.fullNameError?.text,
            enabled = !state.isLoading,
            capitalization = KeyboardCapitalization.Words,
            autofill = ContentType.PersonFullName
        )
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
        AppTextField(
            label = LanguageManager.getString("Email (optional)", "អ៊ីមែល (មិនចាំបាច់)"),
            value = state.email,
            onValueChange = onEmailChange,
            icon = R.drawable.ic_email,
            placeholder = "dara@example.com",
            error = state.emailError?.text,
            enabled = !state.isLoading,
            keyboardType = KeyboardType.Email,
            autofill = ContentType.EmailAddress,
            onDone = onContinueClick
        )
    }
}

@Composable
private fun PasswordFields(
    state: RegisterUiState,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onAgreedToTermsChange: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AppTextField(
            label = LanguageManager.getString("Password", "ពាក្យសម្ងាត់"),
            value = state.password,
            onValueChange = onPasswordChange,
            icon = R.drawable.ic_lock,
            placeholder = LanguageManager.getString("At least 8 characters", "យ៉ាងតិច ៨ តួអក្សរ"),
            error = state.passwordError?.text,
            enabled = !state.isLoading,
            isPassword = true,
            autofill = ContentType.NewPassword
        )
        AppTextField(
            label = LanguageManager.getString("Confirm password", "បញ្ជាក់ពាក្យសម្ងាត់"),
            value = state.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            icon = R.drawable.ic_lock,
            error = state.confirmPasswordError?.text,
            enabled = !state.isLoading,
            isPassword = true,
            autofill = ContentType.NewPassword,
            onDone = {}
        )
        PasswordChecklist(password = state.password, confirmPassword = state.confirmPassword)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = state.agreedToTerms,
                    enabled = !state.isLoading,
                    role = Role.Checkbox,
                    onValueChange = onAgreedToTermsChange
                )
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Checkbox(checked = state.agreedToTerms, onCheckedChange = null, enabled = !state.isLoading)
            Text(
                text = LanguageManager.getString(
                    "I agree to Farm Together's Terms & Privacy Policy",
                    "ខ្ញុំយល់ព្រមតាមលក្ខខណ្ឌ និងគោលការណ៍ឯកជនភាព"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        state.termsError?.let {
            Text(text = it.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Preview
@Composable
private fun RegisterDetailsPreview() {
    FarmTogetherTheme {
        RegisterContent(RegisterUiState(), {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview
@Composable
private fun RegisterPasswordPreview() {
    FarmTogetherTheme {
        RegisterContent(
            RegisterUiState(step = RegisterStep.PASSWORD, password = "password123"), {}, {}, {}, {}, {}, {}, {}, {}, {}, {}
        )
    }
}
