package com.farmtogether.app.feature.farm.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.scene.FarmScene
import com.farmtogether.app.core.ui.scene.SceneControlColor
import com.farmtogether.app.core.ui.theme.FarmTogetherTheme
import com.farmtogether.app.core.ui.theme.FieldGreen
import com.farmtogether.app.core.ui.theme.SunGold
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.feature.community.presentation.CommunityForumSection
import com.farmtogether.app.feature.farm.presentation.components.NavigationCard
import com.farmtogether.app.feature.livestock.presentation.CareScheduleSection
import java.util.Calendar
import java.util.Locale

private val SheetOverlap = 28.dp

/** The farm at this time of day, with everything that needs attention on the sheet below it. */
@Composable
fun HomeScreen(
    userName: String,
    onProfileClick: () -> Unit,
    onFarmsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var hour by remember { mutableIntStateOf(currentHour()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { hour = currentHour() }

    HomeContent(hour, userName, onProfileClick, onFarmsClick, modifier)
}

private fun currentHour(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

@Composable
private fun HomeContent(
    hour: Int,
    userName: String,
    onProfileClick: () -> Unit,
    onFarmsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val sceneHeight = 270.dp + statusBarHeight
    val background = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(background)
    ) {
        Box(modifier = Modifier.verticalScroll(scrollState)) {
            FarmScene(
                sunHeight = sunHeightAt(hour),
                // Keeps the palms clear of the greeting
                headroom = statusBarHeight + 40.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(sceneHeight)
            )
            Column {
                HomeHeader(
                    greeting = greetingAt(hour).text,
                    userName = userName,
                    onProfileClick = onProfileClick,
                    modifier = Modifier
                        .height(sceneHeight - SheetOverlap)
                        .statusBarsPadding()
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                        .background(background)
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    NavigationCard(
                        iconRes = R.drawable.ic_farm,
                        title = LanguageManager.getString("My farms", "កសិដ្ឋានរបស់ខ្ញុំ"),
                        subtitle = LanguageManager.getString("Manage your farms and plots", "គ្រប់គ្រងកសិដ្ឋាន និងដីឡូត៍"),
                        onClick = onFarmsClick
                    )
                    ProfitCard(income = 1_350_000, expense = 645_000)
                    QuickActions()
                    Spacer(modifier = Modifier.height(4.dp))
                    CareScheduleSection()
                    Spacer(modifier = Modifier.height(4.dp))
                    CommunityForumSection()
                }
            }
        }
        // Keeps the clock and battery readable once the content scrolls behind them
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(statusBarHeight)
                .drawBehind {
                    val scrolled = scrollState.value / (sceneHeight - SheetOverlap).toPx()
                    drawRect(background, alpha = scrolled.coerceIn(0f, 1f))
                }
        )
    }
}

@Composable
private fun HomeHeader(
    greeting: String,
    userName: String,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = if (isSystemInDarkTheme()) Color.White else FieldGreen
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = greeting, style = MaterialTheme.typography.titleMedium, color = textColor)
            Text(
                text = userName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box {
            SceneButton {
                Icon(
                    painter = painterResource(R.drawable.ic_bell),
                    contentDescription = LanguageManager.getString("Notifications", "ការជូនដំណឹង"),
                    tint = FieldGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE53935))
            )
        }
        val profileLabel = LanguageManager.getString("Profile", "ប្រវត្តិរូប")
        SceneButton(
            modifier = Modifier
                .clickable(role = Role.Button, onClick = onProfileClick)
                .clearAndSetSemantics { contentDescription = profileLabel }
        ) {
            Text(
                text = userName.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = FieldGreen
            )
        }
    }
}

@Composable
private fun SceneButton(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(SceneControlColor)
            .then(modifier)
    ) {
        content()
    }
}

// TODO: sample numbers until the money API is connected
@Composable
private fun ProfitCard(income: Int, expense: Int) {
    val profit = income - expense
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = FieldGreen,
        contentColor = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = LanguageManager.getString("This month's profit", "ចំណេញខែនេះ"),
                style = MaterialTheme.typography.titleSmall,
                color = Color.White.copy(alpha = 0.8f)
            )
            Text(
                text = formatRiel(profit),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            // All income: what was spent, and what is left of it
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
            ) {
                BarPart(weight = profit, color = SunGold)
                BarPart(weight = expense, color = Color.White.copy(alpha = 0.3f))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row {
                Amount(LanguageManager.getString("Income", "ចំណូល"), income, Modifier.weight(1f))
                Amount(LanguageManager.getString("Expenses", "ចំណាយ"), expense, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RowScope.BarPart(weight: Int, color: Color) = Box(
    modifier = Modifier
        .weight(weight.toFloat())
        .fillMaxHeight()
        .background(color)
)

@Composable
private fun Amount(label: String, riel: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
        Text(text = formatRiel(riel), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

private fun formatRiel(amount: Int): String = "៛" + String.format(Locale.US, "%,d", amount)

@Composable
private fun QuickActions() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        QuickAction(R.drawable.ic_wallet, LanguageManager.getString("+ Money", "+ ចំណាយ"), Modifier.weight(1f))
        QuickAction(R.drawable.ic_both, LanguageManager.getString("+ Care", "+ ថែទាំ"), Modifier.weight(1f))
        QuickAction(R.drawable.ic_person, LanguageManager.getString("+ Post", "+ ប្រកាស"), Modifier.weight(1f))
    }
}

@Composable
private fun QuickAction(iconRes: Int, title: String, modifier: Modifier = Modifier) {
    Surface(
        onClick = { },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp)
        ) {
            Icon(painter = painterResource(iconRes), contentDescription = null, modifier = Modifier.size(26.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    FarmTogetherTheme {
        HomeContent(hour = 8, userName = "Sok Dara", onProfileClick = {}, onFarmsClick = {})
    }
}
