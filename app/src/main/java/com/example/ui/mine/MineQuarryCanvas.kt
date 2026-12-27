package com.example.ui.mine

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.R
import com.example.data.local.MachineEntity
import com.example.data.local.QuarryBlockEntity
import com.example.data.model.MachineType
import com.example.data.model.OreType
import com.example.data.model.WeatherMode
import com.example.ui.viewmodel.FloatingTextEvent
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ShardParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val color: Color,
    val bornAt: Long,
)

@Composable
fun MineQuarryCanvas(
    blocks: List<QuarryBlockEntity>,
    machines: List<MachineEntity>,
    stageLevel: Int,
    timeOfDay: Float,
    weatherMode: WeatherMode,
    weatherEnabled: Boolean,
    crusherLevel: Int,
    officeLevel: Int,
    warehouseReserveRatio: Float,
    selectedBlockId: Int?,
    floatingEvents: List<FloatingTextEvent>,
    lastHitBlockId: Int,
    lastHitTimestamp: Long,
    onBlockTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "quarry_anim")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )
    val fastPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "fast_phase",
    )

    var blockCenters by remember { mutableStateOf<Map<Int, Offset>>(emptyMap()) }
    val particles = remember { mutableStateListOf<ShardParticle>() }
    val context = LocalContext.current
    val cdText = stringResource(R.string.cd_quarry_canvas)

    // Precompute text paint for floating Persian popups
    val popupPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(6f, 0f, 2f, Color.Black.toArgb())
        }
    }

    val ownedMap = remember(machines) {
        machines.associate { it.typeName to it.ownedCount }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("quarry_canvas")
            .semantics { contentDescription = cdText }
            .pointerInput(blocks, blockCenters) {
                detectTapGestures { tap ->
                    var nearestId: Int? = null
                    var bestDist = 82f * (density / 2f).coerceAtLeast(1f)
                    for ((id, center) in blockCenters) {
                        val dx = tap.x - center.x
                        val dy = tap.y - center.y
                        val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                        if (dist < bestDist) {
                            bestDist = dist
                            nearestId = id
                        }
                    }
                    nearestId?.let { hitId ->
                        val block = blocks.firstOrNull { it.id == hitId }
                        val c = blockCenters[hitId]
                        if (c != null && block != null) {
                            val oreColor = if (block.isUnlocked) OreType.valueOf(block.oreName).color else Color(0xFF9C8A70)
                            val now = System.currentTimeMillis()
                            repeat(7) {
                                val angle = Random.nextFloat() * 2f * PI.toFloat()
                                val spd = 55f + Random.nextFloat() * 115f
                                particles.add(
                                    ShardParticle(
                                        x = c.x,
                                        y = c.y - 8f,
                                        vx = cos(angle) * spd,
                                        vy = sin(angle) * spd - 70f,
                                        size = 4f + Random.nextFloat() * 5f,
                                        color = if (it % 2 == 0) oreColor else Color(0xFFD2C0A4),
                                        bornAt = now,
                                    )
                                )
                            }
                        }
                        onBlockTap(hitId)
                    }
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val now = System.currentTimeMillis()

        // 1. Sky reacting to Day/Night cycle
        val nightAmount = computeNightFactor(timeOfDay)
        val sunsetAmount = computeSunsetFactor(timeOfDay)
        drawDesertSky(w, h, nightAmount, sunsetAmount, stageLevel, animPhase)

        // 2. Arid Iranian terraced mountain backdrop
        drawIranianMountains(w, h, nightAmount, stageLevel)

        // 3. Pit terrace floor + winding dirt haul road
        val pitBaseY = h * 0.44f
        drawQuarryFloorAndRoads(w, h, pitBaseY, nightAmount, stageLevel)

        // 4. Mine buildings on upper terrace (Office, Garage, Crusher, Conveyor, Warehouse, Parking)
        val crusherPos = Offset(w * 0.22f, h * 0.34f)
        drawMineBuildings(
            w = w,
            h = h,
            crusherPos = crusherPos,
            crusherLevel = crusherLevel,
            officeLevel = officeLevel,
            reserveRatio = warehouseReserveRatio,
            nightAmount = nightAmount,
            fastPhase = fastPhase,
            hasConveyor = (ownedMap[MachineType.CONVEYOR.name] ?: 0) > 0,
            hasCrane = (ownedMap[MachineType.CRANE.name] ?: 0) > 0,
        )

        // 5. Interactive 3D Isometric 4x4 Quarry Blocks
        val isoCenterX = w * 0.50f
        val isoStartY = h * 0.45f
        val tileW = (w * 0.145f).coerceIn(48f, 118f)
        val tileH = tileW * 0.52f
        val centers = HashMap<Int, Offset>(blocks.size)

        val sortedBlocks = blocks.sortedWith(compareBy({ it.row }, { it.col }))
        for (block in sortedBlocks) {
            val sx = isoCenterX + (block.col - block.row) * (tileW * 0.56f)
            val sy = isoStartY + (block.col + block.row) * (tileH * 0.62f) + (block.benchLevel - 1) * 9f
            val blockHeight = (20f + (block.benchLevel - 1) * 7f).coerceAtMost(42f)
            centers[block.id] = Offset(sx, sy + blockHeight * 0.25f)

            val shake = if (block.id == lastHitBlockId && (now - lastHitTimestamp) < 160L) {
                sin((now - lastHitTimestamp) * 0.08).toFloat() * 5f
            } else 0f

            drawIsometricOreBlock(
                center = Offset(sx + shake, sy),
                tileW = tileW * 0.52f,
                tileH = tileH * 0.56f,
                depth = blockHeight,
                block = block,
                isSelected = block.id == selectedBlockId,
                nightAmount = nightAmount,
            )
        }
        blockCenters = centers

        // 6. Animated Heavy Machinery working inside the quarry!
        drawAnimatedFleet(
            w = w,
            h = h,
            crusherPos = crusherPos,
            ownedMap = ownedMap,
            animPhase = animPhase,
            fastPhase = fastPhase,
            nightAmount = nightAmount,
        )

        // 7. Night quarry floodlights
        if (nightAmount > 0.35f) {
            val lightAlpha = (nightAmount - 0.35f) * 0.30f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFD885).copy(alpha = lightAlpha), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.62f),
                    radius = w * 0.42f,
                ),
                center = Offset(w * 0.5f, h * 0.62f),
                radius = w * 0.42f,
            )
        }

        // 8. Weather overlay (Dust storm / Desert Rain)
        if (weatherEnabled) {
            when (weatherMode) {
                WeatherMode.DUST -> drawDustStorm(w, h, animPhase)
                WeatherMode.RAIN -> drawDesertRain(w, h, fastPhase)
                WeatherMode.CLEAR -> Unit
            }
        }

        // 9. Active rock shard particles
        particles.removeAll { now - it.bornAt > 650L }
        for (p in particles) {
            val age = (now - p.bornAt) / 1000f
            val px = p.x + p.vx * age
            val py = p.y + p.vy * age + 280f * age * age
            val alpha = (1f - age / 0.65f).coerceIn(0f, 1f)
            drawCircle(p.color.copy(alpha = alpha), radius = p.size * alpha, center = Offset(px, py))
        }

        // 10. Floating Persian damage/extraction popups
        popupPaint.textSize = (w * 0.036f).coerceIn(24f, 36f)
        for (ev in floatingEvents) {
            val age = ((now - ev.createdAt) / 1400f).coerceIn(0f, 1f)
            val base = blockCenters[ev.blockId] ?: Offset(w * 0.5f, h * 0.52f)
            val py = base.y - 24f - age * 72f
            val alpha = ((1f - age) * 255).toInt().coerceIn(0, 255)
            popupPaint.color = Color(ev.colorHex).toArgb()
            popupPaint.alpha = alpha
            drawContext.canvas.nativeCanvas.drawText(ev.text, base.x, py, popupPaint)
        }
    }
}

