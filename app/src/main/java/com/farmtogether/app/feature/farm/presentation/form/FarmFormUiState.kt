package com.farmtogether.app.feature.farm.presentation.form

import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.UiText

data class FarmFormUiState(
    /** Success straight away for a new farm; for an existing one, once its values are filled in. */
    val loaded: UiState<Unit> = UiState.Success(Unit),
    val isEditing: Boolean = false,
    val name: String = "",
    val province: String = "",
    val area: String = "",
    val nameError: UiText? = null,
    val provinceError: UiText? = null,
    val areaError: UiText? = null,
    val formError: UiText? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
)
