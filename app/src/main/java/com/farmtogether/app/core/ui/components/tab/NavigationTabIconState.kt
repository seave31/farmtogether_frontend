package com.farmtogether.app.core.ui.components.tab

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavigationTabIconState
{
    data class Vector(
        val default: ImageVector,
        val after: ImageVector? = null
    ) : NavigationTabIconState()

    data class Resource(
        @param:DrawableRes val default: Int,
        @param:DrawableRes val after: Int? = null
    ) : NavigationTabIconState()

    data class Image(
        @param:DrawableRes val default: Int,
        @param:DrawableRes val after: Int? = null
    ) : NavigationTabIconState()
}