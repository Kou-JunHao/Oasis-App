/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.xiaotong6666.uihelper.chrome

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.mode.UiMode
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

private sealed interface PagerMotionEvent {
    data class Delta(val x: Float) : PagerMotionEvent
    data class Finish(val velocityX: Float) : PagerMotionEvent
}

/** Registry of root-coordinate regions whose gestures belong to child content, not the shell pager. */
internal class PagerSwipeExclusionRegistry {
    private val regions = linkedMapOf<Any, () -> Rect?>()
    private val ownerPages = mutableStateMapOf<Any, Int>()

    fun attach(owner: Any, page: Int) {
        if (ownerPages[owner] != page) ownerPages[owner] = page
    }

    fun update(owner: Any, page: Int, currentBoundsInRoot: () -> Rect?) {
        attach(owner, page)
        regions[owner] = currentBoundsInRoot
    }

    fun remove(owner: Any) {
        regions.remove(owner)
        ownerPages.remove(owner)
    }

    fun hasRegions(page: Int): Boolean = ownerPages.values.any { it == page }

    fun contains(page: Int, positionInRoot: Offset): Boolean = regions.any { (owner, currentBoundsInRoot) ->
        ownerPages[owner] == page && currentBoundsInRoot()?.contains(positionInRoot) == true
    }
}

internal val LocalPagerSwipeExclusionRegistry = compositionLocalOf<PagerSwipeExclusionRegistry?> { null }
internal val LocalPagerSwipeExclusionPage = compositionLocalOf<Int?> { null }

/**
 * Marks a chart/map/canvas region as owning every gesture that starts inside its laid-out bounds.
 * The parent shell still allows horizontal tab swipes everywhere else.
 *
 * Unlike child-side pointer consumption, this only registers geometry. The shell performs the
 * arbitration before its own pager drag recognizer can latch the pointer, so custom `pointerInput`
 * and `transformable` children keep their full pan/pinch streams.
 */
@Composable
fun pagerSwipeExclusion(): Modifier {
    val registry = LocalPagerSwipeExclusionRegistry.current ?: return Modifier
    val page = LocalPagerSwipeExclusionPage.current ?: return Modifier
    val owner = remember { Any() }
    DisposableEffect(registry, owner, page) {
        // Register the owner before the first layout; only placed, attached regions can be hit.
        registry.attach(owner, page)
        onDispose { registry.remove(owner) }
    }
    return Modifier.onGloballyPositioned { coordinates ->
        registry.update(owner, page) {
            // The region can move during lazy scrolling. Read its current clipped bounds on down.
            if (coordinates.isAttached) coordinates.boundsInRoot() else null
        }
    }
}

/**
 * Keep one recognizer across a mixed MIUIX pager. CrossAxis settles in a separate scroll
 * mutation after a drag, so detaching it at a transient settledPage can cancel that snap.
 * Touches on the region-aware owner still check only the originating page's exclusions.
 */
internal fun usesRegionAwarePager(
    uiMode: UiMode,
    policies: List<NavigationShellPagerGesturePolicy>,
    settledPage: Int,
): Boolean {
    val regionAware = NavigationShellPagerGesturePolicy.RegionAware
    val canChangeOwner = regionAware in policies && NavigationShellPagerGesturePolicy.Default in policies
    return (uiMode == UiMode.Miuix && canChangeOwner) || policies.getOrNull(settledPage) == regionAware
}

