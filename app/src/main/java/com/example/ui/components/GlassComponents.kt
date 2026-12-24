package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HishabTheme

/**
 * Dreamy soft pearl-aurora canvas drawn behind frosted glass cards so the
 * translucent specular glass effect genuinely shimmers with depth and calm energy.
 */
@Composable
fun AuroraGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = HishabTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Soft cyan aurora glow top-left
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.auroraCyan.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.08f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.12f, size.height * 0.08f)
            )
            // Soft mint aurora glow upper-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.auroraMint.copy(alpha = 0.26f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.24f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.92f, size.height * 0.24f)
            )
            // Soft indigo glow mid-left
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.auroraIndigo.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.08f, size.height * 0.58f),
                    radius = size.width * 0.70f
                ),
                radius = size.width * 0.70f,
                center = Offset(size.width * 0.08f, size.height * 0.58f)
            )
            // Soft warm gold whisper bottom-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.auroraGold.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.86f),
                    radius = size.width * 0.62f
                ),
                radius = size.width * 0.62f,
                center = Offset(size.width * 0.88f, size.height * 0.86f)
            )
        }
        content()
    }
}

/**
 * Premium frosted-glass surface with diagonal translucent fill,
 * bright specular white rim border, and soft luminous sapphire shadow.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    alphaTop: Float = 0.88f,
    alphaBottom: Float = 0.68f,
    elevation: Dp = 8.dp,
    borderWidth: Dp = 1.2.dp,
    tintColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = HishabTheme.colors
    val baseFill = tintColor ?: Color.White
    val fillBrush = Brush.linearGradient(
        colors = listOf(
            baseFill.copy(alpha = alphaTop),
            baseFill.copy(alpha = alphaBottom)
        )
    )
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.96f),
            colors.tealTint.copy(alpha = 0.45f),
            Color.White.copy(alpha = 0.55f)
        )
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = colors.heroStart.copy(alpha = 0.08f),
                spotColor = colors.teal.copy(alpha = 0.12f)
            )
            .clip(shape)
            .background(fillBrush)
            .border(width = borderWidth, brush = rimBrush, shape = shape),
        content = content
    )
}

/**
 * Glossy bKash-style rounded quick-service icon tile with jewel gradient icon pod.
 */
@Composable
fun GlassQuickActionTile(
    icon: ImageVector,
    label: String,
    gradientStart: Color,
    gradientEnd: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HishabTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tileScale"
    )

    GlassCard(
        shape = RoundedCornerShape(22.dp),
        alphaTop = 0.90f,
        alphaBottom = 0.72f,
        elevation = 6.dp,
        modifier = modifier
            .scale(scale)
            .calmPressScale(interaction, 0.93f)
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(color = gradientEnd.copy(alpha = 0.18f)),
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(15.dp),
                        ambientColor = gradientEnd.copy(alpha = 0.30f),
                        spotColor = gradientEnd.copy(alpha = 0.35f)
                    )
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        Brush.linearGradient(listOf(gradientStart, gradientEnd))
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.55f), Color.Transparent)
                        ),
                        shape = RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(23.dp)
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
