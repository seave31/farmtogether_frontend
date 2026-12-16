package com.example.farmtogether.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.farmtogether.R
import com.example.farmtogether.ui.components.AppLanguage
import com.example.farmtogether.ui.components.TextingButtonLiquid
import com.example.farmtogether.ui.components.tab.CustomNavigationTab
import com.example.farmtogether.ui.components.tab.LanguageTabDestination
import com.example.farmtogether.ui.components.tab.NavigationTabIconState
import com.example.farmtogether.ui.components.tab.NavigationTabState
import com.example.farmtogether.ui.theme.FarmTogetherTheme
import com.example.farmtogether.ui.theme.GreenDark
import com.example.farmtogether.ui.theme.GreenPrimary
import com.example.farmtogether.ui.utils.LanguageManager
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@Composable
fun WelcomeScreen(
    onNavigateToLogin: () -> Unit = {},
    onNavigateToRegister: () -> Unit = {}
) {
    var selectedLanguage by remember { mutableStateOf(LanguageManager.currentLanguage) }
    val backdrop: Backdrop = rememberLayerBackdrop()

    val languages = remember {
        listOf(
            LanguageTabDestination(
                route = 0,
                label = R.string.lang_en,
                key = "en",
                icon = NavigationTabIconState.Image(default = R.drawable.ic_flag_en)
            ),
            LanguageTabDestination(
                route = 1,
                label = R.string.lang_km,
                key = "km",
                icon = NavigationTabIconState.Image(default = R.drawable.ic_flag_km)
            )
        )
    }
    val currentRoute = if (selectedLanguage == AppLanguage.KHMER) 1 else 0

    val titleText = if (selectedLanguage == AppLanguage.KHMER) {
        "សូមស្វាគមន៍មកកាន់ កសិដ្ឋានខ្ញុំ"
    } else {
        "Welcome to Farm Together"
    }

    val subtitleText = if (selectedLanguage == AppLanguage.KHMER) {
        "ភ្ជាប់ទំនាក់ទំនងជាមួយកសិករក្នុងស្រុក ជួញដូរបន្លែដំណាំ និងអភិវឌ្ឍសហគមន៍កសិកម្មជាមួយគ្នា។"
    } else {
        "Connect with local farmers, trade crops, and grow your agricultural community together."
    }

    val loginText = if (selectedLanguage == AppLanguage.KHMER) {
        "ចូលប្រើប្រាស់"
    } else {
        "Login"
    }

    val createAccountText = if (selectedLanguage == AppLanguage.KHMER) {
        "បង្កើតគណនី"
    } else {
        "Create Account"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Image(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = "Farm Together Logo",
                    modifier = Modifier
                        .size(130.dp)
                        .clip(CircleShape)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = GreenDark
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Login Button
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextingButtonLiquid(
                        modifier = Modifier.fillMaxWidth(),
                        shape = { RoundedCornerShape(size = 26.dp) },
                        backdrop = backdrop,
                        text = loginText,
                        textColor = colorResource(id = R.color.white),
                        textSize = 15.sp,
                        tint = GreenPrimary,
                        onClick = onNavigateToLogin
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Create Account Button
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextingButtonLiquid(
                        modifier = Modifier.fillMaxWidth(),
                        shape = { RoundedCornerShape(size = 26.dp) },
                        backdrop = backdrop,
                        text = createAccountText,
                        textColor = GreenPrimary,
                        textSize = 15.sp,
                        tint = Color(0xfff5f5f5),
                        onClick = onNavigateToRegister
                    )
                }

                Spacer(modifier = Modifier.height(36.dp))

                // Custom Navigation Tab for Language Selection
                CustomNavigationTab(
                    modifier = Modifier.fillMaxWidth(0.75f),
                    shape = RoundedCornerShape(size = 32.dp),
                    state = NavigationTabState(destinations = languages, selectedRoute = currentRoute),
                    onItemSelected = { destination ->
                        val newLang = if (destination.key == "km") AppLanguage.KHMER else AppLanguage.ENGLISH
                        selectedLanguage = newLang
                        LanguageManager.currentLanguage = newLang
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WelcomeScreenPreview() {
    FarmTogetherTheme {
        WelcomeScreen()
    }
}
