package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

/**
 * Atmospheric background wrapper for Frosted Glass design theme.
 * Paints the dark midnight canvas with glowing blue, purple, and cyan radial light orbs.
 */
@Composable
fun FrostedBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FrostedDarkBg)
            .drawBehind {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // Top-Right Glowing Blue Orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlowBlue.copy(alpha = 0.35f), Color.Transparent),
                        center = Offset(canvasWidth * 0.9f, canvasHeight * 0.1f),
                        radius = canvasWidth * 0.7f
                    ),
                    center = Offset(canvasWidth * 0.9f, canvasHeight * 0.1f),
                    radius = canvasWidth * 0.7f
                )

                // Top-Left Glowing Purple Orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlowPurple.copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(canvasWidth * 0.1f, canvasHeight * 0.35f),
                        radius = canvasWidth * 0.6f
                    ),
                    center = Offset(canvasWidth * 0.1f, canvasHeight * 0.35f),
                    radius = canvasWidth * 0.6f
                )

                // Bottom-Right Glowing Cyan Orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlowCyan.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(canvasWidth * 0.8f, canvasHeight * 0.85f),
                        radius = canvasWidth * 0.65f
                    ),
                    center = Offset(canvasWidth * 0.8f, canvasHeight * 0.85f),
                    radius = canvasWidth * 0.65f
                )
            },
        content = content
    )
}

/**
 * Reusable Frosted Glass Card with translucent fill and specular glass border.
 */
@Composable
fun FrostedCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    backgroundColor: Color = FrostedGlassCard,
    borderColor: Color = FrostedGlassBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .then(
                if (onClick != null) Modifier.clickable { onClick() } else Modifier
            ),
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            content()
        }
    }
}

/**
 * Frosted Glass Chip / Filter Pill.
 */
@Composable
fun FrostedFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(100.dp),
        color = if (selected) GlowBlue.copy(alpha = 0.35f) else Color(0x14FFFFFF),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) GlowBlue.copy(alpha = 0.8f) else FrostedGlassBorder
        ),
        modifier = modifier.height(38.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            }
            label()
        }
    }
}
