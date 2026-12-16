package com.example.farmtogether.ui.components.header

import androidx.annotation.DrawableRes
import androidx.compose.ui.text.font.FontWeight
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.farmtogether.R
import com.example.farmtogether.ui.components.button.AppButton

@Composable
fun AppHeaderSection(
    modifier: Modifier = Modifier,
    @StringRes
    string: Int,
    @DrawableRes
    icon: Int,
    iconRotation: Float? = null,
    /** Optional action at the end of the row (e.g. a "Cancel" button). */
    trailing: (@Composable RowScope.() -> Unit)? = null,
    onClick: () -> Unit,
)
{
    Column(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(top = 5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            AppButton(modifier = Modifier.size(45.dp), onClick = onClick) {
                Icon(
                    modifier = Modifier
                        .size(24.dp)
                        .padding(2.dp),
                    painter = painterResource(id = icon),
                    contentDescription = "Button Back!",
                    tint = colorResource(id = R.color.black),
                )
            }
            Text(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .weight(1f),
                text = stringResource(id = string),
                color = colorResource(id = R.color.black),
                fontSize = 13.sp,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if(trailing != null)
            {
                Row(modifier = Modifier.padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) { trailing() }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .height(1.dp)
                .background(Color.Gray.copy(alpha = 0.25f))
        )
    }
}