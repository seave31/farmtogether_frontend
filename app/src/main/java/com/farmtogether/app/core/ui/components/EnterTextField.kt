package com.farmtogether.app.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Gray
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.farmtogether.app.core.ui.theme.GreenPrimary

@Composable
fun EnterTextField(
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    value: String,
    onValueChange: (String) -> Unit,

    @DrawableRes
    icon: Int,
    iconSize: Dp = 24.dp,
    iconColor: Color = Gray,

    textPlaceHolderTop: String = "",
    textPlaceHolder: String = "",
    textColorPlaceHolder: Color = Gray,

    fontSize: TextUnit = 13.sp,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = fontSize),
    singleLine: Boolean = true,
    enabled: Boolean = true,
    isError: Boolean = false,
    spotColor: Color = Color.DarkGray,
    ambientColor: Color = Color.DarkGray,
    inputStateActiveColor: Color = GreenPrimary,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    var hasFocus by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start,
    ) {
        if (textPlaceHolderTop.isNotEmpty()) {
            TextPlaceHolder(
                modifier = Modifier.padding(start = 5.dp, bottom = 6.dp),
                text = textPlaceHolderTop,
                color = Color.Black,
                fontSize = fontSize
            )
            Spacer(modifier = Modifier.height(height = 4.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 0.5.dp,
                    shape = RoundedCornerShape(size = 16.dp),
                    spotColor = spotColor.copy(alpha = 0.5f),
                    ambientColor = ambientColor
                )
                .background(color = Color.White, shape = RoundedCornerShape(size = 16.dp))
                .border(
                    width = 1.dp,
                    color = if (hasFocus) inputStateActiveColor else Gray.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(size = 16.dp)
                )
                .padding(paddingValues = PaddingValues(start = 5.dp, end = 8.dp, top = 5.dp, bottom = 5.dp)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconPlaceHolder(icon = icon, size = iconSize, color = if (hasFocus) inputStateActiveColor else iconColor)
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                enabled = enabled,
                interactionSource = interactionSource,
                textStyle = textStyle,
                visualTransformation = visualTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next),
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { hasFocus = it.hasFocus },
            ) { innerTextField ->
                OutlinedTextFieldDefaults.DecorationBox(
                    value = value,
                    innerTextField = innerTextField,
                    singleLine = singleLine,
                    enabled = enabled,
                    isError = isError,
                    placeholder = if (value.isBlank()) {
                        { TextPlaceHolder(text = textPlaceHolder, color = textColorPlaceHolder, fontSize = fontSize) }
                    } else {
                        null
                    },
                    interactionSource = interactionSource,
                    visualTransformation = visualTransformation,
                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 3.dp),
                    colors = OutlinedTextFieldDefaults.colors(cursorColor = inputStateActiveColor),
                    container = {
                        TextFieldDefaults.Container(
                            modifier = Modifier.padding(1.dp),
                            shape = RoundedCornerShape(size = 4.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                cursorColor = inputStateActiveColor,
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                errorBorderColor = Color.Transparent,
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            enabled = enabled,
                            isError = isError,
                            interactionSource = interactionSource,
                            focusedIndicatorLineThickness = 0.85.dp,
                            unfocusedIndicatorLineThickness = 0.85.dp,
                        )
                    })
            }
        }
    }
}

@Composable
private fun TextPlaceHolder(modifier: Modifier = Modifier, text: String, color: Color, fontSize: TextUnit) {
    Text(modifier = modifier, text = text, style = MaterialTheme.typography.labelLarge.copy(color = color, fontSize = fontSize))
}

@Composable
private fun IconPlaceHolder(
    @DrawableRes icon: Int,
    color: Color,
    size: Dp
) {
    Box(
        modifier = Modifier
            .wrapContentSize()
            .padding(all = 10.dp)
            .background(color = Gray.copy(alpha = 0.1f), shape = RoundedCornerShape(size = 12.dp))
            .padding(all = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            modifier = Modifier
                .size(size = size)
                .padding(all = 2.dp),
            painter = painterResource(id = icon),
            contentDescription = "Icon PlaceHolder!",
            tint = color
        )
    }
}
