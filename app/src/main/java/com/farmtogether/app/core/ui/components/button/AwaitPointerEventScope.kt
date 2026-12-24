package com.farmtogether.app.core.ui.components.button

import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.util.fastFirstOrNull

suspend inline fun AwaitPointerEventScope.drag(pointerId: PointerId, onDrag: (PointerInputChange) -> Unit): PointerInputChange?
{
    val isPointerUp = currentEvent.changes.fastFirstOrNull { it.id == pointerId }?.pressed != true
    if(isPointerUp)
    {
        return null
    }
    var pointer = pointerId
    while(true)
    {
        val change = awaitDragOrUp(pointer) ?: return null
        if(change.isConsumed)
        {
            return null
        }
        if(change.changedToUpIgnoreConsumed())
        {
            return change
        }
        onDrag(change)
        pointer = change.id
    }
}

suspend inline fun AwaitPointerEventScope.awaitDragOrUp(pointerId: PointerId): PointerInputChange?
{
    var pointer = pointerId
    while(true)
    {
        val event = awaitPointerEvent()
        val dragEvent = event.changes.fastFirstOrNull { it.id == pointer } ?: return null
        if(dragEvent.changedToUpIgnoreConsumed())
        {
            val otherDown = event.changes.fastFirstOrNull { it.pressed }
            if(otherDown == null)
            {
                return dragEvent
            } else
            {
                pointer = otherDown.id
            }
        } else
        {
            val hasDragged = dragEvent.previousPosition != dragEvent.position
            if(hasDragged)
            {
                return dragEvent
            }
        }
    }
}