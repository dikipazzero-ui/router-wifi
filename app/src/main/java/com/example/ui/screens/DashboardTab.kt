package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowCircleDown
import androidx.compose.material.icons.filled.ArrowCircleUp
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OntUiState
import com.example.data.OperationMode
import com.example.data.OpticalHealth
import com.example.ui.components.GlassCard
import com.example.ui.components.MrGradientBrush
import com.example.ui.components.StatusDot
import com.example.ui.components.TrafficLineChart
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalMrColors
import java.util.Locale

@Composable
fun DashboardTab(
    uiState: OntUiState,
    onSimulateOptical: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val mrColors = LocalMrColors.current

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Hero Fiber Status Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MrGradientBrush())
                .padding(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.32f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusDot(color = mrColors.emerald)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "PON REGISTERED (O5)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = mrColors.emerald,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Koneksi Fiber Optimal",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "WAN IP: ${uiState.wanIp} (PPPoE)",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "PAKET AKTIF",
                            style = MaterialTheme.typography.labelSmall,
                            color = mrColors.magentaAccent.copy(alpha = 0.85f),
                        )
                        Text(
                            text = uiState.planName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                        )
                        Text(
                            text = "1:1 Symmetrical",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = mrColors.emerald,
                        )
                    }
                }

                // Real-Time Throughput Mini Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ThroughputMiniCard(
                        label = "Download",
                        value = String.format(Locale.US, "%.1f", uiState.downloadMbps),
                        accent = mrColors.emerald,
                        icon = Icons.Filled.ArrowCircleDown,
                        modifier = Modifier.weight(1f),
                    )
                    ThroughputMiniCard(
                        label = "Upload",
                        value = String.format(Locale.US, "%.1f", uiState.uploadMbps),
                        accent = mrColors.magentaAccent,
                        icon = Icons.Filled.ArrowCircleUp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Real-Time Traffic Graph
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Grafik Trafik Real-Time",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                    )
                    Text(
                        text = "Monitoring throughput interface WAN PON",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LegendChip(label = "DL", color = mrColors.emerald)
                    LegendChip(label = "UL", color = mrColors.magentaAccent)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            TrafficLineChart(
                dlPoints = uiState.dlHistory,
                ulPoints = uiState.ulHistory,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(138.dp),
            )
        }

        // Optical Power & Hardware Telemetry 2-Column Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // RX Optical Power Card
            val (rxColor, rxBg, rxLabel, rxRatio) = when (uiState.opticalHealth) {
                OpticalHealth.HEALTHY -> OpticalUiConfig(mrColors.emerald, mrColors.emeraldSurface, "Sinyal Sehat", 0.85f)
                OpticalHealth.WARNING -> OpticalUiConfig(mrColors.amber, mrColors.amberSurface, "Redaman Tinggi", 0.45f)
                OpticalHealth.CRITICAL -> OpticalUiConfig(mrColors.rose, mrColors.roseSurface, "Kritis / LOS", 0.16f)
            }
            val animatedRatio by animateFloatAsState(
                targetValue = rxRatio,
                animationSpec = tween(durationMillis = 450),
                label = "rx_bar_ratio",
            )

            GlassCard(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "RX Optical Power",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = Icons.Filled.MonitorHeart,
                        contentDescription = null,
                        tint = rxColor,
                        modifier = Modifier.size(16.dp),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = String.format(Locale.US, "%.2f", uiState.currentRxPowerDbm),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = rxColor,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "dBm",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = rxBg.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, rxColor.copy(alpha = 0.4f)),
                    ) {
                        Text(
                            text = rxLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = rxColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "TX: +%.2f", uiState.txPowerDbm),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = mrColors.textMuted,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedRatio)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(rxColor),
                    )
                }
            }

            // Temperature & CPU/RAM Card
            GlassCard(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Suhu & Beban ONT",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = Icons.Filled.Thermostat,
                        contentDescription = null,
                        tint = mrColors.amber,
                        modifier = Modifier.size(16.dp),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = String.format(Locale.US, "%.1f", uiState.ontTempCelsius),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "°C",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "CPU Load",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${uiState.cpuLoadPercent}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = mrColors.magentaAccent,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "RAM Usage",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${uiState.ramUsagePercent}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.White,
                    )
                }
            }
        }

        // Simulation Optical Attenuation Tester
        if (uiState.operationMode == OperationMode.SIMULATION) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = mrColors.purplePrimary.copy(alpha = 0.45f),
                contentPadding = PaddingValues(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = mrColors.magentaAccent,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Simulator Redaman Kabel Fiber (dBm)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = mrColors.magentaAccent,
                        )
                    }
                    Text(
                        text = "Uji Indikator",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OpticalSimButton(
                        label = "Normal\n(-18.4)",
                        color = mrColors.emerald,
                        onClick = { onSimulateOptical(-18.42) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sim_optical_normal"),
                    )
                    OpticalSimButton(
                        label = "Warning\n(-25.8)",
                        color = mrColors.amber,
                        onClick = { onSimulateOptical(-25.80) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sim_optical_warning"),
                    )
                    OpticalSimButton(
                        label = "LOS / Kritis\n(-29.5)",
                        color = mrColors.rose,
                        onClick = { onSimulateOptical(-29.50) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sim_optical_critical"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ThroughputMiniCard(
    label: String,
    value: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.Black.copy(alpha = 0.28f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
                Text(
                    text = "LIVE",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    color = accent,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Mbps",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                )
            }
        }
    }
}

@Composable
private fun LegendChip(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StatusDot(color = color)
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}

@Composable
private fun OpticalSimButton(
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                lineHeight = 13.sp,
            )
        }
    }
}

private data class OpticalUiConfig(
    val color: Color,
    val bg: Color,
    val label: String,
    val ratio: Float,
)
