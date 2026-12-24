package com.farmtogether.app.core.ui.scene

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmtogether.app.core.ui.components.AppLanguage
import com.farmtogether.app.core.ui.theme.FieldGreen
import com.farmtogether.app.core.util.LanguageManager

/** Switches the app between Khmer and English. */
@Composable
fun LanguagePill(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(SceneControlColor)
            .padding(3.dp)
            .selectableGroup()
    ) {
        Segment("ខ្មែរ", AppLanguage.KHMER)
        Segment("EN", AppLanguage.ENGLISH)
    }
}

@Composable
private fun Segment(label: String, language: AppLanguage) {
    val isSelected = LanguageManager.currentLanguage == language
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = if (isSelected) Color.White else FieldGreen,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isSelected) FieldGreen else Color.Transparent)
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = { LanguageManager.currentLanguage = language }
            )
            .heightIn(min = 42.dp)
            .widthIn(min = 52.dp)
            .wrapContentSize()
            .padding(horizontal = 12.dp)
    )
}
