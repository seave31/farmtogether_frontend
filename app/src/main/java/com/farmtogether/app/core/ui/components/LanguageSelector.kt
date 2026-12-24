package com.farmtogether.app.core.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.farmtogether.app.core.ui.theme.FarmTogetherTheme
import com.farmtogether.app.core.ui.theme.GreenPrimary

enum class AppLanguage {
    ENGLISH,
    KHMER
}

@Composable
fun LanguageSelector(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = "LANGUAGE",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.5.sp,
                fontSize = 11.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .background(
                    color = Color(0xFFF8FAFC),
                    shape = CircleShape
                )
                .border(
                    width = 1.dp,
                    color = Color(0xFFE2E8F0),
                    shape = CircleShape
                )
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LanguageOption(
                flag = "🇬🇧",
                label = "English",
                isSelected = selectedLanguage == AppLanguage.ENGLISH,
                onClick = { onLanguageSelected(AppLanguage.ENGLISH) }
            )

            LanguageOption(
                flag = "🇰🇭",
                label = "ខ្មែរ",
                isSelected = selectedLanguage == AppLanguage.KHMER,
                onClick = { onLanguageSelected(AppLanguage.KHMER) }
            )
        }
    }
}

@Composable
private fun LanguageOption(
    flag: String,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) GreenPrimary else Color.Transparent,
        animationSpec = tween(durationMillis = 250),
        label = "bgColor"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color(0xFF475569),
        animationSpec = tween(durationMillis = 250),
        label = "textColor"
    )

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = flag,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                ),
                color = textColor
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LanguageSelectorPreview() {
    var selectedLanguage by remember { mutableStateOf(AppLanguage.ENGLISH) }
    FarmTogetherTheme {
        LanguageSelector(
            selectedLanguage = selectedLanguage,
            onLanguageSelected = { selectedLanguage = it },
            modifier = Modifier.padding(16.dp)
        )
    }
}
