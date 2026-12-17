package com.lmalecic.iis.client.ui.modifier

import com.jakewharton.mosaic.layout.BeyondBoundsLayout
import com.jakewharton.mosaic.layout.BeyondBoundsLayoutProviderModifierNode
import com.jakewharton.mosaic.layout.BringIntoViewModifierNode
import com.jakewharton.mosaic.layout.ContentDrawScope
import com.jakewharton.mosaic.layout.DrawModifier
import com.jakewharton.mosaic.layout.IntrinsicMeasurable
import com.jakewharton.mosaic.layout.LayoutCoordinates
import com.jakewharton.mosaic.layout.LayoutModifier
import com.jakewharton.mosaic.layout.Measurable
import com.jakewharton.mosaic.layout.MeasureResult
import com.jakewharton.mosaic.layout.MeasureScope
import com.jakewharton.mosaic.layout.Remeasurement
import com.jakewharton.mosaic.layout.RemeasurementModifier
import com.jakewharton.mosaic.layout.bringIntoView
import com.jakewharton.mosaic.layout.clipToBounds
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.node.ModifierNodeElement
import com.jakewharton.mosaic.node.requireLayoutCoordinates
import com.jakewharton.mosaic.ui.TextStyle
import com.jakewharton.mosaic.ui.unit.Constraints
import com.jakewharton.mosaic.ui.unit.IntOffset
import com.jakewharton.mosaic.ui.unit.IntRect
import com.jakewharton.mosaic.ui.unit.IntSize
import com.jakewharton.mosaic.ui.unit.constrainHeight
import com.jakewharton.mosaic.ui.unit.constrainWidth
import com.lmalecic.iis.client.ui.state.ScrollState

/** Scrolls focused descendants into view; overflow indicators overlay the first/last row only when needed. */
fun Modifier.verticalScroll(state: ScrollState, showOverflow: Boolean = true): Modifier {
    val remeasurement = ScrollRemeasurementElement()
    return this.clipToBounds()
        .then(ScrollRelocationElement(state, showOverflow, remeasurement))
        .then(remeasurement)
        .then(OverflowIndicator(state, showOverflow))
        .then(VerticalScrollViewport(state))
}

private data class VerticalScrollViewport(val state: ScrollState) : LayoutModifier {
    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        check(constraints.hasBoundedHeight) { "verticalScroll requires a bounded height" }
        val content = measurable.measure(
            constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)
        )
        val width = constraints.constrainWidth(content.width)
        val height = constraints.constrainHeight(content.height)
        state.updateBounds(content.height, height)
        return layout(width, height) { content.place(0, -state.value) }
    }

    override fun minIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int): Int =
        measurable.minIntrinsicWidth(Constraints.Infinity)

    override fun maxIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int): Int =
        measurable.maxIntrinsicWidth(Constraints.Infinity)

    override fun minIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int): Int =
        measurable.minIntrinsicHeight(width)

    override fun maxIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int): Int =
        measurable.maxIntrinsicHeight(width)
}

private data class ScrollRelocationElement(
    val state: ScrollState,
    val showOverflow: Boolean,
    val remeasurement: ScrollRemeasurementElement,
) : ModifierNodeElement<ScrollRelocationNode>() {
    override fun create() = ScrollRelocationNode(state, showOverflow, remeasurement)
    override fun update(node: ScrollRelocationNode) {
        node.state = state
        node.showOverflow = showOverflow
        node.remeasurement = remeasurement
    }
}

private class ScrollRelocationNode(
    var state: ScrollState,
    var showOverflow: Boolean,
    var remeasurement: ScrollRemeasurementElement,
) : Modifier.Node(), BringIntoViewModifierNode, BeyondBoundsLayoutProviderModifierNode {
    // Every row is already measured. Keeping a provider in the focus tree preserves clipped
    // targets so requestFocus and Tab can discover them and trigger bringIntoView.
    override val beyondBoundsLayout = object : BeyondBoundsLayout {
        override fun <T> layout(
            direction: BeyondBoundsLayout.LayoutDirection,
            block: BeyondBoundsLayout.BeyondBoundsScope.() -> T?,
        ): T? {
            if (direction == BeyondBoundsLayout.LayoutDirection.Left ||
                direction == BeyondBoundsLayout.LayoutDirection.Right) return null
            return block(object : BeyondBoundsLayout.BeyondBoundsScope {
                override val hasMoreContent = false
            })
        }
    }

    override suspend fun bringIntoView(childCoordinates: LayoutCoordinates, boundsProvider: () -> IntRect?) {
        if (!isAttached || !childCoordinates.isAttached) return
        val viewport = requireLayoutCoordinates()
        // Revealing a row can make an indicator appear/disappear. Recheck the new visible
        // area after synchronous layout so the focused row never remains behind an overlay.
        while (isAttached && childCoordinates.isAttached) {
            val bounds = boundsProvider() ?: return
            val top = childCoordinates.position.y + bounds.top - viewport.position.y
            val bottom = childCoordinates.position.y + bounds.bottom - viewport.position.y
            val delta = state.deltaToReveal(top, bottom, showOverflow)
            if (!state.scrollBy(delta)) break
            remeasurement.handle?.forceRemeasure()
        }
        // Continue relocation through any enclosing scroll viewport.
        bringIntoView { IntRect(IntOffset.Zero, viewport.size) }
    }
}

private class ScrollRemeasurementElement : RemeasurementModifier {
    var handle: Remeasurement? = null
        private set

    override fun onRemeasurementAvailable(remeasurement: Remeasurement) {
        handle = remeasurement
    }
}

private data class OverflowIndicator(val state: ScrollState, val enabled: Boolean) : DrawModifier {
    override fun ContentDrawScope.draw() {
        drawContent()
        if (!enabled || state.maxValue == 0 || height <= 1 || width == 0) return
        val indicators = state.indicators(enabled)
        if (indicators.top.isNotEmpty()) drawIndicator(0, indicators.top)
        if (indicators.bottom.isNotEmpty()) drawIndicator(height - 1, indicators.bottom)
    }

    private fun ContentDrawScope.drawIndicator(row: Int, label: String) {
        drawRect(char = ' ', topLeft = IntOffset(0, row), size = IntSize(width, 1))
        drawText(row = row, column = 0, string = label.take(width), textStyle = TextStyle.Dim)
    }
}


internal fun ScrollState.deltaToReveal(top: Int, bottom: Int, showOverflow: Boolean = true): Int {
    if (viewportSize == 0) return 0
    val indicators = indicators(showOverflow)
    val visibleTop = if (indicators.top.isNotEmpty()) 1 else 0
    val visibleBottom = viewportSize - if (indicators.bottom.isNotEmpty()) 1 else 0
    return when {
        bottom - top > visibleBottom - visibleTop -> top - visibleTop
        top < visibleTop -> top - visibleTop
        bottom > visibleBottom -> bottom - visibleBottom
        else -> 0
    }
}

private data class ScrollIndicators(val top: String = "", val bottom: String = "")

private fun ScrollState.indicators(enabled: Boolean): ScrollIndicators {
    if (!enabled || maxValue == 0 || viewportSize <= 1) return ScrollIndicators()
    val above = value > 0
    val below = value < maxValue
    // At least one content row must remain visible in a two-row terminal viewport.
    if (viewportSize == 2 && above && below) return ScrollIndicators(bottom = "↑ ... ↓")
    return ScrollIndicators(
        top = if (above) "↑ ..." else "",
        bottom = if (below) "↓ ..." else "",
    )
}