private fun computeNightFactor(time: Float): Float {
    // 0.0 & 1.0 = midnight, 0.5 = noon
    val distFromNoon = abs(time - 0.5f) * 2f // 0 noon, 1 midnight
    return ((distFromNoon - 0.45f) / 0.45f).coerceIn(0f, 1f)
}

private fun computeSunsetFactor(time: Float): Float {
    val sunrise = (1f - abs(time - 0.23f) / 0.14f).coerceIn(0f, 1f)
    val sunset = (1f - abs(time - 0.77f) / 0.14f).coerceIn(0f, 1f)
    return maxOf(sunrise, sunset)
}

private fun DrawScope.drawDesertSky(
    w: Float,
    h: Float,
    night: Float,
    sunset: Float,
    stageLevel: Int,
    phase: Float,
) {
    val dayTop = when (stageLevel) {
        3 -> Color(0xFF4F7EA8)
        4 -> Color(0xFF3E8399)
        5 -> Color(0xFF356A94)
        else -> Color(0xFF4B84B5)
    }
    val dayBottom = when (stageLevel) {
        3 -> Color(0xFFE7BA8E)
        4 -> Color(0xFFE4C9A1)
        else -> Color(0xFFF0CF9B)
    }
    val sunsetTop = Color(0xFF5D466F)
    val sunsetBottom = Color(0xFFE98A46)
    val nightTop = Color(0xFF0A1020)
    val nightBottom = Color(0xFF1E2940)

    var top = lerp(dayTop, sunsetTop, sunset)
    var bottom = lerp(dayBottom, sunsetBottom, sunset)
    top = lerp(top, nightTop, night)
    bottom = lerp(bottom, nightBottom, night)

    drawRect(
        brush = Brush.verticalGradient(listOf(top, bottom), endY = h * 0.46f),
        size = Size(w, h * 0.48f),
    )

    // Sun or Moon
    val celestialX = w * (0.14f + phase * 0.03f)
    val celestialY = h * (0.13f + sunset * 0.08f)
    if (night < 0.65f) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFF4C7), Color(0xFFF7B943).copy(alpha = 0.25f), Color.Transparent),
                center = Offset(celestialX, celestialY),
                radius = 74f,
            ),
            center = Offset(celestialX, celestialY),
            radius = 74f,
        )
        drawCircle(Color(0xFFFFF0B8), radius = 20f, center = Offset(celestialX, celestialY))
    } else {
        drawCircle(Color(0xFFE6ECF5), radius = 16f, center = Offset(w * 0.82f, h * 0.12f))
        // Stars
        val starCoords = listOf(0.12f to 0.07f, 0.28f to 0.11f, 0.45f to 0.05f, 0.63f to 0.09f, 0.72f to 0.04f, 0.90f to 0.14f)
        for ((sx, sy) in starCoords) {
            drawCircle(Color.White.copy(alpha = night * 0.75f), radius = 2.2f, center = Offset(w * sx, h * sy))
        }
    }
}

