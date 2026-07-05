package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

// --- Custom iOS Styled Modifiers ---

/**
 * Maps to sketchyBorder but renders as a clean, rounded iOS-style border.
 */
fun Modifier.sketchyBorder(
    color: Color,
    strokeWidth: Float = 1f,
    doubleLine: Boolean = false
) = this.border(
    width = 0.5.dp,
    color = color.copy(alpha = 0.12f),
    shape = RoundedCornerShape(12.dp)
)

/**
 * Kept for signature compatibility; performs no background hatching for a super clean iOS aesthetic.
 */
fun Modifier.sketchyCrosshatch(
    color: Color = Color.Transparent,
    spacing: Float = 18f,
    strokeWidth: Float = 1.5f
) = this

/**
 * Draw a beautiful liquid gradient mesh backdrop with slow moving colorful blobs.
 * Layering translucent glass cards on top of these blobs generates a gorgeous refractive Glassmorphism effect!
 */
fun Modifier.liquidGlassBackground(): Modifier = this.composed {
    val isDark = ThemeState.isDark
    
    // Set up a low-battery, smooth infinite transition for the moving liquid blobs
    val infiniteTransition = rememberInfiniteTransition(label = "liquid_glass_anim")
    
    // Very slow, soothing oscillations. Long durations (25s - 35s) ensure smooth 60fps rendering with near-zero CPU footprint.
    val animOffset1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "liquid_blob_1"
    )
    
    val animOffset2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(38000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "liquid_blob_2"
    )

    this.drawBehind {
        // 1. Draw base high-contrast dark gradient (OLED black to slate gray) or pristine light background
        if (isDark) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF000000), Color(0xFF08080C), Color(0xFF101015))
                )
            )
        } else {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF8F9FA), Color(0xFFEEF1F6), Color(0xFFE2E7EE))
                )
            )
        }
        
        val w = size.width
        val h = size.height
        
        // Translate angles to trigonometric floats for natural fluid motion paths
        val rad1 = Math.toRadians(animOffset1.toDouble())
        val rad2 = Math.toRadians(animOffset2.toDouble())
        
        val dx1 = (Math.cos(rad1) * w * 0.08).toFloat()
        val dy1 = (Math.sin(rad1) * h * 0.06).toFloat()
        
        val dx2 = (Math.sin(rad2) * w * 0.07).toFloat()
        val dy2 = (Math.cos(rad2) * h * 0.05).toFloat()
        
        // Premium monochromatic black, grey, silver, and soft white floating bubbles
        val bubbleSilver = if (isDark) Color(0xFFD1D1D6).copy(alpha = 0.10f) else Color(0xFF8E8E93).copy(alpha = 0.08f)
        val bubbleCharcoal = if (isDark) Color(0xFF3A3A3C).copy(alpha = 0.28f) else Color(0xFF8E8E93).copy(alpha = 0.05f)
        val bubbleSoftWhite = if (isDark) Color(0xFFFFFFFF).copy(alpha = 0.08f) else Color(0xFFFFFFFF).copy(alpha = 0.45f)
        val bubbleSlate = if (isDark) Color(0xFF2C2C2E).copy(alpha = 0.32f) else Color(0xFFC7C7CC).copy(alpha = 0.08f)
        
        // 2. Render slowly flowing glowing blobs with glossy liquid specular highlights
        // Top Right - Silver Bubble
        val bubbleCenter1 = Offset(w * 0.85f + dx1, h * 0.15f + dy2)
        val bubbleRadius1 = w * 0.9f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(bubbleSilver, Color.Transparent),
                center = bubbleCenter1,
                radius = bubbleRadius1
            ),
            center = bubbleCenter1,
            radius = bubbleRadius1
        )
        // Bubble 1 Specular Highlight
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.12f else 0.45f),
                    Color.Transparent
                ),
                center = bubbleCenter1 - Offset(bubbleRadius1 * 0.25f, bubbleRadius1 * 0.25f),
                radius = bubbleRadius1 * 0.35f
            ),
            center = bubbleCenter1 - Offset(bubbleRadius1 * 0.25f, bubbleRadius1 * 0.25f),
            radius = bubbleRadius1 * 0.35f
        )
        
        // Middle Left - Charcoal Bubble
        val bubbleCenter2 = Offset(w * 0.12f + dx2, h * 0.45f + dy1)
        val bubbleRadius2 = w * 1.0f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(bubbleCharcoal, Color.Transparent),
                center = bubbleCenter2,
                radius = bubbleRadius2
            ),
            center = bubbleCenter2,
            radius = bubbleRadius2
        )
        // Bubble 2 Specular Highlight
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.08f else 0.35f),
                    Color.Transparent
                ),
                center = bubbleCenter2 - Offset(bubbleRadius2 * 0.25f, bubbleRadius2 * 0.25f),
                radius = bubbleRadius2 * 0.35f
            ),
            center = bubbleCenter2 - Offset(bubbleRadius2 * 0.25f, bubbleRadius2 * 0.25f),
            radius = bubbleRadius2 * 0.35f
        )
        
        // Bottom Right - Slate Bubble
        val bubbleCenter3 = Offset(w * 0.82f - dx1, h * 0.80f - dy1)
        val bubbleRadius3 = w * 0.95f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(bubbleSlate, Color.Transparent),
                center = bubbleCenter3,
                radius = bubbleRadius3
            ),
            center = bubbleCenter3,
            radius = bubbleRadius3
        )
        // Bubble 3 Specular Highlight
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.10f else 0.40f),
                    Color.Transparent
                ),
                center = bubbleCenter3 - Offset(bubbleRadius3 * 0.25f, bubbleRadius3 * 0.25f),
                radius = bubbleRadius3 * 0.35f
            ),
            center = bubbleCenter3 - Offset(bubbleRadius3 * 0.25f, bubbleRadius3 * 0.25f),
            radius = bubbleRadius3 * 0.35f
        )

        // Center Top - Soft White Bubble
        val bubbleCenter4 = Offset(w * 0.45f - dx2, h * 0.08f + dy2)
        val bubbleRadius4 = w * 0.7f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(bubbleSoftWhite, Color.Transparent),
                center = bubbleCenter4,
                radius = bubbleRadius4
            ),
            center = bubbleCenter4,
            radius = bubbleRadius4
        )
        // Bubble 4 Specular Highlight
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.15f else 0.55f),
                    Color.Transparent
                ),
                center = bubbleCenter4 - Offset(bubbleRadius4 * 0.25f, bubbleRadius4 * 0.25f),
                radius = bubbleRadius4 * 0.35f
            ),
            center = bubbleCenter4 - Offset(bubbleRadius4 * 0.25f, bubbleRadius4 * 0.25f),
            radius = bubbleRadius4 * 0.35f
        )
        
        // 3. Super efficient woven dotted mesh texture layer overlay matching the reference image!
        // Draws dotted horizontal rows using a single loop and dashed PathEffect. 100% hardware accelerated, zero allocations.
        val dotSpacing = 16.dp.toPx()
        val dotSize = 1.dp.toPx()
        val dotColor = if (isDark) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.03f)
        val pathEffect = PathEffect.dashPathEffect(floatArrayOf(dotSize, dotSpacing - dotSize), 0f)
        
        var y = dotSpacing / 2f
        while (y < h) {
            drawLine(
                color = dotColor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = dotSize,
                pathEffect = pathEffect
            )
            y += dotSpacing
        }
    }
}

