package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BasketThemeTokens
import com.example.viewmodel.BasketTab

object OneUiMotion {
    val SpringSnappy = spring<Float>(
        dampingRatio = 0.56f,
        stiffness = 460f
    )
    val SpringBouncyIcon = spring<Float>(
        dampingRatio = 0.46f,
        stiffness = 440f
    )
    val SpringFluid = spring<Float>(
        dampingRatio = 0.72f,
        stiffness = 340f
    )
    val SpringDp = spring<Dp>(
        dampingRatio = 0.66f,
        stiffness = 360f
    )
}

@Composable
fun AmbientMintBackdrop(
    modifier: Modifier = Modifier
) {
    val palette = BasketThemeTokens.palette
    val infiniteTransition = rememberInfiniteTransition(label = "ambientOrbs")
    val drift by infiniteTransition.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbDrift"
    )

    val bgBrush = remember(palette.bgTop, palette.bgBottom) {
        Brush.verticalGradient(colors = listOf(palette.bgTop, palette.bgBottom))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val d = drift

            // Top-right emerald glow orb
            val topCenter = Offset(w * 0.88f + d, h * 0.08f - d * 0.6f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.orb1, Color.Transparent),
                    center = topCenter,
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = topCenter
            )

            // Mid-left emerald glow orb
            val midCenter = Offset(w * 0.06f - d * 0.8f, h * 0.44f + d)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.orb2, Color.Transparent),
                    center = midCenter,
                    radius = w * 0.68f
                ),
                radius = w * 0.68f,
                center = midCenter
            )

            // Bottom-right emerald glow orb
            val botCenter = Offset(w * 0.85f + d * 0.5f, h * 0.90f - d * 0.7f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.orb3, Color.Transparent),
                    center = botCenter,
                    radius = w * 0.58f
                ),
                radius = w * 0.58f,
                center = botCenter
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = BasketThemeTokens.palette
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && (onClick != null || onLongClick != null)) 0.972f else 1f,
        animationSpec = OneUiMotion.SpringSnappy,
        label = "glassCardScale"
    )
    val shape = RoundedCornerShape(cornerRadius)
    val borderColor by animateColorAsState(
        targetValue = if (isPressed && onLongClick != null) palette.accentMint else palette.glassBorder,
        animationSpec = tween(180),
        label = "glassCardBorder"
    )

    val glassBrush = remember(palette) {
        Brush.verticalGradient(
            colors = listOf(
                palette.glassCard.copy(alpha = (palette.glassCard.alpha + 0.05f).coerceAtMost(0.96f)),
                palette.glassCard
            )
        )
    }

    val rimBrush = remember(palette, borderColor) {
        Brush.verticalGradient(
            colors = listOf(
                if (borderColor == palette.accentMint) palette.accentMint else palette.glassSpecular,
                borderColor,
                borderColor.copy(alpha = borderColor.alpha * 0.65f)
            )
        )
    }

    val clickableMod = when {
        onClick != null && onLongClick != null -> Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = ripple(color = palette.ripple),
            onClick = onClick,
            onLongClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onLongClick()
            }
        )
        onClick != null -> Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = palette.ripple),
            onClick = onClick
        )
        else -> Modifier
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (palette.isDark) 10.dp else 6.dp,
                shape = shape,
                ambientColor = if (palette.isDark) Color.Black else Color(0x220E3E27),
                spotColor = if (palette.isDark) Color.Black else Color(0x1E0E3E27)
            )
            .clip(shape)
            .background(glassBrush)
            .border(width = 1.dp, brush = rimBrush, shape = shape)
            .then(clickableMod)
            .padding(contentPadding),
        content = content
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassSubCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = BasketThemeTokens.palette
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && (onClick != null || onLongClick != null)) 0.975f else 1f,
        animationSpec = OneUiMotion.SpringSnappy,
        label = "glassSubScale"
    )
    val shape = RoundedCornerShape(cornerRadius)
    val rimBrush = remember(palette) {
        Brush.verticalGradient(
            colors = listOf(palette.glassSpecular, palette.glassBorder)
        )
    }

    val clickableMod = when {
        onClick != null && onLongClick != null -> Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = ripple(color = palette.ripple),
            onClick = onClick,
            onLongClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onLongClick()
            }
        )
        onClick != null -> Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = palette.ripple),
            onClick = onClick
        )
        else -> Modifier
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(palette.glassSubCard)
            .border(width = 1.dp, brush = rimBrush, shape = shape)
            .then(clickableMod)
            .padding(contentPadding),
        content = content
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassListRow(
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit
) {
    val palette = BasketThemeTokens.palette
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && (onClick != null || onLongClick != null)) 0.982f else 1f,
        animationSpec = OneUiMotion.SpringSnappy,
        label = "rowScale"
    )

    val clickMod = when {
        onClick != null && onLongClick != null -> Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = ripple(color = palette.ripple),
            onClick = onClick,
            onLongClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onLongClick()
            }
        )
        onClick != null -> Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = palette.ripple),
            onClick = onClick
        )
        else -> Modifier
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(14.dp))
                .then(clickMod)
                .padding(horizontal = 4.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            content = content
        )
        if (showDivider) {
            HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
        }
    }
}