private fun DrawScope.drawIranianMountains(w: Float, h: Float, night: Float, stageLevel: Int) {
    val farColor = lerp(
        if (stageLevel >= 3) Color(0xFFB46F4B) else Color(0xFFC2956A),
        Color(0xFF202A3A),
        night * 0.82f,
    )
    val nearColor = lerp(
        if (stageLevel >= 3) Color(0xFF935032) else Color(0xFFA0734A),
        Color(0xFF19202D),
        night * 0.82f,
    )

    val far = Path().apply {
        moveTo(0f, h * 0.36f)
        lineTo(w * 0.14f, h * 0.20f)
        lineTo(w * 0.30f, h * 0.26f)
        lineTo(w * 0.48f, h * 0.15f)
        lineTo(w * 0.68f, h * 0.24f)
        lineTo(w * 0.84f, h * 0.18f)
        lineTo(w, h * 0.29f)
        lineTo(w, h * 0.48f)
        lineTo(0f, h * 0.48f)
        close()
    }
    drawPath(far, farColor)

    val near = Path().apply {
        moveTo(0f, h * 0.40f)
        lineTo(w * 0.18f, h * 0.29f)
        lineTo(w * 0.38f, h * 0.33f)
        lineTo(w * 0.56f, h * 0.25f)
        lineTo(w * 0.78f, h * 0.31f)
        lineTo(w, h * 0.26f)
        lineTo(w, h * 0.52f)
        lineTo(0f, h * 0.52f)
        close()
    }
    drawPath(near, nearColor)
}

