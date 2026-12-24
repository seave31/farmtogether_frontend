package com.farmtogether.app.feature.auth.presentation.register

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.farmtogether.app.R
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.feature.auth.presentation.MIN_PASSWORD_LENGTH

/** What the password still needs, ticked off while typing. */
@Composable
fun PasswordChecklist(password: String, confirmPassword: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Rule(
            text = LanguageManager.getString("At least 8 characters", "យ៉ាងតិច ៨ តួអក្សរ"),
            isMet = password.length >= MIN_PASSWORD_LENGTH
        )
        Rule(
            text = LanguageManager.getString("Both passwords match", "ពាក្យសម្ងាត់ទាំងពីរដូចគ្នា"),
            isMet = password.isNotEmpty() && password == confirmPassword
        )
    }
}

@Composable
private fun Rule(text: String, isMet: Boolean) {
    val badge by animateColorAsState(
        if (isMet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
        label = "badge"
    )
    val status = if (isMet) LanguageManager.getString("Done", "រួចរាល់") else LanguageManager.getString("Not yet", "មិនទាន់")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.semantics(mergeDescendants = true) { stateDescription = status }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(badge)
        ) {
            if (isMet) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isMet) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
