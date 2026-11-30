package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ConnectedClient
import com.example.data.DeviceFilter
import com.example.data.DeviceType
import com.example.data.OntUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalMrColors
import java.util.Locale

@Composable
fun DevicesTab(
    uiState: OntUiState,
    onFilterChange: (DeviceFilter) -> Unit,
    onRefreshClients: () -> Unit,
    onRequestLimitBandwidth: (ConnectedClient) -> Unit,
    onRequestToggleBlock: (ConnectedClient) -> Unit,
    modifier: Modifier = Modifier,
) {
    val mrColors = LocalMrColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "scan_spin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "scan_spin_angle",
    )

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Perangkat Terhubung",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = mrColors.magentaAccent, fontWeight = FontWeight.Bold)) {
                                    append("${uiState.activeClientCount} aktif")
                                }
                                append(" • ")
                                withStyle(SpanStyle(color = mrColors.rose, fontWeight = FontWeight.Bold)) {
                                    append("${uiState.blockedClientCount} diblokir")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.06f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onRefreshClients)
                            .testTag("scan_clients_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = stringResource(R.string.cd_refresh_clients),
                                tint = Color.White,
                                modifier = Modifier
                                    .size(16.dp)
                                    .then(
                                        if (uiState.isRefreshingClients) Modifier.rotate(spinAngle)
                                        else Modifier
                                    ),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Scan",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChipButton(
                    label = "Semua",
                    selected = uiState.deviceFilter == DeviceFilter.ALL,
                    onClick = { onFilterChange(DeviceFilter.ALL) },
                    testTag = "filter_all_button",
                )
                FilterChipButton(
                    label = "Aktif",
                    selected = uiState.deviceFilter == DeviceFilter.ACTIVE,
                    onClick = { onFilterChange(DeviceFilter.ACTIVE) },
                    testTag = "filter_active_button",
                )
                FilterChipButton(
                    label = "Diblokir (MAC Filter)",
                    selected = uiState.deviceFilter == DeviceFilter.BLOCKED,
                    onClick = { onFilterChange(DeviceFilter.BLOCKED) },
                    testTag = "filter_blocked_button",
                )
            }
        }

        val list = uiState.filteredClients
        if (list.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(24.dp),
                ) {
                    Text(
                        text = "Tidak ada perangkat pada kategori ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(items = list, key = { it.id }) { client ->
                ClientDeviceCard(
                    client = client,
                    onLimitClick = { onRequestLimitBandwidth(client) },
                    onToggleBlockClick = { onRequestToggleBlock(client) },
                )
            }
        }
    }
}

@Composable
private fun FilterChipButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val mrColors = LocalMrColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) mrColors.purplePrimary else mrColors.cardSurface,
        border = BorderStroke(1.dp, if (selected) mrColors.purpleLight else mrColors.border),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ClientDeviceCard(
    client: ConnectedClient,
    onLimitClick: () -> Unit,
    onToggleBlockClick: () -> Unit,
) {
    val mrColors = LocalMrColors.current
    val deviceIcon = when (client.deviceType) {
        DeviceType.PHONE -> Icons.Filled.Smartphone
        DeviceType.LAPTOP -> Icons.Filled.Laptop
        DeviceType.TV -> Icons.Filled.Tv
        DeviceType.IOT -> Icons.Filled.Memory
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (client.blocked) mrColors.rose.copy(alpha = 0.45f) else null,
        containerColor = if (client.blocked) mrColors.roseSurface.copy(alpha = 0.25f) else null,
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (client.blocked) mrColors.rose.copy(alpha = 0.2f)
                        else mrColors.purplePrimary.copy(alpha = 0.25f)
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = deviceIcon,
                    contentDescription = client.name,
                    tint = if (client.blocked) mrColors.rose else mrColors.magentaAccent,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = client.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (client.blocked) mrColors.rose.copy(alpha = 0.2f)
                        else mrColors.emerald.copy(alpha = 0.2f),
                    ) {
                        Text(
                            text = if (client.blocked) "BLOKIR" else client.band,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = if (client.blocked) mrColors.rose else mrColors.emerald,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "IP: ${client.ip} • MAC: ${client.mac}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(5.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = String.format(Locale.US, "↓ %.1f Mbps", client.rxRateMbps),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = mrColors.emerald,
                    )
                    Text(
                        text = buildAnnotatedString {
                            append("Limit: ")
                            withStyle(SpanStyle(color = mrColors.magentaAccent, fontWeight = FontWeight.Bold)) {
                                append(client.speedLimit)
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = mrColors.border.copy(alpha = 0.65f))
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = if (client.blocked) 0.03f else 0.07f),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = !client.blocked, onClick = onLimitClick)
                    .testTag("limit_client_${client.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Speed,
                        contentDescription = null,
                        tint = if (client.blocked) mrColors.textMuted else mrColors.magentaAccent,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Limit Kecepatan",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (client.blocked) mrColors.textMuted else Color.White,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (client.blocked) mrColors.emerald.copy(alpha = 0.18f)
                else mrColors.rose.copy(alpha = 0.16f),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onToggleBlockClick)
                    .testTag("block_client_${client.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (client.blocked) Icons.Filled.LockOpen else Icons.Filled.Block,
                        contentDescription = null,
                        tint = if (client.blocked) mrColors.emerald else mrColors.rose,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (client.blocked) "Buka Blokir MAC" else "Blokir / Kick MAC",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (client.blocked) mrColors.emerald else mrColors.rose,
                    )
                }
            }
        }
    }
}
