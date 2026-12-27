package com.example.ui.mine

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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-detail 3D-shaded, articulated mining machinery sprites rendered directly on Canvas
 * with ambient occlusion contact shadows, hydraulic cylinders, tinted glass cabs, metallic
 * bevels, exhaust smoke, blinking amber beacons, and moving dust trails.
 */
object QuarryMachineSprites {

    private val YellowHighlight = Color(0xFFFFD45E)
    private val YellowBody = Color(0xFFF2A922)
    private val YellowShadow = Color(0xFFB56E06)
    private val Gunmetal = Color(0xFF2B323C)
    private val GunmetalDark = Color(0xFF171B21)
    private val SteelHighlight = Color(0xFFD5DCE6)
    private val GlassTint = Color(0xFF4B91B5)
    private val GlassHighlight = Color(0xFFA7E4FF)

    fun DrawScope.drawDetailedExcavator(
        origin: Offset,
        fastPhase: Float,
        nightAmount: Float,
        scale: Float = 1f,
    ) {
        val s = scale
        val swing = sin(fastPhase * 2f * PI.toFloat())
        val boomLift = swing * 12f * s
        val bucketCurl = cos(fastPhase * 2f * PI.toFloat()) * 14f * s

        // Contact AO shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.48f),
            topLeft = Offset(origin.x - 42f * s, origin.y + 14f * s),
            size = Size(92f * s, 22f * s),
        )

