package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MintCyan
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.OnlineDotGreen
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateText
import com.example.ui.theme.VividAzure

/**
 * Exact blue open-book + magnifying glass vector emblem drawn crisply via Canvas.
 */
@Composable
fun MominBookLogoMark(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Left open book page (royal blue gradient)
        val leftPage = Path().apply {
            moveTo(w * 0.12f, h * 0.22f)
            quadraticTo(w * 0.30f, h * 0.16f, w * 0.46f, h * 0.29f)
            lineTo(w * 0.46f, h * 0.80f)
            quadraticTo(w * 0.30f, h * 0.70f, w * 0.12f, h * 0.74f)
            close()
        }
        drawPath(
            path = leftPage,
            brush = Brush.verticalGradient(listOf(Color(0xFF1F9BFF), Color(0xFF0A49E0))),
        )
        // Left page crisp white lines
        drawLine(Color.White.copy(alpha = 0.88f), Offset(w * 0.20f, h * 0.34f), Offset(w * 0.38f, h * 0.39f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.78f), Offset(w * 0.20f, h * 0.47f), Offset(w * 0.38f, h * 0.52f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.68f), Offset(w * 0.20f, h * 0.60f), Offset(w * 0.34f, h * 0.63f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)

        // Right open book page (vivid cyan-blue)
        val rightPage = Path().apply {
            moveTo(w * 0.82f, h * 0.22f)
            quadraticTo(w * 0.64f, h * 0.16f, w * 0.48f, h * 0.29f)
            lineTo(w * 0.48f, h * 0.80f)
            quadraticTo(w * 0.64f, h * 0.70f, w * 0.82f, h * 0.74f)
            close()
        }
        drawPath(
            path = rightPage,
            brush = Brush.verticalGradient(listOf(Color(0xFF4BE2FF), Color(0xFF136BFF))),
        )
        // Inner white page rim
        drawLine(Color.White.copy(alpha = 0.85f), Offset(w * 0.56f, h * 0.37f), Offset(w * 0.74f, h * 0.33f), strokeWidth = w * 0.042f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.75f), Offset(w * 0.56f, h * 0.49f), Offset(w * 0.71f, h * 0.45f), strokeWidth = w * 0.042f, cap = StrokeCap.Round)

        // Bottom glowing book base curve
        drawArc(
            color = Color(0xFF0A43C9),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.09f, h * 0.64f),
            size = Size(w * 0.76f, h * 0.20f),
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round),
        )

        // Overlapping bold magnifying glass lens (bottom-right)
        val lensCenter = Offset(w * 0.67f, h * 0.61f)
        val lensRadius = w * 0.19f
        // Handle
        drawLine(
            color = Color(0xFF082D8C),
            start = Offset(lensCenter.x + lensRadius * 0.68f, lensCenter.y + lensRadius * 0.68f),
            end = Offset(w * 0.94f, h * 0.89f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round,
        )
        // Outer white halo
        drawCircle(color = PureWhite, radius = lensRadius + w * 0.05f, center = lensCenter)
        // Deep blue ring
        drawCircle(color = Color(0xFF0A43C9), radius = lensRadius + w * 0.01f, center = lensCenter)
        // Translucent cyan lens glass
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFFFFF), Color(0xFF8CEEFF), Color(0xFF1A84FF)),
                center = Offset(lensCenter.x - lensRadius * 0.28f, lensCenter.y - lensRadius * 0.28f),
                radius = lensRadius * 1.4f,
            ),
            radius = lensRadius * 0.74f,
            center = lensCenter,
        )
    }
}

/**
 * Brand wordmark matching MOMIN / PDF SEARCH / Smart Search • Smart Access.
 */