@Composable
fun OneUiHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = BasketThemeTokens.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.displayMedium,
                color = palette.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun OneUiSubScreenNav(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OneUiIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            onClick = onBack,
            modifier = Modifier.testTag("subscreen_back_button")
        )
        if (trailing != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = trailing
            )
        }
    }
}

@Composable
fun OneUiStickyTopBar(
    visible: Boolean,
    title: String,
    showBack: Boolean,
    onBack: () -> Unit,
    backdropState: BackdropBlurState? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = BasketThemeTokens.palette
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + slideInVertically(
            animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
            initialOffsetY = { -it }
        ),
        exit = fadeOut(tween(150)) + slideOutVertically(
            animationSpec = tween(180),
            targetOffsetY = { -it }
        )
    ) {
        FrostedGlassSurface(
            backdropState = backdropState,
            shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
            tintColor = palette.glassSticky,
            topSheenColor = if (palette.isDark) Color(0x206EE7B7) else Color(0xB0FFFFFF),
            specularBorderColor = palette.glassBorder,
            borderColor = palette.glassBorder,
            blurRadius = 24.dp,
            saturation = if (palette.isDark) 1.45f else 1.65f,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (showBack) {
                        OneUiIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            onClick = onBack,
                            size = 38.dp
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (trailing != null) {
                    trailing()
                }
            }
        }
    }
}

@Composable
fun OneUiSectionHeader(
    title: String,
    trailingText: String? = null,
    onTrailingClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = BasketThemeTokens.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary
        )
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (onTrailingClick != null) palette.accentMint else palette.textSecondary,
                modifier = if (onTrailingClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onTrailingClick)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                } else Modifier
            )
        }
    }
}

@Composable
fun OneUiIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = BasketThemeTokens.palette.textPrimary,
    containerColor: Color = BasketThemeTokens.palette.glassCard,
    size: Dp = 44.dp
) {
    val palette = BasketThemeTokens.palette
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = OneUiMotion.SpringSnappy,
        label = "iconBtnScale"
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(containerColor)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(listOf(palette.glassSpecular, palette.glassBorder)),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.ripple),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun OneUiPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val palette = BasketThemeTokens.palette
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.965f else 1f,
        animationSpec = OneUiMotion.SpringSnappy,
        label = "primaryBtnScale"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.5f
            }
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = palette.accentMintSoft,
                spotColor = palette.accentMintSoft
            )
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(palette.accentMint, palette.accentMintStrong)
                )
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.25f)),
                onClick = onClick
            )
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White
        )
    }
}

