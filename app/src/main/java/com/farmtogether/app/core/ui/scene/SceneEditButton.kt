package com.farmtogether.app.core.ui.scene

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmtogether.app.core.ui.theme.FieldGreen
import com.farmtogether.app.core.util.LanguageManager

/** "Edit", at the top right of a [SceneSheet]. */
@Composable
fun SceneEditButton(onClick: () -> Unit, enabled: Boolean = true) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(
            containerColor = SceneControlColor,
            contentColor = FieldGreen,
            disabledContainerColor = SceneControlColor
        ),
        modifier = Modifier.height(48.dp)
    ) {
        Text(
            text = LanguageManager.getString("Edit", "កែប្រែ"),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}
