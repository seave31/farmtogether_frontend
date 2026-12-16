package com.example.farmtogether.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.MaterialTheme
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
import com.example.farmtogether.ui.theme.GreenPrimary
import com.example.farmtogether.ui.utils.LanguageManager
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    onRegisterSuccess: (userName: String) -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fullName by remember { mutableStateOf("") }
    var farmName by remember { mutableStateOf("") }
    var provinceOrCity by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }
    var agreeToTerms by remember { mutableStateOf(false) }

    var fullNameError by remember { mutableStateOf<String?>(null) }
    var farmNameError by remember { mutableStateOf<String?>(null) }
    var provinceOrCityError by remember { mutableStateOf<String?>(null) }
    var phoneNumberError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    var termsError by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    fun validateInputs(): Boolean {
        var isValid = true

        if (fullName.isBlank()) {
            fullNameError = LanguageManager.getString("Full name is required", "សូមបញ្ចូលឈ្មោះពេញ")
            isValid = false
        } else {
            fullNameError = null
        }

        if (farmName.isBlank()) {
            farmNameError = LanguageManager.getString("Farm/Business name is required", "សូមបញ្ចូលឈ្មោះកសិដ្ឋាន")
            isValid = false
        } else {
            farmNameError = null
        }

        if (provinceOrCity.isBlank()) {
            provinceOrCityError = LanguageManager.getString("Province or City is required", "សូមបញ្ចូលខេត្ត ឬរាជធានី")
            isValid = false
        } else {
            provinceOrCityError = null
        }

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

        if (confirmPassword != password) {
            confirmPasswordError = LanguageManager.getString("Passwords do not match", "ពាក្យសម្ងាត់មិនដូចគ្នា")
            isValid = false
        } else {
            confirmPasswordError = null
        }

        if (!agreeToTerms) {
            termsError = LanguageManager.getString("You must agree to the Terms & Conditions", "សូមយល់ព្រមតាមលក្ខខណ្ឌ")
            isValid = false
        } else {
            termsError = null
        }

        return isValid
    }

    fun handleRegister() {
        if (!validateInputs()) return

        isLoading = true
        scope.launch {
            // Simulate account registration
            delay(1500)
            isLoading = false
            onRegisterSuccess(fullName.trim())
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

                // Header Logo & Title
                FarmTogetherLogo(
                    iconSize = 70.dp,
                    showTagline = false
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = LanguageManager.getString("Join Farm Together", "ចូលរួមជាមួយ កសិដ្ឋានខ្ញុំ"),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )

                Text(
                    text = LanguageManager.getString(
                        "Create your account to start growing together",
                        "បង្កើតគណនីរបស់អ្នកដើម្បីចាប់ផ្តើមអភិវឌ្ឍជាមួយគ្នា"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Full Name
                EnterTextField(
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Text,
                    icon = R.drawable.ic_person,
                    inputStateActiveColor = GreenPrimary,
                    textPlaceHolderTop = LanguageManager.getString("Full Name", "ឈ្មោះពេញ"),
                    textPlaceHolder = "John Harvest",
                    value = fullName,
                    fontSize = 13.sp,
                    onValueChange = { value ->
                        fullName = value
                        if (fullNameError != null) fullNameError = null
                    }
                )
                if (fullNameError != null) {
                    Text(
                        text = fullNameError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Farm Name
                EnterTextField(
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Text,
                    icon = R.drawable.ic_farm,
                    inputStateActiveColor = GreenPrimary,
                    textPlaceHolderTop = LanguageManager.getString("Farm / Business Name", "ឈ្មោះកសិដ្ឋាន / អាជីវកម្ម"),
                    textPlaceHolder = "Green Valley Organic Farm",
                    value = farmName,
                    fontSize = 13.sp,
                    onValueChange = { value ->
                        farmName = value
                        if (farmNameError != null) farmNameError = null
                    }
                )
                if (farmNameError != null) {
                    Text(
                        text = farmNameError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Province / City
                EnterTextField(
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Text,
                    icon = R.drawable.ic_location,
                    inputStateActiveColor = GreenPrimary,
                    textPlaceHolderTop = LanguageManager.getString("Province / City", "ខេត្ត / រាជធានី"),
                    textPlaceHolder = "Phnom Penh, Siem Reap, etc.",
                    value = provinceOrCity,
                    fontSize = 13.sp,
                    onValueChange = { value ->
                        provinceOrCity = value
                        if (provinceOrCityError != null) provinceOrCityError = null
                    }
                )
                if (provinceOrCityError != null) {
                    Text(
                        text = provinceOrCityError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Phone Number Input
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

                Spacer(modifier = Modifier.height(10.dp))

                // Password Input
                EnterTextField(
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Password,
                    icon = R.drawable.ic_lock,
                    inputStateActiveColor = GreenPrimary,
                    textPlaceHolderTop = LanguageManager.getString("Password", "ពាក្យសម្ងាត់"),
                    textPlaceHolder = "At least 6 characters",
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

                Spacer(modifier = Modifier.height(10.dp))

                // Confirm Password Input
                EnterTextField(
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Password,
                    icon = R.drawable.ic_lock,
                    inputStateActiveColor = GreenPrimary,
                    textPlaceHolderTop = LanguageManager.getString("Confirm Password", "បញ្ជាក់ពាក្យសម្ងាត់"),
                    textPlaceHolder = "Re-enter password",
                    value = confirmPassword,
                    fontSize = 13.sp,
                    visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    onValueChange = { value ->
                        confirmPassword = value
                        if (confirmPasswordError != null) confirmPasswordError = null
                    }
                )
                if (confirmPasswordError != null) {
                    Text(
                        text = confirmPasswordError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Terms and Conditions Checkbox
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = agreeToTerms,
                        onCheckedChange = {
                            agreeToTerms = it
                            if (termsError != null) termsError = null
                        },
                        colors = CheckboxDefaults.colors(checkedColor = GreenPrimary)
                    )
                    Text(
                        text = LanguageManager.getString(
                            "I agree to Farm Together's Terms & Privacy Policy",
                            "ខ្ញុំយល់ព្រមតាមលក្ខខណ្ឌ និងគោលការណ៍ឯកជនភាព"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (termsError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground
                    )
                }

                termsError?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Create Account Button
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextingButtonLiquid(
                        modifier = Modifier.fillMaxWidth(),
                        shape = { RoundedCornerShape(size = 26.dp) },
                        backdrop = backdrop,
                        text = LanguageManager.getString("Create Farm Account", "បង្កើតគណនីកសិដ្ឋាន"),
                        textColor = colorResource(id = R.color.white),
                        textSize = 15.sp,
                        tint = GreenPrimary,
                        onClick = {
                            handleRegister()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Footer Link to Login
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = LanguageManager.getString("Already have a farm account?", "មានគណនីរួចហើយ?"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    TextButton(onClick = onNavigateToLogin) {
                        Text(
                            text = LanguageManager.getString("Log In", "ចូលប្រើប្រាស់"),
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
fun RegisterScreenPreview() {
    FarmTogetherTheme {
        RegisterScreen(
            onRegisterSuccess = {},
            onNavigateToLogin = {}
        )
    }
}
