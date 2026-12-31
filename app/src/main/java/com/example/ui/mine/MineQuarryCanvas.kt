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
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.MachineEntity
import com.example.data.local.QuarryBlockEntity
import com.example.data.model.MachineType
import com.example.data.model.OreType
import com.example.data.model.WeatherMode
import com.example.ui.mine.QuarryMachineSprites.drawDetailedDozer
import com.example.ui.mine.QuarryMachineSprites.drawDetailedDrillRig
import com.example.ui.mine.QuarryMachineSprites.drawDetailedDumpTruck
import com.example.ui.mine.QuarryMachineSprites.drawDetailedExcavator
import com.example.ui.viewmodel.FloatingTextEvent
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private data class RockDebris(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val isDust: Boolean,
    val color: Color,
    val bornAt: Long,
)

private data class ShockRing(
    val x: Float,
    val y: Float,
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
    val infinite = rememberInfiniteTransition(label = "quarry_v2")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5800, easing = LinearEasing), RepeatMode.Restart),
        label = "haul_phase",
    )
    val fastPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart),
        label = "machine_phase",
    )
    val breathScale by infinite.animateFloat(
        initialValue = 1.03f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Reverse),
        label = "camera_breath",
    )

    var blockCenters by remember { mutableStateOf<Map<Int, Offset>>(emptyMap()) }
    val debris = remember { mutableStateListOf<RockDebris>() }
    val rings = remember { mutableStateListOf<ShockRing>() }
    val cdText = stringResource(R.string.cd_quarry_canvas)

    val nightAmount = computeNightFactor(timeOfDay)
    val sunsetAmount = computeSunsetFactor(timeOfDay)

    val backdropRes = if (stageLevel >= 3) {
        R.drawable.img_stage_metal_mine_1798397615065
    } else {
        R.drawable.img_stage_quarry_1798397615143
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(backdropRes) else null

    val popupPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(8f, 0f, 3f, Color.Black.toArgb())
        }
    }
    val popupBgPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0xCC10141A).toArgb()
        }
    }
    val ownedMap = remember(machines) { machines.associate { it.typeName to it.ownedCount } }

    Box(modifier = modifier.fillMaxSize()) {
        // LAYER 1: Ultra-detailed generated 3D isometric Iranian quarry diorama with subtle breathing camera!
        AsyncImage(
            model = backdropRes,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = breathScale
                    scaleY = breathScale
                },
        )

        // LAYER 2: Dynamic cinematic Day/Sunset/Night grading veil
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to lerp(
                                lerp(Color(0x331B3654), Color(0x66C45B2A), sunsetAmount),
                                Color(0xCC060C18),
                                nightAmount,
                            ),
                            0.42f to lerp(
                                lerp(Color(0x11000000), Color(0x38D97A34), sunsetAmount),
                                Color(0x990C1426),
                                nightAmount,
                            ),
                            1.0f to lerp(Color(0xB811151B), Color(0xE00A0D13), nightAmount),
                        ),
                    ),
                ),
        )

        // LAYER 3: Interactive 3D-beveled ore pit, articulated machines, smoke, weather & blast FX
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("quarry_canvas")
                .semantics { contentDescription = cdText }
                .pointerInput(blocks, blockCenters) {
                    detectTapGestures { tap ->
                        var nearestId: Int? = null
                        var bestDist = 86f * (density / 2f).coerceAtLeast(1f)
                        for ((id, center) in blockCenters) {
                            val dx = tap.x - center.x
                            val dy = tap.y - center.y
                            val dist = sqrt(dx * dx + dy * dy)
                            if (dist < bestDist) {
                                bestDist = dist
                                nearestId = id
                            }
                        }
                        nearestId?.let { hitId ->
                            val block = blocks.firstOrNull { it.id == hitId }
                            val c = blockCenters[hitId]
                            if (c != null && block != null) {
                                val oreColor = if (block.isUnlocked) OreType.valueOf(block.oreName).color else Color(0xFF9E8A70)
                                val now = System.currentTimeMillis()
                                rings.add(ShockRing(c.x, c.y, oreColor, now))
                                repeat(11) { i ->
                                    val angle = Random.nextFloat() * 2f * PI.toFloat()
                                    val isDust = i >= 6
                                    val spd = if (isDust) 25f + Random.nextFloat() * 60f else 85f + Random.nextFloat() * 145f
                                    debris.add(
                                        RockDebris(
                                            x = c.x,
                                            y = c.y - 6f,
                                            vx = cos(angle) * spd,
                                            vy = sin(angle) * spd - (if (isDust) 35f else 95f),
                                            size = if (isDust) 11f + Random.nextFloat() * 12f else 4f + Random.nextFloat() * 6f,
                                            isDust = isDust,
                                            color = if (isDust) Color(0xFFE0C8A4) else if (i % 2 == 0) oreColor else Color(0xFFE5D5BD),
                                            bornAt = now,
                                        ),
                                    )
                                }
                            }
                            onBlockTap(hitId)
                        }
                    }
                },
        ) {
            val w = size.width
            val h = size.height
            val now = System.currentTimeMillis()

            // Sunbeam / Volumetric god rays during daytime & golden hour
            if (nightAmount < 0.55f) {
                val beamAlpha = (0.14f + sunsetAmount * 0.12f) * (1f - nightAmount)
                val sunOrigin = Offset(w * 0.08f, -h * 0.05f)
                for (i in 0..2) {
                    val beam = Path().apply {
                        moveTo(sunOrigin.x, sunOrigin.y)
                        lineTo(w * (0.28f + i * 0.24f), h * 0.72f)
                        lineTo(w * (0.42f + i * 0.24f), h * 0.72f)
                        close()
                    }
                    drawPath(
                        beam,
                        Brush.verticalGradient(listOf(Color(0xFFFFE5A6).copy(alpha = beamAlpha), Color.Transparent), endY = h * 0.72f),
                    )
                }
            } else {
                // Twinkling desert night stars
                val stars = listOf(0.14f to 0.16f, 0.29f to 0.14f, 0.48f to 0.19f, 0.64f to 0.15f, 0.81f to 0.18f, 0.90f to 0.22f)
                stars.forEachIndexed { idx, (sx, sy) ->
                    val tw = 0.45f + 0.55f * sin(fastPhase * 2f * PI.toFloat() + idx * 1.3f)
                    drawCircle(Color.White.copy(alpha = nightAmount * tw * 0.7f), radius = 2.4f, center = Offset(w * sx, h * sy))
                }
            }

            // Rising industrial crusher smoke plumes drifting across the mountain ridge
            val smokeX = w * (if (stageLevel >= 3) 0.72f else 0.64f)
            val smokeY = h * 0.31f
            for (i in 0..3) {
                val sp = ((animPhase * 1.4f + i * 0.25f) % 1f)
                drawCircle(
                    color = Color(0xFFEBE4D8).copy(alpha = (1f - sp) * 0.22f),
                    radius = 12f + sp * 34f,
                    center = Offset(smokeX + sp * 46f, smokeY - sp * 58f),
                )
            }

            // Soft recessed excavation terrace cradle (grounds the interactive 3D ore grid into the diorama!)
            val pitCenter = Offset(w * 0.50f, h * 0.54f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1A140F).copy(alpha = 0.62f), Color(0xFF211A14).copy(alpha = 0.32f), Color.Transparent),
                    center = pitCenter,
                    radius = w * 0.48f,
                ),
                topLeft = Offset(w * 0.04f, h * 0.36f),
                size = Size(w * 0.92f, h * 0.36f),
            )

            // Interactive 4x4 3D beveled crystalline mineral blocks
            val isoStartY = h * 0.42f
            val tileW = (w * 0.148f).coerceIn(52f, 118f)
            val tileH = tileW * 0.54f
            val centers = HashMap<Int, Offset>(blocks.size)

            val sortedBlocks = blocks.sortedWith(compareBy({ it.row }, { it.col }))
            for (block in sortedBlocks) {
                val sx = pitCenter.x + (block.col - block.row) * (tileW * 0.58f)
                val sy = isoStartY + (block.col + block.row) * (tileH * 0.64f) + (block.benchLevel - 1) * 7f
                val depth = (22f + (block.benchLevel - 1) * 7f).coerceAtMost(42f)
                centers[block.id] = Offset(sx, sy + depth * 0.25f)

                val shake = if (block.id == lastHitBlockId && (now - lastHitTimestamp) < 170L) {
                    sin((now - lastHitTimestamp) * 0.09).toFloat() * 6f
                } else 0f

                // Camera perspective: distant benches are smaller, foreground benches feel closer.
                // This adds stronger depth to the isometric quarry without requiring a heavy 3D engine.
                val perspectiveScale = (0.78f + ((block.row + block.col).toFloat() / 6f) * 0.30f)
                    .coerceIn(0.78f, 1.08f)
                val perspectiveY = sy + (perspectiveScale - 1f) * 18f

                drawRichBeveledOreBlock(
                    center = Offset(sx + shake, perspectiveY),
                    tileW = tileW * 0.54f * perspectiveScale,
                    tileH = tileH * 0.56f * perspectiveScale,
                    depth = depth * perspectiveScale,
                    block = block,
                    isSelected = block.id == selectedBlockId,
                    fastPhase = fastPhase,
                    nightAmount = nightAmount,
                )
            }
            blockCenters = centers

            // Animated articulated 3D-shaded heavy machinery fleet!
            val machineScale = (w / 1080f).coerceIn(0.82f, 1.28f)
            if ((ownedMap[MachineType.EXCAVATOR.name] ?: 0) > 0) {
                drawDetailedExcavator(
                    origin = Offset(w * 0.18f, h * 0.57f),
                    fastPhase = fastPhase,
                    nightAmount = nightAmount,
                    scale = machineScale,
                )
            }
            if ((ownedMap[MachineType.DRILL_RIG.name] ?: 0) > 0) {
                drawDetailedDrillRig(
                    origin = Offset(w * 0.84f, h * 0.55f),
                    fastPhase = fastPhase,
                    scale = machineScale,
                )
            }
            if ((ownedMap[MachineType.DOZER.name] ?: 0) > 0 || (ownedMap[MachineType.LOADER.name] ?: 0) > 0) {
                drawDetailedDozer(
                    origin = Offset(w * 0.16f, h * 0.68f),
                    animPhase = animPhase,
                    scale = machineScale * 0.92f,
                )
            }
            val hasDump = (ownedMap[MachineType.DUMP_TRUCK.name] ?: 0) > 0
            val hasTruck = (ownedMap[MachineType.CARGO_TRUCK.name] ?: 0) > 0
            if (hasDump || hasTruck) {
                val pingPong = sin(animPhase * 2f * PI.toFloat())
                val facingRight = cos(animPhase * 2f * PI.toFloat()) >= 0f
                val truckX = w * (0.50f + pingPong * 0.34f)
                val truckY = h * (0.695f + abs(pingPong) * 0.015f)
                drawDetailedDumpTruck(
                    center = Offset(truckX, truckY),
                    facingRight = facingRight,
                    isMassiveDump = hasDump,
                    fastPhase = fastPhase,
                    nightAmount = nightAmount,
                    scale = machineScale * 0.96f,
                )
            }

            // Ambient warm floating desert dust motes
            for (i in 0..11) {
                val mx = w * (((animPhase * 0.35f + i * 0.17f) % 1.1f) - 0.05f)
                val my = h * (0.20f + (i * 0.06f) % 0.55f) + sin(fastPhase * 2f * PI.toFloat() + i) * 8f
                drawCircle(Color(0xFFFFE5B4).copy(alpha = 0.24f * (1f - nightAmount * 0.6f)), radius = 2.6f, center = Offset(mx, my))
            }

            // Weather effects
            if (weatherEnabled) {
                when (weatherMode) {
                    WeatherMode.DUST -> drawDustStormOverlay(w, h, animPhase)
                    WeatherMode.RAIN -> drawDesertRainOverlay(w, h, fastPhase)
                    WeatherMode.CLEAR -> Unit
                }
            }

            // Tap impact shockwave rings
            rings.removeAll { now - it.bornAt > 420L }
            for (r in rings) {
                val age = ((now - r.bornAt) / 420f).coerceIn(0f, 1f)
                drawCircle(
                    color = r.color.copy(alpha = (1f - age) * 0.78f),
                    radius = 16f + age * 58f,
                    center = Offset(r.x, r.y),
                    style = Stroke(width = (1f - age) * 6f),
                )
            }

            // Flying rock shards & billowing dust puffs
            debris.removeAll { now - it.bornAt > 780L }
            for (p in debris) {
                val age = (now - p.bornAt) / 1000f
                val px = p.x + p.vx * age
                val py = p.y + p.vy * age + (if (p.isDust) 30f else 310f) * age * age
                val alpha = (1f - age / 0.78f).coerceIn(0f, 1f)
                if (p.isDust) {
                    drawCircle(p.color.copy(alpha = alpha * 0.42f), radius = p.size * (0.7f + age * 1.1f), center = Offset(px, py))
                } else {
                    drawRoundRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(px - p.size / 2f, py - p.size / 2f),
                        size = Size(p.size, p.size * 0.85f),
                        cornerRadius = CornerRadius(2f),
                    )
                }
            }

            // Crisp floating Persian extraction pills
            popupPaint.textSize = (w * 0.036f).coerceIn(24f, 36f)
            for (ev in floatingEvents) {
                val age = ((now - ev.createdAt) / 1400f).coerceIn(0f, 1f)
                val base = blockCenters[ev.blockId] ?: Offset(w * 0.5f, h * 0.52f)
                val py = base.y - 26f - age * 80f
                val alpha = ((1f - age * age) * 255).toInt().coerceIn(0, 255)
                val textW = popupPaint.measureText(ev.text)
                popupBgPaint.alpha = (alpha * 0.78f).toInt()
                drawContext.canvas.nativeCanvas.drawRoundRect(
                    base.x - textW / 2f - 14f,
                    py - popupPaint.textSize - 2f,
                    base.x + textW / 2f + 14f,
                    py + 12f,
                    16f,
                    16f,
                    popupBgPaint,
                )
                popupPaint.color = Color(ev.colorHex).toArgb()
                popupPaint.alpha = alpha
                drawContext.canvas.nativeCanvas.drawText(ev.text, base.x, py, popupPaint)
            }
        }
    }
}

