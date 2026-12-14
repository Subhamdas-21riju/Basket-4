package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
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
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign
import kotlin.math.tanh

/**
 * Samsung One UI 9 inspired 90Hz/120Hz elastic overscroll stretch & rubber-band bounce.
 * Runs exclusively via GPU graphicsLayer transforms (zero relayouts, zero jitter).
 */
@Stable
class OneUiElasticOverscrollState(
    private val scope: CoroutineScope
) {
    private val rawPull = Animatable(0f)

    // Exposed for draw-phase invalidation (e.g. frosted glass blur tracking elastic shift)
    val offsetPx: Float get() = rawPull.value

    private val maxPullPx = 175f

    private val bounceBackSpec = spring<Float>(
        dampingRatio = 0.54f,
        stiffness = 260f
    )

    private val impactBounceSpec = spring<Float>(
        dampingRatio = 0.52f,
        stiffness = 290f
    )

    // Smooth rubber-band transfer function: responsive near 0, asymptotically resists extreme pulls
    fun visualTranslationPx(): Float {
        val v = rawPull.value
        if (v == 0f) return 0f
        return maxPullPx * tanh(v / (maxPullPx * 1.35f))
    }

    fun visualStretchScaleY(): Float {
        val ratio = abs(visualTranslationPx()) / maxPullPx
        return 1f + (ratio * 0.048f)
    }

    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (source != NestedScrollSource.UserInput) return Offset.Zero
            val current = rawPull.value
            if (current == 0f) return Offset.Zero

            // When user drags back towards rest, release elastic pull 1:1 before scrolling content
            val deltaY = available.y
            if (current > 0f && deltaY < 0f) {
                val next = (current + deltaY).coerceAtLeast(0f)
                val consumed = next - current
                scope.launch { rawPull.snapTo(next) }
                return Offset(0f, consumed)
            }
            if (current < 0f && deltaY > 0f) {
                val next = (current + deltaY).coerceAtMost(0f)
                val consumed = next - current
                scope.launch { rawPull.snapTo(next) }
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

            val next = (rawPull.value + leftoverY * 0.55f).coerceIn(-maxPullPx * 2.2f, maxPullPx * 2.2f)
            scope.launch { rawPull.snapTo(next) }
            return Offset(0f, leftoverY)
        }

        override suspend fun onPreFling(available: Velocity): Velocity {
            if (abs(rawPull.value) > 0.5f) {
                scope.launch {
                    rawPull.animateTo(0f, animationSpec = bounceBackSpec)
                }
                return Velocity(0f, available.y * 0.35f)
            }
            return Velocity.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            val remainingVelocityY = available.y
            if (abs(remainingVelocityY) > 260f && abs(rawPull.value) < 4f) {
                // Ballistic end-of-list elastic bump + bouncy spring return
                val impulse = (remainingVelocityY * 0.022f).coerceIn(-95f, 95f)
                scope.launch {
                    rawPull.animateTo(
                        targetValue = impulse,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = 620f
                        )
                    )
                    rawPull.animateTo(0f, animationSpec = impactBounceSpec)
                }
                return available
            } else if (abs(rawPull.value) > 0.5f) {
                scope.launch {
                    rawPull.animateTo(0f, animationSpec = bounceBackSpec)
                }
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

fun Modifier.oneUiElasticOverscroll(state: OneUiElasticOverscrollState): Modifier = composed {
    this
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
            (fadeIn(tween(170)) + slideInVertically(
                animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f),
                initialOffsetY = { (it * 0.42f * dir).toInt() }
            )) togetherWith (fadeOut(tween(110)) + slideOutVertically(
                animationSpec = tween(140),
                targetOffsetY = { (-it * 0.35f * dir).toInt() }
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
