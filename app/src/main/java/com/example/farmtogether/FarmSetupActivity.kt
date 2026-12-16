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
import com.example.farmtogether.ui.screens.FarmSetupScreen
import com.example.farmtogether.ui.theme.FarmTogetherTheme

class FarmSetupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val userName = intent.getStringExtra("USER_NAME") ?: "Farmer"

        setContent {
            FarmTogetherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FarmSetupScreen(
                        onBackClick = {
                            finish()
                        },
                        onContinueClick = { farmName, farmingType ->
                            val intent = Intent(this@FarmSetupActivity, MainActivity::class.java).apply {
                                putExtra("USER_NAME", userName)
                                putExtra("FARM_NAME", farmName)
                                putExtra("FARMING_TYPE", farmingType.name)
                            }
                            startActivity(intent)
                            finishAffinity()
                        }
                    )
                }
            }
        }
    }
}
