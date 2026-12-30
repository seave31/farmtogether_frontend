package com.farmtogether.app.feature.farm.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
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
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.feature.community.domain.model.QuestionSummary
import com.farmtogether.app.feature.community.presentation.components.LatestQuestions
import com.farmtogether.app.feature.farm.presentation.components.NavigationCard
import com.farmtogether.app.feature.livestock.domain.model.DueCare
import com.farmtogether.app.feature.livestock.presentation.components.CareSection
import com.farmtogether.app.feature.money.domain.model.Currency
import com.farmtogether.app.feature.money.domain.model.MoneyTotals
import com.farmtogether.app.feature.money.presentation.components.MoneySummaryCard
import java.util.Calendar

private val SheetOverlap = 28.dp

/** The farm at this time of day, with everything that needs attention on the sheet below it. */
@Composable
fun HomeScreen(
    userName: String,
    /** This month's money on all farms together. */
    totals: UiState<List<MoneyTotals>>,
    care: UiState<List<DueCare>>,
    questions: UiState<List<QuestionSummary>>,
    onRetry: () -> Unit,
    onProfileClick: () -> Unit,
    onFarmsClick: () -> Unit,
    onMoneyClick: () -> Unit,
    onAddMoneyClick: () -> Unit,
    onCareClick: (DueCare) -> Unit,
    onAddCareClick: () -> Unit,
    onAllCareClick: () -> Unit,
    onQuestionClick: (questionId: String) -> Unit,
    onAskClick: () -> Unit,
    onAllQuestionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var hour by remember { mutableIntStateOf(currentHour()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { hour = currentHour() }

    HomeContent(
        hour = hour,
        userName = userName,
        totals = totals,
        care = care,
        questions = questions,
        onRetry = onRetry,
        onProfileClick = onProfileClick,
        onFarmsClick = onFarmsClick,
        onMoneyClick = onMoneyClick,
        onAddMoneyClick = onAddMoneyClick,
        onCareClick = onCareClick,
        onAddCareClick = onAddCareClick,
        onAllCareClick = onAllCareClick,
        onQuestionClick = onQuestionClick,
        onAskClick = onAskClick,
        onAllQuestionsClick = onAllQuestionsClick,
        modifier = modifier
    )
}

private fun currentHour(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

@Composable
private fun HomeContent(
    hour: Int,
    userName: String,
    totals: UiState<List<MoneyTotals>>,
    care: UiState<List<DueCare>>,
    questions: UiState<List<QuestionSummary>>,
    onRetry: () -> Unit,
    onProfileClick: () -> Unit,
    onFarmsClick: () -> Unit,
    onMoneyClick: () -> Unit,
    onAddMoneyClick: () -> Unit,
    onCareClick: (DueCare) -> Unit,
    onAddCareClick: () -> Unit,
    onAllCareClick: () -> Unit,
    onQuestionClick: (questionId: String) -> Unit,
    onAskClick: () -> Unit,
    onAllQuestionsClick: () -> Unit,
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
                    MoneySummaryCard(
                        title = LanguageManager.getString("This month's profit", "ចំណេញខែនេះ"),
                        totals = totals,
                        onRetry = onRetry,
                        onClick = onMoneyClick
                    )
                    QuickActions(onAddMoneyClick, onAddCareClick, onAskClick)
                    Spacer(modifier = Modifier.height(4.dp))
                    CareSection(
                        care = care,
                        onCareClick = onCareClick,
                        onRetry = onRetry,
                        limit = 3,
                        onShowAll = onAllCareClick
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LatestQuestions(questions, onQuestionClick, onRetry, onShowAll = onAllQuestionsClick)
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

@Composable
private fun QuickActions(onAddMoneyClick: () -> Unit, onAddCareClick: () -> Unit, onAskClick: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        QuickAction(R.drawable.ic_wallet, LanguageManager.getString("+ Money", "+ ប្រាក់"), onAddMoneyClick, Modifier.weight(1f))
        QuickAction(R.drawable.ic_both, LanguageManager.getString("+ Care", "+ ថែទាំ"), onAddCareClick, Modifier.weight(1f))
        QuickAction(R.drawable.ic_person, LanguageManager.getString("+ Post", "+ ប្រកាស"), onAskClick, Modifier.weight(1f))
    }
}

@Composable
private fun QuickAction(iconRes: Int, title: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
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
        HomeContent(
            hour = 8,
            userName = "Sok Dara",
            totals = UiState.Success(listOf(MoneyTotals(Currency.KHR, income = 1_350_000.0, expense = 645_000.0))),
            care = UiState.Success(emptyList()),
            questions = UiState.Success(emptyList()),
            onRetry = {},
            onProfileClick = {},
            onFarmsClick = {},
            onMoneyClick = {},
            onAddMoneyClick = {},
            onCareClick = {},
            onAddCareClick = {},
            onAllCareClick = {},
            onQuestionClick = {},
            onAskClick = {},
            onAllQuestionsClick = {}
        )
    }
}
