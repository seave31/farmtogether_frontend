package com.farmtogether.app.feature.money.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.EnterTextField
import com.farmtogether.app.core.ui.components.TextingButtonLiquid
import com.farmtogether.app.core.ui.theme.GreenDark
import com.farmtogether.app.core.ui.theme.GreenPrimary
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.isHasNavigationStatus
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionBottomSheet(
    onDismissRequest: () -> Unit,
    onSaveTransaction: (
        isIncome: Boolean,
        amount: String,
        description: String,
        category: String
    ) -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState()
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        AddTransactionSheetContent(
            onDismiss = onDismissRequest,
            onSaveTransaction = onSaveTransaction
        )
    }
}

@Composable
fun AddTransactionSheetContent(
    onDismiss: () -> Unit,
    onSaveTransaction: (
        isIncome: Boolean,
        amount: String,
        description: String,
        category: String
    ) -> Unit
) {
    var isIncome by remember { mutableStateOf(true) }
    var amountText by remember { mutableStateOf("") }
    var descriptionText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Animal Sale") }

    val categories = if (isIncome) {
        listOf("Animal Sale", "Crop Sale", "Other Income")
    } else {
        listOf("Fertilizer", "Seeds", "Medicine", "Feed", "Equipment")
    }

    val backdrop: Backdrop = rememberLayerBackdrop()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = if (isHasNavigationStatus()) 12.dp else 24.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        // Sheet Drag Handle / Header Title
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE2E8F0))
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = LanguageManager.getString("Add New Transaction", "បន្ថែមប្រតិបត្តិការថ្មី"),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            ),
            color = GreenDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = LanguageManager.getString("Log your income or expense", "កត់ត្រាចំណូល ឬចំណាយកសិដ្ឋាន"),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Type Selector Switch (Income vs Expense)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF1F8E9), CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Income Button
            val incomeBg = if (isIncome) GreenPrimary else Color.Transparent
            val incomeText = if (isIncome) Color.White else GreenDark
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(incomeBg)
                    .clickable {
                        isIncome = true
                        selectedCategory = "Animal Sale"
                    }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_up),
                        contentDescription = "Income",
                        tint = incomeText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = LanguageManager.getString("+ Income", "+ ចំណូល"),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        color = incomeText
                    )
                }
            }

            // Expense Button
            val expenseBg = if (!isIncome) Color(0xFFC62828) else Color.Transparent
            val expenseText = if (!isIncome) Color.White else Color(0xFFC62828)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(expenseBg)
                    .clickable {
                        isIncome = false
                        selectedCategory = "Fertilizer"
                    }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_down),
                        contentDescription = "Expense",
                        tint = expenseText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = LanguageManager.getString("- Expense", "- ចំណាយ"),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        color = expenseText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Amount Field
        EnterTextField(
            modifier = Modifier.fillMaxWidth(),
            keyboardType = KeyboardType.Number,
            icon = R.drawable.ic_wallet,
            inputStateActiveColor = if (isIncome) GreenPrimary else Color(0xFFC62828),
            textPlaceHolderTop = LanguageManager.getString("Amount (KHR)", "ចំនួនទឹកប្រាក់ (រៀល)"),
            textPlaceHolder = "0.00 ៛ KHR",
            value = amountText,
            fontSize = 14.sp,
            onValueChange = { amountText = it }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Description Field
        EnterTextField(
            modifier = Modifier.fillMaxWidth(),
            keyboardType = KeyboardType.Text,
            icon = R.drawable.ic_farm,
            inputStateActiveColor = GreenPrimary,
            textPlaceHolderTop = LanguageManager.getString("Description", "បរិយាយ / ឈ្មោះប្រតិបត្តិការ"),
            textPlaceHolder = LanguageManager.getString("e.g. Sold 40kg Chickens", "ឧ. លក់មាន់សាច់ 40 គីឡូ"),
            value = descriptionText,
            fontSize = 14.sp,
            onValueChange = { descriptionText = it }
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Category Chips Label
        Text(
            text = LanguageManager.getString("Category", "ប្រភេទ"),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            ),
            color = GreenDark
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Category Chips Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                val isSelected = category == selectedCategory
                val chipBg = if (isSelected) GreenDark else Color(0xFFF1F8E9)
                val chipText = if (isSelected) Color.White else GreenDark

                Box(
                    modifier = Modifier
                        .shadow(if (isSelected) 2.dp else 0.dp, CircleShape)
                        .clip(CircleShape)
                        .background(chipBg)
                        .border(1.dp, if (isSelected) GreenDark else Color(0xFFE2E8F0), CircleShape)
                        .clickable { selectedCategory = category }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = chipText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Save Button
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TextingButtonLiquid(
                modifier = Modifier.fillMaxWidth(),
                shape = { RoundedCornerShape(size = 26.dp) },
                backdrop = backdrop,
                text = LanguageManager.getString("Save Transaction", "រក្សាទុកប្រតិបត្តិការ"),
                textColor = colorResource(id = R.color.white),
                textSize = 15.sp,
                tint = if (isIncome) GreenPrimary else Color(0xFFC62828),
                onClick = {
                    onSaveTransaction(
                        isIncome,
                        amountText,
                        descriptionText,
                        selectedCategory
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Cancel Button
        OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = LanguageManager.getString("Cancel", "បោះបង់"),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Gray
                )
            )
        }
    }
}
