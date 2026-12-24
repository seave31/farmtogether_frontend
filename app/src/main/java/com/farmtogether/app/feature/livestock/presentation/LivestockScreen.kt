package com.farmtogether.app.feature.livestock.presentation

import androidx.compose.foundation.background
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.theme.GreenDark
import com.farmtogether.app.core.util.LanguageManager
import androidx.compose.foundation.layout.statusBarsPadding

@Composable
fun LivestockScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F8E9))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        CareScheduleSection()
    }
}

@Composable
fun CareScheduleSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = LanguageManager.getString("Today's Care Schedule", "ការថែទាំថ្ងៃនេះ"),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = GreenDark
            )

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFFE8F5E9))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = LanguageManager.getString("2 Tasks", "2 ភារកិច្ច"),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = GreenDark
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Schedule Item 1: Animals
        CareScheduleCard(
            iconRes = R.drawable.ic_animals,
            tagText = LanguageManager.getString("Animal", "សត្វ"),
            timeText = "8:00 AM",
            titleText = LanguageManager.getString("Chicken Vaccine - Batch A", "ចាក់វ៉ាក់សាំងមាន់ - ក្រុម A"),
            isChecked = false
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Schedule Item 2: Vegetables
        CareScheduleCard(
            iconRes = R.drawable.ic_vegetables,
            tagText = LanguageManager.getString("Vegetable", "បន្លែ"),
            timeText = "5:00 PM",
            titleText = LanguageManager.getString("Water & Fertilize Morning Glory", "ស្រោចទឹក និងដាក់ជីត្រកួន - វគ្គ ១"),
            isChecked = false
        )
    }
}

@Composable
private fun CareScheduleCard(
    iconRes: Int,
    tagText: String,
    timeText: String,
    titleText: String,
    isChecked: Boolean
) {
    var checkedState by remember { mutableStateOf(isChecked) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { checkedState = !checkedState }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE8F5E9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = tagText,
                        tint = GreenDark,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFF1F8E9))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = tagText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = GreenDark
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "⏰ $timeText",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color(0xFFE65100)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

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
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Check Circle
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (checkedState) GreenDark else Color(0xFFE0E0E0)),
                contentAlignment = Alignment.Center
            ) {
                if (checkedState) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
