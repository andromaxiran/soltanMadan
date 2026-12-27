package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ExplorationSiteEntity
import com.example.data.model.ExplorationCatalog
import com.example.data.model.ExplorationStep
import com.example.data.model.ExplorationZoneSpec
import com.example.ui.components.MineSubScreenHeader
import com.example.ui.mine.QuarryMachineSprites.drawDetailedDozer
import com.example.ui.mine.QuarryMachineSprites.drawDetailedDrillRig
import com.example.ui.theme.BasaltBg
import com.example.ui.theme.BasaltBorder
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.BasaltSurfaceElevated
import com.example.ui.theme.FuelAmber
import com.example.ui.theme.OchreGold
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.TurquoiseCopper
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSandMuted
import com.example.ui.viewmodel.MineUiState
import com.example.util.PersianFormat
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun ExplorationScreen(
    state: MineUiState,
    onPerformStep: (String, ExplorationStep) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var selectedZoneId by remember { mutableStateOf(ExplorationCatalog.zones.first().id) }
    val selectedZone = ExplorationCatalog.zoneFor(selectedZoneId)
    val siteState = state.explorationSites.firstOrNull { it.zoneId == selectedZone.id }
        ?: ExplorationSiteEntity(zoneId = selectedZone.id)
    val zoneUnlocked = state.profile.stageLevel >= selectedZone.minStage

    val totalDiscovered = state.explorationSites.count { it.assayDone }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BasaltBg),
    ) {
        MineSubScreenHeader(
            title = "اکتشاف و عملیات صحرایی",
            subtitle = "راهسازی، ترانشه‌برداری، حفاری • ${PersianFormat.integer(totalDiscovered)} از ۵ ذخیره کشف شده",
            money = state.profile.money,
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Horizontal zone selector
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ExplorationCatalog.zones.forEach { zone ->
                        val zSite = state.explorationSites.firstOrNull { it.zoneId == zone.id }
                        val zUnlocked = state.profile.stageLevel >= zone.minStage
                        FilterChip(
                            selected = zone.id == selectedZone.id,
                            onClick = { selectedZoneId = zone.id },
                            label = {
                                Text(
                                    text = if (zSite?.assayDone == true) "${zone.oreType.titleFa} ✓" else zone.oreType.titleFa,
                                    maxLines = 1,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = when {
                                        zSite?.assayDone == true -> Icons.Filled.CheckCircle
                                        !zUnlocked -> Icons.Filled.Lock
                                        else -> Icons.Filled.Explore
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = zone.oreType.color.copy(alpha = 0.90f),
                                selectedLabelColor = BasaltBg,
                                selectedLeadingIconColor = BasaltBg,
                            ),
                            modifier = Modifier.testTag("exp_zone_${zone.id}"),
                        )
                    }
                }
            }

            // Live Geological Cross-Section Visualization
            item {
                Surface(
                    color = BasaltSurface,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(listOf(selectedZone.oreType.color.copy(alpha = 0.7f), BasaltBorder, OchreGold.copy(alpha = 0.45f))),
                    ),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        ExplorationCrossSectionCanvas(
                            zone = selectedZone,
                            site = siteState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(198.dp)
                                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
                        )
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(selectedZone.titleFa, style = MaterialTheme.typography.titleLarge, color = WarmIvory)
                                    Text("${selectedZone.regionFa} • کانی هدف: ${selectedZone.oreType.titleFa}", style = MaterialTheme.typography.labelSmall, color = selectedZone.oreType.color)
                                }
                                Surface(
                                    color = BasaltSurfaceElevated,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, OchreGold.copy(alpha = 0.4f)),
                                ) {
                                    Text(
                                        text = "${PersianFormat.integer(siteState.completedStepsCount())} / ۵ مرحله",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = OchreGold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(selectedZone.summaryFa, style = MaterialTheme.typography.bodySmall, color = WarmSandMuted)
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { siteState.completedStepsCount() / 5f },
                                color = if (siteState.assayDone) ProfitGreen else selectedZone.oreType.color,
                                trackColor = BasaltSurfaceElevated,
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (siteState.discoveredGradePercent > 0) {
                                        "عیار تخمینی: ${PersianFormat.percent(siteState.discoveredGradePercent)}"
                                    } else {
                                        "عیار: نامشخص (نیاز به نقشه‌برداری)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TurquoiseCopper,
                                )
                                Text(
                                    text = "مغزه حفاری: ${PersianFormat.integer(siteState.coreSamplesCollected)} نمونه",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmIvory,
                                )
                            }
                        }
                    }
                }
            }

            if (!zoneUnlocked) {
                item {
                    Surface(
                        color = BasaltSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, FuelAmber.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = FuelAmber)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "برای شروع عملیات اکتشاف در «${selectedZone.titleFa}»، ابتدا در نقشه معدن به مرحله ${PersianFormat.integer(selectedZone.minStage)} ارتقا یابید.",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmIvory,
                            )
                        }
                    }
                }
            }

            // 5 Sequential Field Exploration Operations
            items(ExplorationStep.entries, key = { it.name }) { step ->
                val done = when (step) {
                    ExplorationStep.GEOLOGY -> siteState.geologyDone
                    ExplorationStep.ROAD_BUILDING -> siteState.roadDone
                    ExplorationStep.TRENCHING -> siteState.trenchDone
                    ExplorationStep.DRILLING -> siteState.drillingDone
                    ExplorationStep.ASSAY_RESERVE -> siteState.assayDone
                }
                val prereqMet = when (step) {
                    ExplorationStep.GEOLOGY -> true
                    ExplorationStep.ROAD_BUILDING -> siteState.geologyDone
                    ExplorationStep.TRENCHING -> siteState.roadDone
                    ExplorationStep.DRILLING -> siteState.trenchDone
                    ExplorationStep.ASSAY_RESERVE -> siteState.drillingDone
                }
                val cost = ExplorationCatalog.stepCost(selectedZone, step)
                val isActionable = zoneUnlocked && prereqMet && !done

                ExplorationStepCard(
                    zone = selectedZone,
                    step = step,
                    cost = cost,
                    done = done,
                    isActionable = isActionable,
                    prereqMet = prereqMet,
                    onExecute = { onPerformStep(selectedZone.id, step) },
                )
            }
        }
    }
}

