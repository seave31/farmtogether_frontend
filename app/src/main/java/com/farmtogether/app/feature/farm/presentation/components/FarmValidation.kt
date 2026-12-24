package com.farmtogether.app.feature.farm.presentation.components

import com.farmtogether.app.core.util.UiText
import com.farmtogether.app.core.util.parseArea

fun requiredError(value: String, message: UiText): UiText? = if(value.isBlank()) message else null

/** Area is optional, so blank is fine. */
fun areaError(area: String): UiText? =
    if(area.isBlank() || parseArea(area) != null) null
    else UiText("Enter hectares, for example 2.5", "សូមបញ្ចូលជាហិកតា ឧទាហរណ៍ 2.5")
