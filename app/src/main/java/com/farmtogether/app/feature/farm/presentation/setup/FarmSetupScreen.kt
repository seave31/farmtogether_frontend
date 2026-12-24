package com.farmtogether.app.feature.farm.presentation.setup

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.AppTextField
import com.farmtogether.app.core.ui.components.FormError
import com.farmtogether.app.core.ui.components.PrimaryButton
import com.farmtogether.app.core.ui.scene.LanguagePill
import com.farmtogether.app.core.ui.scene.SceneFormScaffold
import com.farmtogether.app.core.ui.theme.FarmTogetherTheme
import com.farmtogether.app.core.ui.theme.FieldGreen
import com.farmtogether.app.core.ui.theme.SunGold
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.feature.farm.presentation.form.FarmFormUiState
import com.farmtogether.app.feature.farm.presentation.form.FarmFormViewModel

enum class FarmingType {
    ANIMALS,
    VEGETABLES,
    BOTH
}

/** Creates the first farm right after registering. Going back skips it; farms can be added later. */
@Composable
fun FarmSetupScreen(
    onFarmCreated: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: FarmFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onFarmCreated()
    }

    FarmSetupContent(
        state = state,
        onNameChange = viewModel::onNameChange,
        onProvinceChange = viewModel::onProvinceChange,
        onContinueClick = viewModel::save,
        onBackClick = onBackClick
    )
}

@Composable
private fun FarmSetupContent(
    state: FarmFormUiState,
    onNameChange: (String) -> Unit,
    onProvinceChange: (String) -> Unit,
    onContinueClick: () -> Unit,
    onBackClick: () -> Unit
) {
    // TODO: the backend has no field for this yet, so the choice is not saved
    var selectedFarmingType by rememberSaveable { mutableStateOf(FarmingType.BOTH) }

    SceneFormScaffold(
        title = LanguageManager.getString("Your farm", "កសិដ្ឋានរបស់អ្នក"),
        subtitle = LanguageManager.getString("Last step: tell us where you grow", "ជំហានចុងក្រោយ៖ ប្រាប់យើងពីកសិដ្ឋានរបស់អ្នក"),
        // Continues the day of the register screen
        sunHeight = 1f,
        onBackClick = onBackClick,
        trailing = { LanguagePill() }
    ) {
        AppTextField(
            label = LanguageManager.getString("Farm name", "ឈ្មោះកសិដ្ឋាន"),
            value = state.name,
            onValueChange = onNameChange,
            icon = R.drawable.ic_farm,
            placeholder = "Dara Family Farm",
            error = state.nameError?.text,
            enabled = !state.isSaving
        )

        Spacer(modifier = Modifier.height(16.dp))

        AppTextField(
            label = LanguageManager.getString("Province / City", "ខេត្ត / រាជធានី"),
            value = state.province,
            onValueChange = onProvinceChange,
            icon = R.drawable.ic_location,
            placeholder = LanguageManager.getString("Takeo", "តាកែវ"),
            error = state.provinceError?.text,
            enabled = !state.isSaving
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = LanguageManager.getString("What do you farm?", "តើអ្នកធ្វើកសិកម្មអ្វីខ្លះ?"),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.selectableGroup()) {
            FarmingType.entries.forEach { type ->
                FarmingTypeTile(
                    type = type,
                    isSelected = type == selectedFarmingType,
                    onClick = { selectedFarmingType = type },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        state.formError?.let {
            Spacer(modifier = Modifier.height(16.dp))
            FormError(message = it.text)
        }
        Spacer(modifier = Modifier.height(24.dp))
        PrimaryButton(
            text = LanguageManager.getString("Continue", "បន្ត"),
            onClick = onContinueClick,
            isLoading = state.isSaving
        )
    }
}

@Composable
private fun FarmingTypeTile(
    type: FarmingType,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (iconRes, title) = when (type) {
        FarmingType.ANIMALS -> R.drawable.ic_animals to LanguageManager.getString("Animals", "សត្វ")
        FarmingType.VEGETABLES -> R.drawable.ic_vegetables to LanguageManager.getString("Vegetables", "បន្លែ")
        FarmingType.BOTH -> R.drawable.ic_both to LanguageManager.getString("Both", "ទាំងពីរ")
    }
    val colors = MaterialTheme.colorScheme
    val background by animateColorAsState(if (isSelected) FieldGreen else colors.surface, label = "background")
    val content by animateColorAsState(if (isSelected) Color.White else colors.onSurface, label = "content")
    val shape = RoundedCornerShape(18.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .clip(shape)
            .background(background)
            .border(1.dp, if (isSelected) SunGold else colors.outlineVariant, shape)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 16.dp)
    ) {
        Icon(painter = painterResource(iconRes), contentDescription = null, tint = content, modifier = Modifier.size(28.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = content,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FarmSetupScreenPreview() {
    FarmTogetherTheme {
        FarmSetupContent(FarmFormUiState(), {}, {}, {}, {})
    }
}
