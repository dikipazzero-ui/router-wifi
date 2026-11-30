package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BridgeResult
import com.example.data.ConfirmDialogState
import com.example.data.ConnectedClient
import com.example.data.DeviceFilter
import com.example.data.MainTab
import com.example.data.OntModelProfile
import com.example.data.OntUiState
import com.example.data.OperationMode
import com.example.data.PingLineType
import com.example.data.PingLogLine
import com.example.data.RouterBridge
import com.example.data.RouterPreferencesRepository
import com.example.data.ToastEvent
import com.example.data.ToastSeverity
import com.example.data.WifiBand
import com.example.data.WifiBandConfig
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class OntViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = RouterPreferencesRepository(application)
    private val routerBridge = RouterBridge(application)

    private val _uiState = MutableStateFlow(OntUiState())
    val uiState: StateFlow<OntUiState> = _uiState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<ToastEvent>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<ToastEvent> = _toastEvents.asSharedFlow()

    private var telemetryJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = prefsRepo.profileFlow.first()
            _uiState.update { state ->
                state.copy(
                    selectedModel = saved.model,
                    gatewayIp = saved.gatewayIp,
                    username = saved.username,
                    password = saved.model.defaultPass,
                    operationMode = if (saved.isSimulation) OperationMode.SIMULATION else OperationMode.LIVE_API,
                )
            }
        }
    }

    private fun emitToast(message: String, severity: ToastSeverity = ToastSeverity.INFO) {
        _toastEvents.tryEmit(ToastEvent(message = message, severity = severity))
    }

    fun selectModel(model: OntModelProfile) {
        _uiState.update {
            it.copy(
                selectedModel = model,
                gatewayIp = model.defaultIp,
                username = model.defaultUser,
                password = model.defaultPass,
            )
        }
    }

    fun updateGatewayIp(ip: String) {
        _uiState.update { it.copy(gatewayIp = ip) }
    }

    fun updateUsername(username: String) {
        _uiState.update { it.copy(username = username) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password) }
    }

    fun toggleOperationMode() {
        val nextMode = if (_uiState.value.operationMode == OperationMode.SIMULATION) {
            OperationMode.LIVE_API
        } else {
            OperationMode.SIMULATION
        }
        _uiState.update { it.copy(operationMode = nextMode) }
        if (nextMode == OperationMode.SIMULATION) {
            emitToast("Mode Simulasi diaktifkan", ToastSeverity.INFO)
        } else {
            val onWifi = routerBridge.isConnectedToWifi()
            if (onWifi) {
                emitToast("Mode Live API aktif! Mengirim perintah langsung ke gateway.", ToastSeverity.WARNING)
            } else {
                emitToast("Mode Live API aktif! Hubungkan ponsel ke WiFi MyRepublic agar router dapat dijangkau.", ToastSeverity.WARNING)
            }
        }
    }

    fun connectToRouter() {
        val current = _uiState.value
        if (current.isConnecting) return
        val ip = current.gatewayIp.trim()
        val user = current.username.trim()
        if (ip.isEmpty() || user.isEmpty() || current.password.isEmpty()) {
            emitToast("Lengkapi IP Gateway, Username, dan Password admin.", ToastSeverity.ERROR)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isConnecting = true) }
            val result = routerBridge.sendCommand(
                mode = current.operationMode,
                model = current.selectedModel,
                gatewayIp = ip,
                endpoint = "login.cgi",
                params = mapOf(
                    "Username" to user,
                    "Password" to current.password,
                ),
            )
            when (result) {
                is BridgeResult.Success -> {
                    prefsRepo.saveProfile(
                        model = current.selectedModel,
                        gatewayIp = ip,
                        username = user,
                        isSimulation = current.operationMode == OperationMode.SIMULATION,
                    )
                    _uiState.update {
                        it.copy(
                            isConnecting = false,
                            isAuthenticated = true,
                            activeTab = MainTab.DASHBOARD,
                            gatewayIp = ip,
                            username = user,
                        )
                    }
                    startTelemetryLoop()
                    emitToast("Terhubung ke ${current.selectedModel.fullName} ($ip)", ToastSeverity.SUCCESS)
                }

                is BridgeResult.Failure -> {
                    _uiState.update { it.copy(isConnecting = false) }
                    emitToast(result.message, ToastSeverity.ERROR)
                }
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun requestLogoutConfirmation() {
        _uiState.update { it.copy(confirmDialog = ConfirmDialogState.Logout) }
    }

    fun dismissConfirmDialog() {
        _uiState.update { it.copy(confirmDialog = ConfirmDialogState.Hidden) }
    }

    fun confirmLogout() {
        telemetryJob?.cancel()
        telemetryJob = null
        _uiState.update {
            it.copy(
                isAuthenticated = false,
                confirmDialog = ConfirmDialogState.Hidden,
            )
        }
        emitToast("Sesi router diputus", ToastSeverity.INFO)
    }

    fun simulateOpticalPower(dbm: Double) {
        _uiState.update {
            it.copy(
                baseRxPowerDbm = dbm,
                currentRxPowerDbm = dbm,
            )
        }
        emitToast(String.format(Locale.US, "Simulasi RX Optical Power: %.1f dBm", dbm), ToastSeverity.INFO)
    }

    fun selectWifiBand(band: WifiBand) {
        _uiState.update { it.copy(selectedWifiBand = band) }
    }

    fun saveWifiConfig(config: WifiBandConfig) {
        val current = _uiState.value
        if (config.ssid.isBlank()) {
            emitToast("Nama WiFi (SSID) tidak boleh kosong.", ToastSeverity.ERROR)
            return
        }
        if (config.password.length < 8) {
            emitToast("Password WiFi minimal 8 karakter.", ToastSeverity.ERROR)
            return
        }

        val band = current.selectedWifiBand
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingWifi = true) }
            val result = routerBridge.sendCommand(
                mode = current.operationMode,
                model = current.selectedModel,
                gatewayIp = current.gatewayIp,
                endpoint = "wlan_config.cgi",
                params = mapOf(
                    "band" to band.label,
                    "enabled" to config.enabled.toString(),
                    "ssid" to config.ssid.trim(),
                    "password" to config.password,
                    "channel" to config.channel,
                    "maxClients" to config.maxClients.toString(),
                    "hidden" to config.hidden.toString(),
                ),
            )
            when (result) {
                is BridgeResult.Success -> {
                    _uiState.update { state ->
                        val cleanCfg = config.copy(ssid = config.ssid.trim())
                        if (band == WifiBand.BAND_2_4G) {
                            state.copy(wifi24Config = cleanCfg, isSavingWifi = false)
                        } else {
                            state.copy(wifi5Config = cleanCfg, isSavingWifi = false)
                        }
                    }
                    emitToast("Pengaturan WiFi ${band.label} (${config.ssid.trim()}) berhasil disimpan!", ToastSeverity.SUCCESS)
                }

                is BridgeResult.Failure -> {
                    _uiState.update { it.copy(isSavingWifi = false) }
                    emitToast(result.message, ToastSeverity.ERROR)
                }
            }
        }
    }

    fun notifyRandomWifiPassFilled() {
        emitToast("Password kuat diisikan ke kolom", ToastSeverity.INFO)
    }

    fun setDeviceFilter(filter: DeviceFilter) {
        _uiState.update { it.copy(deviceFilter = filter) }
    }

    fun refreshClients() {
        if (_uiState.value.isRefreshingClients) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingClients = true) }
            delay(500L)
            _uiState.update { state ->
                val updated = state.clients.map { c ->
                    if (c.blocked) c
                    else c.copy(rxRateMbps = max(0.8, (c.rxRateMbps + Random.nextDouble(-3.5, 4.0))))
                }
                state.copy(clients = updated, isRefreshingClients = false)
            }
            emitToast("Daftar DHCP & ARP klien diperbarui", ToastSeverity.INFO)
        }
    }

    fun requestToggleBlockClient(client: ConnectedClient) {
        _uiState.update { it.copy(confirmDialog = ConfirmDialogState.ToggleBlockClient(client)) }
    }

    fun confirmToggleBlockClient(client: ConnectedClient) {
        val current = _uiState.value
        val willBlock = !client.blocked
        _uiState.update { it.copy(confirmDialog = ConfirmDialogState.Hidden) }

        viewModelScope.launch {
            val result = routerBridge.sendCommand(
                mode = current.operationMode,
                model = current.selectedModel,
                gatewayIp = current.gatewayIp,
                endpoint = "mac_filter.cgi",
                params = mapOf(
                    "mac" to client.mac,
                    "action" to if (willBlock) "deny" else "allow",
                ),
            )
            when (result) {
                is BridgeResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            clients = state.clients.map { item ->
                                if (item.id == client.id) {
                                    item.copy(
                                        blocked = willBlock,
                                        rxRateMbps = if (willBlock) 0.0 else 4.8,
                                    )
                                } else item
                            }
                        )
                    }
                    if (willBlock) {
                        emitToast("${client.name} berhasil diblokir!", ToastSeverity.WARNING)
                    } else {
                        emitToast("Akses ${client.name} dipulihkan", ToastSeverity.SUCCESS)
                    }
                }

                is BridgeResult.Failure -> {
                    emitToast(result.message, ToastSeverity.ERROR)
                }
            }
        }
    }

    fun requestLimitBandwidth(client: ConnectedClient) {
        _uiState.update { it.copy(confirmDialog = ConfirmDialogState.LimitBandwidth(client)) }
    }

    fun confirmLimitBandwidth(client: ConnectedClient, limitLabel: String) {
        val current = _uiState.value
        _uiState.update { it.copy(confirmDialog = ConfirmDialogState.Hidden) }

        viewModelScope.launch {
            val result = routerBridge.sendCommand(
                mode = current.operationMode,
                model = current.selectedModel,
                gatewayIp = current.gatewayIp,
                endpoint = "qos_limit.cgi",
                params = mapOf(
                    "ip" to client.ip,
                    "limit" to limitLabel,
                ),
            )
            when (result) {
                is BridgeResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            clients = state.clients.map { item ->
                                if (item.id == client.id) item.copy(speedLimit = limitLabel) else item
                            }
                        )
                    }
                    emitToast("Limit kecepatan ${client.name} diatur ke $limitLabel", ToastSeverity.SUCCESS)
                }

                is BridgeResult.Failure -> {
                    emitToast(result.message, ToastSeverity.ERROR)
                }
            }
        }
    }

    fun requestRebootRouter() {
        _uiState.update { it.copy(confirmDialog = ConfirmDialogState.RebootRouter) }
    }

    fun confirmRebootRouter() {
        val current = _uiState.value
        _uiState.update { it.copy(confirmDialog = ConfirmDialogState.Hidden) }

        viewModelScope.launch {
            val result = routerBridge.sendCommand(
                mode = current.operationMode,
                model = current.selectedModel,
                gatewayIp = current.gatewayIp,
                endpoint = "reboot.cgi",
                params = mapOf("reboot" to "1"),
            )
            when (result) {
                is BridgeResult.Success -> {
                    _uiState.update { it.copy(uptimeSeconds = 0L) }
                    emitToast("Perintah Reboot dikirim ke ONT! Modem sedang memulai ulang…", ToastSeverity.WARNING)
                }

                is BridgeResult.Failure -> {
                    emitToast(result.message, ToastSeverity.ERROR)
                }
            }
        }
    }

    fun updatePingTarget(target: String) {
        _uiState.update { it.copy(pingTarget = target) }
    }

    fun runPingDiagnostic() {
        val current = _uiState.value
        if (current.isPinging) return
        val target = current.pingTarget
        val mode = current.operationMode

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isPinging = true,
                    pingLogs = listOf(
                        PingLogLine("\$ ping -c 4 $target", PingLineType.COMMAND),
                        PingLogLine("PING $target: 56 data bytes…", PingLineType.INFO),
                    ),
                )
            }

            val latencies = mutableListOf<Double>()
            for (seq in 1..4) {
                val probe = routerBridge.probePingOnce(mode, target)
                probe.onSuccess { ms ->
                    latencies.add(ms)
                    val lineText = String.format(Locale.US, "64 bytes from %s: icmp_seq=%d ttl=58 time=%.1f ms", target, seq, ms)
                    _uiState.update { state ->
                        state.copy(pingLogs = state.pingLogs + PingLogLine(lineText, PingLineType.REPLY))
                    }
                }.onFailure { err ->
                    val errText = "Request timeout for icmp_seq $seq (${err.message ?: "unreachable"})"
                    _uiState.update { state ->
                        state.copy(pingLogs = state.pingLogs + PingLogLine(errText, PingLineType.ERROR))
                    }
                }
                if (mode == OperationMode.LIVE_API && seq < 4) {
                    delay(250L)
                }
            }

            val lossPercent = ((4 - latencies.size) * 25)
            val summaryText = if (latencies.isNotEmpty()) {
                val avg = latencies.average()
                String.format(Locale.US, "--- %s ping statistics --- %d%% packet loss, avg=%.1f ms", target, lossPercent, avg)
            } else {
                "--- $target ping statistics --- 100% packet loss"
            }

            _uiState.update { state ->
                state.copy(
                    isPinging = false,
                    pingLogs = state.pingLogs + PingLogLine(summaryText, PingLineType.SUMMARY),
                )
            }
        }
    }

    fun updatePasswordLength(length: Int) {
        val clamped = length.coerceIn(8, 24)
        _uiState.update {
            it.copy(
                generatedPasswordLength = clamped,
                generatedPassword = generatePasswordString(clamped),
            )
        }
    }

    fun regeneratePassword() {
        val len = _uiState.value.generatedPasswordLength
        _uiState.update { it.copy(generatedPassword = generatePasswordString(len)) }
    }

    fun notifyPasswordCopied() {
        emitToast("Password WiFi disalin ke clipboard!", ToastSeverity.SUCCESS)
    }

    private fun startTelemetryLoop() {
        telemetryJob?.cancel()
        telemetryJob = viewModelScope.launch {
            while (true) {
                delay(1500L)
                _uiState.update { state ->
                    if (!state.isAuthenticated) return@update state
                    val lastDl = state.dlHistory.lastOrNull() ?: 140f
                    val lastUl = state.ulHistory.lastOrNull() ?: 95f
                    val newDl = max(12.0, min(248.0, lastDl + (Random.nextDouble() - 0.48) * 35.0))
                    val newUl = max(8.0, min(240.0, lastUl + (Random.nextDouble() - 0.48) * 28.0))
                    val jitterRx = state.baseRxPowerDbm + (Random.nextDouble() - 0.5) * 0.08
                    val jitterTemp = (46.5 + (Random.nextDouble() - 0.5) * 0.6).coerceIn(42.0, 56.0)
                    val cpu = Random.nextInt(18, 35)
                    val ram = Random.nextInt(54, 63)

                    state.copy(
                        uptimeSeconds = state.uptimeSeconds + 2L,
                        downloadMbps = newDl,
                        uploadMbps = newUl,
                        dlHistory = (state.dlHistory.drop(1) + newDl.toFloat()),
                        ulHistory = (state.ulHistory.drop(1) + newUl.toFloat()),
                        currentRxPowerDbm = jitterRx,
                        ontTempCelsius = jitterTemp,
                        cpuLoadPercent = cpu,
                        ramUsagePercent = ram,
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        telemetryJob?.cancel()
    }

    companion object {
        fun generatePasswordString(length: Int): String {
            val charset = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%&*"
            return buildString(length) {
                repeat(length) {
                    append(charset[Random.nextInt(charset.length)])
                }
            }
        }

        fun generateQuickWifiPassword(): String {
            val charset = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789@#$"
            return buildString {
                append("MyRep_")
                repeat(8) {
                    append(charset[Random.nextInt(charset.length)])
                }
            }
        }

        fun formatUptime(seconds: Long): String {
            val d = seconds / 86400L
            val h = (seconds % 86400L) / 3600L
            val m = (seconds % 3600L) / 60L
            return String.format(Locale.US, "%dd %02dh %02dm", d, h, m)
        }
    }
}
