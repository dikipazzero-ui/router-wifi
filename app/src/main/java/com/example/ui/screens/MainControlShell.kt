package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ConnectedClient
import com.example.data.DeviceFilter
import com.example.data.MainTab
import com.example.data.OntUiState
import com.example.data.OperationMode
import com.example.data.WifiBand
import com.example.data.WifiBandConfig
import com.example.ui.OntViewModel
import com.example.ui.components.MrGradientBrush
import com.example.ui.components.StatusDot
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalMrColors

private data class NavTabItem(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val navItems = listOf(
    NavTabItem(MainTab.DASHBOARD, R.string.nav_dashboard, Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    NavTabItem(MainTab.WIFI, R.string.nav_wifi, Icons.Filled.Wifi, Icons.Outlined.Wifi, "nav_wifi"),
    NavTabItem(MainTab.DEVICES, R.string.nav_devices, Icons.Filled.Devices, Icons.Outlined.Devices, "nav_devices"),
    NavTabItem(MainTab.TOOLS, R.string.nav_tools, Icons.Filled.Build, Icons.Outlined.Build, "nav_tools"),
)

@Composable
fun MainControlShell(
    uiState: OntUiState,
    onSelectTab: (MainTab) -> Unit,
    onRequestLogout: () -> Unit,
    onSimulateOptical: (Double) -> Unit,
    onSelectWifiBand: (WifiBand) -> Unit,
    onSaveWifiConfig: (WifiBandConfig) -> Unit,
    onRandomPassFilled: () -> Unit,
    onDeviceFilterChange: (DeviceFilter) -> Unit,
    onRefreshClients: () -> Unit,
    onRequestLimitBandwidth: (ConnectedClient) -> Unit,
    onRequestToggleBlock: (ConnectedClient) -> Unit,
    onRequestReboot: () -> Unit,
    onPingTargetChange: (String) -> Unit,
    onRunPing: () -> Unit,
    onPasswordLengthChange: (Int) -> Unit,
    onRegeneratePassword: () -> Unit,
    onPasswordCopied: () -> Unit,
) {
    val mrColors = LocalMrColors.current

    BackHandler {
        if (uiState.activeTab != MainTab.DASHBOARD) {
            onSelectTab(MainTab.DASHBOARD)
        } else {
            onRequestLogout()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                OntTopBar(
                    uiState = uiState,
                    onRequestLogout = onRequestLogout,
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = mrColors.cardSurface.copy(alpha = 0.95f),
                        contentColor = mrColors.magentaAccent,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectTab(item.tab) },
                                icon = {
                                    TabIconWithBadge(
                                        item = item,
                                        selected = selected,
                                        activeDeviceCount = uiState.activeClientCount,
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = mrColors.magentaAccent,
                                    selectedTextColor = mrColors.magentaAccent,
                                    indicatorColor = mrColors.purplePrimary.copy(alpha = 0.28f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = mrColors.cardSurface.copy(alpha = 0.95f),
                        contentColor = mrColors.magentaAccent,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.size(12.dp))
                        navItems.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onSelectTab(item.tab) },
                                icon = {
                                    TabIconWithBadge(
                                        item = item,
                                        selected = selected,
                                        activeDeviceCount = uiState.activeClientCount,
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = mrColors.magentaAccent,
                                    selectedTextColor = mrColors.magentaAccent,
                                    indicatorColor = mrColors.purplePrimary.copy(alpha = 0.28f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxSize(),
                    ) {
                        when (uiState.activeTab) {
                            MainTab.DASHBOARD -> DashboardTab(
                                uiState = uiState,
                                onSimulateOptical = onSimulateOptical,
                                modifier = Modifier.fillMaxSize(),
                            )

                            MainTab.WIFI -> WifiTab(
                                uiState = uiState,
                                onSelectBand = onSelectWifiBand,
                                onSaveConfig = onSaveWifiConfig,
                                onRandomPassFilled = onRandomPassFilled,
                                modifier = Modifier.fillMaxSize(),
                            )

                            MainTab.DEVICES -> DevicesTab(
                                uiState = uiState,
                                onFilterChange = onDeviceFilterChange,
                                onRefreshClients = onRefreshClients,
                                onRequestLimitBandwidth = onRequestLimitBandwidth,
                                onRequestToggleBlock = onRequestToggleBlock,
                                modifier = Modifier.fillMaxSize(),
                            )

                            MainTab.TOOLS -> ToolsTab(
                                uiState = uiState,
                                onRequestReboot = onRequestReboot,
                                onPingTargetChange = onPingTargetChange,
                                onRunPing = onRunPing,
                                onPasswordLengthChange = onPasswordLengthChange,
                                onRegeneratePassword = onRegeneratePassword,
                                onPasswordCopied = onPasswordCopied,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    item: NavTabItem,
    selected: Boolean,
    activeDeviceCount: Int,
) {
    val mrColors = LocalMrColors.current
    val icon = if (selected) item.selectedIcon else item.unselectedIcon
    if (item.tab == MainTab.DEVICES) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = mrColors.purplePrimary,
                    contentColor = Color.White,
                ) {
                    Text(
                        text = activeDeviceCount.toString(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
        ) {
            Icon(imageVector = icon, contentDescription = stringResource(item.labelRes))
        }
    } else {
        Icon(imageVector = icon, contentDescription = stringResource(item.labelRes))
    }
}

@Composable
private fun OntTopBar(
    uiState: OntUiState,
    onRequestLogout: () -> Unit,
) {
    val mrColors = LocalMrColors.current
    val isSim = uiState.operationMode == OperationMode.SIMULATION

    Surface(
        color = mrColors.cardSurface.copy(alpha = 0.94f),
        tonalElevation = 4.dp,
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MrGradientBrush()),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Wifi,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = uiState.selectedModel.fullName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isSim) mrColors.amber.copy(alpha = 0.18f)
                                else mrColors.emerald.copy(alpha = 0.18f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSim) mrColors.amber.copy(alpha = 0.35f)
                                    else mrColors.emerald.copy(alpha = 0.35f),
                                ),
                            ) {
                                Text(
                                    text = if (isSim) "SIMULASI" else "LIVE ONT",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = if (isSim) mrColors.amber else mrColors.emerald,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            StatusDot(color = mrColors.emerald)
                            Text(
                                text = "${uiState.gatewayIp} • ${OntViewModel.formatUptime(uiState.uptimeSeconds)}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onRequestLogout,
                    modifier = Modifier.testTag("logout_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(R.string.cd_logout),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            HorizontalDivider(color = mrColors.border.copy(alpha = 0.8f))
        }
    }
}