// --- Premium iOS Card Component ---

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = SolidWhite,
    alpha: Float = if (ThemeState.isDark) 0.08f else 0.45f,
    borderColor: Color = Color.Transparent,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier.clickable { onClick() }
    } else {
        modifier
    }

    // Specular highlight border for authentic refractive glass look
    val borderBrush = Brush.linearGradient(
        colors = if (ThemeState.isDark) {
            listOf(
                Color.White.copy(alpha = 0.18f),
                Color.White.copy(alpha = 0.04f),
                Color.Black.copy(alpha = 0.12f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.65f),
                Color.White.copy(alpha = 0.15f),
                Color.Black.copy(alpha = 0.06f)
            )
        },
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

    val resolvedBgColor = if (ThemeState.isDark) {
        if (backgroundColor == SolidWhite) Color.White.copy(alpha = alpha) else backgroundColor.copy(alpha = alpha)
    } else {
        if (backgroundColor == SolidWhite) Color.White.copy(alpha = alpha) else backgroundColor.copy(alpha = alpha)
    }

    Box(
        modifier = cardModifier
            .padding(4.dp)
            .background(
                color = resolvedBgColor,
                shape = RoundedCornerShape(cornerRadius)
            )
            .border(
                width = 0.8.dp,
                brush = borderBrush,
                shape = RoundedCornerShape(cornerRadius)
            )
    ) {
        // High-end diagonal glossy glass highlight shimmer
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (ThemeState.isDark) 0.05f else 0.15f),
                            Color.White.copy(alpha = 0.00f),
                            Color.Black.copy(alpha = if (ThemeState.isDark) 0.01f else 0.00f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    ),
                    shape = RoundedCornerShape(cornerRadius)
                )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            content()
        }
    }
}

