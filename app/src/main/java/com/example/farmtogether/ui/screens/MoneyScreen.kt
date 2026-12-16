package com.example.farmtogether.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.farmtogether.R
import com.example.farmtogether.ui.components.AddTransactionBottomSheet
import com.example.farmtogether.ui.components.AppBottomNavigation
import com.example.farmtogether.ui.theme.FarmTogetherTheme
import com.example.farmtogether.ui.theme.GreenDark
import com.example.farmtogether.ui.theme.GreenPrimary
import com.example.farmtogether.ui.utils.LanguageManager

enum class MoneyFilter {
    ALL,
    ANIMALS,
    VEGETABLES
}

data class TransactionItem(
    val id: Int,
    val iconRes: Int,
    val titleKhmer: String,
    val titleEnglish: String,
    val isIncome: Boolean,
    val amountText: String,
    val dateText: String,
    val categoryLabel: String,
    val filterType: MoneyFilter
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoneyScreen(
    onNavigateHome: () -> Unit = {},
    onNavigateCare: () -> Unit = {},
    onNavigateCommunity: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showAddTransactionSheet by remember { mutableStateOf(false) }

    if (showAddTransactionSheet) {
        AddTransactionBottomSheet(
            onDismissRequest = { showAddTransactionSheet = false },
            onSaveTransaction = { _, _, _, _ ->
                showAddTransactionSheet = false
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddTransactionSheet = true },
                containerColor = GreenDark,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_plus),
                    contentDescription = "Add Transaction",
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        bottomBar = {
            AppBottomNavigation(
                activeTab = 1,
                onTabSelected = { index ->
                    when (index) {
                        0 -> onNavigateHome()
                        2 -> onNavigateCare()
                        3 -> onNavigateCommunity()
                    }
                }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF1F8E9))
        ) {
            MoneyScreenContent()
        }
    }
}

