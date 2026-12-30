package com.farmtogether.app.feature.community.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.theme.FieldGreen
import com.farmtogether.app.core.ui.theme.SunGold
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.core.util.timeAgo
import com.farmtogether.app.feature.community.domain.model.Author

fun Author.displayName(): String =
    if (id != null) name else LanguageManager.getString("Deleted user", "អ្នកប្រើដែលបានលុប")

/** Who wrote a post and when, with their initial in a circle. */
@Composable
fun AuthorRow(
    author: Author,
    createdAt: String,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val name = author.displayName()
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.fillMaxWidth()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(colors.primaryContainer)
        ) {
            Text(
                text = name.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onPrimaryContainer
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = timeAgo(createdAt).text,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
        trailing()
    }
}

/** A small rounded label, such as "Solved". */
@Composable
fun Badge(text: String, containerColor: Color, contentColor: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = contentColor,
        modifier = Modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
fun SolvedBadge(text: String) = Badge(text, SunGold, FieldGreen)

/** Up and down arrows around the score. [onVote] gets 1 or -1, or 0 when the user takes their vote back. */
@Composable
fun VoteBar(score: Int, myVote: Int, enabled: Boolean, onVote: (value: Int) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        VoteButton(
            icon = R.drawable.ic_arrow_up,
            description = LanguageManager.getString("Helpful", "មានប្រយោជន៍"),
            isSelected = myVote == 1,
            enabled = enabled,
            onClick = { onVote(if (myVote == 1) 0 else 1) }
        )
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        VoteButton(
            icon = R.drawable.ic_arrow_down,
            description = LanguageManager.getString("Not helpful", "គ្មានប្រយោជន៍"),
            isSelected = myVote == -1,
            enabled = enabled,
            onClick = { onVote(if (myVote == -1) 0 else -1) }
        )
    }
}

@Composable
private fun VoteButton(
    @DrawableRes icon: Int,
    description: String,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val content = if (isSelected) colors.onPrimaryContainer else colors.onSurfaceVariant
    IconButton(
        onClick = onClick,
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = if (isSelected) colors.primaryContainer else Color.Transparent,
            contentColor = content,
            disabledContentColor = content.copy(alpha = 0.35f)
        ),
        modifier = Modifier.semantics { selected = isSelected }
    ) {
        Icon(painter = painterResource(icon), contentDescription = description, modifier = Modifier.size(20.dp))
    }
}

/** "#rice #pests" */
@Composable
fun TagLine(tags: List<String>, modifier: Modifier = Modifier) {
    if (tags.isEmpty()) return
    Text(
        text = tags.joinToString("  ") { "#$it" },
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier
    )
}