/** Parent-side pager drag that checks the current page's registered interactive regions. */
@Composable
internal fun Modifier.pagerSwipeExclusionHost(
    registry: PagerSwipeExclusionRegistry,
    page: Int,
    pagerState: PagerState,
    enabled: Boolean,
    settleAnimationSpec: AnimationSpec<Float> = spring(stiffness = Spring.StiffnessMediumLow),
): Modifier {
    val layoutDirection = LocalLayoutDirection.current
    val hostCoordinates = remember { mutableStateOf<LayoutCoordinates?>(null) }
    val latestPage = rememberUpdatedState(page)
    val latestEnabled = rememberUpdatedState(enabled)
    return this
        .onGloballyPositioned { hostCoordinates.value = it }
        .pointerInput(registry, pagerState, layoutDirection, settleAnimationSpec) {
            val minimumVelocity = 400.dp.toPx()
            coroutineScope {
                val gestureScope = this
                var motionJob: Job? = null
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Main)
                    // Decide ownership on down, without replacing the handler when settledPage
                    // changes while the current gesture is finishing.
                    if (!latestEnabled.value) return@awaitEachGesture
                    val positionInRoot = hostCoordinates.value
                        ?.takeIf { it.isAttached }
                        ?.localToRoot(down.position)
                        ?: return@awaitEachGesture
                    if (registry.contains(latestPage.value, positionInRoot)) return@awaitEachGesture

                    val velocityTracker = VelocityTracker().apply { addPointerInputChange(down) }
                    val touchSlop = viewConfiguration.touchSlop
                    var accumulated = Offset.Zero
                    var trackedId = down.id

                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Main)
                        val change = event.changes.firstOrNull { it.id == trackedId }
                            ?: event.changes.firstOrNull { it.pressed }
                            ?: return@awaitEachGesture
                        trackedId = change.id
                        velocityTracker.addPointerInputChange(change)
                        if (change.changedToUpIgnoreConsumed()) return@awaitEachGesture
                        if (change.isConsumed) return@awaitEachGesture

                        accumulated += change.positionChange()
                        if (accumulated.getDistance() < touchSlop) continue
                        if (abs(accumulated.x) <= abs(accumulated.y)) return@awaitEachGesture
                        change.consume()

                        // A new horizontal drag takes over from the currently displayed position.
                        // Only another horizontal pager gesture may interrupt this motion; a
                        // vertical child gesture must not cancel a pending snap and strand the
                        // pager between pages.
                        motionJob?.cancel()
                        motionJob = null

                        val directionSign = if (
                            (layoutDirection == LayoutDirection.Rtl) xor pagerState.layoutInfo.reverseLayout
                        ) {
                            1f
                        } else {
                            -1f
                        }

                        val events = Channel<PagerMotionEvent>(Channel.UNLIMITED)
                        motionJob = gestureScope.launch(start = CoroutineStart.UNDISPATCHED) {
                            try {
                                // Keep drag and settle in the same mutation. Releasing the mutation
                                // between them can change settledPage and the gesture owner.
                                pagerState.scroll(MutatePriority.UserInput) {
                                    for (motionEvent in events) {
                                        when (motionEvent) {
                                            is PagerMotionEvent.Delta -> scrollBy(motionEvent.x * directionSign)

                                            is PagerMotionEvent.Finish -> pagerState.settleRegionAwarePagerSwipe(
                                                scope = this,
                                                velocity = motionEvent.velocityX * directionSign,
                                                minimumVelocity = minimumVelocity,
                                                animationSpec = settleAnimationSpec,
                                            )
                                        }
                                    }
                                }
                            } finally {
                                // A tab click or later drag may preempt this mutation. The old job
                                // should release its queue, not snap over the newer motion.
                                events.cancel()
                            }
                        }
                        events.trySend(PagerMotionEvent.Delta(accumulated.x))
                        var releaseVelocity = 0f
                        try {
                            while (true) {
                                val dragEvent = awaitPointerEvent(pass = PointerEventPass.Main)
                                val dragChange = dragEvent.changes.firstOrNull { it.id == trackedId }
                                    ?: dragEvent.changes.firstOrNull { it.pressed }
                                    ?: break
                                trackedId = dragChange.id
                                // A synthetic cancel or a child taking ownership must not fling.
                                if (dragChange.isConsumed) break
                                velocityTracker.addPointerInputChange(dragChange)
                                if (dragChange.changedToUpIgnoreConsumed()) {
                                    releaseVelocity = velocityTracker.calculateVelocity().x
                                    break
                                }
                                val deltaX = dragChange.positionChange().x
                                dragChange.consume()
                                events.trySend(PagerMotionEvent.Delta(deltaX))
                            }
                        } finally {
                            events.trySend(PagerMotionEvent.Finish(releaseVelocity))
                            events.close()
                        }
                        return@awaitEachGesture
                    }
                }
            }
        }
}

/** Uses the same target calculation and final in-mutation snap as MIUIX's pager. */
private suspend fun PagerState.settleRegionAwarePagerSwipe(
    scope: ScrollScope,
    velocity: Float,
    minimumVelocity: Float,
    animationSpec: AnimationSpec<Float>,
): Unit = with(scope) {
    val target = regionAwarePagerTargetPage(
        position = currentPage + currentPageOffsetFraction,
        velocity = velocity,
        minimumVelocity = minimumVelocity,
        pageCount = pageCount,
    ) ?: return@with
    updateTargetPage(target)
    val pageSize = layoutInfo.pageSize + layoutInfo.pageSpacing
    if (pageSize > 0) {
        val distance = getOffsetDistanceInPages(target) * pageSize
        var previousValue = 0f
        animate(
            initialValue = 0f,
            targetValue = distance,
            initialVelocity = velocity,
            animationSpec = animationSpec,
        ) { value, _ ->
            previousValue += scrollBy(value - previousValue)
        }
    }
    if (pageCount > 0) updateCurrentPage(target.coerceAtMost(pageCount - 1))
}

internal fun regionAwarePagerTargetPage(
    position: Float,
    velocity: Float,
    minimumVelocity: Float,
    pageCount: Int,
): Int? {
    if (pageCount <= 0) return null
    val target = when {
        velocity > minimumVelocity -> ceil(position).toInt()
        velocity < -minimumVelocity -> floor(position).toInt()
        else -> position.roundToInt()
    }
    return target.coerceIn(0, pageCount - 1)
}
