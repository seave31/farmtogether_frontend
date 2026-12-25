package com.farmtogether.app.core.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.theme.FieldGreen
import com.farmtogether.app.core.ui.theme.SunGold

/** The gold floating button that adds something to the list on the screen. */
@Composable
fun AddButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        containerColor = SunGold,
        contentColor = FieldGreen,
        icon = { Icon(painterResource(R.drawable.ic_plus), null, Modifier.size(20.dp)) },
        text = { Text(text = text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
        modifier = modifier
    )
}
