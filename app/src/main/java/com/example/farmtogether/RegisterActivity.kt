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
import com.example.farmtogether.ui.screens.RegisterScreen
import com.example.farmtogether.ui.theme.FarmTogetherTheme

class RegisterActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FarmTogetherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RegisterScreen(
                        onRegisterSuccess = { userName ->
                            val intent = Intent(this@RegisterActivity, FarmSetupActivity::class.java).apply {
                                putExtra("USER_NAME", userName)
                            }
                            startActivity(intent)
                            finishAffinity()
                        },
                        onNavigateToLogin = {
                            startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                        }
                    )
                }
            }
        }
    }
}