@Composable
fun MoneyScreenContent() {
    var selectedFilter by remember { mutableStateOf(MoneyFilter.ALL) }
    var selectedMonthIndex by remember { mutableStateOf(0) }

    val months = listOf(
        "November 2026" to "វិច្ឆិកា 2026",
        "October 2026" to "តុលា 2026",
        "September 2026" to "កញ្ញា 2026"
    )

    val currentMonthPair = months[selectedMonthIndex]

    val transactions = remember {
        mutableListOf(
            TransactionItem(
                id = 1,
                iconRes = R.drawable.ic_animals,
                titleKhmer = "លក់មាន់សាច់ 40 គីឡូ (ក្រុម A)",
                titleEnglish = "Sold 40 kg Chickens, Batch A",
                isIncome = true,
                amountText = "+៛1,200,000",
                dateText = "20 វិច្ឆិកា",
                categoryLabel = "Animal Sale",
                filterType = MoneyFilter.ANIMALS
            ),
            TransactionItem(
                id = 2,
                iconRes = R.drawable.ic_seed,
                titleKhmer = "ទិញជីកំប៉ុសធម្មជាតិ",
                titleEnglish = "Bought Fertilizer",
                isIncome = false,
                amountText = "-៛95,000",
                dateText = "14 វិច្ឆិកា",
                categoryLabel = "Fertilizer",
                filterType = MoneyFilter.VEGETABLES
            ),
            TransactionItem(
                id = 3,
                iconRes = R.drawable.ic_vegetables,
                titleKhmer = "លក់ត្រកួន វគ្គ ១",
                titleEnglish = "Sold Morning Glory, Plot 1",
                isIncome = true,
                amountText = "+៛150,000",
                dateText = "12 វិច្ឆិកា",
                categoryLabel = "Crop Sale",
                filterType = MoneyFilter.VEGETABLES
            ),
            TransactionItem(
                id = 4,
                iconRes = R.drawable.ic_seed,
                titleKhmer = "ទិញគ្រាប់ពូជបន្លែចម្រុះ",
                titleEnglish = "Bought Vegetable Seeds",
                isIncome = false,
                amountText = "-៛80,000",
                dateText = "08 វិច្ឆិកា",
                categoryLabel = "Seeds",
                filterType = MoneyFilter.VEGETABLES
            ),
            TransactionItem(
                id = 5,
                iconRes = R.drawable.ic_medicine,
                titleKhmer = "ថ្នាំវ៉ាក់សាំងមាន់ (ក្រុម A)",
                titleEnglish = "Chicken Vaccine, Batch A",
                isIncome = false,
                amountText = "-៛120,000",
                dateText = "05 វិច្ឆិកា",
                categoryLabel = "Medicine",
                filterType = MoneyFilter.ANIMALS
            ),
            TransactionItem(
                id = 6,
                iconRes = R.drawable.ic_feed,
                titleKhmer = "ទិញចំណីមាន់ 2 បាវ",
                titleEnglish = "Bought Chicken Feed",
                isIncome = false,
                amountText = "-៛350,000",
                dateText = "03 វិច្ឆិកា",
                categoryLabel = "Feed",
                filterType = MoneyFilter.ANIMALS
            )
        )
    }

    val filteredTransactions = transactions.filter {
        selectedFilter == MoneyFilter.ALL || it.filterType == selectedFilter
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Top Month Picker Header Card
        MonthPickerCard(
            monthTitleEn = currentMonthPair.first,
            monthTitleKm = currentMonthPair.second,
            onPrevClick = {
                if (selectedMonthIndex < months.size - 1) selectedMonthIndex++
            },
            onNextClick = {
                if (selectedMonthIndex > 0) selectedMonthIndex--
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Filter Chips Row
        FilterChipsRow(
            selectedFilter = selectedFilter,
            onFilterSelect = { selectedFilter = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Net Profit Summary Card
        NetProfitSummaryCard()

        Spacer(modifier = Modifier.height(20.dp))

        // Transactions Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = LanguageManager.getString("Transactions", "ប្រតិបត្តិការ"),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                ),
                color = GreenDark
            )

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE2E8F0), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = LanguageManager.getString("Newest", "ថ្មីបំផុត (Newest)"),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Transactions List Cards
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            filteredTransactions.forEach { item ->
                TransactionCard(item = item)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MonthPickerCard(
    monthTitleEn: String,
    monthTitleKm: String,
    onPrevClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPrevClick,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = "Previous Month",
                    tint = GreenDark,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = LanguageManager.getString(monthTitleEn, monthTitleKm),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    ),
                    color = GreenDark
                )
                Text(
                    text = monthTitleEn,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onNextClick,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_forward),
                    contentDescription = "Next Month",
                    tint = GreenDark,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun FilterChipsRow(
    selectedFilter: MoneyFilter,
    onFilterSelect: (MoneyFilter) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Chip 1: All
        FilterChipItem(
            iconRes = R.drawable.ic_check,
            label = LanguageManager.getString("All", "ទាំងអស់"),
            isSelected = selectedFilter == MoneyFilter.ALL,
            onClick = { onFilterSelect(MoneyFilter.ALL) },
            modifier = Modifier.weight(1f)
        )

        // Chip 2: Animals
        FilterChipItem(
            iconRes = R.drawable.ic_animals,
            label = LanguageManager.getString("Animals", "សត្វ"),
            isSelected = selectedFilter == MoneyFilter.ANIMALS,
            onClick = { onFilterSelect(MoneyFilter.ANIMALS) },
            modifier = Modifier.weight(1f)
        )

        // Chip 3: Vegetables
        FilterChipItem(
            iconRes = R.drawable.ic_vegetables,
            label = LanguageManager.getString("Vegetables", "បន្លែ"),
            isSelected = selectedFilter == MoneyFilter.VEGETABLES,
            onClick = { onFilterSelect(MoneyFilter.VEGETABLES) },
            modifier = Modifier.weight(1.2f)
        )
    }
}

@Composable
private fun FilterChipItem(
    iconRes: Int,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isSelected) GreenDark else Color.White
    val contentColor = if (isSelected) Color.White else GreenDark

    Box(
        modifier = modifier
            .shadow(if (isSelected) 2.dp else 0.5.dp, CircleShape)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                1.dp,
                if (isSelected) GreenDark else Color(0xFFE2E8F0),
                CircleShape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 8.dp, horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NetProfitSummaryCard() {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = LanguageManager.getString("Net Profit", "ចំណេញសុទ្ធ / Net Profit"),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = GreenDark
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8F5E9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_wallet),
                        contentDescription = "Wallet",
                        tint = GreenDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "៛705,000",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                ),
                color = GreenDark
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Income & Expense Split Boxes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Income Box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE8F5E9))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_up),
                                contentDescription = "Income",
                                tint = GreenPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = LanguageManager.getString("Income", "ចំណូល Inc."),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = GreenDark
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "+៛1,350,000",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = GreenPrimary
                        )
                        Text(
                            text = LanguageManager.getString("2 Sales", "2 ប្រតិបត្តិការ (Sales)"),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Expense Box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFEBEE))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_down),
                                contentDescription = "Expense",
                                tint = Color(0xFFC62828),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = LanguageManager.getString("Expense", "ចំណាយ Exp."),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = Color(0xFFC62828)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "-៛645,000",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = Color(0xFFC62828)
                        )
                        Text(
                            text = LanguageManager.getString("4 Costs", "4 ប្រតិបត្តិការ (Costs)"),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0))
            Spacer(modifier = Modifier.height(10.dp))

            // Monthly Report Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_report),
                        contentDescription = "Monthly Report",
                        tint = GreenDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = LanguageManager.getString("Monthly Report", "របាយការណ៍ប្រចាំខែ Monthly Report"),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = GreenDark
                    )
                }

                Icon(
                    painter = painterResource(R.drawable.ic_arrow_forward),
                    contentDescription = "View Report",
                    tint = GreenDark,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun TransactionCard(item: TransactionItem) {
    val titleText = LanguageManager.getString(item.titleEnglish, item.titleKhmer)
    val badgeBgColor = if (item.isIncome) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
    val amountColor = if (item.isIncome) GreenPrimary else Color(0xFFC62828)
    val tagBgColor = if (item.isIncome) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
    val tagTextColor = if (item.isIncome) GreenPrimary else Color(0xFFC62828)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(badgeBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(item.iconRes),
                        contentDescription = titleText,
                        tint = tagTextColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        color = GreenDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(tagBgColor)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (item.isIncome) LanguageManager.getString("Income", "ចំណូល Income") else LanguageManager.getString("Expense", "ចំណាយ Expense"),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                ),
                                color = tagTextColor
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = item.dateText,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = item.amountText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = amountColor
                )
                Text(
                    text = item.categoryLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MoneyScreenPreview() {
    FarmTogetherTheme {
        MoneyScreen()
    }
}