private fun computeNightFactor(time: Float): Float {
    val distFromNoon = abs(time - 0.5f) * 2f
    return ((distFromNoon - 0.45f) / 0.45f).coerceIn(0f, 1f)
}

private fun computeSunsetFactor(time: Float): Float {
    val sunrise = (1f - abs(time - 0.23f) / 0.14f).coerceIn(0f, 1f)
    val sunset = (1f - abs(time - 0.77f) / 0.14f).coerceIn(0f, 1f)
    return maxOf(sunrise, sunset)
}

private fun DrawScope.drawRichBeveledOreBlock(
    center: Offset,
    tileW: Float,
    tileH: Float,
    depth: Float,
    block: QuarryBlockEntity,
    isSelected: Boolean,
    fastPhase: Float,
    nightAmount: Float,
) {
    val ore = OreType.valueOf(block.oreName)
    val rawTop = if (block.isUnlocked) ore.color else Color(0xFF6B5D4D)
    val topBase = lerp(rawTop, Color(0xFF202A37), nightAmount * 0.36f)
    val topLit = lerp(topBase, Color.White, 0.28f)
    val leftBase = lerp(topBase, Color(0xFF1D1712), 0.38f)
    val rightBase = lerp(topBase, Color(0xFF0E0B08), 0.56f)

    // Ground ambient occlusion rim under block
    val shadowPath = Path().apply {
        moveTo(center.x, center.y - tileH * 0.45f + depth + 4f)
        lineTo(center.x + tileW + 3f, center.y + depth + 4f)
        lineTo(center.x, center.y + tileH * 0.55f + depth + 5f)
        lineTo(center.x - tileW - 3f, center.y + depth + 4f)
        close()
    }
    drawPath(shadowPath, Color.Black.copy(alpha = 0.38f))

    // Left rocky stratified face
    val leftPath = Path().apply {
        moveTo(center.x - tileW, center.y)
        lineTo(center.x, center.y + tileH * 0.5f)
        lineTo(center.x, center.y + tileH * 0.5f + depth)
        lineTo(center.x - tileW, center.y + depth)
        close()
    }
    drawPath(leftPath, Brush.verticalGradient(listOf(leftBase, lerp(leftBase, Color.Black, 0.28f)), center.y, center.y + depth))
    // Rock strata lines
    drawLine(Color.White.copy(alpha = 0.08f), Offset(center.x - tileW + 3f, center.y + depth * 0.45f), Offset(center.x - 2f, center.y + tileH * 0.5f + depth * 0.45f), strokeWidth = 1.6f)

    // Right shaded face
    val rightPath = Path().apply {
        moveTo(center.x, center.y + tileH * 0.5f)
        lineTo(center.x + tileW, center.y)
        lineTo(center.x + tileW, center.y + depth)
        lineTo(center.x, center.y + tileH * 0.5f + depth)
        close()
    }
    drawPath(rightPath, Brush.verticalGradient(listOf(rightBase, lerp(rightBase, Color.Black, 0.30f)), center.y, center.y + depth))

    // Glossy beveled top face
    val topPath = Path().apply {
        moveTo(center.x, center.y - tileH * 0.5f)
        lineTo(center.x + tileW, center.y)
        lineTo(center.x, center.y + tileH * 0.5f)
        lineTo(center.x - tileW, center.y)
        close()
    }
    drawPath(
        topPath,
        Brush.linearGradient(
            listOf(topLit, topBase),
            start = Offset(center.x - tileW, center.y - tileH * 0.4f),
            end = Offset(center.x + tileW, center.y + tileH * 0.5f),
        ),
    )

    // Outer edge bevel highlight or glowing selection outline
    drawPath(
        topPath,
        color = if (isSelected) Color(0xFFFFE074) else Color.White.copy(alpha = 0.30f),
        style = Stroke(width = if (isSelected) 3.8f else 1.4f),
    )

    if (block.isUnlocked) {
        // Faceted protruding 3D crystal ore cluster on rich blocks
        val sparkle = 0.55f + 0.45f * sin(fastPhase * 2f * PI.toFloat() + block.id * 0.9f)
        val crystalBase = Offset(center.x - tileW * 0.14f, center.y - 2f)
        val crystal = Path().apply {
            moveTo(crystalBase.x, crystalBase.y - tileH * 0.34f)
            lineTo(crystalBase.x + tileW * 0.22f, crystalBase.y - 1f)
            lineTo(crystalBase.x, crystalBase.y + tileH * 0.14f)
            lineTo(crystalBase.x - tileW * 0.20f, crystalBase.y - 2f)
            close()
        }
        drawPath(crystal, lerp(ore.color, Color.White, 0.45f))
        drawPath(crystal, Color.White.copy(alpha = sparkle * 0.65f), style = Stroke(width = 1.2f))

        // Secondary glowing mineral fleck
        drawCircle(
            lerp(ore.color, Color.White, 0.65f).copy(alpha = sparkle),
            radius = tileW * 0.09f,
            center = Offset(center.x + tileW * 0.22f, center.y + 3f),
        )

        // Fracture cracks & HP gauge when damaged
        val hpRatio = (block.currentHp.toFloat() / block.maxHp.toFloat()).coerceIn(0f, 1f)
        if (hpRatio < 0.88f) {
            drawLine(Color.Black.copy(alpha = 0.72f), Offset(center.x - tileW * 0.32f, center.y - 2f), Offset(center.x + tileW * 0.18f, center.y + 6f), strokeWidth = 2.4f)
            if (hpRatio < 0.52f) {
                drawLine(Color.Black.copy(alpha = 0.80f), Offset(center.x + tileW * 0.24f, center.y - 6f), Offset(center.x - tileW * 0.12f, center.y + 8f), strokeWidth = 2.5f)
            }
            val barW = tileW * 1.18f
            drawRoundRect(Color(0xBB0C1016), Offset(center.x - barW / 2f, center.y + tileH * 0.58f), Size(barW, 6f), CornerRadius(3f))
            drawRoundRect(
                Brush.horizontalGradient(listOf(Color(0xFFFFD45E), Color(0xFFF2A922))),
                Offset(center.x - barW / 2f, center.y + tileH * 0.58f),
                Size(barW * hpRatio, 6f),
                CornerRadius(3f),
            )
        }
    } else {
        // Locked overburden caution stripes
        drawLine(Color(0xFFFFB703).copy(alpha = 0.58f), Offset(center.x - 10f, center.y - 5f), Offset(center.x + 10f, center.y + 5f), strokeWidth = 2.8f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFB703).copy(alpha = 0.58f), Offset(center.x + 10f, center.y - 5f), Offset(center.x - 10f, center.y + 5f), strokeWidth = 2.8f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawDustStormOverlay(w: Float, h: Float, phase: Float) {
    drawRect(
        Brush.verticalGradient(listOf(Color(0xFFD99A5B).copy(alpha = 0.28f), Color(0xFFC27A3A).copy(alpha = 0.18f))),
    )
    for (i in 0..16) {
        val y = h * ((i * 0.065f + 0.02f) % 1f)
        val x = w * (((phase * 1.5f + i * 0.19f) % 1.25f) - 0.1f)
        drawLine(
            color = Color(0xFFF7D6AC).copy(alpha = 0.34f),
            start = Offset(x, y),
            end = Offset(x + 84f, y + 7f),
            strokeWidth = 3.2f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawDesertRainOverlay(w: Float, h: Float, phase: Float) {
    drawRect(Color(0xFF1A2C40).copy(alpha = 0.26f))
    for (i in 0..28) {
        val rx = w * ((i * 0.077f + phase * 0.45f) % 1f)
        val ry = h * ((phase * 1.9f + i * 0.12f) % 1f)
        drawLine(
            color = Color(0xFFA9D8FF).copy(alpha = 0.62f),
            start = Offset(rx, ry),
            end = Offset(rx - 12f, ry + 32f),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round,
        )
    }
}
