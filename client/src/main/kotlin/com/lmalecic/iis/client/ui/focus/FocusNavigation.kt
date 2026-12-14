package com.lmalecic.iis.client.ui.focus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import com.jakewharton.mosaic.focus.FocusRequester
import com.jakewharton.mosaic.focus.FocusState
import com.jakewharton.mosaic.focus.focusRequester
import com.jakewharton.mosaic.focus.focusable
import com.jakewharton.mosaic.focus.onFocusChanged
import com.jakewharton.mosaic.layout.KeyEvent
import com.jakewharton.mosaic.layout.onKeyEvent
import com.jakewharton.mosaic.layout.onPreviewKeyEvent
import com.jakewharton.mosaic.modifier.Modifier

enum class FocusAxis { Horizontal, Vertical }

/** Ordered focus navigation for a group of controls. */
class FocusNavigation internal constructor(
    val axis: FocusAxis,
    private val exit: () -> (() -> Unit)?,
    private val fallbackExit: () -> Unit,
) {
    private data class Target(val order: Int, val requestFocus: (restore: Boolean) -> Boolean)

    private val targets = mutableMapOf<Any, Target>()
    private val targetCount = mutableStateOf(0)
    private var current: Any? = null
    private var parent: FocusNavigation? = null

    internal fun register(requester: FocusRequester, order: Int) {
        if (targets[requester]?.order != order) {
            targets[requester] = Target(order) { requester.requestFocus() }
            targetCount.value = targets.size
        }
    }

    internal fun register(child: FocusNavigation, order: Int) {
        child.parent = this
        targets[child] = Target(order) { restore ->
            if (restore) child.requestCurrent() else child.requestFirst()
        }
        targetCount.value = targets.size
    }

    internal fun unregister(target: Any) {
        if (targets.remove(target) != null) targetCount.value = targets.size
        if (current === target) current = null
        if (target is FocusNavigation) target.parent = null
    }

    internal fun focused(target: Any) {
        current = target
        parent?.focused(this)
    }

    private fun orderedTargets() = targets.entries.sortedBy { it.value.order }

    fun requestFirst(): Boolean = orderedTargets().firstOrNull()?.value?.requestFocus?.invoke(false) ?: false

    fun requestFocus(order: Int): Boolean =
        targets.values.firstOrNull { it.order == order }?.requestFocus?.invoke(true) ?: false

    fun requestCurrent(): Boolean = targets[current]?.requestFocus?.invoke(true) ?: requestFirst()

    internal fun hasTargets(): Boolean =
        targetCount.value > 0 && targets.keys.any { target ->
            target !is FocusNavigation || target.hasTargets()
        }

    /** Save orders instead of requesters, which are detached when the screen leaves composition. */
    internal fun currentPath(): List<Int> {
        val target = current ?: return emptyList()
        val order = targets[target]?.order ?: return emptyList()
        return listOf(order) + (target as? FocusNavigation)?.currentPath().orEmpty()
    }

    internal fun requestPath(path: List<Int>): Boolean {
        val target = targets.entries.firstOrNull { it.value.order == path.firstOrNull() }
            ?: return requestFirst()
        val child = target.key as? FocusNavigation
        val restored = if (child != null) {
            child.requestPath(path.drop(1))
        } else {
            target.value.requestFocus(true)
        }
        return restored || requestFirst()
    }

    private fun requestExit() {
        val handler = exit()
        when {
            handler != null -> handler()
            parent != null -> parent?.requestExit()
            else -> fallbackExit()
        }
    }

    internal fun handle(event: KeyEvent, target: Any): Boolean {
        if (event.ctrl || event.alt || event.shift) return false
        if (event.key == "Escape") {
            requestExit()
            return true
        }
        val offset = when (axis) {
            FocusAxis.Horizontal -> when (event.key) {
                "ArrowLeft" -> -1
                "ArrowRight" -> 1
                "ArrowUp", "ArrowDown" -> return true
                else -> return false
            }
            FocusAxis.Vertical -> when (event.key) {
                "ArrowUp" -> -1
                "ArrowDown" -> 1
                "ArrowLeft", "ArrowRight" -> return parent?.handle(event, this) ?: true
                else -> return false
            }
        }
        return move(target, offset)
    }

    internal fun cycle(forward: Boolean): Boolean = move(current, if (forward) 1 else -1, wrap = true)

    private fun move(target: Any?, offset: Int, wrap: Boolean = false): Boolean {
        val ordered = orderedTargets()
        val index = ordered.indexOfFirst { it.key === target }
        if (index < 0) return false
        val next = index + offset
        val destination = if (wrap) ordered[next.mod(ordered.size)] else ordered.getOrNull(next)
        destination?.value?.requestFocus?.invoke(true)
        // Consume navigation keys at the boundaries of this group.
        return true
    }
}

/** Cycles Tab and Shift+Tab within the given group. */
internal fun Modifier.wrapFocusWithTab(navigation: FocusNavigation, enabled: Boolean = true): Modifier =
    onPreviewKeyEvent { event ->
        when {
            !enabled -> false
            event == KeyEvent("Tab") -> navigation.cycle(forward = true)
            event == KeyEvent("Tab", shift = true) -> navigation.cycle(forward = false)
            else -> false
        }
    }

val LocalFocusNavigation = staticCompositionLocalOf<FocusNavigation?> { null }

@Composable
fun rememberFocusNavigation(
    axis: FocusAxis,
    onExit: (() -> Unit)? = null,
): FocusNavigation {
    val parent = LocalFocusNavigation.current
    val exit = rememberUpdatedState(onExit)
    return remember(axis, parent) {
        FocusNavigation(axis, { exit.value }) {
            parent?.requestCurrent()
        }
    }
}

/**
 * With [orderInParent], the enclosing group treats this group as one focus target. Moving to it
 * restores its last focused control. Escape uses the enclosing group's exit unless overridden.
 */
@Composable
fun FocusNavigationGroup(
    navigation: FocusNavigation,
    orderInParent: Int? = null,
    content: @Composable () -> Unit,
) {
    val parent = LocalFocusNavigation.current
    if (parent != null && orderInParent != null) {
        DisposableEffect(parent, navigation, orderInParent) {
            parent.register(navigation, orderInParent)
            onDispose { parent.unregister(navigation) }
        }
    }
    CompositionLocalProvider(LocalFocusNavigation provides navigation, content = content)
}

/**
 * Use a unique order within the current group. Component key handling runs first, so inputs
 * retain cursor keys. Nested groups return to their parent's last focused control on Escape.
 */
@Composable
fun Modifier.navigationFocusable(
    order: Int,
    enabled: Boolean = true,
    autoFocus: Boolean = false,
    requester: FocusRequester = rememberFocusRequester(),
    onFocusChanged: (FocusState) -> Unit = {},
    onKeyEvent: (KeyEvent) -> Boolean = { false },
): Modifier {
    val navigation = LocalFocusNavigation.current
    DisposableEffect(navigation, requester, enabled) {
        if (enabled) navigation?.register(requester, order)
        onDispose { navigation?.unregister(requester) }
    }
    SideEffect { if (enabled) navigation?.register(requester, order) }
    return this
        .focusRequester(requester)
        .onFocusChanged {
            if (it.isFocused) navigation?.focused(requester)
            onFocusChanged(it)
        }
        .onKeyEvent {
            onKeyEvent(it) || navigation?.handle(it, requester) == true
        }
        .focusable(enabled = enabled, autoFocus = autoFocus)
}