@Composable
fun MominBrandHeader(
    modifier: Modifier = Modifier,
    lightText: Boolean = false,
    showTagline: Boolean = true,
    logoSize: Dp = 42.dp,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        MominBookLogoMark(size = logoSize)
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text(
                text = "MOMIN",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (showTagline) 19.sp else 16.sp,
                    lineHeight = if (showTagline) 20.sp else 17.sp,
                    letterSpacing = 0.4.sp,
                ),
                color = if (lightText) PureWhite else NavyDeep,
                maxLines = 1,
            )
            Text(
                text = "PDF SEARCH",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (showTagline) 14.sp else 12.sp,
                    lineHeight = if (showTagline) 15.sp else 13.sp,
                    letterSpacing = 0.5.sp,
                ),
                color = if (lightText) ElectricCyan else NavyDeep,
                maxLines = 1,
            )
            if (showTagline) {
                Text(
                    text = "Smart Search • Smart Access",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = if (lightText) PureWhite.copy(alpha = 0.85f) else SlateText.copy(alpha = 0.82f),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Glowing electric royal blue wave hero background mirroring the reference image.
 */
@Composable
fun WaveHeroContainer(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    bottomWaveColor: Color = MaterialTheme.colorScheme.background,
    drawBottomCutout: Boolean = false,
    showDigitalDots: Boolean = true,
    showTranslucentBook: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    topStart = cornerRadius,
                    topEnd = cornerRadius,
                    bottomStart = if (drawBottomCutout) 0.dp else cornerRadius,
                    bottomEnd = if (drawBottomCutout) 0.dp else cornerRadius,
                )
            )
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF03195C), Color(0xFF0842C9), Color(0xFF0F74F7), Color(0xFF0942C9)),
                    start = Offset.Zero,
                    end = Offset(1400f, 900f),
                )
            ),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // Top-right electric blue ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricCyan.copy(alpha = 0.36f), VividAzure.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(w * 0.84f, h * 0.25f),
                    radius = w * 0.45f,
                ),
                center = Offset(w * 0.84f, h * 0.25f),
                radius = w * 0.45f,
            )

            // Sweeping translucent silk wave 1 (top-left to bottom-right)
            val silkWave1 = Path().apply {
                moveTo(0f, h * 0.16f)
                cubicTo(w * 0.25f, h * 0.02f, w * 0.55f, h * 0.45f, w, h * 0.18f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = silkWave1,
                brush = Brush.verticalGradient(listOf(SkyHighlight.copy(alpha = 0.14f), Color.Transparent)),
            )

            // Sweeping glowing cyan ribbon curve bottom
            val ribbonPath = Path().apply {
                moveTo(0f, h * 0.72f)
                cubicTo(w * 0.26f, h * 0.48f, w * 0.52f, h * 0.96f, w, h * 0.62f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = ribbonPath,
                brush = Brush.horizontalGradient(
                    listOf(RoyalBlue.copy(alpha = 0.24f), ElectricCyan.copy(alpha = 0.22f), VividAzure.copy(alpha = 0.30f))
                ),
            )

            // Fine glowing wave stroke line
            val glowStroke = Path().apply {
                moveTo(w * 0.05f, h * 0.84f)
                cubicTo(w * 0.30f, h * 0.62f, w * 0.68f, h * 0.98f, w * 0.98f, h * 0.58f)
            }
            drawPath(
                path = glowStroke,
                color = ElectricCyan.copy(alpha = 0.45f),
                style = Stroke(width = 3f, cap = StrokeCap.Round),
            )

            // Subtle translucent open book silhouette on mobile hero right
            if (showTranslucentBook) {
                val bx = w * 0.62f
                val by = h * 0.08f
                val bw = w * 0.34f
                val bh = h * 0.38f
                val bookLeft = Path().apply {
                    moveTo(bx, by + bh * 0.16f)
                    quadraticTo(bx + bw * 0.24f, by, bx + bw * 0.46f, by + bh * 0.22f)
                    lineTo(bx + bw * 0.46f, by + bh * 0.92f)
                    quadraticTo(bx + bw * 0.22f, by + bh * 0.76f, bx, by + bh * 0.88f)
                    close()
                }
                val bookRight = Path().apply {
                    moveTo(bx + bw * 0.92f, by + bh * 0.12f)
                    quadraticTo(bx + bw * 0.70f, by - bh * 0.04f, bx + bw * 0.49f, by + bh * 0.22f)
                    lineTo(bx + bw * 0.49f, by + bh * 0.92f)
                    quadraticTo(bx + bw * 0.72f, by + bh * 0.74f, bx + bw * 0.92f, by + bh * 0.84f)
                    close()
                }
                drawPath(bookLeft, Color.White.copy(alpha = 0.18f))
                drawPath(bookRight, Color.White.copy(alpha = 0.28f))
            }

            // Digital dot matrix pattern on right edge of desktop hero
            if (showDigitalDots) {
                val cols = 5
                val rows = 10
                val startX = w * 0.91f
                val startY = h * 0.08f
                val step = 18f
                for (c in 0 until cols) {
                    for (r in 0 until rows) {
                        val alpha = 0.08f + ((c + r) % 3) * 0.09f
                        drawCircle(
                            color = ElectricCyan.copy(alpha = alpha),
                            radius = 3.2f,
                            center = Offset(startX + c * step, startY + r * step),
                        )
                    }
                }
            }

            if (drawBottomCutout) {
                val cutout = Path().apply {
                    moveTo(0f, h * 0.94f)
                    quadraticTo(w * 0.5f, h * 0.84f, w, h * 0.94f)
                    lineTo(w, h + 4f)
                    lineTo(0f, h + 4f)
                    close()
                }
                drawPath(cutout, bottomWaveColor)
            }
        }

        content()
    }
}