private fun DrawScope.drawQuarryFloorAndRoads(
    w: Float,
    h: Float,
    pitBaseY: Float,
    night: Float,
    stageLevel: Int,
) {
    val soilTop = lerp(if (stageLevel >= 3) Color(0xFF7D482E) else Color(0xFF8C6B4B), Color(0xFF1D222B), night * 0.78f)
    val soilBot = lerp(Color(0xFF423125), Color(0xFF0E1218), night * 0.78f)
    drawRect(
        brush = Brush.verticalGradient(listOf(soilTop, soilBot), startY = h * 0.34f, endY = h),
        topLeft = Offset(0f, h * 0.34f),
        size = Size(w, h * 0.66f),
    )

    // Stepped bench contour rings
    val terraceColor = lerp(Color(0xFFA6815A), Color(0xFF28303D), night * 0.8f)
    drawOval(
        color = terraceColor.copy(alpha = 0.32f),
        topLeft = Offset(w * 0.08f, pitBaseY - h * 0.05f),
        size = Size(w * 0.84f, h * 0.50f),
    )
    drawOval(
        color = Color(0xFF2E2219).copy(alpha = 0.35f),
        topLeft = Offset(w * 0.16f, pitBaseY + h * 0.02f),
        size = Size(w * 0.68f, h * 0.42f),
    )

    // Winding dirt haul road from quarry pit to crusher
    val road = Path().apply {
        moveTo(w * 0.18f, h * 0.38f)
        cubicTo(w * 0.06f, h * 0.56f, w * 0.14f, h * 0.74f, w * 0.34f, h * 0.78f)
        cubicTo(w * 0.58f, h * 0.83f, w * 0.80f, h * 0.72f, w * 0.86f, h * 0.52f)
    }
    drawPath(road, color = lerp(Color(0xFFC4A073), Color(0xFF39414E), night * 0.78f), style = Stroke(width = 24f, cap = StrokeCap.Round))
    drawPath(road, color = lerp(Color(0xFF8C6E4C), Color(0xFF262D38), night * 0.78f), style = Stroke(width = 2.5f, cap = StrokeCap.Round))
}

