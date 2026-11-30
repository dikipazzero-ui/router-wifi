package com.example.data

enum class OntModelProfile(
    val id: String,
    val brand: String,
    val modelShort: String,
    val fullName: String,
    val defaultIp: String,
    val defaultUser: String,
    val defaultPass: String,
) {
    ZTE(
        id = "ZTE",
        brand = "ZTE",
        modelShort = "F609 / F670L",
        fullName = "ZTE F609 / F670L",
        defaultIp = "192.168.1.1",
        defaultUser = "admin",
        defaultPass = "admin",
    ),
    HUAWEI(
        id = "HUAWEI",
        brand = "Huawei",
        modelShort = "HG8245H5",
        fullName = "Huawei HG8245H5",
        defaultIp = "192.168.100.1",
        defaultUser = "telecomadmin",
        defaultPass = "admintelecom",
    ),
    FIBERHOME(
        id = "FIBERHOME",
        brand = "FiberHome",
        modelShort = "AN5506 / HG",
        fullName = "FiberHome HG6243C",
        defaultIp = "192.168.1.1",
        defaultUser = "admin",
        defaultPass = "admin",
    );

    companion object {
        fun fromId(id: String?): OntModelProfile =
            entries.firstOrNull { it.id == id } ?: ZTE
    }
}

enum class OperationMode {
    SIMULATION,
    LIVE_API,
}

enum class MainTab(val route: String) {
    DASHBOARD("dashboard"),
    WIFI("wifi"),
    DEVICES("devices"),
    TOOLS("tools"),
}

enum class WifiBand(val label: String, val ifaceHint: String, val channelOptions: List<Pair<String, String>>) {
    BAND_2_4G(
        label = "2.4 GHz",
        ifaceHint = "wlan0 / SSID-1 (802.11b/g/n)",
        channelOptions = listOf(
            "Auto" to "Auto (Rekomendasi)",
            "1" to "Channel 1 (2412 MHz)",
            "6" to "Channel 6 (2437 MHz)",
            "11" to "Channel 11 (2462 MHz)",
        ),
    ),
    BAND_5G(
        label = "5 GHz",
        ifaceHint = "wlan1 / SSID-5 (802.11ac/ax)",
        channelOptions = listOf(
            "Auto" to "Auto (DFS / Non-DFS)",
            "36" to "Channel 36 (5180 MHz)",
            "44" to "Channel 44 (5220 MHz)",
            "149" to "Channel 149 (5745 MHz)",
            "157" to "Channel 157 (5785 MHz)",
        ),
    ),
}

data class WifiBandConfig(
    val enabled: Boolean,
    val ssid: String,
    val password: String,
    val channel: String,
    val maxClients: Int,
    val hidden: Boolean,
)

enum class DeviceType {
    PHONE,
    LAPTOP,
    TV,
    IOT,
}

data class ConnectedClient(
    val id: Int,
    val name: String,
    val deviceType: DeviceType,
    val ip: String,
    val mac: String,
    val band: String,
    val speedLimit: String,
    val rxRateMbps: Double,
    val blocked: Boolean,
)

enum class DeviceFilter {
    ALL,
    ACTIVE,
    BLOCKED,
}

enum class PingLineType {
    COMMAND,
    INFO,
    REPLY,
    SUMMARY,
    ERROR,
}

data class PingLogLine(
    val text: String,
    val type: PingLineType,
)

enum class ToastSeverity {
    INFO,
    SUCCESS,
    WARNING,
    ERROR,
}

data class ToastEvent(
    val id: Long = System.nanoTime(),
    val message: String,
    val severity: ToastSeverity = ToastSeverity.INFO,
)

enum class OpticalHealth {
    HEALTHY,
    WARNING,
    CRITICAL,
}

sealed interface ConfirmDialogState {
    data object Hidden : ConfirmDialogState
    data object Logout : ConfirmDialogState
    data object RebootRouter : ConfirmDialogState
    data class ToggleBlockClient(val client: ConnectedClient) : ConfirmDialogState
    data class LimitBandwidth(val client: ConnectedClient) : ConfirmDialogState
}

