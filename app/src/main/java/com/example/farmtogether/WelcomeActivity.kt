package com.example.farmtogether

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.farmtogether.ui.screens.WelcomeScreen
import com.example.farmtogether.ui.theme.FarmTogetherTheme

class WelcomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FarmTogetherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WelcomeScreen(
                        onNavigateToLogin = {
                            startActivity(Intent(this@WelcomeActivity, LoginActivity::class.java))
                        },
                        onNavigateToRegister = {
                            startActivity(Intent(this@WelcomeActivity, RegisterActivity::class.java))
                        }
                    )
                }
            }
        }
    }
}
