package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConfirmDialogState
import com.example.data.ToastEvent
import com.example.data.ToastSeverity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalMrColors

@Composable
fun CyberGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val mrColors = LocalMrColors.current
    val bgColor = MaterialTheme.colorScheme.background
    val dotColor = mrColors.purplePrimary.copy(alpha = 0.16f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val spacing = 20.dp.toPx()
            val radius = 1.2.dp.toPx()
            var x = spacing / 2f
            while (x < size.width) {
                var y = spacing / 2f
                while (y < size.height) {
                    drawCircle(
                        color = dotColor,
                        radius = radius,
                        center = Offset(x, y),
                    )
                    y += spacing
                }
                x += spacing
            }
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    containerColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val mrColors = LocalMrColors.current
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor ?: mrColors.cardSurface.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, borderColor ?: mrColors.purpleLight.copy(alpha = 0.22f)),
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun MrGradientBrush(): Brush {
    val mrColors = LocalMrColors.current
    return Brush.linearGradient(
        colors = listOf(
            mrColors.purplePrimary,
            mrColors.purpleMid,
            mrColors.purpleDeep,
        ),
    )
}

@Composable
fun GradientActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String? = null,
    content: @Composable () -> Unit,
) {
    val mrColors = LocalMrColors.current
    val shape = RoundedCornerShape(14.dp)
    val finalModifier = if (testTag != null) modifier.testTag(testTag) else modifier

    Box(
        modifier = finalModifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(
                brush = if (enabled) MrGradientBrush() else Brush.linearGradient(
                    listOf(mrColors.border, mrColors.border)
                ),
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
fun FloatingToastBanner(
    toast: ToastEvent?,
    modifier: Modifier = Modifier,
) {
    val mrColors = LocalMrColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedVisibility(
            visible = toast != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
        ) {
            toast?.let { event ->
                val (bg, border, iconTint, icon) = when (event.severity) {
                    ToastSeverity.SUCCESS -> ToastStyle(
                        bg = mrColors.emeraldSurface.copy(alpha = 0.96f),
                        border = mrColors.emerald.copy(alpha = 0.55f),
                        tint = mrColors.emerald,
                        icon = Icons.Filled.CheckCircle,
                    )
                    ToastSeverity.ERROR -> ToastStyle(
                        bg = mrColors.roseSurface.copy(alpha = 0.96f),
                        border = mrColors.rose.copy(alpha = 0.55f),
                        tint = mrColors.rose,
                        icon = Icons.Filled.Error,
                    )
                    ToastSeverity.WARNING -> ToastStyle(
                        bg = mrColors.amberSurface.copy(alpha = 0.96f),
                        border = mrColors.amber.copy(alpha = 0.55f),
                        tint = mrColors.amber,
                        icon = Icons.Filled.Warning,
                    )
                    ToastSeverity.INFO -> ToastStyle(
                        bg = mrColors.cardElevated.copy(alpha = 0.96f),
                        border = mrColors.purpleLight.copy(alpha = 0.55f),
                        tint = mrColors.magentaAccent,
                        icon = Icons.Filled.Info,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = bg,
                    border = BorderStroke(1.dp, border),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = event.message,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

private data class ToastStyle(
    val bg: Color,
    val border: Color,
    val tint: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

@Composable
fun TrafficLineChart(
    dlPoints: List<Float>,
    ulPoints: List<Float>,
    modifier: Modifier = Modifier,
) {
    val mrColors = LocalMrColors.current
    val dlColor = mrColors.emerald
    val ulColor = mrColors.magentaAccent
    val gridColor = Color.White.copy(alpha = 0.08f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f || dlPoints.size < 2 || ulPoints.size < 2) return@Canvas

        for (i in 1..3) {
            val y = (h / 4f) * i
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx(),
            )
        }

        val maxVal = 260f

        fun drawSeries(points: List<Float>, strokeColor: Color) {
            val stepX = w / (points.size - 1).toFloat()
            val linePath = Path()
            val fillPath = Path()

            points.forEachIndexed { index, value ->
                val x = index * stepX
                val clamped = value.coerceIn(0f, maxVal)
                val y = h - (clamped / maxVal) * (h - 10.dp.toPx()) - 4.dp.toPx()
                if (index == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, h)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo(w, h)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        strokeColor.copy(alpha = 0.24f),
                        strokeColor.copy(alpha = 0.0f),
                    ),
                    startY = 0f,
                    endY = h,
                ),
            )
            drawPath(
                path = linePath,
                color = strokeColor,
                style = Stroke(
                    width = 2.2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }

        drawSeries(dlPoints, dlColor)
        drawSeries(ulPoints, ulColor)
    }
}

@Composable
fun OntConfirmDialogs(
    dialogState: ConfirmDialogState,
    onDismiss: () -> Unit,
    onConfirmLogout: () -> Unit,
    onConfirmReboot: () -> Unit,
    onConfirmToggleBlock: (com.example.data.ConnectedClient) -> Unit,
    onConfirmLimitBandwidth: (com.example.data.ConnectedClient, String) -> Unit,
) {
    val mrColors = LocalMrColors.current

    when (dialogState) {
        ConfirmDialogState.Hidden -> Unit

        ConfirmDialogState.Logout -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = mrColors.cardSurface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                title = {
                    Text(
                        text = "Putuskan Sesi Router?",
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                text = {
                    Text(
                        text = "Anda akan keluar dari panel kontrol ONT MyRepublic dan kembali ke halaman profil router.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, mrColors.border),
                    ) {
                        Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onConfirmLogout,
                        colors = ButtonDefaults.buttonColors(containerColor = mrColors.purplePrimary),
                        modifier = Modifier.testTag("confirm_logout_button"),
                    ) {
                        Text("Keluar", color = Color.White)
                    }
                },
            )
        }

        ConfirmDialogState.RebootRouter -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = mrColors.cardSurface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                title = {
                    Text(
                        text = "Restart Router ONT Sekarang?",
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                text = {
                    Text(
                        text = "Koneksi internet dan WiFi di seluruh rumah akan terputus sementara selama ± 90 detik saat modem melakukan booting ulang.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, mrColors.border),
                    ) {
                        Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onConfirmReboot,
                        colors = ButtonDefaults.buttonColors(containerColor = mrColors.rose),
                        modifier = Modifier.testTag("confirm_reboot_button"),
                    ) {
                        Text("Ya, Reboot Router", color = Color.White)
                    }
                },
            )
        }

        is ConfirmDialogState.ToggleBlockClient -> {
            val client = dialogState.client
            val willBlock = !client.blocked
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = mrColors.cardSurface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                title = {
                    Text(
                        text = if (willBlock) "Blokir ${client.name}?" else "Buka Blokir ${client.name}?",
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                text = {
                    Text(
                        text = if (willBlock) {
                            "Perangkat dengan MAC ${client.mac} akan diputus paksa dari WiFi dan dimasukkan ke daftar hitam (MAC Filter)."
                        } else {
                            "Perangkat dengan MAC ${client.mac} akan diizinkan kembali terhubung ke jaringan WiFi Anda."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, mrColors.border),
                    ) {
                        Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { onConfirmToggleBlock(client) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (willBlock) mrColors.rose else mrColors.purplePrimary,
                        ),
                        modifier = Modifier.testTag("confirm_block_button"),
                    ) {
                        Text(if (willBlock) "Blokir Sekarang" else "Izinkan Akses", color = Color.White)
                    }
                },
            )
        }

        is ConfirmDialogState.LimitBandwidth -> {
            val client = dialogState.client
            val options = listOf(
                "Unlimited" to "Unlimited (Tanpa Batas)",
                "50 Mbps" to "50 Mbps (Streaming 4K)",
                "20 Mbps" to "20 Mbps (Normal)",
                "5 Mbps" to "5 Mbps (Hemat / IoT)",
                "1 Mbps" to "1 Mbps (Strict Limit)",
            )
            var selectedLimit by remember(client.id) { mutableStateOf(client.speedLimit) }

            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = mrColors.cardSurface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                title = {
                    Text(
                        text = "Limit Bandwidth: ${client.name}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Atur alokasi kecepatan maksimum untuk IP ${client.ip} melalui fitur QoS router.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        options.forEach { (value, label) ->
                            val isSelected = selectedLimit == value
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) mrColors.purplePrimary.copy(alpha = 0.2f)
                                        else Color.Transparent
                                    )
                                    .clickable { selectedLimit = value }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedLimit = value },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = mrColors.magentaAccent,
                                        unselectedColor = mrColors.textMuted,
                                    ),
                                )
                                Text(
                                    text = label,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, mrColors.border),
                    ) {
                        Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { onConfirmLimitBandwidth(client, selectedLimit) },
                        colors = ButtonDefaults.buttonColors(containerColor = mrColors.purplePrimary),
                        modifier = Modifier.testTag("confirm_limit_button"),
                    ) {
                        Text("Terapkan Limit", color = Color.White)
                    }
                },
            )
        }
    }
}

@Composable
fun StatusDot(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color),
    )
}
