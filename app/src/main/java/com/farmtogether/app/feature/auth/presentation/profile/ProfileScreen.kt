package com.farmtogether.app.feature.auth.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.components.ConfirmDialog
import com.farmtogether.app.core.ui.components.ErrorView
import com.farmtogether.app.core.ui.components.LoadingView
import com.farmtogether.app.core.ui.components.SecondaryButton
import com.farmtogether.app.core.ui.theme.FarmTogetherTheme
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.feature.auth.domain.model.User
import com.farmtogether.app.feature.auth.presentation.components.AuthTheme
import com.farmtogether.app.feature.auth.presentation.components.FarmScene
import com.farmtogether.app.feature.auth.presentation.components.SceneTopBar

private val AvatarSize = 104.dp
private val SheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ProfileContent(
        state = state,
        onBackClick = onBackClick,
        onRetry = viewModel::load,
        onLogout = viewModel::logout
    )
}

@Composable
private fun ProfileContent(
    state: UiState<User>,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onLogout: () -> Unit
) {
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = LanguageManager.getString("Log out?", "ចាកចេញ?"),
            message = LanguageManager.getString(
                "You will need your phone number and password to log in again.",
                "អ្នកនឹងត្រូវការលេខទូរស័ព្ទ និងពាក្យសម្ងាត់ដើម្បីចូលម្តងទៀត។"
            ),
            confirmText = LanguageManager.getString("Log out", "ចាកចេញ"),
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    val sheetTop = 200.dp + WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    AuthTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            FarmScene(
                sunHeight = 1f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(sheetTop + 40.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = sheetTop)
                    .clip(SheetShape)
                    .background(MaterialTheme.colorScheme.background)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    when (state) {
                        UiState.Loading -> LoadingView(Modifier.padding(top = sheetTop))
                        is UiState.Error -> ErrorView(
                            message = state.message.text,
                            onRetry = onRetry,
                            modifier = Modifier.padding(top = sheetTop)
                        )
                        is UiState.Success -> UserDetails(user = state.data, sheetTop = sheetTop)
                    }
                }
                // Always available, even when the profile can't be loaded
                SecondaryButton(
                    text = LanguageManager.getString("Log out", "ចាកចេញ"),
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )
            }
            SceneTopBar(onBackClick = onBackClick)
        }
    }
}

@Composable
private fun UserDetails(user: User, sheetTop: Dp) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            // The avatar sits on the edge of the sheet
            .padding(top = sheetTop - AvatarSize / 2)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(AvatarSize)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.background)
                .padding(5.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            Text(
                text = user.fullName.take(1).uppercase(),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = user.fullName,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)) {
                DetailRow(R.drawable.ic_phone, LanguageManager.getString("Phone number", "លេខទូរស័ព្ទ"), user.phone)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                DetailRow(R.drawable.ic_email, LanguageManager.getString("Email", "អ៊ីមែល"), user.email)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                DetailRow(R.drawable.ic_location, LanguageManager.getString("Province", "ខេត្ត"), user.province)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DetailRow(iconRes: Int, label: String, value: String?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp)
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value ?: LanguageManager.getString("Not added", "មិនទាន់បញ្ចូល"),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    FarmTogetherTheme {
        ProfileContent(
            state = UiState.Success(
                User(id = "1", fullName = "Sok Dara", phone = "+85512345678")
            ),
            onBackClick = {},
            onRetry = {},
            onLogout = {}
        )
    }
}