        // Crawler undercarriage tracks
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Gunmetal, GunmetalDark), origin.y + 6f * s, origin.y + 24f * s),
            topLeft = Offset(origin.x - 32f * s, origin.y + 7f * s),
            size = Size(64f * s, 17f * s),
            cornerRadius = CornerRadius(9f * s),
        )
        // Track tread highlight strip & rollers
        for (i in 0..4) {
            val rx = origin.x - 22f * s + i * 11f * s
            drawCircle(Color(0xFF566170), radius = 3.8f * s, center = Offset(rx, origin.y + 15.5f * s))
            drawCircle(Color(0xFF1F252E), radius = 1.8f * s, center = Offset(rx, origin.y + 15.5f * s))
        }
        // Track top rim bevel
        drawLine(
            Color(0xFF7D8A9B).copy(alpha = 0.6f),
            Offset(origin.x - 25f * s, origin.y + 8.5f * s),
            Offset(origin.x + 25f * s, origin.y + 8.5f * s),
            strokeWidth = 1.5f * s,
        )

        // Turret ring
        drawRect(GunmetalDark, Offset(origin.x - 16f * s, origin.y + 3f * s), Size(32f * s, 5f * s))

        // Counterweight + Engine Housing
        val bodyRect = Offset(origin.x - 30f * s, origin.y - 16f * s)
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(YellowHighlight, YellowBody, YellowShadow),
                startY = bodyRect.y,
                endY = bodyRect.y + 22f * s,
            ),
            topLeft = bodyRect,
            size = Size(48f * s, 21f * s),
            cornerRadius = CornerRadius(5f * s),
        )
        // Dark counterweight rear bumper
        drawRoundRect(
            color = Gunmetal,
            topLeft = Offset(origin.x - 31f * s, origin.y - 6f * s),
            size = Size(12f * s, 11f * s),
            cornerRadius = CornerRadius(3f * s),
        )
        // Engine louver vents
        for (i in 0..2) {
            drawLine(
                GunmetalDark.copy(alpha = 0.7f),
                Offset(origin.x - 20f * s, origin.y - 10f * s + i * 4f * s),
                Offset(origin.x - 8f * s, origin.y - 10f * s + i * 4f * s),
                strokeWidth = 1.8f * s,
            )
        }

        // Glass operator cab
        val cabPath = Path().apply {
            moveTo(origin.x - 2f * s, origin.y - 16f * s)
            lineTo(origin.x + 15f * s, origin.y - 16f * s)
            lineTo(origin.x + 18f * s, origin.y - 30f * s)
            lineTo(origin.x - 2f * s, origin.y - 30f * s)
            close()
        }
        drawPath(cabPath, GunmetalDark)
        drawPath(
            Path().apply {
                moveTo(origin.x + 1f * s, origin.y - 18f * s)
                lineTo(origin.x + 13.5f * s, origin.y - 18f * s)
                lineTo(origin.x + 15.5f * s, origin.y - 27.5f * s)
                lineTo(origin.x + 1f * s, origin.y - 27.5f * s)
                close()
            },
            Brush.linearGradient(listOf(GlassHighlight, GlassTint), Offset(origin.x, origin.y - 28f * s), Offset(origin.x + 15f * s, origin.y - 18f * s)),
        )
        // Blinking amber roof safety beacon
        val beaconAlpha = 0.45f + 0.55f * ((sin(fastPhase * 12f) + 1f) / 2f)
        drawCircle(Color(0xFFFFB703).copy(alpha = beaconAlpha), radius = 3.2f * s, center = Offset(origin.x + 6f * s, origin.y - 32.5f * s))
        drawCircle(Color(0xFFFF9500).copy(alpha = beaconAlpha * 0.35f), radius = 8.5f * s, center = Offset(origin.x + 6f * s, origin.y - 32.5f * s))

        // Exhaust smoke puff
        val smokePhase = (fastPhase * 1.8f) % 1f
        drawCircle(
            Color(0xFFD5CCBE).copy(alpha = (1f - smokePhase) * 0.42f),
            radius = (4f + smokePhase * 10f) * s,
            center = Offset(origin.x - 24f * s - smokePhase * 18f * s, origin.y - 20f * s - smokePhase * 22f * s),
        )

        // Articulated Boom + Hydraulic cylinder
        val pivot = Offset(origin.x + 13f * s, origin.y - 9f * s)
        val elbow = Offset(origin.x + 42f * s, origin.y - 44f * s + boomLift * 0.55f)
        val wrist = Offset(origin.x + 62f * s + swing * 8f * s, origin.y - 10f * s + boomLift * 0.45f)

        // Main hydraulic piston (silver chrome shaft)
        drawLine(GunmetalDark, pivot + Offset(5f * s, 6f * s), elbow + Offset(-8f * s, 18f * s), strokeWidth = 5f * s, cap = StrokeCap.Round)
        drawLine(SteelHighlight, pivot + Offset(12f * s, -2f * s), elbow + Offset(-8f * s, 18f * s), strokeWidth = 2.6f * s, cap = StrokeCap.Round)

        // Boom outer shadow & golden core
        drawLine(YellowShadow, pivot + Offset(0f, 2f * s), elbow + Offset(0f, 2f * s), strokeWidth = 11.5f * s, cap = StrokeCap.Round)
        drawLine(YellowBody, pivot, elbow, strokeWidth = 9.5f * s, cap = StrokeCap.Round)
        drawLine(YellowHighlight, pivot + Offset(-1f * s, -2f * s), elbow + Offset(-1f * s, -2f * s), strokeWidth = 3.2f * s, cap = StrokeCap.Round)

        // Stick hydraulic cylinder
        drawLine(SteelHighlight, elbow + Offset(-10f * s, -4f * s), wrist + Offset(-6f * s, -14f * s), strokeWidth = 2.4f * s, cap = StrokeCap.Round)

        // Stick arm
        drawLine(YellowShadow, elbow + Offset(0f, 2f * s), wrist + Offset(0f, 2f * s), strokeWidth = 8f * s, cap = StrokeCap.Round)
        drawLine(YellowBody, elbow, wrist, strokeWidth = 6.5f * s, cap = StrokeCap.Round)

        // Pivot joint bolts
        drawCircle(GunmetalDark, radius = 4.2f * s, center = pivot)
        drawCircle(SteelHighlight, radius = 1.8f * s, center = pivot)
        drawCircle(GunmetalDark, radius = 3.8f * s, center = elbow)
        drawCircle(SteelHighlight, radius = 1.6f * s, center = elbow)

        // Toothed Steel Bucket
        val bucketPath = Path().apply {
            moveTo(wrist.x, wrist.y)
            lineTo(wrist.x + 15f * s, wrist.y + 4f * s + bucketCurl * 0.25f)
            lineTo(wrist.x + 11f * s, wrist.y + 18f * s + bucketCurl * 0.25f)
            lineTo(wrist.x - 6f * s, wrist.y + 14f * s)
            close()
        }
        drawPath(bucketPath, Gunmetal)
        drawPath(bucketPath, SteelHighlight.copy(alpha = 0.55f), style = Stroke(width = 1.4f * s))

        // Work light cone at night
        if (nightAmount > 0.30f) {
            val lightPath = Path().apply {
                moveTo(origin.x + 16f * s, origin.y - 22f * s)
                lineTo(origin.x + 92f * s, origin.y - 10f * s)
                lineTo(origin.x + 84f * s, origin.y + 28f * s)
                close()
            }
            drawPath(
                lightPath,
                Brush.horizontalGradient(
                    listOf(Color(0xFFFFE58F).copy(alpha = nightAmount * 0.38f), Color.Transparent),
                    startX = origin.x + 16f * s,
                    endX = origin.x + 92f * s,
                ),
            )
        }
    }

    fun DrawScope.drawDetailedDumpTruck(
        center: Offset,
        facingRight: Boolean,
        isMassiveDump: Boolean,
        fastPhase: Float,
        nightAmount: Float,
        scale: Float = 1f,
    ) {
        val dir = if (facingRight) 1f else -1f
        val s = scale * if (isMassiveDump) 1.18f else 0.96f

        // Ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.45f),
            topLeft = Offset(center.x - 36f * s, center.y + 11f * s),
            size = Size(72f * s, 16f * s),
        )

        // Dust trail behind rear tire
        val dustShift = (fastPhase * 2f) % 1f
        drawCircle(
            Color(0xFFD9BE98).copy(alpha = (1f - dustShift) * 0.38f),
            radius = (5f + dustShift * 12f) * s,
            center = Offset(center.x - dir * (28f + dustShift * 26f) * s, center.y + 12f * s - dustShift * 6f * s),
        )

        // Heaped mineral ore mound in dump bed
        val oreMound = Path().apply {
            moveTo(center.x - dir * 30f * s, center.y - 9f * s)
            lineTo(center.x - dir * 18f * s, center.y - 23f * s)
            lineTo(center.x - dir * 4f * s, center.y - 20f * s)
            lineTo(center.x + dir * 7f * s, center.y - 10f * s)
            close()
        }
        drawPath(oreMound, Brush.verticalGradient(listOf(Color(0xFF9E8366), Color(0xFF5C4735))))
        // Gleaming ore nugget flecks
        drawCircle(Color(0xFF24B5A0), radius = 2.6f * s, center = Offset(center.x - dir * 16f * s, center.y - 16f * s))
        drawCircle(Color(0xFFF7C948), radius = 2.2f * s, center = Offset(center.x - dir * 8f * s, center.y - 14f * s))

        // Heavy sloped dump bed
        val bedPath = Path().apply {
            moveTo(center.x - dir * 34f * s, center.y - 12f * s)
            lineTo(center.x + dir * 12f * s, center.y - 10f * s)
            lineTo(center.x + dir * 8f * s, center.y + 8f * s)
            lineTo(center.x - dir * 28f * s, center.y + 8f * s)
            close()
        }
        drawPath(
            bedPath,
            Brush.verticalGradient(listOf(YellowHighlight, YellowBody, YellowShadow), center.y - 12f * s, center.y + 8f * s),
        )
        // Ribbed bed reinforcements
        for (i in 0..2) {
            val rx = center.x - dir * (22f - i * 10f) * s
            drawLine(YellowShadow, Offset(rx, center.y - 10f * s), Offset(rx, center.y + 7f * s), strokeWidth = 2.2f * s)
        }
        // Bed top visor lip protecting cab
        drawLine(YellowHighlight, Offset(center.x + dir * 6f * s, center.y - 11f * s), Offset(center.x + dir * 24f * s, center.y - 14f * s), strokeWidth = 4f * s, cap = StrokeCap.Round)

        // Cab chassis
        val cabX = if (facingRight) center.x + 8f * s else center.x - 28f * s
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(YellowHighlight, YellowBody), center.y - 10f * s, center.y + 8f * s),
            topLeft = Offset(cabX, center.y - 9f * s),
            size = Size(20f * s, 17f * s),
            cornerRadius = CornerRadius(3f * s),
        )
        // Windshield
        val winX = if (facingRight) cabX + 10f * s else cabX + 2f * s
        drawRoundRect(
            brush = Brush.linearGradient(listOf(GlassHighlight, GlassTint)),
            topLeft = Offset(winX, center.y - 6f * s),
            size = Size(8f * s, 7f * s),
            cornerRadius = CornerRadius(1.5f * s),
        )
        // Front radiator grill
        val grillX = if (facingRight) cabX + 17f * s else cabX
        drawRect(GunmetalDark, Offset(grillX, center.y + 2f * s), Size(3f * s, 6f * s))

        // Massive rubber tires with rotating hub bolts
        val wheelPositions = listOf(center.x - dir * 18f * s, center.x + dir * 17f * s)
        val tireR = if (isMassiveDump) 10.5f * s else 8.8f * s
        for (wx in wheelPositions) {
            val wc = Offset(wx, center.y + 9.5f * s)
            drawCircle(GunmetalDark, radius = tireR, center = wc)
            drawCircle(Color(0xFF3E4652), radius = tireR * 0.72f, center = wc, style = Stroke(width = 1.6f * s))
            drawCircle(YellowBody, radius = tireR * 0.44f, center = wc)
            rotate(degrees = fastPhase * (if (facingRight) 360f else -360f), pivot = wc) {
                drawLine(GunmetalDark, wc + Offset(-tireR * 0.3f, 0f), wc + Offset(tireR * 0.3f, 0f), strokeWidth = 1.5f * s)
                drawLine(GunmetalDark, wc + Offset(0f, -tireR * 0.3f), wc + Offset(0f, tireR * 0.3f), strokeWidth = 1.5f * s)
            }
        }

        // Headlight glow at night / dusk
        if (nightAmount > 0.25f) {
            val hx = center.x + dir * 28f * s
            val beam = Path().apply {
                moveTo(hx, center.y + 2f * s)
                lineTo(hx + dir * 68f * s, center.y - 12f * s)
                lineTo(hx + dir * 68f * s, center.y + 20f * s)
                close()
            }
            drawPath(
                beam,
                Brush.horizontalGradient(
                    if (facingRight) listOf(Color(0xFFFFEA9E).copy(alpha = nightAmount * 0.42f), Color.Transparent)
                    else listOf(Color.Transparent, Color(0xFFFFEA9E).copy(alpha = nightAmount * 0.42f)),
                    startX = if (facingRight) hx else hx - 68f * s,
                    endX = if (facingRight) hx + 68f * s else hx,
                ),
            )
        }
    }

    fun DrawScope.drawDetailedDrillRig(
        origin: Offset,
        fastPhase: Float,
        scale: Float = 1f,
    ) {
        val s = scale
        val hammer = sin(fastPhase * 12f * PI.toFloat()) * 4.5f * s

        drawOval(Color.Black.copy(alpha = 0.45f), Offset(origin.x - 28f * s, origin.y + 10f * s), Size(56f * s, 14f * s))
        drawRoundRect(GunmetalDark, Offset(origin.x - 22f * s, origin.y + 6f * s), Size(44f * s, 12f * s), CornerRadius(6f * s))
        drawRoundRect(
            Brush.verticalGradient(listOf(Color(0xFF47DFCB), Color(0xFF1A8F80))),
            Offset(origin.x - 18f * s, origin.y - 12f * s),
            Size(32f * s, 18f * s),
            CornerRadius(4f * s),
        )
        // Tall steel lattice drill tower
        val mastX = origin.x + 12f * s
        drawLine(YellowBody, Offset(mastX - 5f * s, origin.y + 6f * s), Offset(mastX - 3f * s, origin.y - 52f * s), strokeWidth = 3.2f * s)
        drawLine(YellowBody, Offset(mastX + 5f * s, origin.y + 6f * s), Offset(mastX + 3f * s, origin.y - 52f * s), strokeWidth = 3.2f * s)
        for (i in 0..4) {
            val y = origin.y - 4f * s - i * 11f * s
            drawLine(YellowHighlight, Offset(mastX - 4f * s, y), Offset(mastX + 4f * s, y - 6f * s), strokeWidth = 1.6f * s)
        }
        // Reciprocating drill rod
        drawLine(SteelHighlight, Offset(mastX, origin.y - 36f * s + hammer), Offset(mastX, origin.y + 18f * s + hammer), strokeWidth = 3.4f * s)
        // Drilling dust puff ring
        val p = (fastPhase * 3f) % 1f
        drawCircle(Color(0xFFE3C89C).copy(alpha = (1f - p) * 0.55f), radius = (4f + p * 14f) * s, center = Offset(mastX, origin.y + 18f * s))
    }

    fun DrawScope.drawDetailedDozer(
        origin: Offset,
        animPhase: Float,
        scale: Float = 1f,
    ) {
        val s = scale
        val drift = sin(animPhase * 2f * PI.toFloat()) * 14f * s
        val x = origin.x + drift
        val y = origin.y

        drawOval(Color.Black.copy(alpha = 0.44f), Offset(x - 28f * s, y + 8f * s), Size(64f * s, 14f * s))
        drawRoundRect(GunmetalDark, Offset(x - 20f * s, y + 4f * s), Size(38f * s, 12f * s), CornerRadius(6f * s))
        drawRoundRect(
            Brush.verticalGradient(listOf(YellowHighlight, YellowBody, YellowShadow)),
            Offset(x - 16f * s, y - 12f * s),
            Size(28f * s, 16f * s),
            CornerRadius(4f * s),
        )
        drawRoundRect(
            Brush.linearGradient(listOf(GlassHighlight, GlassTint)),
            Offset(x - 10f * s, y - 22f * s),
            Size(16f * s, 10f * s),
            CornerRadius(2.5f * s),
        )
        // Steel blade arm + curved steel blade
        drawLine(YellowShadow, Offset(x + 10f * s, y + 2f * s), Offset(x + 24f * s, y + 5f * s), strokeWidth = 4f * s)
        val blade = Path().apply {
            moveTo(x + 20f * s, y - 9f * s)
            quadraticTo(x + 31f * s, y + 3f * s, x + 22f * s, y + 16f * s)
            lineTo(x + 18f * s, y + 15f * s)
            quadraticTo(x + 25f * s, y + 3f * s, x + 16f * s, y - 8f * s)
            close()
        }
        drawPath(blade, Brush.verticalGradient(listOf(SteelHighlight, Gunmetal)))
        // Dirt mound pushed in front of blade
        drawCircle(lerp(Color(0xFF8C6B4B), Color(0xFFB38B59), 0.5f), radius = 8f * s, center = Offset(x + 28f * s, y + 12f * s))
    }
}
