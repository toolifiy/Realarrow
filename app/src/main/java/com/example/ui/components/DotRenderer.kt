package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.model.DotSkin
import com.example.model.DotStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared themed animated dot renderer used across Home, Shop previews, Shop cards, and In-Game.
 * All geometry is scaled relative to [coreRadiusPx] so every dot fits identically inside its box.
 */
fun DrawScope.drawThemedDot(
    dot: DotSkin,
    center: Offset,
    coreRadiusPx: Float,
    glowRadiusPx: Float,
    pulseScale: Float,
    spinDeg: Float,
    density: Density
) {
    val cX = center.x
    val cY = center.y
    val px = { dpVal: Float -> with(density) { dpVal.dp.toPx() } }

    when (dot.style) {
        // 1. Classic Minimal — bold crimson orb with crisp dark maroon rim & soft breathing red glow
        DotStyle.CLASSIC_TARGET -> {
            val orbR = coreRadiusPx * (1.72f + (pulseScale - 1f) * 0.18f)
            val outerHaloR = orbR * (1.42f + (pulseScale - 1f) * 0.16f)
            val rimStroke = px(1.15f)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to dot.glowColor.copy(alpha = 0.85f),
                        0.46f to dot.glowColor.copy(alpha = 0.55f),
                        0.74f to dot.glowColor.copy(alpha = 0.20f),
                        1.0f to Color.Transparent
                    ),
                    center = center,
                    radius = outerHaloR
                ),
                radius = outerHaloR,
                center = center
            )
            drawCircle(color = dot.centerColor, radius = orbR, center = center)
            drawCircle(color = dot.accentColor, radius = orbR, center = center, style = Stroke(width = rimStroke))
        }

        // 2. Cyber Circuit — dark chip core, pulsing neon cyan nodes & rotating radar scan arc
        DotStyle.CYBER_CIRCUIT -> {
            val orbR = coreRadiusPx * 1.72f
            val haloR = orbR * (1.38f + (pulseScale - 1f) * 0.14f)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to dot.glowColor.copy(alpha = 0.52f),
                        0.55f to dot.glowColor.copy(alpha = 0.20f),
                        1.0f to Color.Transparent
                    ),
                    center = center,
                    radius = haloR
                ),
                radius = haloR,
                center = center
            )
            drawCircle(color = dot.accentColor, radius = orbR, center = center)
            drawCircle(color = dot.glowColor, radius = orbR, center = center, style = Stroke(width = px(1.25f)))
            // Inner circuit cross lines
            val traceR = orbR * 0.88f
            for (i in 0..3) {
                val a = (i * 90.0) * PI / 180.0
                val nx = (cX + traceR * cos(a)).toFloat()
                val ny = (cY + traceR * sin(a)).toFloat()
                drawLine(
                    color = dot.centerColor.copy(alpha = 0.72f),
                    start = Offset((cX + orbR * 0.34f * cos(a)).toFloat(), (cY + orbR * 0.34f * sin(a)).toFloat()),
                    end = Offset(nx, ny),
                    strokeWidth = px(0.95f),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = dot.centerColor.copy(alpha = 0.75f + (pulseScale - 1f) * 0.5f),
                    radius = px(1.2f),
                    center = Offset((cX + orbR * 1.02f * cos(a)).toFloat(), (cY + orbR * 1.02f * sin(a)).toFloat())
                )
            }
            // Rotating radar scan arc
            rotate(degrees = spinDeg, pivot = center) {
                val arcR = orbR * 0.68f
                drawArc(
                    color = dot.centerColor,
                    startAngle = -55f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(cX - arcR, cY - arcR),
                    size = Size(arcR * 2f, arcR * 2f),
                    style = Stroke(width = px(1.5f), cap = StrokeCap.Round)
                )
                drawArc(
                    color = dot.centerColor.copy(alpha = 0.4f),
                    startAngle = 145f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(cX - arcR, cY - arcR),
                    size = Size(arcR * 2f, arcR * 2f),
                    style = Stroke(width = px(1.1f), cap = StrokeCap.Round)
                )
            }
            // Bright central chip core
            drawCircle(
                color = dot.centerColor,
                radius = coreRadiusPx * (0.48f + (pulseScale - 1f) * 0.14f),
                center = center
            )
            drawCircle(color = Color.White, radius = coreRadiusPx * 0.2f, center = center)
        }

        // 3. Royal Gold — ornate beveled 24K gold medallion with rotating star glint
        DotStyle.ROYAL_GOLD -> {
            val orbR = coreRadiusPx * (1.7f + (pulseScale - 1f) * 0.08f)
            val haloR = orbR * (1.4f + (pulseScale - 1f) * 0.12f)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to dot.glowColor.copy(alpha = 0.62f),
                        0.6f to dot.glowColor.copy(alpha = 0.22f),
                        1.0f to Color.Transparent
                    ),
                    center = center,
                    radius = haloR
                ),
                radius = haloR,
                center = center
            )
            // Outer beveled gold coin body
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFC88719), Color(0xFFFFE082)),
                    start = Offset(cX - orbR, cY - orbR),
                    end = Offset(cX + orbR, cY + orbR)
                ),
                radius = orbR,
                center = center
            )
            drawCircle(color = dot.accentColor, radius = orbR, center = center, style = Stroke(width = px(1.15f)))
            drawCircle(color = Color(0xFF8C5A08), radius = orbR * 0.72f, center = center, style = Stroke(width = px(0.9f)))
            // Rotating ornate 8-point crown star glint
            rotate(degrees = spinDeg * 0.5f, pivot = center) {
                for (i in 0..7) {
                    val a = (i * 45.0) * PI / 180.0
                    val len = if (i % 2 == 0) orbR * 0.66f else orbR * 0.42f
                    drawLine(
                        color = if (i % 2 == 0) Color(0xFFFFFDE7) else dot.accentColor.copy(alpha = 0.6f),
                        start = center,
                        end = Offset((cX + len * cos(a)).toFloat(), (cY + len * sin(a)).toFloat()),
                        strokeWidth = px(if (i % 2 == 0) 1.25f else 0.9f),
                        cap = StrokeCap.Round
                    )
                }
            }
            drawCircle(color = Color(0xFFFFF8E1), radius = coreRadiusPx * 0.42f, center = center)
            drawCircle(color = dot.accentColor, radius = coreRadiusPx * 0.42f, center = center, style = Stroke(width = px(0.7f)))
        }

        // 4. Emerald Viper — jade dragon-scale ring with golden rim & pulsing vertical viper eye
        DotStyle.EMERALD_VIPER -> {
            val orbR = coreRadiusPx * 1.72f
            val haloR = orbR * (1.38f + (pulseScale - 1f) * 0.14f)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to dot.centerColor.copy(alpha = 0.58f),
                        0.55f to dot.glowColor.copy(alpha = 0.28f),
                        1.0f to Color.Transparent
                    ),
                    center = center,
                    radius = haloR
                ),
                radius = haloR,
                center = center
            )
            // Deep emerald iris body
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF00E676), Color(0xFF1B8A56), Color(0xFF063824)),
                    center = center,
                    radius = orbR
                ),
                radius = orbR,
                center = center
            )
            // Rotating subtle gold dragon-scale notches around outer rim
            rotate(degrees = spinDeg * 0.35f, pivot = center) {
                for (i in 0..7) {
                    val a = (i * 45.0) * PI / 180.0
                    val sx = (cX + orbR * 0.84f * cos(a)).toFloat()
                    val sy = (cY + orbR * 0.84f * sin(a)).toFloat()
                    drawCircle(color = dot.accentColor.copy(alpha = 0.8f), radius = px(1.05f), center = Offset(sx, sy))
                }
            }
            drawCircle(color = Color(0xFF042617), radius = orbR, center = center, style = Stroke(width = px(1.25f)))
            drawCircle(color = dot.accentColor.copy(alpha = 0.7f), radius = orbR * 0.68f, center = center, style = Stroke(width = px(0.8f)))
            // Breathing golden-lime ring & dark vertical viper slit pupil
            val slitHalfH = orbR * 0.54f
            val slitHalfW = (coreRadiusPx * (0.34f + (pulseScale - 1f) * 0.16f)).coerceAtLeast(px(1.2f))
            val slit = Path().apply {
                moveTo(cX, cY - slitHalfH)
                quadraticTo(cX + slitHalfW, cY, cX, cY + slitHalfH)
                quadraticTo(cX - slitHalfW, cY, cX, cY - slitHalfH)
                close()
            }
            drawPath(path = slit, color = Color(0xFF041C11))
            drawCircle(
                color = Color(0xFFE8FFBD).copy(alpha = 0.9f),
                radius = px(1.05f),
                center = Offset(cX - orbR * 0.2f, cY - orbR * 0.2f)
            )
        }

        // 5. Crimson Ruby — faceted octagon scarlet ruby gemstone with bright sparkle flare
        DotStyle.CRIMSON_RUBY -> {
            val orbR = coreRadiusPx * (1.72f + (pulseScale - 1f) * 0.1f)
            val haloR = orbR * (1.4f + (pulseScale - 1f) * 0.14f)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to dot.centerColor.copy(alpha = 0.68f),
                        0.55f to dot.glowColor.copy(alpha = 0.28f),
                        1.0f to Color.Transparent
                    ),
                    center = center,
                    radius = haloR
                ),
                radius = haloR,
                center = center
            )
            // Outer faceted ruby octagon
            val outerOct = regularPolygonPath(center, orbR, 8, spinDeg * 0.25f + 22.5f)
            drawPath(
                path = outerOct,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFF5252), Color(0xFFD5002C), Color(0xFF6A0016)),
                    start = Offset(cX - orbR, cY - orbR),
                    end = Offset(cX + orbR, cY + orbR)
                )
            )
            drawPath(path = outerOct, color = Color(0xFF4A000D), style = Stroke(width = px(1.15f), join = StrokeJoin.Round))
            // Inner bright facet table
            val innerOct = regularPolygonPath(center, orbR * 0.56f, 8, spinDeg * 0.25f + 22.5f)
            drawPath(path = innerOct, color = Color(0xFFFF4567))
            drawPath(path = innerOct, color = dot.accentColor.copy(alpha = 0.65f), style = Stroke(width = px(0.7f)))
            // Twinkling gemstone specular star glint on corner
            val glintLen = coreRadiusPx * (0.55f + (pulseScale - 1f) * 0.65f)
            val gx = cX - orbR * 0.26f
            val gy = cY - orbR * 0.28f
            drawLine(color = Color.White, start = Offset(gx - glintLen, gy), end = Offset(gx + glintLen, gy), strokeWidth = px(1.05f), cap = StrokeCap.Round)
            drawLine(color = Color.White, start = Offset(gx, gy - glintLen), end = Offset(gx, gy + glintLen), strokeWidth = px(1.05f), cap = StrokeCap.Round)
        }

        // 6. Frost Glacier — arctic cyan crystal core with slowly spinning 6-point snowflake
        DotStyle.FROST_GLACIER -> {
            val orbR = coreRadiusPx * 1.72f
            val haloR = orbR * (1.42f + (pulseScale - 1f) * 0.14f)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to dot.glowColor.copy(alpha = 0.64f),
                        0.5f to dot.accentColor.copy(alpha = 0.25f),
                        1.0f to Color.Transparent
                    ),
                    center = center,
                    radius = haloR
                ),
                radius = haloR,
                center = center
            )
            // Soft icy ring behind snowflake
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFB3E5FC), Color(0xFF0288D1), Color(0xFF014A7A)),
                    center = center,
                    radius = orbR * 0.92f
                ),
                radius = orbR * 0.92f,
                center = center
            )
            drawCircle(color = dot.accentColor, radius = orbR * 0.92f, center = center, style = Stroke(width = px(1.05f)))
            // Slowly rotating 6-arm crisp snowflake
            rotate(degrees = spinDeg * 0.45f, pivot = center) {
                val armLen = orbR * (0.86f + (pulseScale - 1f) * 0.08f)
                for (i in 0..5) {
                    val a = (i * 60.0) * PI / 180.0
                    val ex = (cX + armLen * cos(a)).toFloat()
                    val ey = (cY + armLen * sin(a)).toFloat()
                    drawLine(color = Color.White, start = center, end = Offset(ex, ey), strokeWidth = px(1.3f), cap = StrokeCap.Round)
                    // Small angled crystal barbs on each arm
                    val bx = (cX + armLen * 0.56f * cos(a)).toFloat()
                    val by = (cY + armLen * 0.56f * sin(a)).toFloat()
                    val barbL = armLen * 0.34f
                    val b1 = a + 0.68
                    val b2 = a - 0.68
                    drawLine(
                        color = Color(0xFFE1F5FE),
                        start = Offset(bx, by),
                        end = Offset((bx + barbL * cos(b1)).toFloat(), (by + barbL * sin(b1)).toFloat()),
                        strokeWidth = px(0.9f),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFE1F5FE),
                        start = Offset(bx, by),
                        end = Offset((bx + barbL * cos(b2)).toFloat(), (by + barbL * sin(b2)).toFloat()),
                        strokeWidth = px(0.9f),
                        cap = StrokeCap.Round
                    )
                }
            }
            drawCircle(color = Color.White, radius = coreRadiusPx * 0.38f, center = center)
        }

        // 7. Amethyst Crystal — faceted royal-violet hex prism pulsing with lavender starlight
        DotStyle.AMETHYST_CRYSTAL -> {
            val orbR = coreRadiusPx * (1.72f + (pulseScale - 1f) * 0.09f)
            val haloR = orbR * (1.42f + (pulseScale - 1f) * 0.14f)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to dot.centerColor.copy(alpha = 0.65f),
                        0.5f to dot.glowColor.copy(alpha = 0.3f),
                        1.0f to Color.Transparent
                    ),
                    center = center,
                    radius = haloR
                ),
                radius = haloR,
                center = center
            )
            val outerHex = regularPolygonPath(center, orbR, 6, spinDeg * 0.3f)
            drawPath(
                path = outerHex,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFEA80FC), Color(0xFF9C27B0), Color(0xFF4A148C)),
                    start = Offset(cX - orbR, cY - orbR),
                    end = Offset(cX + orbR, cY + orbR)
                )
            )
            drawPath(path = outerHex, color = Color(0xFF311B92), style = Stroke(width = px(1.15f), join = StrokeJoin.Round))
            // Counter-rotating inner crystal prism
            val innerHex = regularPolygonPath(center, orbR * 0.58f, 6, -spinDeg * 0.45f + 30f)
            drawPath(path = innerHex, color = Color(0xFFCE93D8).copy(alpha = 0.85f))
            drawPath(path = innerHex, color = dot.accentColor, style = Stroke(width = px(0.8f), join = StrokeJoin.Round))
            // Bright starlight core
            drawCircle(color = Color.White, radius = coreRadiusPx * (0.36f + (pulseScale - 1f) * 0.14f), center = center)
        }

        // 8. Solar Ember — liquid amber-gold sun core surrounded by rotating solar flare rays
        DotStyle.SOLAR_EMBER -> {
            val orbR = coreRadiusPx * 1.56f
            val haloR = orbR * (1.56f + (pulseScale - 1f) * 0.18f)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to dot.glowColor.copy(alpha = 0.8f),
                        0.48f to dot.accentColor.copy(alpha = 0.38f),
                        1.0f to Color.Transparent
                    ),
                    center = center,
                    radius = haloR
                ),
                radius = haloR,
                center = center
            )
            // Slowly rotating blazing sun rays
            rotate(degrees = spinDeg * 0.6f, pivot = center) {
                for (i in 0..11) {
                    val a = (i * 30.0) * PI / 180.0
                    val rayLen = orbR * (if (i % 2 == 0) 1.24f else 1.06f) * (0.94f + (pulseScale - 1f) * 0.22f)
                    val baseR = orbR * 0.72f
                    val spread = 0.14
                    val flame = Path().apply {
                        moveTo((cX + baseR * cos(a - spread)).toFloat(), (cY + baseR * sin(a - spread)).toFloat())
                        lineTo((cX + rayLen * cos(a)).toFloat(), (cY + rayLen * sin(a)).toFloat())
                        lineTo((cX + baseR * cos(a + spread)).toFloat(), (cY + baseR * sin(a + spread)).toFloat())
                        close()
                    }
                    drawPath(path = flame, color = if (i % 2 == 0) Color(0xFFFFB300) else Color(0xFFFF6D00))
                }
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFDE7), Color(0xFFFFD54F), Color(0xFFFF6F00)),
                    center = center,
                    radius = orbR
                ),
                radius = orbR,
                center = center
            )
            drawCircle(color = dot.accentColor, radius = orbR, center = center, style = Stroke(width = px(1.0f)))
        }

        // 9. Magma Forge — cracked volcanic obsidian orb pulsing with molten lava fissures
        DotStyle.MAGMA_FORGE -> {
            val orbR = coreRadiusPx * 1.72f
            val haloR = orbR * (1.42f + (pulseScale - 1f) * 0.18f)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to dot.glowColor.copy(alpha = 0.78f),
                        0.55f to Color(0xFFFF6D00).copy(alpha = 0.3f),
                        1.0f to Color.Transparent
                    ),
                    center = center,
                    radius = haloR
                ),
                radius = haloR,
                center = center
            )
            // Molten lava inner sphere visible through obsidian fissures
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF176), Color(0xFFFF8F00), Color(0xFFD50000)),
                    center = center,
                    radius = orbR
                ),
                radius = orbR,
                center = center
            )
            // Dark volcanic crust wedges with glowing breathing seams between them
            val gapDeg = 9f + (pulseScale - 1f) * 14f
            rotate(degrees = spinDeg * 0.18f, pivot = center) {
                for (i in 0..3) {
                    val startA = i * 90f + gapDeg
                    val sweepA = 90f - 2f * gapDeg
                    val shellR = orbR * 0.94f
                    drawArc(
                        color = dot.accentColor,
                        startAngle = startA,
                        sweepAngle = sweepA,
                        useCenter = false,
                        topLeft = Offset(cX - shellR * 0.72f, cY - shellR * 0.72f),
                        size = Size(shellR * 1.44f, shellR * 1.44f),
                        style = Stroke(width = orbR * 0.56f, cap = StrokeCap.Butt)
                    )
                }
            }
            drawCircle(color = Color(0xFF1A1110), radius = orbR, center = center, style = Stroke(width = px(1.15f)))
            drawCircle(
                color = dot.centerColor,
                radius = coreRadiusPx * (0.46f + (pulseScale - 1f) * 0.18f),
                center = center
            )
        }

        // 10. Cosmic Nebula — indigo mini-galaxy orb with rotating cyan/magenta arms & orbiting stardust
        DotStyle.COSMIC_NEBULA -> {
            val orbR = coreRadiusPx * 1.72f
            val haloR = orbR * (1.46f + (pulseScale - 1f) * 0.16f)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to dot.glowColor.copy(alpha = 0.65f),
                        0.5f to dot.accentColor.copy(alpha = 0.25f),
                        1.0f to Color.Transparent
                    ),
                    center = center,
                    radius = haloR
                ),
                radius = haloR,
                center = center
            )
            // Deep indigo galaxy core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF5E35B1), Color(0xFF1A1348), Color(0xFF0A0620)),
                    center = center,
                    radius = orbR
                ),
                radius = orbR,
                center = center
            )
            // Rotating dual nebula spiral arcs (magenta & cyan)
            rotate(degrees = spinDeg, pivot = center) {
                val r1 = orbR * 0.66f
                drawArc(
                    color = dot.glowColor.copy(alpha = 0.9f),
                    startAngle = 0f,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = Offset(cX - r1, cY - r1),
                    size = Size(r1 * 2f, r1 * 2f),
                    style = Stroke(width = px(2.0f), cap = StrokeCap.Round)
                )
                drawArc(
                    color = dot.accentColor.copy(alpha = 0.9f),
                    startAngle = 180f,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = Offset(cX - r1, cY - r1),
                    size = Size(r1 * 2f, r1 * 2f),
                    style = Stroke(width = px(2.0f), cap = StrokeCap.Round)
                )
                // Orbiting gold stardust specks
                for (i in 0..3) {
                    val a = (i * 90.0 + 45.0) * PI / 180.0
                    val sr = if (i % 2 == 0) orbR * 0.88f else orbR * 0.48f
                    drawCircle(
                        color = Color(0xFFFFE57F),
                        radius = px(if (i % 2 == 0) 1.15f else 0.85f),
                        center = Offset((cX + sr * cos(a)).toFloat(), (cY + sr * sin(a)).toFloat())
                    )
                }
            }
            drawCircle(color = Color(0xFF311B92), radius = orbR, center = center, style = Stroke(width = px(1.05f)))
            drawCircle(color = Color(0xFFFFE57F), radius = coreRadiusPx * (0.42f + (pulseScale - 1f) * 0.14f), center = center)
            drawCircle(color = Color.White, radius = coreRadiusPx * 0.22f, center = center)
        }

        else -> {
            // Fallback for any legacy style
            drawCircle(color = dot.glowColor.copy(alpha = 0.45f), radius = glowRadiusPx, center = center)
            drawCircle(color = dot.centerColor, radius = coreRadiusPx * 1.4f, center = center)
        }
    }
}

private fun regularPolygonPath(
    center: Offset,
    radius: Float,
    sides: Int,
    rotationDeg: Float
): Path {
    val path = Path()
    for (i in 0 until sides) {
        val angleRad = (rotationDeg + i * 360f / sides) * PI / 180.0
        val x = (center.x + radius * cos(angleRad)).toFloat()
        val y = (center.y + radius * sin(angleRad)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
