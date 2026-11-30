package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.ToastEvent
import com.example.ui.OntViewModel
import com.example.ui.components.CyberGridBackground
import com.example.ui.components.FloatingToastBanner
import com.example.ui.components.OntConfirmDialogs
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MainControlShell
import com.example.ui.theme.OntControlTheme
import kotlinx.coroutines.delay

const val ROUTE_LOGIN = "login"
const val ROUTE_MAIN = "main"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OntControlTheme {
                OntControlApp()
            }
        }
    }
}

@Composable
fun OntControlApp(
    viewModel: OntViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    var activeToast by remember { mutableStateOf<ToastEvent?>(null) }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { event ->
            activeToast = event
        }
    }

    LaunchedEffect(activeToast?.id) {
        if (activeToast != null) {
            delay(3200L)
            activeToast = null
        }
    }

    LaunchedEffect(uiState.isAuthenticated) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (uiState.isAuthenticated && currentRoute != ROUTE_MAIN) {
            navController.navigate(ROUTE_MAIN) {
                popUpTo(ROUTE_LOGIN) { inclusive = true }
                launchSingleTop = true
            }
        } else if (!uiState.isAuthenticated && currentRoute != ROUTE_LOGIN) {
            navController.navigate(ROUTE_LOGIN) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    CyberGridBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = ROUTE_LOGIN,
            ) {
                composable(ROUTE_LOGIN) {
                    LoginScreen(
                        uiState = uiState,
                        onSelectModel = viewModel::selectModel,
                        onGatewayIpChange = viewModel::updateGatewayIp,
                        onUsernameChange = viewModel::updateUsername,
                        onPasswordChange = viewModel::updatePassword,
                        onToggleMode = viewModel::toggleOperationMode,
                        onConnectClick = viewModel::connectToRouter,
                    )
                }

                composable(ROUTE_MAIN) {
                    MainControlShell(
                        uiState = uiState,
                        onSelectTab = viewModel::selectTab,
                        onRequestLogout = viewModel::requestLogoutConfirmation,
                        onSimulateOptical = viewModel::simulateOpticalPower,
                        onSelectWifiBand = viewModel::selectWifiBand,
                        onSaveWifiConfig = viewModel::saveWifiConfig,
                        onRandomPassFilled = viewModel::notifyRandomWifiPassFilled,
                        onDeviceFilterChange = viewModel::setDeviceFilter,
                        onRefreshClients = viewModel::refreshClients,
                        onRequestLimitBandwidth = viewModel::requestLimitBandwidth,
                        onRequestToggleBlock = viewModel::requestToggleBlockClient,
                        onRequestReboot = viewModel::requestRebootRouter,
                        onPingTargetChange = viewModel::updatePingTarget,
                        onRunPing = viewModel::runPingDiagnostic,
                        onPasswordLengthChange = viewModel::updatePasswordLength,
                        onRegeneratePassword = viewModel::regeneratePassword,
                        onPasswordCopied = viewModel::notifyPasswordCopied,
                    )
                }
            }

            FloatingToastBanner(
                toast = activeToast,
                modifier = Modifier.align(Alignment.TopCenter),
            )

            OntConfirmDialogs(
                dialogState = uiState.confirmDialog,
                onDismiss = viewModel::dismissConfirmDialog,
                onConfirmLogout = viewModel::confirmLogout,
                onConfirmReboot = viewModel::confirmRebootRouter,
                onConfirmToggleBlock = viewModel::confirmToggleBlockClient,
                onConfirmLimitBandwidth = viewModel::confirmLimitBandwidth,
            )
        }
    }
}
