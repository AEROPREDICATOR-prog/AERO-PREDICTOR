package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

// Representation of stars or digital particles
private data class VisualParticle(
    val xPercent: Float,
    val yPercent: Float,
    val baseSize: Float,
    val driftSpeed: Float,
    val pulseSpeed: Float,
    val isGold: Boolean = false
)

@Composable
fun ParticleBackground(
    modifier: Modifier = Modifier,
    isAtmosphericIntense: Boolean = false, // If true, rendering is more vivid (night mode)
    content: @Composable BoxScope.() -> Unit
) {
    // Generate static list of particles once
    val particles = remember {
        List(25) {
            VisualParticle(
                xPercent = (0..100).random() / 100f,
                yPercent = (0..100).random() / 100f,
                baseSize = (2..6).random().toFloat(),
                driftSpeed = (5..15).random() / 1000000f,
                pulseSpeed = (15..35).random() / 10f,
                isGold = (1..5).random() == 1 // 20% golden particles
            )
        }
    }

    // Infinite transitions for dynamic motion
    val infiniteTransition = rememberInfiniteTransition(label = "background_loops")
    
    // Timer running for drift displacement
    val timeState by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(40000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift_timer"
    )

    // Pulse factor for brightness breathing
    val pulseFactor by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_timer"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .drawBehind {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // 1. Draw central core dark red radial glow (Atmospheric cockpit ambient lighting)
                val radialGlowCenter = Offset(canvasWidth * 0.5f, canvasHeight * 0.45f)
                val glowRadius = canvasWidth * (if (isAtmosphericIntense) 0.85f else 0.70f)
                val radialBrush = Brush.radialGradient(
                    colors = listOf(
                        NeonRed.copy(alpha = if (isAtmosphericIntense) 0.16f else 0.08f),
                        Color.Transparent
                    ),
                    center = radialGlowCenter,
                    radius = glowRadius
                )
                drawCircle(brush = radialBrush, center = radialGlowCenter, radius = glowRadius)

                // 2. Draw modern scifi diagnostic grids background (horizontal rule scanner guidelines)
                val gridSpacing = canvasHeight / 14f
                val gridAlpha = if (isAtmosphericIntense) 0.05f else 0.03f
                for (i in 1..13) {
                    val y = i * gridSpacing
                    drawLine(
                        color = BorderGray.copy(alpha = gridAlpha),
                        start = Offset(0f, y),
                        end = Offset(canvasWidth, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // 3. Draw drifting stars particles
                particles.forEach { particle ->
                    // Calculate drifted coordinates with continuous wraps
                    val currentYFraction = (particle.yPercent - (timeState * particle.driftSpeed)) % 1.0f
                    val animatedY = if (currentYFraction < 0) currentYFraction + 1.0f else currentYFraction
                    val x = particle.xPercent * canvasWidth
                    val y = animatedY * canvasHeight

                    // Floating breathing brightness
                    val particlePulse = 0.5f + 0.5f * sin(timeState * particle.pulseSpeed * 0.02f)
                    val computedAlpha = particlePulse * (if (isAtmosphericIntense) 0.75f else 0.55f)

                    val particleColor = if (particle.isGold) {
                        CyberGold.copy(alpha = computedAlpha)
                    } else {
                        NeonRed.copy(alpha = computedAlpha)
                    }

                    // Hover neon halo glow for golden stars or intense night stars
                    if (isAtmosphericIntense && particle.isGold) {
                        drawCircle(
                            color = particleColor.copy(alpha = computedAlpha * 0.3f),
                            radius = particle.baseSize * 2.8f,
                            center = Offset(x, y)
                        )
                    }

                    drawCircle(
                        color = particleColor,
                        radius = particle.baseSize,
                        center = Offset(x, y)
                    )
                }
            }
    ) {
        content()
    }
}

@Composable
fun AeroRadarScanner(
    modifier: Modifier = Modifier,
    isScanning: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_loops")
    
    // Continuous rotation angle state
    val rotationState by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isScanning) 2200 else 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_rotation"
    )

    // Breathing pulse for neon sweep dots
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = .8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_radar"
    )

    Canvas(
        modifier = modifier
            .size(170.dp)
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = size.width * 0.46f

        // Draw radar HUD backing plate circular grooves
        drawCircle(
            color = BorderGray.copy(alpha = 0.4f),
            radius = outerRadius,
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawCircle(
            color = BorderGray.copy(alpha = 0.25f),
            radius = outerRadius * 0.7f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = BorderGray.copy(alpha = 0.15f),
            radius = outerRadius * 0.4f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )

        // Draw vertical & horizontal diagnostic axis lines
        drawLine(
            color = BorderGray.copy(alpha = 0.2f),
            start = Offset(center.x - outerRadius, center.y),
            end = Offset(center.x + outerRadius, center.y),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = BorderGray.copy(alpha = 0.2f),
            start = Offset(center.x, center.y - outerRadius),
            end = Offset(center.x, center.y + outerRadius),
            strokeWidth = 1.dp.toPx()
        )

        // Draw digital angle indicators details (glowing ticks)
        for (angle in 0 until 360 step 45) {
            val angleRad = Math.toRadians(angle.toDouble())
            val startOff = Offset(
                (center.x + (outerRadius - 8.dp.toPx()) * cos(angleRad)).toFloat(),
                (center.y + (outerRadius - 8.dp.toPx()) * sin(angleRad)).toFloat()
            )
            val endOff = Offset(
                (center.x + outerRadius * cos(angleRad)).toFloat(),
                (center.y + outerRadius * sin(angleRad)).toFloat()
            )
            drawLine(
                color = if (angle % 90 == 0) CyberGold.copy(alpha = 0.45f) else NeonRed.copy(alpha = 0.3f),
                start = startOff,
                end = endOff,
                strokeWidth = 1.5.dp.toPx()
            )
        }

        // Rotate canvas to draw sweep scanner
        rotate(degrees = rotationState, pivot = center) {
            // Draw radial sweep beam line
            val endScanX = center.x + outerRadius * cos(0f)
            val endScanY = center.y + outerRadius * sin(0f)
            
            // Neon glowing radial sweep gradient brush
            val sweepBrush = Brush.sweepGradient(
                colors = listOf(
                    NeonRed.copy(alpha = 0.45f),
                    NeonRed.copy(alpha = 0.0f),
                    Color.Transparent
                ),
                center = center
            )
            
            drawCircle(
                brush = sweepBrush,
                radius = outerRadius,
                center = center
            )

            drawLine(
                color = NeonRed.copy(alpha = 0.85f),
                start = center,
                end = Offset(endScanX, endScanY),
                strokeWidth = 2.dp.toPx()
            )

            // Draw scanning sweep dot
            drawCircle(
                color = NeonRed,
                radius = 3.dp.toPx() * pulseRadius,
                center = Offset(center.x + outerRadius * 0.74f, center.y)
            )
        }

        // Constant rotating simulated aircraft target pips on radar screen
        val targetRad1 = Math.toRadians((rotationState + 140) % 360.0)
        val pip1Center = Offset(
            (center.x + outerRadius * 0.55f * cos(targetRad1)).toFloat(),
            (center.y + outerRadius * 0.55f * sin(targetRad1)).toFloat()
        )
        // Pulse alpha of pip depending on sweep angle distance (phosphor decay simulator)
        drawCircle(
            color = CyberGold.copy(alpha = 0.75f),
            radius = 3.5.dp.toPx(),
            center = pip1Center
        )
        drawCircle(
            color = CyberGold.copy(alpha = 0.18f),
            radius = 7.dp.toPx() * pulseRadius,
            center = pip1Center
        )

        val targetRad2 = Math.toRadians((rotationState + 290) % 360.0)
        val pip2Center = Offset(
            (center.x + outerRadius * 0.8f * cos(targetRad2)).toFloat(),
            (center.y + outerRadius * 0.8f * sin(targetRad2)).toFloat()
        )
        drawCircle(
            color = NeonRed.copy(alpha = 0.8f),
            radius = 3.dp.toPx(),
            center = pip2Center
        )
    }
}