/**
 * Curved glowing mint-cyan underline swoosh used right below "Instantly".
 */
@Composable
fun InstantlyCyanSwoosh(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val swoosh = Path().apply {
            moveTo(0f, h * 0.82f)
            quadraticTo(w * 0.50f, h * 0.08f, w, h * 0.52f)
        }
        drawPath(
            path = swoosh,
            brush = Brush.horizontalGradient(listOf(Color.Transparent, MintCyan, ElectricCyan)),
            style = Stroke(width = 5f, cap = StrokeCap.Round),
        )
    }
}

/**
 * Replaceable profile avatar supporting custom Photo Picker URIs or the exact bundled portrait.
 */
@Composable
fun UserAvatarImage(
    avatarUri: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    borderColor: Color = PrimaryBlue,
    showOnlineDot: Boolean = false,
) {
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .border(2.dp, borderColor, CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            if (!avatarUri.isNullOrBlank()) {
                AsyncImage(
                    model = avatarUri,
                    contentDescription = "User profile photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(id = R.drawable.img_momin_avatar),
                    error = painterResource(id = R.drawable.img_momin_avatar),
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_momin_avatar),
                    contentDescription = "Momin profile avatar",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }
        if (showOnlineDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-1).dp, y = (-1).dp)
                    .size((size.value * 0.27f).coerceIn(10f, 16f).dp)
                    .clip(CircleShape)
                    .background(PureWhite)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(OnlineDotGreen),
            )
        }
    }
}

/**
 * Decorative cyan/blue glowing rounded badge used for sidebar bottom Premium Search Engine card.
 */
@Composable
fun SidebarSilkWaveOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val wave1 = Path().apply {
            moveTo(0f, h * 0.78f)
            cubicTo(w * 0.30f, h * 0.62f, w * 0.70f, h * 0.94f, w, h * 0.70f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = wave1,
            brush = Brush.horizontalGradient(listOf(PrimaryBlue.copy(alpha = 0.24f), ElectricCyan.copy(alpha = 0.20f))),
        )
        for (i in 0..4) {
            val offset = i * 8f
            val line = Path().apply {
                moveTo(0f, h * 0.80f + offset)
                cubicTo(w * 0.32f, h * 0.66f + offset, w * 0.68f, h * 0.96f - offset * 0.5f, w, h * 0.74f + offset * 0.5f)
            }
            drawPath(
                path = line,
                color = ElectricCyan.copy(alpha = 0.14f + i * 0.04f),
                style = Stroke(width = 1.6f),
            )
        }
    }
}

/**
 * Glowing red folded PDF file badge matching the reference Search Results rows.
 */
@Composable
fun RedPdfBadge(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFFFEEEE)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.66f)) {
            val w = this.size.width
            val h = this.size.height
            drawRoundRect(
                color = Color(0xFFEF3E3E),
                topLeft = Offset(w * 0.08f, h * 0.04f),
                size = Size(w * 0.84f, h * 0.92f),
                cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
            )
            val fold = Path().apply {
                moveTo(w * 0.62f, h * 0.04f)
                lineTo(w * 0.92f, h * 0.34f)
                lineTo(w * 0.62f, h * 0.34f)
                close()
            }
            drawPath(fold, Color(0xFFFF8A8A))
        }
        Text(
            text = "PDF",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.3.sp,
            ),
            color = PureWhite,
            modifier = Modifier.offset(y = 3.dp),
        )
    }
}
