package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.example.ui.theme.WarningRed
import com.example.ui.viewmodel.MineUiState
import com.example.util.PersianFormat

@Composable
fun FinanceScreen(
    state: MineUiState,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val netDaily = state.profile.dailyRevenue - state.profile.dailyExpense

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BasaltBg),
    ) {
        MineSubScreenHeader(
            title = "حساب مالی",
            subtitle = "گزارش درآمد، هزینه‌ها و قراردادهای فعال",
            money = state.profile.money,
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    color = BasaltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, OchreGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("تراز روز ${PersianFormat.integer(state.profile.dayNumber)}", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text("درآمد امروز", style = MaterialTheme.typography.labelSmall, color = WarmSandMuted)
                                Text("+${PersianFormat.compactToman(state.profile.dailyRevenue)}", style = MaterialTheme.typography.titleMedium, color = ProfitGreen, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("هزینه امروز", style = MaterialTheme.typography.labelSmall, color = WarmSandMuted)
                                Text("−${PersianFormat.compactToman(state.profile.dailyExpense)}", style = MaterialTheme.typography.titleMedium, color = WarningRed, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("سود خالص", style = MaterialTheme.typography.labelSmall, color = WarmSandMuted)
                                Text(
                                    text = PersianFormat.compactToman(netDaily),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (netDaily >= 0) OchreGold else WarningRed,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        // Simple visual comparison bar chart
                        val maxVal = maxOf(state.profile.dailyRevenue, state.profile.dailyExpense, 100_000L).toFloat()
                        val revRatio = (state.profile.dailyRevenue / maxVal).coerceIn(0.05f, 1f)
                        val expRatio = (state.profile.dailyExpense / maxVal).coerceIn(0.05f, 1f)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
                        ) {
                            drawRoundRect(
                                color = BasaltSurfaceElevated,
                                topLeft = Offset(0f, 8f),
                                size = Size(size.width, 18f),
                                cornerRadius = CornerRadius(9f),
                            )
                            drawRoundRect(
                                color = ProfitGreen,
                                topLeft = Offset(0f, 8f),
                                size = Size(size.width * revRatio, 18f),
                                cornerRadius = CornerRadius(9f),
                            )
                            drawRoundRect(
                                color = BasaltSurfaceElevated,
                                topLeft = Offset(0f, 38f),
                                size = Size(size.width, 18f),
                                cornerRadius = CornerRadius(9f),
                            )
                            drawRoundRect(
                                color = WarningRed,
                                topLeft = Offset(0f, 38f),
                                size = Size(size.width * expRatio, 18f),
                                cornerRadius = CornerRadius(9f),
                            )
                        }
                        Text(
                            text = "کل درآمد انباشته معدن: ${PersianFormat.compactTomanFull(state.profile.lifetimeRevenue)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmSandMuted,
                        )
                    }
                }
            }

            item {
                val c = state.activeContract
                val prog = (state.profile.activeContractProgress / c.targetTons).toFloat().coerceIn(0f, 1f)
                Surface(
                    color = BasaltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, TurquoiseCopper.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Description, contentDescription = null, tint = TurquoiseCopper)
                            Spacer(Modifier.width(8.dp))
                            Text("قرارداد فعال: ${c.titleFa}", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "پاداش تکمیل: ${PersianFormat.compactTomanFull(c.rewardMoney)} + ${PersianFormat.integer(c.rewardXp)} تجربه",
                            style = MaterialTheme.typography.bodySmall,
                            color = OchreGold,
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { prog },
                            color = TurquoiseCopper,
                            trackColor = BasaltSurfaceElevated,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${PersianFormat.tons(state.profile.activeContractProgress)} از ${PersianFormat.tons(c.targetTons)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmSandMuted,
                        )
                    }
                }
            }

            item {
                Text(
                    text = "دفتر کل تراکنش‌ها",
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            items(state.ledger, key = { it.id }) { entry ->
                Surface(
                    color = BasaltSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BasaltBorder.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (entry.isIncome) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                            contentDescription = null,
                            tint = if (entry.isIncome) ProfitGreen else WarningRed,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.titleFa, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                            Text("روز ${PersianFormat.integer(entry.dayNumber)} • ${entry.categoryFa}", style = MaterialTheme.typography.labelSmall, color = WarmSandMuted)
                        }
                        Text(
                            text = "${if (entry.isIncome) "+" else "−"}${PersianFormat.compactToman(entry.amount)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (entry.isIncome) ProfitGreen else WarningRed,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
