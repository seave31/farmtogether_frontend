package com.farmtogether.app.feature.farm.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.theme.FarmTogetherTheme
import com.farmtogether.app.core.ui.theme.GreenDark
import com.farmtogether.app.core.ui.theme.GreenLight
import com.farmtogether.app.core.ui.theme.GreenPrimary
import com.farmtogether.app.core.ui.theme.HarvestGold
import com.farmtogether.app.core.util.LanguageManager
import androidx.compose.foundation.layout.statusBarsPadding
import com.farmtogether.app.feature.farm.presentation.components.NavigationCard
import com.farmtogether.app.feature.livestock.presentation.CareScheduleSection
import com.farmtogether.app.feature.community.presentation.CommunityForumSection

@Composable
fun HomeScreen(
    userName: String,
    onProfileClick: () -> Unit,
    onFarmsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F8E9))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Top Header Row
        TopHeaderSection(userName = userName, onProfileClick = onProfileClick)

        Spacer(modifier = Modifier.height(16.dp))

        // Farms and plots
        NavigationCard(
            iconRes = R.drawable.ic_farm,
            title = LanguageManager.getString("My farms", "កសិដ្ឋានរបស់ខ្ញុំ"),
            subtitle = LanguageManager.getString("Manage your farms and plots", "គ្រប់គ្រងកសិដ្ឋាន និងដីឡូត៍"),
            onClick = onFarmsClick
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Financial Profit Card
        FinancialProfitCard()

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Action Grid
        QuickActionGridSection()

        Spacer(modifier = Modifier.height(20.dp))

        // Today's Care Schedule Section
        CareScheduleSection()

        Spacer(modifier = Modifier.height(20.dp))

        // Community Forum Section
        CommunityForumSection()

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun TopHeaderSection(userName: String, onProfileClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_sun),
                contentDescription = "Sun",
                tint = HarvestGold,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = LanguageManager.getString("Good Morning, $userName", "អរុណសួស្តី, $userName"),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                ),
                color = GreenDark
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            // Bell Notification Icon with Red Badge
            Box {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE2E8F0), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_bell),
                        contentDescription = "Notification Bell",
                        tint = GreenDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE53935))
                        .align(Alignment.TopEnd)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // User Avatar
            Image(
                painter = painterResource(R.drawable.app_logo),
                contentDescription = "Profile Avatar",
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, GreenPrimary, CircleShape)
                    .clickable(onClick = onProfileClick)
            )
        }
    }
}

@Composable
private fun FinancialProfitCard() {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = GreenDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = LanguageManager.getString("This Month's Profit", "ចំណេញខែនេះ"),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ),
                    color = Color.White
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_wallet),
                        contentDescription = "Wallet Icon",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Profit Amount
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "៛705,000",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp
                    ),
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "KHR",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = GreenLight,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Income & Expense Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Income
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2E7D32)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_up),
                            contentDescription = "Income",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = LanguageManager.getString("Income", "ចំណូល"),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "៛1,350,000",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = Color.White
                        )
                    }
                }

                // Expense
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFC62828)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_down),
                            contentDescription = "Expense",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = LanguageManager.getString("Expense", "ចំណាយ"),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "៛645,000",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionGridSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        QuickActionButton(
            iconRes = R.drawable.ic_wallet,
            title = LanguageManager.getString("+ Money", "+ ចំណាយ"),
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            iconRes = R.drawable.ic_both,
            title = LanguageManager.getString("+ Care", "+ ថែទាំ"),
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            iconRes = R.drawable.ic_person,
            title = LanguageManager.getString("+ Post", "+ ប្រកាស"),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionButton(
    iconRes: Int,
    title: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.clip(RoundedCornerShape(16.dp)).clickable { }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F8E9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = title,
                    tint = GreenDark,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = GreenDark
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    FarmTogetherTheme {
        HomeScreen(userName = "Sok Dara", onProfileClick = {}, onFarmsClick = {})
    }
}
