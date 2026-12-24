package com.farmtogether.app.core.ui.components.button

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.positionChange

suspend fun PointerInputScope.inspectDragGestures(onDragStart: (down: PointerInputChange) -> Unit = {},
                                                  onDragEnd: (change: PointerInputChange) -> Unit = {},
                                                  onDragCancel: () -> Unit = {},
                                                  onDrag: (change: PointerInputChange, dragAmount: Offset) -> Unit
)
{
    awaitEachGesture {
        val initialDown = awaitFirstDown(false, PointerEventPass.Initial)
        val down = awaitFirstDown(false)

        onDragStart(down)
        onDrag(initialDown, Offset.Zero)
        val upEvent = drag(pointerId = initialDown.id, onDrag = { onDrag(it, it.positionChange()) })
        if(upEvent == null)
        {
            onDragCancel()
        } else
        {
            onDragEnd(upEvent)
        }
    }
}