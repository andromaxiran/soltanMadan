package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.MineSubScreenHeader
import com.example.ui.theme.BasaltBg
import com.example.ui.theme.BasaltBorder
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.BasaltSurfaceElevated
import com.example.ui.theme.OchreGold
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.TurquoiseCopper
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSandMuted
import com.example.ui.viewmodel.MineUiState
import com.example.util.PersianFormat

@Composable
fun MissionsScreen(
    state: MineUiState,
    onClaimMission: (String) -> Unit,
    onClaimCrate: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val completedCount = state.missions.count { it.isClaimed }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BasaltBg),
    ) {
        MineSubScreenHeader(
            title = "مأموریت‌ها",
            subtitle = "${PersianFormat.integer(completedCount)} از ${PersianFormat.integer(state.missions.size)} تکمیل شده • تجربه: ${PersianFormat.integer(state.profile.xp)}",
            money = state.profile.money,
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                val ready = state.metrics.crateReadyInSec <= 0
                Surface(
                    color = BasaltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (ready) ProfitGreen else BasaltBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.CardGiftcard,
                            contentDescription = null,
                            tint = if (ready) ProfitGreen else OchreGold,
                            modifier = Modifier.size(34.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("صندوق تدارکات شیفت", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                            Text(
                                text = "دریافت پاداش نقدی و سوخت کامل بدون نیاز به تبلیغات",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmSandMuted,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onClaimCrate,
                            enabled = ready,
                            colors = ButtonDefaults.buttonColors(containerColor = ProfitGreen, contentColor = BasaltBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("missions_claim_crate_button"),
                        ) {
                            Text(
                                text = if (ready) "دریافت" else PersianFormat.timer(state.metrics.crateReadyInSec),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }

            items(state.missions, key = { it.id }) { m ->
                val done = m.currentValue >= m.targetValue
                val prog = (m.currentValue / m.targetValue.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                Surface(
                    color = BasaltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        1.dp,
                        when {
                            m.isClaimed -> BasaltBorder.copy(alpha = 0.5f)
                            done -> ProfitGreen.copy(alpha = 0.8f)
                            else -> BasaltBorder
                        }
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (m.isClaimed) Icons.Filled.CheckCircle else Icons.Filled.TaskAlt,
                                contentDescription = null,
                                tint = when {
                                    m.isClaimed -> ProfitGreen
                                    done -> OchreGold
                                    else -> TurquoiseCopper
                                },
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(m.titleFa, style = MaterialTheme.typography.titleMedium, color = WarmIvory, modifier = Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(m.descriptionFa, style = MaterialTheme.typography.bodySmall, color = WarmSandMuted)
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { prog },
                            color = if (done) ProfitGreen else OchreGold,
                            trackColor = BasaltSurfaceElevated,
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = OchreGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${PersianFormat.compactToman(m.rewardMoney)} • +${PersianFormat.integer(m.rewardXp)} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OchreGold,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            if (m.isClaimed) {
                                Text("دریافت شده", style = MaterialTheme.typography.labelMedium, color = ProfitGreen)
                            } else if (done) {
                                Button(
                                    onClick = { onClaimMission(m.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ProfitGreen, contentColor = BasaltBg),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp).testTag("claim_${m.id}"),
                                ) {
                                    Text("دریافت پاداش", style = MaterialTheme.typography.labelMedium)
                                }
                            } else {
                                Text(
                                    text = "${PersianFormat.integer(m.currentValue.toLong())} / ${PersianFormat.integer(m.targetValue.toLong())}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmSandMuted,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