@Composable
fun OneUiSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val palette = BasketThemeTokens.palette
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = OneUiMotion.SpringSnappy,
        label = "secondaryBtnScale"
    )

    Row(
        modifier = modifier
            .height(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(palette.bgPill)
            .border(1.dp, palette.glassBorder, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.ripple),
                onClick = onClick
            )
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accentMint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.5.sp),
            color = palette.textPrimary
        )
    }
}

@Composable
fun OneUiDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = BasketThemeTokens.palette
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.965f else 1f,
        animationSpec = OneUiMotion.SpringSnappy,
        label = "dangerBtnScale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(palette.accentRedSoft)
            .border(1.dp, palette.accentRed.copy(alpha = 0.25f), CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.accentRed.copy(alpha = 0.22f)),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = palette.accentRed
        )
    }
}

enum class BadgeTone { MINT, RED, NEUTRAL }

@Composable
fun OneUiBadge(
    text: String,
    tone: BadgeTone = BadgeTone.NEUTRAL,
    modifier: Modifier = Modifier
) {
    val palette = BasketThemeTokens.palette
    val bg = when (tone) {
        BadgeTone.MINT -> palette.accentMintSoft
        BadgeTone.RED -> palette.accentRedSoft
        BadgeTone.NEUTRAL -> palette.bgPill
    }
    val fg = when (tone) {
        BadgeTone.MINT -> palette.accentMint
        BadgeTone.RED -> palette.accentRed
        BadgeTone.NEUTRAL -> palette.textSecondary
    }
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun OneUiEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    val palette = BasketThemeTokens.palette
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 22.dp, horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(palette.accentMintSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accentMint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(modifier = Modifier.height(14.dp))
            action()
        }
    }
}

