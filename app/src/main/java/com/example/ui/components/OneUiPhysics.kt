package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.tanh

/**
 * Samsung One UI 9 inspired 90Hz/120Hz elastic overscroll stretch & rubber-band bounce.
 * Uses synchronous float updates during finger drag (zero coroutine churn, zero 1-frame lag)
 * and a single GPU-driven spring animation on release.
 */
@Stable
class OneUiElasticOverscrollState(
    private val scope: CoroutineScope
) {
    private var rawPullPx by mutableFloatStateOf(0f)
    private var settleJob: Job? = null

    val offsetPx: Float get() = rawPullPx

    private val maxPullPx = 148f

    private val bounceBackSpec = spring<Float>(
        dampingRatio = 0.64f,
        stiffness = 460f
    )

    private val impactBounceSpec = spring<Float>(
        dampingRatio = 0.60f,
        stiffness = 480f
    )

    fun visualTranslationPx(): Float {
        val v = rawPullPx
        if (v == 0f) return 0f
        return maxPullPx * tanh(v / (maxPullPx * 1.4f))
    }

    fun visualStretchScaleY(): Float {
        val ratio = abs(visualTranslationPx()) / maxPullPx
        return 1f + (ratio * 0.042f)
    }

    private fun cancelSettle() {
        settleJob?.cancel()
        settleJob = null
    }

    private fun animateBackToRest(initialVelocity: Float = 0f, spec: androidx.compose.animation.core.AnimationSpec<Float> = bounceBackSpec) {
        cancelSettle()
        val start = rawPullPx
        if (abs(start) < 0.25f) {
            rawPullPx = 0f
            return
        }
        settleJob = scope.launch {
            animate(
                initialValue = start,
                targetValue = 0f,
                initialVelocity = initialVelocity,
                animationSpec = spec
            ) { value, _ ->
                rawPullPx = value
            }
            rawPullPx = 0f
        }
    }

    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (source != NestedScrollSource.UserInput) return Offset.Zero
            val current = rawPullPx
            if (current == 0f) return Offset.Zero

            cancelSettle()
            val deltaY = available.y
            if (current > 0f && deltaY < 0f) {
                val next = (current + deltaY).coerceAtLeast(0f)
                val consumed = next - current
                rawPullPx = next
                return Offset(0f, consumed)
            }
            if (current < 0f && deltaY > 0f) {
                val next = (current + deltaY).coerceAtMost(0f)
                val consumed = next - current
                rawPullPx = next
                return Offset(0f, consumed)
            }
            return Offset.Zero
        }

        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource
        ): Offset {
            if (source != NestedScrollSource.UserInput) return Offset.Zero
            val leftoverY = available.y
            if (abs(leftoverY) < 0.1f) return Offset.Zero

            cancelSettle()
            rawPullPx = (rawPullPx + leftoverY * 0.52f).coerceIn(-maxPullPx * 2.1f, maxPullPx * 2.1f)
            return Offset(0f, leftoverY)
        }

        override suspend fun onPreFling(available: Velocity): Velocity {
            if (abs(rawPullPx) > 0.5f) {
                animateBackToRest(initialVelocity = available.y * 0.15f)
                return Velocity(0f, available.y * 0.4f)
            }
            return Velocity.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            val remainingVelocityY = available.y
            if (abs(remainingVelocityY) > 320f && abs(rawPullPx) < 4f) {
                cancelSettle()
                val impulse = (remainingVelocityY * 0.02f).coerceIn(-84f, 84f)
                settleJob = scope.launch {
                    animate(
                        initialValue = 0f,
                        targetValue = impulse,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = 680f
                        )
                    ) { value, _ ->
                        rawPullPx = value
                    }
                    animate(
                        initialValue = rawPullPx,
                        targetValue = 0f,
                        animationSpec = impactBounceSpec
                    ) { value, _ ->
                        rawPullPx = value
                    }
                    rawPullPx = 0f
                }
                return available
            } else if (abs(rawPullPx) > 0.5f) {
                animateBackToRest()
            }
            return Velocity.Zero
        }
    }
}

@Composable
fun rememberOneUiElasticOverscrollState(): OneUiElasticOverscrollState {
    val scope = rememberCoroutineScope()
    return remember(scope) { OneUiElasticOverscrollState(scope) }
}

fun Modifier.oneUiElasticOverscroll(state: OneUiElasticOverscrollState): Modifier = this
    .nestedScroll(state.nestedScrollConnection)
    .graphicsLayer {
        val ty = state.visualTranslationPx()
        translationY = ty
        if (abs(ty) > 0.25f) {
            scaleY = state.visualStretchScaleY()
            transformOrigin = TransformOrigin(0.5f, if (ty >= 0f) 0f else 1f)
        } else {
            scaleY = 1f
        }
    }

/**
 * Smooth vertical slide-and-bounce text ticker for dynamic currency amounts and cart counters.
 */
@Composable
fun OneUiRollingText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    directionHint: Int = 1
) {
    val dir = if (directionHint >= 0) 1 else -1
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (fadeIn(tween(110)) + slideInVertically(
                animationSpec = spring(dampingRatio = 0.74f, stiffness = 600f),
                initialOffsetY = { (it * 0.34f * dir).toInt() }
            )) togetherWith (fadeOut(tween(75)) + slideOutVertically(
                animationSpec = tween(90),
                targetOffsetY = { (-it * 0.28f * dir).toInt() }
            ))
        },
        label = "oneUiRollingText",
        modifier = modifier
    ) { value ->
        Text(
            text = value,
            style = style,
            color = color
        )
    }
}
