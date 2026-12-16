package com.example.farmtogether.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.farmtogether.R
import com.example.farmtogether.ui.components.EnterTextField
import com.example.farmtogether.ui.components.TextingButtonLiquid
import com.example.farmtogether.ui.components.header.AppHeaderSection
import com.example.farmtogether.ui.theme.FarmTogetherTheme
import com.example.farmtogether.ui.theme.GreenDark
import com.example.farmtogether.ui.theme.GreenPrimary
import com.example.farmtogether.ui.utils.LanguageManager
import com.example.farmtogether.ui.utils.isHasNavigationStatus
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

enum class FarmingType {
    ANIMALS,
    VEGETABLES,
    BOTH
}

@Composable
fun FarmSetupScreen(
    onBackClick: () -> Unit = {},
    onContinueClick: (farmName: String, farmingType: FarmingType) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var farmName by remember { mutableStateOf("Dara Family Farm") }
    var selectedFarmingType by remember { mutableStateOf(FarmingType.BOTH) }
    val backdrop: Backdrop = rememberLayerBackdrop()

    Scaffold(
        topBar = {
            AppHeaderSection(
                modifier = Modifier
                    .background(color = Color.White)
                    .statusBarsPadding(),
                string = R.string.registration_customer_sso,
                icon = R.drawable.icon_rounded_arrow_downward_alt,
                onClick = onBackClick
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                TextingButtonLiquid(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = if(isHasNavigationStatus()) 12.dp else 39.dp),
                    shape = { RoundedCornerShape(size = 26.dp) },
                    backdrop = backdrop,
                    text = LanguageManager.getString("Continue", "បន្ត"),
                    textColor = colorResource(id = R.color.white),
                    textSize = 15.sp,
                    tint = GreenDark,
                    onClick = {
                        onContinueClick(farmName, selectedFarmingType)
                    }
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // Title "Your Farm"
            Text(
                text = LanguageManager.getString("Your farm", "កសិដ្ឋានរបស់អ្នក"),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                ),
                color = GreenDark
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Farm Name Field
            Column {
                Text(
                    text = LanguageManager.getString("Farm name", "ឈ្មោះកសិដ្ឋាន"),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = GreenDark
                )

                Spacer(modifier = Modifier.height(8.dp))

                EnterTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = farmName,
                    onValueChange = { farmName = it },
                    icon = R.drawable.ic_farm,
                    inputStateActiveColor = GreenPrimary,
                    textPlaceHolder = "Dara Family Farm",
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // "What do you farm?"
            Text(
                text = LanguageManager.getString("What do you farm?", "តើអ្នកធ្វើកសិកម្មអ្វីខ្លះ?"),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                ),
                color = GreenDark
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Option 1: Animals
            FarmingTypeCard(
                iconRes = R.drawable.ic_animals,
                title = LanguageManager.getString("Animals", "សត្វ"),
                isSelected = selectedFarmingType == FarmingType.ANIMALS,
                onClick = { selectedFarmingType = FarmingType.ANIMALS }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Option 2: Vegetables
            FarmingTypeCard(
                iconRes = R.drawable.ic_vegetables,
                title = LanguageManager.getString("Vegetables", "បន្លែ"),
                isSelected = selectedFarmingType == FarmingType.VEGETABLES,
                onClick = { selectedFarmingType = FarmingType.VEGETABLES }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Option 3: Both
            FarmingTypeCard(
                iconRes = R.drawable.ic_both,
                title = LanguageManager.getString("Both", "ទាំងពីរ"),
                isSelected = selectedFarmingType == FarmingType.BOTH,
                onClick = { selectedFarmingType = FarmingType.BOTH }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FarmingTypeCard(
    iconRes: Int,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFFDCEDC8) else Color.White,
        animationSpec = tween(200),
        label = "bgColor"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) GreenPrimary else Color(0xFFE2E8F0),
        animationSpec = tween(200),
        label = "borderColor"
    )
    val badgeBgColor by animateColorAsState(
        targetValue = if (isSelected) GreenDark else Color(0xFFF1F8E9),
        animationSpec = tween(200),
        label = "badgeBg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) Color.White else GreenDark,
        animationSpec = tween(200),
        label = "iconTint"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isSelected) 2.dp else 0.5.dp,
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = GreenDark
            )
        }

        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(GreenDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FarmSetupScreenPreview() {
    FarmTogetherTheme {
        FarmSetupScreen()
    }
}
