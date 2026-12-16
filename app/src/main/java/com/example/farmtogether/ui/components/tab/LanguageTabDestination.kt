package com.example.farmtogether.ui.components.tab

import com.example.farmtogether.R

data class LanguageTabDestination(
    override val route: Int,
    override val label: Int,
    override val key: String,
    override val color: Pair<Int, Int> = Pair(R.color.color_selected_tab, R.color.color_unselected_tab),
    override val paint: Pair<Int, Int> = Pair(R.color.paint_selected_tab, R.color.paint_unselected_tab),
    override val icon: NavigationTabIconState
) : NavigationTabDestination
