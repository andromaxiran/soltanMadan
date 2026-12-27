package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.WorkerEntity
import com.example.data.model.WorkerRole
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
fun WorkersScreen(
    state: MineUiState,
    onHire: (WorkerRole) -> Unit,
    onTrain: (WorkerRole) -> Unit,
    onDismiss: (WorkerRole) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BasaltBg),
    ) {
        MineSubScreenHeader(
            title = "مدیریت کارگران",
            subtitle = "${PersianFormat.integer(state.metrics.totalWorkers)} نفر مشغول به کار",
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
                    border = BorderStroke(1.dp, TurquoiseCopper.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Groups, contentDescription = null, tint = TurquoiseCopper, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("وضعیت نیروی انسانی", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                            }
                            Text(
                                text = "روحیه: ${PersianFormat.percent(state.profile.workerMorale)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ProfitGreen,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (state.profile.workerMorale / 100f).coerceIn(0f, 1f) },
                            color = ProfitGreen,
                            trackColor = BasaltSurfaceElevated,
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "تعداد کل: ${PersianFormat.integer(state.metrics.totalWorkers)} نفر",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmSandMuted,
                            )
                            Text(
                                text = "حقوق روزانه: ${PersianFormat.compactTomanFull(state.metrics.dailyWages)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarningRed,
                            )
                        }
                    }
                }
            }

            items(WorkerRole.entries, key = { it.name }) { role ->
                val worker = state.workers.firstOrNull { it.roleName == role.name } ?: WorkerEntity(role.name, 0, 1)
                val hireCost = (role.hireCost * (1.0 + worker.count * 0.28)).toLong()
                val trainCost = (role.hireCost * 1.15 * worker.trainingLevel).toLong()

                Surface(
                    color = BasaltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, BasaltBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(role.titleFa, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                                Text(role.benefitFa, style = MaterialTheme.typography.bodySmall, color = TurquoiseCopper)
                            }
                            Surface(
                                color = BasaltSurfaceElevated,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = "${PersianFormat.integer(worker.count)} نفر • مهارت ${PersianFormat.integer(worker.trainingLevel)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OchreGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "حقوق روزانه هر نفر: ${PersianFormat.compactTomanFull(role.dailyWage)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmSandMuted,
                        )
                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { onHire(role) },
                                colors = ButtonDefaults.buttonColors(containerColor = OchreGold, contentColor = BasaltBg),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.3f).height(48.dp).testTag("hire_${role.name.lowercase()}"),
                            ) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("استخدام (${PersianFormat.compactToman(hireCost)})", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                            if (worker.count > 0) {
                                OutlinedButton(
                                    onClick = { onTrain(role) },
                                    border = BorderStroke(1.dp, TurquoiseCopper),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("train_${role.name.lowercase()}"),
                                ) {
                                    Icon(Icons.Filled.School, contentDescription = "آموزش", tint = TurquoiseCopper, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(PersianFormat.compactToman(trainCost), style = MaterialTheme.typography.labelSmall, color = TurquoiseCopper, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { onDismiss(role) },
                                    border = BorderStroke(1.dp, WarningRed.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp).testTag("dismiss_${role.name.lowercase()}"),
                                ) {
                                    Icon(Icons.Filled.PersonRemove, contentDescription = "مرخص کردن", tint = WarningRed, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
