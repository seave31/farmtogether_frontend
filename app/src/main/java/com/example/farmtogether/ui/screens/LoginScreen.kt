package com.example.farmtogether.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.farmtogether.R
import com.example.farmtogether.ui.components.EnterTextField
import com.example.farmtogether.ui.components.FarmTogetherLogo
import com.example.farmtogether.ui.components.TextingButtonLiquid
import com.example.farmtogether.ui.theme.FarmTogetherTheme
import com.example.farmtogether.ui.theme.GreenDark
import com.example.farmtogether.ui.theme.GreenPrimary
import com.example.farmtogether.ui.utils.LanguageManager
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLoginSuccess: (userName: String) -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }

    var phoneNumberError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    fun validateInputs(): Boolean {
        var isValid = true
        if (phoneNumber.isBlank()) {
            phoneNumberError = LanguageManager.getString("Phone number is required", "សូមបញ្ចូលលេខទូរស័ព្ទ")
            isValid = false
        } else if (phoneNumber.trim().length < 8) {
            phoneNumberError = LanguageManager.getString("Enter a valid phone number", "លេខទូរស័ព្ទមិនត្រឹមត្រូវ")
            isValid = false
        } else {
            phoneNumberError = null
        }

        if (password.isBlank()) {
            passwordError = LanguageManager.getString("Password is required", "សូមបញ្ចូលពាក្យសម្ងាត់")
            isValid = false
        } else if (password.length < 6) {
            passwordError = LanguageManager.getString("Password must be at least 6 characters", "ពាក្យសម្ងាត់យ៉ាងហោចណាស់ ៦ ខ្ទង់")
            isValid = false
        } else {
            passwordError = null
        }

        return isValid
    }

    fun handleLogin() {
        if (!validateInputs()) return

        isLoading = true
        scope.launch {
            // Simulate authentication delay
            delay(1200)
            isLoading = false
            onLoginSuccess("Farmer (${phoneNumber.takeLast(4)})")
        }
    }

    val backdrop: Backdrop = rememberLayerBackdrop()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = true,
                onClick = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                },
            ),
        contentWindowInsets = WindowInsets(0.dp), containerColor = colorResource(id = R.color.white),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Logo & Header Title
                FarmTogetherLogo(
                    iconSize = 80.dp,
                    showTagline = false
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = LanguageManager.getString("Welcome Back!", "សូមស្វាគមន៍ត្រឡប់មកវិញ!"),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )

                Text(
                    text = LanguageManager.getString(
                        "Sign in to manage your crops, livestock & market",
                        "ចូលប្រើប្រាស់ដើម្បីគ្រប់គ្រងដំណាំ សត្វពាហនៈ និងទីផ្សារ"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Phone Number Input Field
                EnterTextField(
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Phone,
                    icon = R.drawable.ic_phone,
                    inputStateActiveColor = GreenPrimary,
                    textPlaceHolderTop = LanguageManager.getString("Phone Number", "លេខទូរស័ព្ទ"),
                    textPlaceHolder = "+855 12 345 678",
                    value = phoneNumber,
                    fontSize = 13.sp,
                    onValueChange = { value ->
                        phoneNumber = value
                        if (phoneNumberError != null) phoneNumberError = null
                    }
                )
                if (phoneNumberError != null) {
                    Text(
                        text = phoneNumberError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Password Input Field
                EnterTextField(
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Password,
                    icon = R.drawable.ic_lock,
                    inputStateActiveColor = GreenPrimary,
                    textPlaceHolderTop = LanguageManager.getString("Password", "ពាក្យសម្ងាត់"),
                    textPlaceHolder = "••••••••",
                    value = password,
                    fontSize = 13.sp,
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    onValueChange = { value ->
                        password = value
                        if (passwordError != null) passwordError = null
                    }
                )
                if (passwordError != null) {
                    Text(
                        text = passwordError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Remember Me & Forgot Password
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it },
                            colors = CheckboxDefaults.colors(checkedColor = GreenPrimary)
                        )
                        Text(
                            text = LanguageManager.getString("Remember me", "ចងចាំខ្ញុំ"),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    TextButton(
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    LanguageManager.getString(
                                        "SMS verification sent to your phone number",
                                        "សារផ្ទៀងផ្ទាត់ត្រូវបានផ្ញើទៅកាន់លេខទូរស័ព្ទរបស់អ្នក"
                                    )
                                )
                            }
                        }
                    ) {
                        Text(
                            text = LanguageManager.getString("Forgot Password?", "ភ្លេចពាក្យសម្ងាត់?"),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = GreenPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Login Button
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextingButtonLiquid(
                        modifier = Modifier.fillMaxWidth(),
                        shape = { RoundedCornerShape(size = 26.dp) },
                        backdrop = backdrop,
                        text = LanguageManager.getString("Login", "ចូលប្រើប្រាស់"),
                        textColor = colorResource(id = R.color.white),
                        textSize = 15.sp,
                        tint = GreenPrimary,
                        onClick = {
                            handleLogin()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Divider Or Connect With
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f))
                    Text(
                        text = " OR ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Quick Demo Login Button
                OutlinedButton(
                    onClick = {
                        phoneNumber = "+855 12 345 678"
                        password = "password123"
                        handleLogin()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = LanguageManager.getString("Demo Quick Access", "គណនីសាកល្បង"),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = GreenDark
                        )
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Register Link Footer
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = LanguageManager.getString("Don't have a farm account?", "មិនទាន់មានគណនី?"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    TextButton(onClick = onNavigateToRegister) {
                        Text(
                            text = LanguageManager.getString("Register Now", "ចុះឈ្មោះឥឡូវនេះ"),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = GreenPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    FarmTogetherTheme {
        LoginScreen(
            onLoginSuccess = {},
            onNavigateToRegister = {}
        )
    }
}
