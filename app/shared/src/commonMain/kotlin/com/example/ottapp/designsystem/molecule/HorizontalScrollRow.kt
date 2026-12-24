package com.example.ottapp.designsystem.molecule

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Horizontal rail. Only consumes horizontal scroll deltas so a parent
 * [verticalScroll] still receives vertical wheel / trackpad on Web.
 */
@Composable
fun HorizontalScrollRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: @Composable RowScope.() -> Unit,
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = modifier
            .horizontalScroll(scrollState)
            .pointerInput(scrollState) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        if (event.type != PointerEventType.Scroll) continue
                        val change = event.changes.firstOrNull() ?: continue
                        val amount = change.scrollDelta.x
                        if (amount != 0f) {
                            scrollState.dispatchRawDelta(amount)
                            change.consume()
                        }
                    }
                }
            },
        horizontalArrangement = horizontalArrangement,
        content = content,
    )
}