@Composable
fun BrutalistCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = SolidWhite,
    borderColor: Color = HeavyInk,
    borderWidth: Dp = 1.dp,
    shadowColor: Color = Color.Transparent,
    shadowOffset: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    GlassCard(
        modifier = modifier,
        backgroundColor = backgroundColor,
        borderColor = borderColor,
        borderWidth = borderWidth,
        onClick = onClick,
        content = content
    )
}

// --- Premium iOS Rounded Button ---

@Composable
fun BrutalistButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = AnimeNeonYellow,
    borderColor: Color = HeavyInk,
    borderWidth: Dp = 1.dp,
    shadowColor: Color = Color.Transparent,
    shadowOffset: Dp = 0.dp,
    textColor: Color = Color.Unspecified,
    fontSize: Int = 15
) {
    // Dynamic glass button gradients mapping from basic colors
    val (buttonBrush, buttonBorderColor) = when (backgroundColor) {
        AnimeNeonYellow, BrutalYellow -> Pair(
            Brush.verticalGradient(
                if (ThemeState.isDark) {
                    listOf(Color(0xFF3A3A3C), Color(0xFF1C1C1E))
                } else {
                    listOf(Color(0xFFE5E5EA), Color(0xFFC7C7CC))
                }
            ),
            Color.White.copy(alpha = 0.15f)
        )
        IosBlue, AnimeNeonCyan -> Pair(
            Brush.verticalGradient(
                if (ThemeState.isDark) {
                    listOf(Color(0xFF2C2C2E), Color(0xFF121214))
                } else {
                    listOf(Color(0xFFF2F2F7), Color(0xFFE5E5EA))
                }
            ),
            Color.White.copy(alpha = 0.12f)
        )
        AnimeNeonPink, CoralPunch, IosPink -> Pair(
            Brush.verticalGradient(
                if (ThemeState.isDark) {
                    listOf(Color(0xFF222224), Color(0xFF0F0F11))
                } else {
                    listOf(Color(0xFFE5E5EA), Color(0xFFD1D1D6))
                }
            ),
            Color.White.copy(alpha = 0.10f)
        )
        AnimeNeonGreen, IosGreen -> Pair(
            Brush.verticalGradient(listOf(Color(0xFF58D68D), Color(0xFF34C759))),
            Color.White.copy(alpha = 0.25f)
        )
        AnimeNeonOrange, IosOrange -> Pair(
            Brush.verticalGradient(listOf(Color(0xFFFFB033), Color(0xFFFF9500))),
            Color.White.copy(alpha = 0.25f)
        )
        AnimePurple, IosPurple -> Pair(
            Brush.verticalGradient(listOf(Color(0xFF7D7BFF), Color(0xFF5856D6))),
            Color.White.copy(alpha = 0.25f)
        )
        SolidWhite -> Pair(
            Brush.verticalGradient(
                if (ThemeState.isDark) {
                    listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.05f))
                } else {
                    listOf(Color.White.copy(alpha = 0.9f), Color.White.copy(alpha = 0.75f))
                }
            ),
            if (ThemeState.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f)
        )
        else -> Pair(
            Brush.verticalGradient(listOf(backgroundColor, backgroundColor.copy(alpha = 0.85f))),
            Color.White.copy(alpha = 0.2f)
        )
    }

    val finalTextColor = if (ThemeState.isDark) {
        if (textColor != Color.Unspecified && textColor != Color.Black) {
            textColor
        } else {
            when (backgroundColor) {
                ElectricBlue -> Color.Black
                else -> Color.White
            }
        }
    } else {
        if (textColor != Color.Unspecified) {
            textColor
        } else {
            when (backgroundColor) {
                SolidWhite, BrutalYellow, AnimeNeonYellow, AnimeNeonCyan, IosBlue, AnimeNeonPink, CoralPunch, IosPink -> HeavyInk
                else -> Color.White
            }
        }
    }

    Box(
        modifier = modifier
            .padding(vertical = 4.dp)
            .background(buttonBrush, RoundedCornerShape(16.dp))
            .border(width = 0.8.dp, color = buttonBorderColor, shape = RoundedCornerShape(16.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = finalTextColor,
                fontSize = fontSize.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp
            )
        }
    }
}

