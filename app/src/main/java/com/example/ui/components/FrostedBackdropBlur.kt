package com.example.ui.components

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Stable
class BackdropBlurState(
    val graphicsLayer: GraphicsLayer
) {
    var sourcePositionInRoot by mutableStateOf(Offset.Zero)
    var invalidationTick: () -> Int = { 0 }
}

@Composable
fun rememberBackdropBlurState(
    invalidationTick: () -> Int = { 0 }
): BackdropBlurState {
    val layer = rememberGraphicsLayer()
    val state = remember(layer) { BackdropBlurState(layer) }
    state.invalidationTick = invalidationTick
    return state
}

/**
 * Captures the composable subtree (background + scrolling content) into a GPU GraphicsLayer
 * so overlaid One UI glass bars can sample and blur the exact pixels behind them in real time.
 */
fun Modifier.backdropBlurSource(state: BackdropBlurState): Modifier = this
    .onGloballyPositioned { coords ->
        state.sourcePositionInRoot = coords.positionInRoot()
    }
    .drawWithContent {
        state.graphicsLayer.record {
            this@drawWithContent.drawContent()
        }
        drawLayer(state.graphicsLayer)
    }

/**
 * Renders a hardware-accelerated Samsung One UI 9 frosted glass backdrop (GPU RenderEffect blur +
 * color saturation boost on Android 12+, with rich layered translucent frosted fallback on older APIs).
 */
@Composable
fun FrostedGlassSurface(
    backdropState: BackdropBlurState?,
    shape: Shape,
    tintColor: Color,
    topSheenColor: Color,
    specularBorderColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    blurRadius: Dp = 24.dp,
    saturation: Float = 1.48f,
    content: @Composable BoxScope.() -> Unit
) {
    val density = LocalDensity.current
    val blurPx = with(density) { blurRadius.toPx() }
    var surfacePosInRoot by remember { mutableStateOf(Offset.Zero) }

    val blurRenderEffect = remember(blurPx, saturation) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val blur = AndroidRenderEffect.createBlurEffect(
                blurPx,
                blurPx,
                Shader.TileMode.CLAMP
            )
            val satMatrix = ColorMatrix().apply { setSaturation(saturation) }
            val satEffect = AndroidRenderEffect.createColorFilterEffect(
                ColorMatrixColorFilter(satMatrix)
            )
            AndroidRenderEffect.createChainEffect(blur, satEffect).asComposeRenderEffect()
        } else {
            null
        }
    }

    val rimBrush = remember(specularBorderColor, borderColor) {
        Brush.verticalGradient(
            colors = listOf(
                specularBorderColor,
                borderColor,
                borderColor.copy(alpha = borderColor.alpha * 0.65f)
            )
        )
    }

    val sheenBrush = remember(tintColor, topSheenColor) {
        Brush.verticalGradient(
            colors = listOf(
                topSheenColor,
                tintColor,
                tintColor.copy(alpha = (tintColor.alpha + 0.08f).coerceAtMost(0.95f))
            )
        )
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                surfacePosInRoot = coords.positionInRoot()
            }
            .clip(shape)
    ) {
        // Layer 1: Live GPU-blurred backdrop sampled from behind this exact glass bar
        if (backdropState != null && blurRenderEffect != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        renderEffect = blurRenderEffect
                        clip = true
                        this.shape = shape
                    }
                    .drawBehind {
                        // Read scroll/redraw tick inside draw phase only -> 0 recompositions on scroll!
                        @Suppress("UNUSED_VARIABLE")
                        val tick = backdropState.invalidationTick()
                        val relX = backdropState.sourcePositionInRoot.x - surfacePosInRoot.x
                        val relY = backdropState.sourcePositionInRoot.y - surfacePosInRoot.y
                        translate(left = relX, top = relY) {
                            drawLayer(backdropState.graphicsLayer)
                        }
                    }
            )
        }

        // Layer 2: Frosted glass translucent tint + top luminance sheen + crisp specular rim
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    if (backdropState != null && blurRenderEffect != null) {
                        sheenBrush
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                topSheenColor.copy(alpha = (topSheenColor.alpha + 0.25f).coerceAtMost(0.96f)),
                                tintColor.copy(alpha = (tintColor.alpha + 0.24f).coerceAtMost(0.94f))
                            )
                        )
                    }
                )
                .border(width = 1.dp, brush = rimBrush, shape = shape)
        )

        // Layer 3: Sharp, unblurred interactive foreground content (icons, pills, labels)
        content()
    }
}
