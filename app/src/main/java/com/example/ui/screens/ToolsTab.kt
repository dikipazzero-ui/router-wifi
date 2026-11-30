package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OntUiState
import com.example.data.PingLineType
import com.example.ui.components.GlassCard
import com.example.ui.components.MrGradientBrush
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalMrColors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsTab(
    uiState: OntUiState,
    onRequestReboot: () -> Unit,
    onPingTargetChange: (String) -> Unit,
    onRunPing: () -> Unit,
    onPasswordLengthChange: (Int) -> Unit,
    onRegeneratePassword: () -> Unit,
    onPasswordCopied: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mrColors = LocalMrColors.current
    val clipboardManager = LocalClipboardManager.current
    var pingDropdownExpanded by remember { mutableStateOf(false) }
    val terminalScroll = rememberScrollState()

    val pingTargets = remember(uiState.gatewayIp) {
        listOf(
            "8.8.8.8" to "Google DNS (8.8.8.8)",
            "1.1.1.1" to "Cloudflare DNS (1.1.1.1)",
            "sg-gw.myrepublic.net.id" to "MyRepublic SG Gateway",
            uiState.gatewayIp to "Local ONT (${uiState.gatewayIp})",
        )
    }

    LaunchedEffect(uiState.pingLogs.size) {
        terminalScroll.animateScrollTo(terminalScroll.maxValue)
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Remote Reboot Router Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = mrColors.rose.copy(alpha = 0.35f),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(mrColors.rose.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.PowerSettingsNew,
                        contentDescription = null,
                        tint = mrColors.rose,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Restart Router ONT",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Text(
                        text = "Segarkan IP WAN & bersihkan cache memori modem (± 90 detik).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onRequestReboot,
                colors = ButtonDefaults.buttonColors(containerColor = mrColors.rose),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("reboot_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.RestartAlt,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Reboot Modem Sekarang",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
            }
        }

        // Ping & Latency Diagnostic Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ping & Latency Test",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Text(
                        text = "Uji kestabilan rute MyRepublic ke server DNS / Game",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.Terminal,
                    contentDescription = null,
                    tint = mrColors.magentaAccent,
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val selectedLabel = pingTargets.firstOrNull { it.first == uiState.pingTarget }?.second
                    ?: uiState.pingTarget

                ExposedDropdownMenuBox(
                    expanded = pingDropdownExpanded,
                    onExpandedChange = { pingDropdownExpanded = !pingDropdownExpanded },
                    modifier = Modifier.weight(1f),
                ) {
                    OutlinedTextField(
                        value = selectedLabel,
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = pingDropdownExpanded)
                        },
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = Color.White,
                        ),
                        colors = ontInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("ping_target_dropdown"),
                    )

                    ExposedDropdownMenu(
                        expanded = pingDropdownExpanded,
                        onDismissRequest = { pingDropdownExpanded = false },
                        containerColor = mrColors.cardElevated,
                    ) {
                        pingTargets.forEach { (host, label) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        color = Color.White,
                                    )
                                },
                                onClick = {
                                    onPingTargetChange(host)
                                    pingDropdownExpanded = false
                                },
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (!uiState.isPinging) MrGradientBrush()
                            else androidx.compose.ui.graphics.SolidColor(mrColors.border)
                        )
                        .clickable(enabled = !uiState.isPinging, onClick = onRunPing)
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("ping_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (uiState.isPinging) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(14.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Ping",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Terminal Output Box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.Black.copy(alpha = 0.86f),
                border = BorderStroke(1.dp, mrColors.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp),
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(terminalScroll)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    uiState.pingLogs.forEach { line ->
                        val lineColor = when (line.type) {
                            PingLineType.COMMAND -> mrColors.magentaAccent
                            PingLineType.INFO -> MaterialTheme.colorScheme.onSurfaceVariant
                            PingLineType.REPLY -> mrColors.emerald
                            PingLineType.SUMMARY -> Color.White
                            PingLineType.ERROR -> mrColors.rose
                        }
                        Text(
                            text = line.text,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = if (line.type == PingLineType.SUMMARY) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.sp,
                            color = lineColor,
                        )
                    }
                }
            }
        }

        // Secure WiFi Password Generator Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Generator Password WiFi Aman",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Text(
                        text = "Anti brute-force WPA2/WPA3",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = mrColors.emerald,
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, mrColors.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = uiState.generatedPassword,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = mrColors.magentaAccent,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = onRegeneratePassword,
                        modifier = Modifier.testTag("regenerate_password_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.cd_regenerate_password),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(uiState.generatedPassword))
                            onPasswordCopied()
                        },
                        modifier = Modifier.testTag("copy_password_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_password),
                            tint = mrColors.magentaAccent,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Panjang: ${uiState.generatedPasswordLength} karakter",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Slider(
                    value = uiState.generatedPasswordLength.toFloat(),
                    onValueChange = { onPasswordLengthChange(it.roundToInt()) },
                    valueRange = 8f..24f,
                    steps = 15,
                    colors = SliderDefaults.colors(
                        thumbColor = mrColors.magentaAccent,
                        activeTrackColor = mrColors.purpleLight,
                        inactiveTrackColor = mrColors.border,
                    ),
                    modifier = Modifier
                        .width(170.dp)
                        .testTag("password_length_slider"),
                )
            }
        }
    }
}
