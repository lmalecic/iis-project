package com.lmalecic.iis.client.ui.component

import androidx.compose.runtime.Composable
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Arrangement
import com.jakewharton.mosaic.ui.Box
import com.jakewharton.mosaic.ui.Row
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle

/** Keeps the selected option visible and reserves lines for overflow indicators when needed. */
@Composable
internal fun DropdownOptions(
    size: Int,
    selected: Int,
    availableRows: Int,
    option: @Composable (Int) -> Unit,
) {
    if (size <= availableRows) {
        for (index in 0 until size) option(index)
        return
    }

    val up = "↑ ..."
    val down = "↓ ..."
    if (availableRows == 1) {
        Row(horizontalArrangement = Arrangement.spacedBy(1)) {
            if (selected > 0) Text(up, textStyle = TextStyle.Dim)
            Box(Modifier.weight(1f, fill = false)) { option(selected) }
            if (selected < size - 1) Text(down, textStyle = TextStyle.Dim)
        }
        return
    }

    if (availableRows == 2) {
        if (selected == size - 1) Text(up, textStyle = TextStyle.Dim)
        option(selected)
        if (selected < size - 1) {
            Text(if (selected > 0) "$up $down" else down, textStyle = TextStyle.Dim)
        }
        return
    }

    val edgeCount = availableRows - 1
    val visible = when {
        selected < edgeCount -> 0 until edgeCount
        selected >= size - edgeCount -> (size - edgeCount) until size
        else -> {
            val count = availableRows - 2
            val start = (selected - count / 2).coerceIn(1, size - count - 1)
            start until start + count
        }
    }
    if (visible.first > 0) Text(up, textStyle = TextStyle.Dim)
    for (index in visible) option(index)
    if (visible.last < size - 1) Text(down, textStyle = TextStyle.Dim)
}