// Vector Jet draw helper
fun DrawScope.drawDeltaWingPlane(center: Offset, size: Float, angleDegree: Float, isGlow: Boolean = false) {
    val deltaPath = Path().apply {
        moveTo(0f, -size * 0.5f) // Supersonic Nose
        lineTo(size * 0.38f, size * 0.32f) // Starboard flight wing
        lineTo(size * 0.12f, size * 0.18f) // Inwards aft body
        lineTo(0f, size * 0.38f) // Auxiliary propulsion tail cone
        lineTo(-size * 0.12f, size * 0.18f)
        lineTo(-size * 0.38f, size * 0.32f) // Port wingtip
        close()
    }

    rotate(degrees = angleDegree, pivot = center) {
        translate(center.x, center.y) {
            if (isGlow) {
                // Drawing trailing glow layers
                drawPath(path = deltaPath, color = NeonRed.copy(alpha = 0.32f), style = Stroke(width = 6f))
                drawPath(path = deltaPath, color = NeonRed.copy(alpha = 0.15f), style = Stroke(width = 14f))
            } else {
                // Drawing crisp outline and core fill
                drawPath(path = deltaPath, color = ObsidianBlack)
                drawPath(path = deltaPath, color = NeonRed, style = Stroke(width = 2.5f))
                // Draw luxury micro gold engine thruster pilot pip
                drawCircle(
                    color = CyberGold,
                    radius = 2.3f,
                    center = Offset(0f, size * 0.18f)
                )
            }
        }
    }
}

