package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OntUiState
import com.example.data.WifiBand
import com.example.data.WifiBandConfig
import com.example.ui.OntViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.MrGradientBrush
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalMrColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifiTab(
    uiState: OntUiState,
    onSelectBand: (WifiBand) -> Unit,
    onSaveConfig: (WifiBandConfig) -> Unit,
    onRandomPassFilled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mrColors = LocalMrColors.current
    val currentBand = uiState.selectedWifiBand
    val bandConfig = uiState.activeWifiConfig

    var enabled by remember(currentBand, bandConfig) { mutableStateOf(bandConfig.enabled) }
    var ssid by remember(currentBand, bandConfig) { mutableStateOf(bandConfig.ssid) }
    var password by remember(currentBand, bandConfig) { mutableStateOf(bandConfig.password) }
    var channel by remember(currentBand, bandConfig) { mutableStateOf(bandConfig.channel) }
    var maxClientsText by remember(currentBand, bandConfig) { mutableStateOf(bandConfig.maxClients.toString()) }
    var hidden by remember(currentBand, bandConfig) { mutableStateOf(bandConfig.hidden) }
    var showPassword by remember { mutableStateOf(false) }
    var channelExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(currentBand) {
        channelExpanded = false
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Band Selector Tabs
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BandSelectorButton(
                    title = "WiFi 2.4 GHz (Jangkauan)",
                    icon = Icons.Filled.Radio,
                    selected = currentBand == WifiBand.BAND_2_4G,
                    onClick = { onSelectBand(WifiBand.BAND_2_4G) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("band_24_button"),
                )
                BandSelectorButton(
                    title = "WiFi 5 GHz (Kecepatan)",
                    icon = Icons.Filled.Bolt,
                    selected = currentBand == WifiBand.BAND_5G,
                    onClick = { onSelectBand(WifiBand.BAND_5G) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("band_5_button"),
                )
            }
        }

        // Configuration Form Card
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
                        text = "Konfigurasi WLAN ${currentBand.label}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Text(
                        text = "Interface: ${currentBand.ifaceHint}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = mrColors.magentaAccent,
                    )
                }

                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = mrColors.purplePrimary,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = mrColors.border,
                    ),
                    modifier = Modifier.testTag("wifi_enable_switch"),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = mrColors.border)
            Spacer(modifier = Modifier.height(14.dp))

            // SSID Input
            Text(
                text = "Nama WiFi (SSID)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = ssid,
                onValueChange = { if (it.length <= 32) ssid = it },
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Wifi,
                        contentDescription = null,
                        tint = mrColors.magentaAccent,
                    )
                },
                colors = ontInputColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wifi_ssid_input"),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Password Header + Randomize CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Password WiFi (WPA2-PSK)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            password = OntViewModel.generateQuickWifiPassword()
                            showPassword = true
                            onRandomPassFilled()
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("wifi_random_pass_button"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = mrColors.magentaAccent,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Acak Password",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = mrColors.magentaAccent,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { if (it.length <= 63) password = it },
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Key,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Filled.VisibilityOff
                            else Icons.Filled.Visibility,
                            contentDescription = stringResource(R.string.cd_toggle_password),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                visualTransformation = if (showPassword) VisualTransformation.None
                else PasswordVisualTransformation(),
                textStyle = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 14.sp,
                    color = Color.White,
                ),
                colors = ontInputColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wifi_pass_input"),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Minimal 8 karakter kombinasi huruf & angka.",
                style = MaterialTheme.typography.bodySmall,
                color = mrColors.textMuted,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Channel & Max Clients Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(modifier = Modifier.weight(1.3f)) {
                    Text(
                        text = "WiFi Channel",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val selectedChannelLabel = currentBand.channelOptions
                        .firstOrNull { it.first == channel }?.second ?: channel

                    ExposedDropdownMenuBox(
                        expanded = channelExpanded,
                        onExpandedChange = { channelExpanded = !channelExpanded },
                    ) {
                        OutlinedTextField(
                            value = selectedChannelLabel,
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = channelExpanded)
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
                                .testTag("wifi_channel_dropdown"),
                        )

                        ExposedDropdownMenu(
                            expanded = channelExpanded,
                            onDismissRequest = { channelExpanded = false },
                            containerColor = mrColors.cardElevated,
                        ) {
                            currentBand.channelOptions.forEach { (value, label) ->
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
                                        channel = value
                                        channelExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }

                Column(modifier = Modifier.weight(0.7f)) {
                    Text(
                        text = "Maks. Perangkat",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = maxClientsText,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }.take(2)
                            maxClientsText = digits
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            color = Color.White,
                        ),
                        colors = ontInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wifi_max_clients_input"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Hide SSID Toggle Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sembunyikan SSID (Hide Broadcast)",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = Color.White,
                        )
                        Text(
                            text = "WiFi tidak muncul di daftar pencarian publik",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = hidden,
                        onCheckedChange = { hidden = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = mrColors.purplePrimary,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = mrColors.border,
                        ),
                        modifier = Modifier.testTag("wifi_hide_ssid_switch"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            GradientActionButton(
                onClick = {
                    val maxClients = (maxClientsText.toIntOrNull() ?: 16).coerceIn(1, 32)
                    maxClientsText = maxClients.toString()
                    onSaveConfig(
                        WifiBandConfig(
                            enabled = enabled,
                            ssid = ssid,
                            password = password,
                            channel = channel,
                            maxClients = maxClients,
                            hidden = hidden,
                        ),
                    )
                },
                enabled = !uiState.isSavingWifi,
                testTag = "save_wifi_button",
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (uiState.isSavingWifi) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Menyimpan…",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Terapkan Perubahan WiFi",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BandSelectorButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .then(
                if (selected) Modifier.background(MrGradientBrush())
                else Modifier.background(Color.Transparent)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
