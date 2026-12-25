package com.farmtogether.app.feature.farm.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.EmptyView
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.util.LanguageManager

/** Shown on screens that need a farm; [message] says why. */
@Composable
fun NoFarm(message: String, onAddFarmClick: () -> Unit) {
    Column {
        EmptyView(
            icon = R.drawable.ic_farm,
            title = LanguageManager.getString("Add a farm first", "សូមបន្ថែមកសិដ្ឋានជាមុនសិន"),
            message = message
        )
        PrimaryButton(text = LanguageManager.getString("Add farm", "បន្ថែមកសិដ្ឋាន"), onClick = onAddFarmClick)
    }
}
