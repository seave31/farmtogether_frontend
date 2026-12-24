package com.farmtogether.app.core.ui.components.tab

interface NavigationTabDestination
{
    val route: Int
    val label: Int
    val key: String
    val color: Pair<Int, Int>
    val paint: Pair<Int, Int>
    val icon: NavigationTabIconState
}