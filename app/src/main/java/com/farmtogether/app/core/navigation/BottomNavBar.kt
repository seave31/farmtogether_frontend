package com.farmtogether.app.core.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.farmtogether.app.R
import com.farmtogether.app.core.util.LanguageManager

/** Tabs of the main graph, in display order. */
enum class BottomTab(val route: Any, val iconRes: Int, private val labelEn: String, private val labelKm: String) {
    FARM(HomeRoute, R.drawable.ic_farm, "Farm", "កសិដ្ឋាន"),
    LIVESTOCK(LivestockRoute, R.drawable.ic_animals, "Livestock", "សត្វ"),
    MONEY(MoneyRoute, R.drawable.ic_wallet, "Money", "ចំណូល-ចំណាយ"),
    COMMUNITY(CommunityRoute, R.drawable.ic_person, "Community", "សហគមន៍");

    val label: String get() = LanguageManager.getString(labelEn, labelKm)
}

@Composable
fun BottomNavBar(
    selectedTab: BottomTab,
    onTabSelected: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .selectableGroup()
        ) {
            BottomTab.entries.forEach { tab ->
                BottomNavItem(
                    iconRes = tab.iconRes,
                    label = tab.label,
                    isSelected = tab == selectedTab,
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    iconRes: Int,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val pill by animateColorAsState(
        targetValue = if (isSelected) colors.primaryContainer else colors.primaryContainer.copy(alpha = 0f),
        label = "pill"
    )
    val content = if (isSelected) colors.onPrimaryContainer else colors.onSurfaceVariant

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick)
            .padding(vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(pill)
                .padding(horizontal = 18.dp, vertical = 5.dp)
        ) {
            Icon(painter = painterResource(iconRes), contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