@Composable
fun OneUiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val palette = BasketThemeTokens.palette
    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textSecondary,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textMuted
                )
            },
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = palette.bgInput,
                unfocusedContainerColor = palette.bgInput,
                focusedBorderColor = palette.accentMint,
                unfocusedBorderColor = palette.glassBorder,
                focusedTextColor = palette.textPrimary,
                unfocusedTextColor = palette.textPrimary,
                cursorColor = palette.accentMint
            ),
            textStyle = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun FloatingAddPurchasePill(
    visible: Boolean,
    condensed: Boolean,
    onClick: () -> Unit,
    backdropState: BackdropBlurState? = null,
    modifier: Modifier = Modifier
) {
    val palette = BasketThemeTokens.palette
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.94f
            condensed -> 0.95f
            else -> 1f
        },
        animationSpec = OneUiMotion.SpringSnappy,
        label = "fabScale"
    )

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(200)) + slideInVertically(
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
            initialOffsetY = { it / 2 }
        ),
        exit = fadeOut(tween(150)) + slideOutVertically(
            animationSpec = tween(180),
            targetOffsetY = { it / 2 }
        )
    ) {
        FrostedGlassSurface(
            backdropState = backdropState,
            shape = CircleShape,
            tintColor = palette.glassNav,
            topSheenColor = if (palette.isDark) Color(0x306EE7B7) else Color(0xC8FFFFFF),
            specularBorderColor = palette.glassSpecular,
            borderColor = palette.glassBorder,
            blurRadius = 26.dp,
            saturation = if (palette.isDark) 1.55f else 1.75f,
            modifier = Modifier
                .testTag("fab_add_purchase")
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(
                    elevation = if (palette.isDark) 16.dp else 10.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.45f),
                    spotColor = Color.Black.copy(alpha = 0.45f)
                )
        ) {
            Row(
                modifier = Modifier
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = palette.ripple),
                        onClick = onClick
                    )
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Add purchase",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary
                )
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add purchase",
                    tint = palette.accentMint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun FloatingGlassBottomNav(
    activeTab: BasketTab,
    cartBadgeCount: Int,
    onSelectTab: (BasketTab) -> Unit,
    backdropState: BackdropBlurState? = null,
    modifier: Modifier = Modifier
) {
    val palette = BasketThemeTokens.palette
    val haptic = LocalHapticFeedback.current
    val tabs = BasketTab.entries
    val selectedIndex = tabs.indexOf(activeTab).coerceAtLeast(0)

    FrostedGlassSurface(
        backdropState = backdropState,
        shape = CircleShape,
        tintColor = palette.glassNav,
        topSheenColor = if (palette.isDark) Color(0x2C6EE7B7) else Color(0xCCFFFFFF),
        specularBorderColor = palette.glassSpecular,
        borderColor = palette.glassBorder,
        blurRadius = 26.dp,
        saturation = if (palette.isDark) 1.55f else 1.75f,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .height(66.dp)
            .shadow(
                elevation = if (palette.isDark) 20.dp else 12.dp,
                shape = CircleShape,
                ambientColor = if (palette.isDark) Color.Black else Color(0x280E3E27),
                spotColor = if (palette.isDark) Color.Black else Color(0x280E3E27)
            )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
        ) {
            val tabWidth = maxWidth / tabs.size
            val pillOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = OneUiMotion.SpringDp,
                label = "navCapsuleOffset"
            )

            // Sliding frosted mint capsule indicator
            Box(
                modifier = Modifier
                    .offset(x = pillOffset)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(palette.navPill)
                    .border(1.dp, palette.glassSpecular, CircleShape)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEach { tab ->
                    val isSelected = tab == activeTab
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.16f else 1f,
                        animationSpec = OneUiMotion.SpringBouncyIcon,
                        label = "tabIconScale"
                    )
                    val iconLiftY by animateFloatAsState(
                        targetValue = if (isSelected) -2.2f else 0f,
                        animationSpec = OneUiMotion.SpringBouncyIcon,
                        label = "tabIconLift"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) palette.accentMint else palette.textSecondary,
                        animationSpec = tween(200),
                        label = "tabColor"
                    )
                    val icon = when (tab) {
                        BasketTab.HOME -> if (isSelected) Icons.Rounded.Home else Icons.Outlined.Home
                        BasketTab.MONTHS -> if (isSelected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
                        BasketTab.ANALYSIS -> if (isSelected) Icons.Rounded.Analytics else Icons.Outlined.Analytics
                        BasketTab.MENU -> if (isSelected) Icons.Rounded.Menu else Icons.Outlined.Menu
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .testTag("nav_tab_${tab.name.lowercase()}")
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = palette.ripple),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTab(tab)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    tint = contentColor,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                            translationY = iconLiftY
                                        }
                                )
                                if (tab == BasketTab.MENU && cartBadgeCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 6.dp, y = (-3).dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(palette.accentMint)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                color = contentColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OneUiToastPill(
    message: String?,
    backdropState: BackdropBlurState? = null,
    modifier: Modifier = Modifier
) {
    val palette = BasketThemeTokens.palette
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        modifier = modifier.statusBarsPadding().padding(top = 12.dp),
        enter = fadeIn(tween(180)) + slideInVertically(
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 380f),
            initialOffsetY = { -it }
        ),
        exit = fadeOut(tween(180)) + slideOutVertically(
            animationSpec = tween(180),
            targetOffsetY = { -it }
        )
    ) {
        FrostedGlassSurface(
            backdropState = backdropState,
            shape = CircleShape,
            tintColor = palette.glassNav,
            topSheenColor = if (palette.isDark) Color(0x306EE7B7) else Color(0xCCFFFFFF),
            specularBorderColor = palette.glassSpecular,
            borderColor = palette.glassBorder,
            blurRadius = 22.dp,
            saturation = 1.5f,
            modifier = Modifier.shadow(12.dp, CircleShape)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = message.orEmpty(),
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                    color = palette.textPrimary
                )
            }
        }
    }
}