data class OntUiState(
    val isAuthenticated: Boolean = false,
    val isConnecting: Boolean = false,
    val operationMode: OperationMode = OperationMode.SIMULATION,
    val selectedModel: OntModelProfile = OntModelProfile.ZTE,
    val gatewayIp: String = OntModelProfile.ZTE.defaultIp,
    val username: String = OntModelProfile.ZTE.defaultUser,
    val password: String = OntModelProfile.ZTE.defaultPass,
    val activeTab: MainTab = MainTab.DASHBOARD,
    val uptimeSeconds: Long = 14 * 86400L + 6 * 3600L + 22 * 60L + 15L,
    val wanIp: String = "103.147.88.214",
    val planName: String = "MyGamer 250 Mbps",
    val downloadMbps: Double = 142.8,
    val uploadMbps: Double = 98.4,
    val dlHistory: List<Float> = listOf(
        118f, 134f, 129f, 148f, 162f, 151f, 139f, 156f,
        171f, 164f, 149f, 132f, 144f, 158f, 169f, 155f,
        138f, 126f, 140f, 152f, 160f, 148f, 136f, 142.8f,
    ),
    val ulHistory: List<Float> = listOf(
        78f, 89f, 94f, 82f, 101f, 110f, 96f, 88f,
        104f, 118f, 99f, 91f, 85f, 93f, 108f, 115f,
        102f, 95f, 89f, 97f, 105f, 101f, 92f, 98.4f,
    ),
    val baseRxPowerDbm: Double = -18.42,
    val currentRxPowerDbm: Double = -18.42,
    val txPowerDbm: Double = 2.14,
    val ontTempCelsius: Double = 46.5,
    val cpuLoadPercent: Int = 24,
    val ramUsagePercent: Int = 58,
    val selectedWifiBand: WifiBand = WifiBand.BAND_2_4G,
    val wifi24Config: WifiBandConfig = WifiBandConfig(
        enabled = true,
        ssid = "MyRepublic-Home-2.4G",
        password = "MyRep2026#Fast",
        channel = "Auto",
        maxClients = 16,
        hidden = false,
    ),
    val wifi5Config: WifiBandConfig = WifiBandConfig(
        enabled = true,
        ssid = "MyRepublic-Gamer-5G",
        password = "MyRep2026#Ultra",
        channel = "149",
        maxClients = 24,
        hidden = false,
    ),
    val isSavingWifi: Boolean = false,
    val deviceFilter: DeviceFilter = DeviceFilter.ALL,
    val isRefreshingClients: Boolean = false,
    val clients: List<ConnectedClient> = defaultClients(),
    val pingTarget: String = "8.8.8.8",
    val isPinging: Boolean = false,
    val pingLogs: List<PingLogLine> = listOf(
        PingLogLine("\$ ready — pilih target dan tekan Ping…", PingLineType.INFO)
    ),
    val generatedPasswordLength: Int = 14,
    val generatedPassword: String = "MyRep#98xK!2mP",
    val confirmDialog: ConfirmDialogState = ConfirmDialogState.Hidden,
) {
    val opticalHealth: OpticalHealth
        get() = when {
            currentRxPowerDbm >= -24.0 -> OpticalHealth.HEALTHY
            currentRxPowerDbm >= -27.5 -> OpticalHealth.WARNING
            else -> OpticalHealth.CRITICAL
        }

    val activeClientCount: Int
        get() = clients.count { !it.blocked }

    val blockedClientCount: Int
        get() = clients.count { it.blocked }

    val filteredClients: List<ConnectedClient>
        get() = when (deviceFilter) {
            DeviceFilter.ALL -> clients
            DeviceFilter.ACTIVE -> clients.filter { !it.blocked }
            DeviceFilter.BLOCKED -> clients.filter { it.blocked }
        }

    val activeWifiConfig: WifiBandConfig
        get() = if (selectedWifiBand == WifiBand.BAND_2_4G) wifi24Config else wifi5Config
}

fun defaultClients(): List<ConnectedClient> = listOf(
    ConnectedClient(
        id = 1,
        name = "ROG Phone 8 Pro",
        deviceType = DeviceType.PHONE,
        ip = "192.168.1.102",
        mac = "A4:83:E7:2B:91:04",
        band = "5 GHz",
        speedLimit = "Unlimited",
        rxRateMbps = 68.4,
        blocked = false,
    ),
    ConnectedClient(
        id = 2,
        name = "MacBook Pro M3",
        deviceType = DeviceType.LAPTOP,
        ip = "192.168.1.105",
        mac = "F0:18:98:4C:11:8A",
        band = "5 GHz",
        speedLimit = "Unlimited",
        rxRateMbps = 42.1,
        blocked = false,
    ),
    ConnectedClient(
        id = 3,
        name = "Samsung Smart TV 55\"",
        deviceType = DeviceType.TV,
        ip = "192.168.1.110",
        mac = "8C:79:F5:D2:30:19",
        band = "5 GHz",
        speedLimit = "50 Mbps",
        rxRateMbps = 24.5,
        blocked = false,
    ),
    ConnectedClient(
        id = 4,
        name = "iPhone 15",
        deviceType = DeviceType.PHONE,
        ip = "192.168.1.114",
        mac = "3C:22:FB:88:01:C2",
        band = "2.4 GHz",
        speedLimit = "Unlimited",
        rxRateMbps = 5.2,
        blocked = false,
    ),
    ConnectedClient(
        id = 5,
        name = "CCTV Teras Depan",
        deviceType = DeviceType.IOT,
        ip = "192.168.1.120",
        mac = "B0:4E:26:99:7D:41",
        band = "2.4 GHz",
        speedLimit = "5 Mbps",
        rxRateMbps = 2.6,
        blocked = false,
    ),
    ConnectedClient(
        id = 6,
        name = "Unknown Android (Tetangga)",
        deviceType = DeviceType.PHONE,
        ip = "192.168.1.189",
        mac = "DE:AD:BE:EF:12:99",
        band = "2.4 GHz",
        speedLimit = "0 Mbps",
        rxRateMbps = 0.0,
        blocked = true,
    ),
)