private fun DrawScope.drawMineBuildings(
    w: Float,
    h: Float,
    crusherPos: Offset,
    crusherLevel: Int,
    officeLevel: Int,
    reserveRatio: Float,
    nightAmount: Float,
    fastPhase: Float,
    hasConveyor: Boolean,
    hasCrane: Boolean,
) {
    val wall = lerp(Color(0xFFD9CDB8), Color(0xFF424E5E), nightAmount * 0.68f)
    val accent = Color(0xFFF2A922)
    val steel = lerp(Color(0xFF5C6878), Color(0xFF2A323D), nightAmount * 0.6f)

    // Crusher Plant & Silo (Left Upper Terrace)
    val siloW = 22f + crusherLevel * 3f
    drawRoundRect(
        color = steel,
        topLeft = Offset(crusherPos.x - siloW, crusherPos.y - 46f),
        size = Size(siloW, 56f),
        cornerRadius = CornerRadius(6f),
    )
    drawRoundRect(
        color = accent,
        topLeft = Offset(crusherPos.x - siloW - 2f, crusherPos.y - 36f),
        size = Size(siloW + 4f, 8f),
        cornerRadius = CornerRadius(2f),
    )
    // Spinning crusher flywheel
    val gearCenter = Offset(crusherPos.x + 12f, crusherPos.y - 16f)
    rotate(degrees = fastPhase * 360f, pivot = gearCenter) {
        drawCircle(accent, radius = 11f, center = gearCenter, style = Stroke(width = 4f))
        drawLine(steel, gearCenter + Offset(-10f, 0f), gearCenter + Offset(10f, 0f), strokeWidth = 3f)
        drawLine(steel, gearCenter + Offset(0f, -10f), gearCenter + Offset(0f, 10f), strokeWidth = 3f)
    }

    // Conveyor belt connecting crusher to pit
    val beltColor = if (hasConveyor) Color(0xFF22B8A6) else steel
    val beltStart = Offset(crusherPos.x + 18f, crusherPos.y - 4f)
    val beltEnd = Offset(w * 0.42f, h * 0.45f)
    drawLine(beltColor, beltStart, beltEnd, strokeWidth = if (hasConveyor) 9f else 6f, cap = StrokeCap.Round)
    for (i in 0..3) {
        val t = ((i * 0.25f + fastPhase) % 1f)
        val dot = Offset(beltStart.x + (beltEnd.x - beltStart.x) * t, beltStart.y + (beltEnd.y - beltStart.y) * t)
        drawCircle(Color(0xFFF5B335), radius = 4f, center = dot)
    }

    // Site Office Building (Right Upper Terrace)
    val offX = w * 0.72f
    val offY = h * 0.30f
    val offH = 26f + officeLevel * 4f
    drawRoundRect(wall, Offset(offX, offY), Size(54f, offH), CornerRadius(4f))
    drawRect(Color(0xFF2B6777), Offset(offX - 3f, offY - 6f), Size(60f, 9f))
    val winColor = if (nightAmount > 0.3f) Color(0xFFFFD86B) else Color(0xFF4CA8FF)
    for (i in 0..2) {
        drawRect(winColor, Offset(offX + 8f + i * 14f, offY + 8f), Size(9f, 9f))
    }

    // Warehouse ore stockpile mound (grows dynamically with reserve!)
    val pileX = w * 0.62f
    val pileY = h * 0.37f
    val pileScale = 0.55f + reserveRatio.coerceIn(0f, 1f) * 0.65f
    val pilePath = Path().apply {
        moveTo(pileX - 36f * pileScale, pileY)
        lineTo(pileX, pileY - 28f * pileScale)
        lineTo(pileX + 36f * pileScale, pileY)
        close()
    }
    drawPath(pilePath, lerp(Color(0xFFB38B59), Color(0xFF3E352B), nightAmount * 0.7f))

    // Repair Garage Bay (Far right)
    val garX = w * 0.87f
    val garY = h * 0.35f
    drawRoundRect(steel, Offset(garX, garY), Size(38f, 26f), CornerRadius(3f))
    drawRect(accent, Offset(garX + 5f, garY + 10f), Size(28f, 16f))

    // Optional Tower Crane
    if (hasCrane) {
        val cx = w * 0.34f
        val cy = h * 0.31f
        drawLine(accent, Offset(cx, cy + 32f), Offset(cx, cy - 36f), strokeWidth = 5f)
        val swing = sin(fastPhase * 2f * PI.toFloat()) * 16f
        drawLine(accent, Offset(cx - 24f, cy - 32f), Offset(cx + 42f, cy - 32f), strokeWidth = 4f)
        drawLine(Color.LightGray, Offset(cx + 30f + swing * 0.4f, cy - 32f), Offset(cx + 30f + swing * 0.4f, cy - 8f), strokeWidth = 2f)
    }
}