@Composable
fun AviatorFlightGraph(
    modifier: Modifier = Modifier,
    isScanningState: Boolean = false,
    scanProgress: Float = 0f,
    isFlightActive: Boolean = false,
    liveMultiplierStr: String = "1.00x",
    liveMultiplierFloat: Float = 1.0f,
    lastPredictedMultiplier: String? = null
) {
    val infiniteTransition = rememberInfiniteTransition(label = "aviator_flight_loops")

    // Smooth subtle plane hovering animation (wiggle)
    val flightOscillation by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = SineWaveEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aviator_plane_hover"
    )

    // Moving stardust particle layers to simulate rapid motion
    val speedPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stardust_motion"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
            .border(1.dp, Color(0xFF1E1E24), RoundedCornerShape(12.dp))
            .background(Color(0xFF0C0C0E)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val paddingX = 16.dp.toPx()
            val paddingY = 20.dp.toPx()

            // 1. Draw subtle digital coordinates backdrop
            val totalSectionsY = 5
            for (i in 0..totalSectionsY) {
                val fraction = i.toFloat() / totalSectionsY
                val y = paddingY + (height - paddingY * 2) * fraction
                drawLine(
                    color = Color(0xFF1A1A22).copy(alpha = 0.5f),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
            }

            // Draw Y-Axis markings on the left side
            // 20.0x, 16.0x, 12.0x, 8.0x, 4.0x, 1.0x
            // Draw axis vertical separator
            drawLine(
                color = Color(0xFF202026),
                start = Offset(45.dp.toPx(), 0f),
                end = Offset(45.dp.toPx(), height),
                strokeWidth = 1f
            )

            // 2. Draw moving background speed lines (only during active scanning or active flight flight)
            if (isScanningState || isFlightActive) {
                val dustColor = Color(0xFFFF2E2E).copy(alpha = 0.08f)
                val segmentWidth = width / 6
                for (j in 0..7) {
                    val lineX = (j * segmentWidth - speedPhase * segmentWidth) % width
                    val finalX = if (lineX < 0) lineX + width else lineX
                    drawLine(
                        color = dustColor,
                        start = Offset(finalX, height * 0.1f),
                        end = Offset(finalX - 40.dp.toPx(), height * 0.9f),
                        strokeWidth = 1.2.dp.toPx()
                    )
                }
            }

            // 3. Draw Red Ribbon Plane Curve if scan or flight is active
            if (isScanningState || isFlightActive || liveMultiplierFloat > 1.0) {
                // Map current climb progress factor
                // Limit multiplier maps between 1x and 40x visually for smooth layout
                val progressFactor = ((liveMultiplierFloat - 1f) / 19f).coerceIn(0f, 1f)
                
                // Bottom left start point of the curve (aligned to the right of Y-axis separator)
                val curveStartX = 45.dp.toPx()
                val curveStartY = height - 16.dp.toPx()
                
                // Ascent trajectory endpoint
                val availableWidth = width - curveStartX - 32.dp.toPx()
                val availableHeight = height - 42.dp.toPx()
                val planeX = curveStartX + (availableWidth * progressFactor * 0.9f)
                val planeY = curveStartY - (availableHeight * (progressFactor * progressFactor * 0.82f + progressFactor * 0.18f))

                // Build curve geometry
                val flightCurvePoints = mutableListOf<Offset>()
                val numSteps = 50
                for (step in 0..numSteps) {
                    val stepFraction = (step.toFloat() / numSteps) * progressFactor
                    val x = curveStartX + (availableWidth * stepFraction * 0.9f)
                    val y = curveStartY - (availableHeight * (stepFraction * stepFraction * 0.82f + stepFraction * 0.18f))
                    flightCurvePoints.add(Offset(x, y))
                }

                if (flightCurvePoints.size > 1) {
                    // Path for the ribbon curve
                    val linePath = Path().apply {
                        moveTo(flightCurvePoints[0].x, flightCurvePoints[0].y)
                        for (idx in 1 until flightCurvePoints.size) {
                            lineTo(flightCurvePoints[idx].x, flightCurvePoints[idx].y)
                        }
                    }

                    // Bottom fill translucency
                    val fillPath = Path().apply {
                        moveTo(curveStartX, curveStartY)
                        for (idx in 0 until flightCurvePoints.size) {
                            lineTo(flightCurvePoints[idx].x, flightCurvePoints[idx].y)
                        }
                        lineTo(planeX, curveStartY)
                        close()
                    }

                    // Draw the vertical fill gradient
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFF2E2E).copy(alpha = 0.35f),
                                Color(0xFFFF2E2E).copy(alpha = 0.0f)
                            ),
                            startY = planeY,
                            endY = curveStartY
                        )
                    )

                    // Draw the red neon ribbon outline
                    drawPath(
                        path = linePath,
                        color = Color(0xFFFF2E2E).copy(alpha = 0.35f),
                        style = Stroke(width = 9.dp.toPx())
                    )
                    drawPath(
                        path = linePath,
                        color = Color(0xFFFF2E2E),
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // 4. Draw the soaring Aviator red plane with propeller glow at the curve head!
                    val jetCenter = Offset(planeX, planeY + flightOscillation)
                    
                    // Outer targeting radar halo
                    drawCircle(
                        color = Color(0xFFFF2E2E).copy(alpha = 0.25f),
                        radius = 20.dp.toPx(),
                        center = jetCenter,
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Draw custom high-contrast jet vector representation
                    drawDeltaWingPlane(center = jetCenter, size = 19.dp.toPx(), angleDegree = -24f, isGlow = true)
                    drawDeltaWingPlane(center = jetCenter, size = 19.dp.toPx(), angleDegree = -24f, isGlow = false)
                }
            }
        }

        // Draw Y-Axis labels overlaying cleanly
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .width(42.dp)
                .padding(vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("20.0x", color = Color(0xFF6B6A78), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Text("16.0x", color = Color(0xFF6B6A78), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Text("12.0x", color = Color(0xFF6B6A78), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Text("8.0x", color = Color(0xFF6B6A78), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Text("4.0x", color = Color(0xFF6B6A78), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Text("1.0x", color = Color(0xFF6B6A78), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
        }

        // Real giant multiplier display text overlapping the central flight arena
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isScanningState) {
                Text(
                    text = "ESCANEANDO...",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = liveMultiplierStr,
                    color = Color(0xFFFF2E2E), // Bright Neon Red
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            } else if (isFlightActive) {
                Text(
                    text = liveMultiplierStr,
                    color = Color.White,
                    fontSize = 62.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            } else {
                // Idle or fly away state
                if (liveMultiplierFloat > 1.0f) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE50914).copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                            .border(1.5.dp, Color(0xFFE50914), RoundedCornerShape(8.dp))
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "VOOU ALTO!",
                                color = Color(0xFFFF2E2E),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = liveMultiplierStr,
                                color = Color.White,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                } else {
                    // Completely idle
                    Text(
                        text = "AGUARDANDO ATIVAÇÃO",
                        color = Color(0xFF535260),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

private val SineWaveEasing = Easing { fraction ->
    sin(fraction * Math.PI).toFloat()
}

@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    borderColor: Color = BorderGray,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.2.dp, borderColor, RoundedCornerShape(14.dp)),
        colors = CardDefaults.cardColors(
            containerColor = TechDarkGray.copy(alpha = 0.82f)
        ),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            content()
        }
    }
}

@Composable
fun CyberButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = true,
    isPrimary: Boolean = true
) {
    val surfaceColor = if (isPrimary) NeonRed else TechDarkGray
    val borderClr = if (isPrimary) CyberGold.copy(alpha = 0.9f) else BorderGray
    val textClr = if (isPrimary) ObsidianBlack else Color.White

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isActive) surfaceColor else surfaceColor.copy(alpha = 0.4f))
            .border(
                width = 1.5.dp,
                color = if (isActive) borderClr else borderClr.copy(alpha = 0.3f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(
                enabled = isActive,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = text.uppercase(),
                color = textClr,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.5.sp
            )
        }
    }
}