// --- Premium iOS Rounded Input Field ---

@Composable
fun BrutalistTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val glassBg = if (ThemeState.isDark) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.03f)
    val glassBorder = if (ThemeState.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)

    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                color = MutedGray.copy(alpha = 0.5f),
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp
            )
        },
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        textStyle = androidx.compose.ui.text.TextStyle(
            color = HeavyInk,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp
        ),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = glassBg,
            unfocusedContainerColor = glassBg,
            disabledContainerColor = glassBg.copy(alpha = 0.5f),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            cursorColor = AnimeNeonCyan,
            focusedTextColor = HeavyInk,
            unfocusedTextColor = HeavyInk
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(width = 0.8.dp, color = glassBorder, shape = RoundedCornerShape(14.dp))
    )
}

// --- iMessage Speech Bubble Components ---

/**
 * Renders beautifully as iOS iMessage style chat bubbles
 */
@Composable
fun MangaSpeechBubble(
    modifier: Modifier = Modifier,
    backgroundColor: Color = SolidWhite,
    isLeft: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val bubbleShape = if (isLeft) {
        RoundedCornerShape(28.dp, 28.dp, 28.dp, 8.dp)
    } else {
        RoundedCornerShape(28.dp, 28.dp, 8.dp, 28.dp)
    }

    // Glassy translucent bubble backgrounds
    val bubbleBg = if (isLeft) {
        if (ThemeState.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
    } else {
        if (ThemeState.isDark) Color(0xFF3A3A3C) else Color(0xFF1C1C1E)
    }

    val bubbleBorderColor = if (isLeft) {
        if (ThemeState.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
    } else {
        if (ThemeState.isDark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.10f)
    }

    Box(
        modifier = modifier
            .padding(vertical = 4.dp)
            .background(bubbleBg, bubbleShape)
            .border(width = 0.8.dp, color = bubbleBorderColor, shape = bubbleShape)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            content()
        }
    }
}

/**
 * Modern pill-shaped capsule tag
 */
@Composable
fun MangaSoundFXBadge(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = if (ThemeState.isDark) Color(0xFF3A3A3C) else Color(0xFF1C1C1E),
    angle: Float = 0f
) {
    Box(
        modifier = modifier
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(100.dp)
            )
            .padding(horizontal = 12.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}