private fun DrawScope.drawIsometricOreBlock(
    center: Offset,
    tileW: Float,
    tileH: Float,
    depth: Float,
    block: QuarryBlockEntity,
    isSelected: Boolean,
    nightAmount: Float,
) {
    val ore = OreType.valueOf(block.oreName)
    val baseTop = if (block.isUnlocked) ore.color else Color(0xFF6B5C4B)
    val topColor = lerp(baseTop, Color(0xFF1F2733), nightAmount * 0.42f)
    val leftColor = lerp(topColor, Color.Black, 0.28f)
    val rightColor = lerp(topColor, Color.Black, 0.42f)

    // Top diamond
    val topPath = Path().apply {
        moveTo(center.x, center.y - tileH * 0.5f)
        lineTo(center.x + tileW, center.y)
        lineTo(center.x, center.y + tileH * 0.5f)
        lineTo(center.x - tileW, center.y)
        close()
    }
    // Left face
    val leftPath = Path().apply {
        moveTo(center.x - tileW, center.y)
        lineTo(center.x, center.y + tileH * 0.5f)
        lineTo(center.x, center.y + tileH * 0.5f + depth)
        lineTo(center.x - tileW, center.y + depth)
        close()
    }
    // Right face
    val rightPath = Path().apply {
        moveTo(center.x, center.y + tileH * 0.5f)
        lineTo(center.x + tileW, center.y)
        lineTo(center.x + tileW, center.y + depth)
        lineTo(center.x, center.y + tileH * 0.5f + depth)
        close()
    }

    drawPath(leftPath, leftColor)
    drawPath(rightPath, rightColor)
    drawPath(topPath, topColor)
    drawPath(
        topPath,
        color = if (isSelected) Color(0xFFFFD86B) else Color.White.copy(alpha = 0.22f),
        style = Stroke(width = if (isSelected) 3.8f else 1.2f),
    )

    if (block.isUnlocked) {
        // Gleaming ore vein crystals on top
        val veinColor = lerp(ore.color, Color.White, 0.45f)
        drawCircle(veinColor, radius = tileW * 0.14f, center = Offset(center.x - tileW * 0.22f, center.y - 2f))
        drawCircle(veinColor.copy(alpha = 0.85f), radius = tileW * 0.10f, center = Offset(center.x + tileW * 0.18f, center.y + 4f))

        // Cracks if damaged
        val hpRatio = (block.currentHp.toFloat() / block.maxHp.toFloat()).coerceIn(0f, 1f)
        if (hpRatio < 0.85f) {
            drawLine(
                Color.Black.copy(alpha = 0.65f),
                Offset(center.x - tileW * 0.3f, center.y - 3f),
                Offset(center.x + tileW * 0.15f, center.y + 5f),
                strokeWidth = 2.2f,
            )
            if (hpRatio < 0.48f) {
                drawLine(
                    Color.Black.copy(alpha = 0.72f),
                    Offset(center.x + tileW * 0.25f, center.y - 5f),
                    Offset(center.x - tileW * 0.1f, center.y + 7f),
                    strokeWidth = 2.4f,
                )
            }
            // Tiny crisp HP bar under selected/damaged block
            val barW = tileW * 1.1f
            drawRoundRect(
                Color.Black.copy(alpha = 0.55f),
                Offset(center.x - barW / 2f, center.y + tileH * 0.6f),
                Size(barW, 5f),
                CornerRadius(3f),
            )
            drawRoundRect(
                Color(0xFFF2A922),
                Offset(center.x - barW / 2f, center.y + tileH * 0.6f),
                Size(barW * hpRatio, 5f),
                CornerRadius(3f),
            )
        }
    } else {
        // Locked overburden X pattern
        drawLine(Color(0xFFB8A389).copy(alpha = 0.6f), Offset(center.x - 10f, center.y - 5f), Offset(center.x + 10f, center.y + 5f), strokeWidth = 2.5f)
        drawLine(Color(0xFFB8A389).copy(alpha = 0.6f), Offset(center.x + 10f, center.y - 5f), Offset(center.x - 10f, center.y + 5f), strokeWidth = 2.5f)
    }
}