@Composable
private fun ExplorationStepCard(
    zone: ExplorationZoneSpec,
    step: ExplorationStep,
    cost: Long,
    done: Boolean,
    isActionable: Boolean,
    prereqMet: Boolean,
    onExecute: () -> Unit,
) {
    val icon: ImageVector = when (step) {
        ExplorationStep.GEOLOGY -> Icons.Filled.Explore
        ExplorationStep.ROAD_BUILDING -> Icons.Filled.AltRoute
        ExplorationStep.TRENCHING -> Icons.Filled.Terrain
        ExplorationStep.DRILLING -> Icons.Filled.VerticalAlignBottom
        ExplorationStep.ASSAY_RESERVE -> Icons.Filled.Analytics
    }
    val accent = when {
        done -> ProfitGreen
        isActionable -> OchreGold
        else -> WarmSandMuted
    }

    Surface(
        color = BasaltSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (isActionable) OchreGold.copy(alpha = 0.7f) else if (done) ProfitGreen.copy(alpha = 0.45f) else BasaltBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(if (done) Icons.Filled.CheckCircle else icon, contentDescription = step.titleFa, tint = accent, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("${PersianFormat.integer(step.orderIndex + 1)}. ${step.titleFa}", style = MaterialTheme.typography.titleMedium, color = WarmIvory, fontWeight = FontWeight.Bold)
                    Text(step.descriptionFa, style = MaterialTheme.typography.bodySmall, color = WarmSandMuted)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocalGasStation, contentDescription = null, tint = FuelAmber, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${PersianFormat.integer(step.fuelCost.toInt())} لیتر سوخت", style = MaterialTheme.typography.labelSmall, color = WarmSandMuted)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = OchreGold, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("+${PersianFormat.integer(step.rewardXp)} XP", style = MaterialTheme.typography.labelSmall, color = OchreGold)
                }
                if (step == ExplorationStep.ASSAY_RESERVE) {
                    Text("جایزه: +${PersianFormat.compactToman(zone.discoveryBonusMoney)}", style = MaterialTheme.typography.labelSmall, color = ProfitGreen, fontWeight = FontWeight.Bold)
                } else if (step.sampleOreFactor > 0.0) {
                    val sample = (zone.reserveTons * step.sampleOreFactor * 0.45).coerceAtLeast(2.0)
                    Text("+${PersianFormat.tons(sample)} نمونه", style = MaterialTheme.typography.labelSmall, color = TurquoiseCopper)
                }
            }
            Spacer(Modifier.height(10.dp))
            if (done) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ProfitGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("تکمیل و ثبت شده در گزارش اکتشاف", style = MaterialTheme.typography.labelMedium, color = ProfitGreen)
                }
            } else {
                Button(
                    onClick = onExecute,
                    enabled = isActionable,
                    colors = ButtonDefaults.buttonColors(containerColor = OchreGold, contentColor = BasaltBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("exp_btn_${zone.id}_${step.name.lowercase()}"),
                ) {
                    Icon(if (prereqMet) Icons.Filled.Engineering else Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (prereqMet) {
                            "اجرای ${step.shortTitleFa} (${PersianFormat.compactTomanFull(cost)})"
                        } else {
                            "ابتدا مرحله قبل را تکمیل کنید"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExplorationCrossSectionCanvas(
    zone: ExplorationZoneSpec,
    site: ExplorationSiteEntity,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "exp_canvas")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "exp_phase",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val surfaceY = h * 0.44f

        // Warm Iranian desert sky
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF284D6E), Color(0xFFDDA16B)), endY = surfaceY),
            size = Size(w, surfaceY),
        )
        // Sun halo
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFF1BA), Color.Transparent), Offset(w * 0.14f, h * 0.16f), 58f),
            center = Offset(w * 0.14f, h * 0.16f),
            radius = 58f,
        )

        // Arid mountain ridge
        val ridge = Path().apply {
            moveTo(0f, surfaceY)
            lineTo(w * 0.18f, h * 0.24f)
            lineTo(w * 0.40f, h * 0.30f)
            lineTo(w * 0.62f, h * 0.18f)
            lineTo(w * 0.85f, h * 0.28f)
            lineTo(w, surfaceY)
            close()
        }
        drawPath(ridge, Color(0xFF8E6340))

        // Subsurface stratified rock cross-section
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF9C7650), Color(0xFF6B4E34), Color(0xFF3E3026), Color(0xFF231D1A)), startY = surfaceY, endY = h),
            topLeft = Offset(0f, surfaceY),
            size = Size(w, h - surfaceY),
        )
        // Strata bands
        drawLine(Color(0x44FFFFFF), Offset(0f, h * 0.56f), Offset(w, h * 0.59f), strokeWidth = 2f)
        drawLine(Color(0x33FFFFFF), Offset(0f, h * 0.72f), Offset(w, h * 0.69f), strokeWidth = 2.5f)

        // Deep hidden/revealed mineral ore body!
        val oreAlpha = when {
            site.assayDone -> 0.95f
            site.drillingDone -> 0.78f
            site.trenchDone -> 0.50f
            site.geologyDone -> 0.28f
            else -> 0.12f
        }
        val oreBody = Path().apply {
            moveTo(w * 0.26f, h * 0.76f)
            lineTo(w * 0.48f, h * 0.62f)
            lineTo(w * 0.74f, h * 0.68f)
            lineTo(w * 0.80f, h * 0.86f)
            lineTo(w * 0.44f, h * 0.92f)
            lineTo(w * 0.24f, h * 0.84f)
            close()
        }
        drawPath(oreBody, zone.oreType.color.copy(alpha = oreAlpha))
        if (site.assayDone) {
            val pulse = 0.55f + 0.45f * sin(phase * 2f * PI.toFloat())
            drawPath(oreBody, Color.White.copy(alpha = pulse * 0.75f), style = Stroke(width = 3.2f))
        }

        // Step 1: GEOLOGY survey stakes & laser scan line
        if (site.geologyDone) {
            val flagPositions = listOf(0.22f, 0.50f, 0.78f)
            for (fx in flagPositions) {
                drawLine(Color.White, Offset(w * fx, surfaceY - 22f), Offset(w * fx, surfaceY + 2f), strokeWidth = 2.5f)
                drawRect(Color(0xFF22B8A6), Offset(w * fx, surfaceY - 22f), Size(14f, 9f))
            }
        }

        // Step 2: ROAD_BUILDING dirt access road & dozer
        if (site.roadDone) {
            val road = Path().apply {
                moveTo(0f, surfaceY - 4f)
                cubicTo(w * 0.18f, surfaceY - 10f, w * 0.26f, surfaceY + 8f, w * 0.42f, surfaceY + 2f)
            }
            drawPath(road, Color(0xFFD5B58A), style = Stroke(width = 12f, cap = StrokeCap.Round))
            drawDetailedDozer(Offset(w * 0.20f, surfaceY - 10f), animPhase = phase, scale = 0.56f)
        }

        // Step 3: TRENCHING excavated exploration cut revealing ore edge
        if (site.trenchDone) {
            val trench = Path().apply {
                moveTo(w * 0.36f, surfaceY)
                lineTo(w * 0.42f, h * 0.65f)
                lineTo(w * 0.54f, h * 0.65f)
                lineTo(w * 0.58f, surfaceY)
                close()
            }
            drawPath(trench, Color(0xFF1A1410).copy(alpha = 0.72f))
            drawPath(trench, zone.oreType.color.copy(alpha = 0.55f), style = Stroke(width = 2f))
        }

        // Step 4: DRILLING rotary drill rig & borehole penetrating ore body
        if (site.drillingDone) {
            val drillX = w * 0.68f
            // Vertical cased borehole
            drawLine(Color(0xFFD8E0EC), Offset(drillX, surfaceY), Offset(drillX, h * 0.84f), strokeWidth = 5f)
            drawLine(zone.oreType.color, Offset(drillX, h * 0.66f), Offset(drillX, h * 0.84f), strokeWidth = 4f)
            drawDetailedDrillRig(Offset(drillX - 10f, surfaceY - 10f), fastPhase = phase, scale = 0.72f)
        }
    }
}
