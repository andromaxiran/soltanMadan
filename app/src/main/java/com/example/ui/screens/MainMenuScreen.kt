package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ScreenRoute
import com.example.ui.theme.BasaltBg
import com.example.ui.theme.BasaltBorder
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.OchreGold
import com.example.ui.theme.TurquoiseCopper
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSandMuted
import com.example.ui.viewmodel.MineUiState
import com.example.util.PersianFormat

@Composable
fun MainMenuScreen(
    state: MineUiState,
    onPlay: () -> Unit,
    onNavigate: (ScreenRoute) -> Unit,
    onToggleSound: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_main_menu_hero_1798397614508)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BasaltBg),
    ) {
        // Full-bleed golden hour Iranian mine hero art
        AsyncImage(
            model = R.drawable.img_main_menu_hero_1798397614508,
            contentDescription = stringResource(R.string.cd_main_menu_hero),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Cinematic dark gradient veil for razor-sharp Persian legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Black.copy(alpha = 0.50f),
                            0.35f to Color.Transparent,
                            0.60f to BasaltBg.copy(alpha = 0.72f),
                            1.0f to BasaltBg.copy(alpha = 0.96f),
                        )
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: Sound toggle + Day badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = BasaltSurface.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BasaltBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "مرحله فعلی",
                            tint = OchreGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "روز ${PersianFormat.integer(state.profile.dayNumber)} • ${state.activeStage.titleFa}",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmIvory,
                        )
                    }
                }

                Surface(
                    color = BasaltSurface.copy(alpha = 0.78f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, BasaltBorder),
                ) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("menu_sound_button"),
                    ) {
                        Icon(
                            imageVector = if (state.profile.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = stringResource(R.string.cd_sound_toggle),
                            tint = if (state.profile.soundEnabled) OchreGold else WarmSandMuted,
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Brand emblem & title
            Surface(
                color = OchreGold.copy(alpha = 0.16f),
                shape = CircleShape,
                border = BorderStroke(1.5.dp, OchreGold.copy(alpha = 0.7f)),
                modifier = Modifier.size(66.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Landscape,
                        contentDescription = null,
                        tint = OchreGold,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Surface(
                color = TurquoiseCopper.copy(alpha = 0.18f),
                shape = RoundedCornerShape(50.dp),
                border = BorderStroke(1.dp, TurquoiseCopper.copy(alpha = 0.55f)),
            ) {
                Text(
                    text = "شبیه‌ساز استخراج و مدیریت معدن",
                    style = MaterialTheme.typography.labelMedium,
                    color = TurquoiseCopper,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "معدنکار",
                style = MaterialTheme.typography.displayLarge,
                color = WarmIvory,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )

            Text(
                text = "از یک معدن کوچک تا بزرگ‌ترین امپراتوری معدنی ایران",
                style = MaterialTheme.typography.bodyMedium,
                color = WarmSandMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )

            Spacer(Modifier.height(18.dp))

            // Saved profile snapshot card
            Surface(
                color = BasaltSurface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, OchreGold.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MenuStatItem(
                        icon = Icons.Filled.AccountBalanceWallet,
                        label = "سرمایه فعلی",
                        value = PersianFormat.compactToman(state.profile.money),
                        tint = OchreGold,
                    )
                    MenuStatItem(
                        icon = Icons.Filled.Landscape,
                        label = "کل استخراج",
                        value = PersianFormat.tons(state.profile.totalExtractedTons),
                        tint = TurquoiseCopper,
                    )
                    MenuStatItem(
                        icon = Icons.Filled.Star,
                        label = "امتیاز تجربه",
                        value = PersianFormat.integer(state.profile.xp),
                        tint = WarmIvory,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Primary Enter Mine CTA
            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OchreGold,
                    contentColor = BasaltBg,
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("start_mine_button"),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (state.profile.totalExtractedTons > 0.5) "ادامه مدیریت معدن" else "شروع بازی",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Spacer(Modifier.height(12.dp))

            // Secondary Quick Action Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MenuQuickTile(
                    icon = Icons.Filled.Map,
                    label = "نقشه معدن",
                    onClick = { onNavigate(ScreenRoute.MAP) },
                    modifier = Modifier.weight(1f).testTag("menu_map_button"),
                )
                MenuQuickTile(
                    icon = Icons.Filled.TaskAlt,
                    label = "مأموریت‌ها",
                    onClick = { onNavigate(ScreenRoute.MISSIONS) },
                    modifier = Modifier.weight(1f).testTag("menu_missions_button"),
                )
                MenuQuickTile(
                    icon = Icons.Filled.Settings,
                    label = "تنظیمات",
                    onClick = { onNavigate(ScreenRoute.SETTINGS) },
                    modifier = Modifier.weight(1f).testTag("menu_settings_button"),
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "ذخیره خودکار فعال • آماده اجرا بدون نیاز به اینترنت",
                style = MaterialTheme.typography.labelSmall,
                color = WarmSandMuted.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun MenuStatItem(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, color = tint, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = WarmSandMuted)
    }
}

@Composable
private fun MenuQuickTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = BasaltSurface.copy(alpha = 0.86f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BasaltBorder),
        modifier = modifier.height(54.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, tint = WarmIvory, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = WarmIvory,
                maxLines = 1,
            )
        }
    }
}