private fun DrawScope.drawAnimatedFleet(
    w: Float,
    h: Float,
    crusherPos: Offset,
    ownedMap: Map<String, Int>,
    animPhase: Float,
    fastPhase: Float,
    nightAmount: Float,
) {
    // 1. Crawler Excavator on left quarry bank with swinging boom & bucket
    if ((ownedMap[MachineType.EXCAVATOR.name] ?: 0) > 0) {
        val exX = w * 0.26f
        val exY = h * 0.58f
        val boomSwing = sin(fastPhase * 2f * PI.toFloat()) * 16f
        // Tracks
        drawRoundRect(Color(0xFF1F242B), Offset(exX - 22f, exY + 8f), Size(44f, 12f), CornerRadius(6f))
        // Body
        drawRoundRect(Color(0xFFF2A922), Offset(exX - 18f, exY - 8f), Size(34f, 18f), CornerRadius(4f))
        drawRect(Color(0xFF283444), Offset(exX - 12f, exY - 14f), Size(14f, 10f))
        // Boom
        val elbow = Offset(exX + 26f, exY - 26f + boomSwing * 0.4f)
        val tip = Offset(exX + 42f + boomSwing * 0.4f, exY - 2f + boomSwing * 0.3f)
        drawLine(Color(0xFFF5B335), Offset(exX + 12f, exY - 2f), elbow, strokeWidth = 7f, cap = StrokeCap.Round)
        drawLine(Color(0xFFD68D0E), elbow, tip, strokeWidth = 5.5f, cap = StrokeCap.Round)
        // Bucket
        drawCircle(Color(0xFF39424E), radius = 7f, center = tip)
    }

    // 2. Hauling Truck / Dump Truck traveling smoothly along the road
    val hasDump = (ownedMap[MachineType.DUMP_TRUCK.name] ?: 0) > 0
    val hasTruck = (ownedMap[MachineType.CARGO_TRUCK.name] ?: 0) > 0
    if (hasDump || hasTruck) {
        val t = animPhase
        val truckX = w * (0.20f + 0.58f * sin(t * PI.toFloat()))
        val truckY = h * (0.76f - 0.10f * sin(t * 2f * PI.toFloat()))
        drawRoundRect(
            color = if (hasDump) Color(0xFFFFB703) else Color(0xFFE09F3E),
            topLeft = Offset(truckX - 20f, truckY - 14f),
            size = Size(if (hasDump) 44f else 36f, 18f),
            cornerRadius = CornerRadius(4f),
        )
        // Ore mound inside truck bed
        drawCircle(Color(0xFF8C6B4B), radius = 9f, center = Offset(truckX - 4f, truckY - 14f))
        // Headlight beam at night
        if (nightAmount > 0.35f) {
            drawCircle(Color(0xFFFFE590).copy(alpha = 0.35f), radius = 22f, center = Offset(truckX + 24f, truckY - 4f))
        }
        // Wheels
        drawCircle(Color(0xFF1A1E24), radius = 6.5f, center = Offset(truckX - 10f, truckY + 6f))
        drawCircle(Color(0xFF1A1E24), radius = 6.5f, center = Offset(truckX + 12f, truckY + 6f))
    }

    // 3. Drill Rig on right bench when owned
    if ((ownedMap[MachineType.DRILL_RIG.name] ?: 0) > 0) {
        val dx = w * 0.78f
        val dy = h * 0.57f
        val piston = sin(fastPhase * 6f * PI.toFloat()) * 4f
        drawRoundRect(Color(0xFF21262D), Offset(dx - 16f, dy + 8f), Size(32f, 10f), CornerRadius(5f))
        drawRoundRect(Color(0xFF22B8A6), Offset(dx - 12f, dy - 6f), Size(24f, 14f), CornerRadius(4f))
        drawLine(Color(0xFFF2A922), Offset(dx + 8f, dy - 38f), Offset(dx + 8f, dy + 6f), strokeWidth = 5f)
        drawLine(Color.LightGray, Offset(dx + 8f, dy - 20f + piston), Offset(dx + 8f, dy + 16f + piston), strokeWidth = 3f)
    }

    // 4. Bulldozer / Loader on bottom-left clearing overburden
    if ((ownedMap[MachineType.DOZER.name] ?: 0) > 0 || (ownedMap[MachineType.LOADER.name] ?: 0) > 0) {
        val bx = w * (0.14f + sin(animPhase * 2f * PI.toFloat()) * 0.04f)
        val by = h * 0.69f
        drawRoundRect(Color(0xFF1F242B), Offset(bx - 16f, by + 6f), Size(32f, 10f), CornerRadius(5f))
        drawRoundRect(Color(0xFFF5A623), Offset(bx - 12f, by - 8f), Size(24f, 14f), CornerRadius(3f))
        drawRect(Color(0xFF5A6575), Offset(bx + 12f, by - 4f), Size(7f, 18f))
    }
}

private fun DrawScope.drawDustStorm(w: Float, h: Float, phase: Float) {
    drawRect(Color(0xFFD99A5B).copy(alpha = 0.24f))
    for (i in 0..14) {
        val y = h * ((i * 0.07f + 0.03f) % 1f)
        val x = w * (((phase * 1.4f + i * 0.19f) % 1.2f) - 0.1f)
        drawLine(
            color = Color(0xFFF4D0A4).copy(alpha = 0.30f),
            start = Offset(x, y),
            end = Offset(x + 68f, y + 6f),
            strokeWidth = 3f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawDesertRain(w: Float, h: Float, phase: Float) {
    drawRect(Color(0xFF23374D).copy(alpha = 0.22f))
    for (i in 0..24) {
        val rx = w * ((i * 0.083f + phase * 0.4f) % 1f)
        val ry = h * ((phase * 1.8f + i * 0.13f) % 1f)
        drawLine(
            color = Color(0xFFA9D6FF).copy(alpha = 0.55f),
            start = Offset(rx, ry),
            end = Offset(rx - 10f, ry + 26f),
            strokeWidth = 2f,
            cap = StrokeCap.Round,
        )
    }
}
