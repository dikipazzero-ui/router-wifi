package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.FormBody
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlin.random.Random
import kotlin.system.measureNanoTime

sealed class BridgeResult {
    data class Success(val mode: OperationMode, val httpStatus: Int = 200) : BridgeResult()
    data class Failure(val message: String) : BridgeResult()
}

private enum class DetectedWebEngine {
    ZTE_V9_XML,
    ZTE_LEGACY_GCH,
    HUAWEI_ASP,
    FIBERHOME_BOA,
    GENERIC_HTTP,
}

class RouterBridge(private val context: Context) {

    private val cookieStore = mutableMapOf<String, MutableList<Cookie>>()
    private var detectedEngine: DetectedWebEngine? = null

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5000, TimeUnit.MILLISECONDS)
        .readTimeout(5000, TimeUnit.MILLISECONDS)
        .writeTimeout(5000, TimeUnit.MILLISECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .cookieJar(object : CookieJar {
            override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
                val existing = cookieStore.getOrPut(url.host) { mutableListOf() }
                for (cookie in cookies) {
                    existing.removeAll { it.name == cookie.name }
                    existing.add(cookie)
                }
            }

            override fun loadForRequest(url: HttpUrl): List<Cookie> {
                val stored = cookieStore[url.host].orEmpty()
                val hasTestCookie = stored.any { it.name == "_TESTCOOKIESUPPORT" }
                return if (hasTestCookie) {
                    stored
                } else {
                    stored + Cookie.Builder()
                        .name("_TESTCOOKIESUPPORT")
                        .value("1")
                        .domain(url.host)
                        .path("/")
                        .build()
                }
            }
        })
        .build()

    fun isConnectedToWifi(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    suspend fun sendCommand(
        mode: OperationMode,
        model: OntModelProfile,
        gatewayIp: String,
        endpoint: String,
        params: Map<String, String> = emptyMap(),
    ): BridgeResult = withContext(Dispatchers.IO) {
        if (mode == OperationMode.SIMULATION) {
            delay(Random.nextLong(180L, 340L))
            return@withContext BridgeResult.Success(OperationMode.SIMULATION)
        }

        val cleanIp = gatewayIp.trim().removePrefix("http://").removePrefix("https://").trimEnd('/')
        if (cleanIp.isBlank()) {
            return@withContext BridgeResult.Failure("IP Gateway tidak boleh kosong.")
        }

        if (endpoint == "login.cgi") {
            return@withContext performLiveLogin(
                model = model,
                cleanIp = cleanIp,
                username = params["Username"].orEmpty(),
                password = params["Password"].orEmpty(),
            )
        }

        return@withContext performLiveAction(
            model = model,
            cleanIp = cleanIp,
            endpoint = endpoint,
            params = params,
        )
    }

    private fun performLiveLogin(
        model: OntModelProfile,
        cleanIp: String,
        username: String,
        password: String,
    ): BridgeResult {
        val baseUrl = "http://$cleanIp"
        cookieStore.remove(cleanIp)

        return try {
            // Step 1: GET / to acquire session cookies & detect ONT web engine
            val landingReq = Request.Builder()
                .url("$baseUrl/")
                .get()
                .header("User-Agent", BROWSER_UA)
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .build()

            val landingHtml = client.newCall(landingReq).execute().use { resp ->
                if (resp.code == 403) {
                    return BridgeResult.Failure(
                        "Router $cleanIp menolak akses awal (HTTP 403). Pastikan tidak ada sesi admin lain yang sedang aktif di browser."
                    )
                }
                resp.body?.string().orEmpty()
            }

            val engine = detectWebEngine(model, landingHtml)
            detectedEngine = engine

            when (engine) {
                DetectedWebEngine.ZTE_V9_XML -> loginZteV9(baseUrl, username, password)
                DetectedWebEngine.ZTE_LEGACY_GCH -> loginZteLegacy(baseUrl, landingHtml, username, password)
                DetectedWebEngine.HUAWEI_ASP -> loginHuawei(baseUrl, username, password)
                DetectedWebEngine.FIBERHOME_BOA -> loginFiberHome(baseUrl, landingHtml, username, password)
                DetectedWebEngine.GENERIC_HTTP -> BridgeResult.Success(OperationMode.LIVE_API, 200)
            }
        } catch (e: IOException) {
            BridgeResult.Failure(
                "Gagal menjangkau $cleanIp (${e.localizedMessage ?: "Timeout"}). Pastikan HP terhubung ke WiFi MyRepublic."
            )
        } catch (e: IllegalArgumentException) {
            BridgeResult.Failure("Format IP Gateway tidak valid: $cleanIp")
        }
    }

    private fun detectWebEngine(model: OntModelProfile, html: String): DetectedWebEngine {
        val lower = html.lowercase()
        return when {
            lower.contains("_type=logindata") || lower.contains("login_token") || lower.contains("getloginentry") ->
                DetectedWebEngine.ZTE_V9_XML
            lower.contains("frm_logintoken") || lower.contains("getpage.gch") || lower.contains("zte") ->
                DetectedWebEngine.ZTE_LEGACY_GCH
            lower.contains("getrandcount.asp") || lower.contains("x_hw_token") || lower.contains("huawei") ->
                DetectedWebEngine.HUAWEI_ASP
            lower.contains("boaform") || lower.contains("formlogin") || lower.contains("fiberhome") ->
                DetectedWebEngine.FIBERHOME_BOA
            model == OntModelProfile.ZTE -> DetectedWebEngine.ZTE_LEGACY_GCH
            model == OntModelProfile.HUAWEI -> DetectedWebEngine.HUAWEI_ASP
            model == OntModelProfile.FIBERHOME -> DetectedWebEngine.FIBERHOME_BOA
            else -> DetectedWebEngine.GENERIC_HTTP
        }
    }

    private fun loginZteV9(baseUrl: String, username: String, password: String): BridgeResult {
        val tokenReq = Request.Builder()
            .url("$baseUrl/?_type=loginData&_tag=login_token")
            .get()
            .header("User-Agent", BROWSER_UA)
            .header("Referer", "$baseUrl/")
            .header("X-Requested-With", "XMLHttpRequest")
            .build()

        val tokenXml = client.newCall(tokenReq).execute().use { it.body?.string().orEmpty() }
        val loginToken = Regex("""<login_token>(.*?)</login_token>""")
            .find(tokenXml)?.groupValues?.getOrNull(1)?.trim().orEmpty()

        val hashedPassword = if (loginToken.isNotEmpty()) {
            sha256Hex(password + loginToken)
        } else {
            password
        }

        val form = FormBody.Builder()
            .add("action", "login")
            .add("Username", username)
            .add("Password", hashedPassword)
            .build()

        val loginReq = Request.Builder()
            .url("$baseUrl/?_type=loginData&_tag=login_entry")
            .post(form)
            .header("User-Agent", BROWSER_UA)
            .header("Referer", "$baseUrl/")
            .header("Origin", baseUrl)
            .header("X-Requested-With", "XMLHttpRequest")
            .build()

        client.newCall(loginReq).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            val lower = body.lowercase()
            return when {
                resp.code == 403 -> BridgeResult.Failure(
                    "Router menolak login (HTTP 403). Periksa username/password atau tutup sesi login lain."
                )
                lower.contains("login_error") || lower.contains("lockingtime") || lower.contains("incorrect") ->
                    BridgeResult.Failure("Username atau Password router ZTE salah.")
                resp.isSuccessful -> BridgeResult.Success(OperationMode.LIVE_API, resp.code)
                else -> BridgeResult.Failure("Router ZTE merespons HTTP ${resp.code}.")
            }
        }
    }

    private fun loginZteLegacy(
        baseUrl: String,
        landingHtml: String,
        username: String,
        password: String,
    ): BridgeResult {
        val token = extractZteLoginToken(landingHtml)
        val checkToken = Regex("""Frm_Loginchecktoken["']?[^>]*value=["']([^"']*)["']""")
            .find(landingHtml)?.groupValues?.getOrNull(1).orEmpty()

        val usesSha256 = landingHtml.contains("hex_sha256", ignoreCase = true) ||
            landingHtml.contains("CryptoJS.SHA256", ignoreCase = true)
        val passwordToSend = if (usesSha256 && checkToken.isNotEmpty()) {
            sha256Hex(password + checkToken)
        } else {
            password
        }

        val formBuilder = FormBody.Builder()
            .add("action", "login")
            .add("Username", username)
            .add("Password", passwordToSend)
            .add("frashnum", "")
        if (token.isNotEmpty()) {
            formBuilder.add("Frm_Logintoken", token)
        }
        if (checkToken.isNotEmpty()) {
            formBuilder.add("Frm_Loginchecktoken", checkToken)
        }

        val postUrl = if (landingHtml.contains("getpage.gch", ignoreCase = true) &&
            !landingHtml.contains("action=\"/\"", ignoreCase = true) &&
            !landingHtml.contains("action=\"\"", ignoreCase = true)
        ) {
            "$baseUrl/"
        } else {
            "$baseUrl/"
        }

        val loginReq = Request.Builder()
            .url(postUrl)
            .post(formBuilder.build())
            .header("User-Agent", BROWSER_UA)
            .header("Referer", "$baseUrl/")
            .header("Origin", baseUrl)
            .build()

        client.newCall(loginReq).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            val lower = body.lowercase()
            return when {
                resp.code == 403 -> BridgeResult.Failure(
                    "Router menolak permintaan (HTTP 403). Coba tutup tab browser 192.168.1.1 lain atau periksa kredensial."
                )
                lower.contains("wrong password") ||
                    lower.contains("login failed") ||
                    lower.contains("username or password") ||
                    lower.contains("password is incorrect") ||
                    (lower.contains("frm_logintoken") && lower.contains("errmsg")) ->
                    BridgeResult.Failure("Username atau Password router ZTE salah.")
                lower.contains("has logined") || lower.contains("already logged") ->
                    BridgeResult.Failure("Akun sedang login di perangkat/browser lain. Logout terlebih dahulu.")
                resp.isSuccessful || resp.code in 300..399 ->
                    BridgeResult.Success(OperationMode.LIVE_API, resp.code)
                else -> BridgeResult.Failure("Router merespons HTTP ${resp.code}.")
            }
        }
    }

    private fun loginHuawei(baseUrl: String, username: String, password: String): BridgeResult {
        val randReq = Request.Builder()
            .url("$baseUrl/asp/GetRandCount.asp")
            .post(FormBody.Builder().build())
            .header("User-Agent", BROWSER_UA)
            .header("Referer", "$baseUrl/")
            .build()

        val randToken = client.newCall(randReq).execute().use { resp ->
            resp.body?.string()?.replace("\uFEFF", "")?.trim().orEmpty()
        }

        val encodedPass = Base64.encodeToString(password.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        val form = FormBody.Builder()
            .add("UserName", username)
            .add("PassWord", encodedPass)
            .add("Language", "english")
            .add("x.X_HW_Token", randToken)
            .build()

        val loginReq = Request.Builder()
            .url("$baseUrl/login.cgi")
            .post(form)
            .header("User-Agent", BROWSER_UA)
            .header("Referer", "$baseUrl/")
            .header("Origin", baseUrl)
            .header("Cookie", "body:Language:english:id=-1")
            .build()

        client.newCall(loginReq).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            val lower = body.lowercase()
            return when {
                resp.code == 403 -> BridgeResult.Failure(
                    "Router Huawei menolak akses (HTTP 403). Periksa username/password."
                )
                lower.contains("errlogin") || lower.contains("invalid") ->
                    BridgeResult.Failure("Username atau Password Huawei salah.")
                resp.isSuccessful || resp.code in 300..399 ->
                    BridgeResult.Success(OperationMode.LIVE_API, resp.code)
                else -> BridgeResult.Failure("Router Huawei merespons HTTP ${resp.code}.")
            }
        }
    }

    private fun loginFiberHome(
        baseUrl: String,
        landingHtml: String,
        username: String,
        password: String,
    ): BridgeResult {
        val actionPath = Regex("""<form[^>]*action=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
            .find(landingHtml)?.groupValues?.getOrNull(1)
            ?.takeIf { it.isNotBlank() }
            ?: "/boaform/admin/formLogin"

        val targetUrl = if (actionPath.startsWith("http")) actionPath
        else "$baseUrl/${actionPath.trimStart('/')}"

        val form = FormBody.Builder()
            .add("username", username)
            .add("password", password)
            .add("submit.htm?login.htm", "Send")
            .build()

        val loginReq = Request.Builder()
            .url(targetUrl)
            .post(form)
            .header("User-Agent", BROWSER_UA)
            .header("Referer", "$baseUrl/")
            .header("Origin", baseUrl)
            .build()

        client.newCall(loginReq).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            val lower = body.lowercase()
            return when {
                resp.code == 403 -> BridgeResult.Failure(
                    "Router FiberHome menolak akses (HTTP 403). Periksa kredensial."
                )
                lower.contains("incorrect") || lower.contains("fail") ->
                    BridgeResult.Failure("Username atau Password FiberHome salah.")
                resp.isSuccessful || resp.code in 300..399 ->
                    BridgeResult.Success(OperationMode.LIVE_API, resp.code)
                else -> BridgeResult.Failure("Router FiberHome merespons HTTP ${resp.code}.")
            }
        }
    }

    private fun performLiveAction(
        model: OntModelProfile,
        cleanIp: String,
        endpoint: String,
        params: Map<String, String>,
    ): BridgeResult {
        val baseUrl = "http://$cleanIp"
        val engine = detectedEngine ?: when (model) {
            OntModelProfile.ZTE -> DetectedWebEngine.ZTE_LEGACY_GCH
            OntModelProfile.HUAWEI -> DetectedWebEngine.HUAWEI_ASP
            OntModelProfile.FIBERHOME -> DetectedWebEngine.FIBERHOME_BOA
        }

        val targetUrl = when (engine) {
            DetectedWebEngine.ZTE_V9_XML -> "$baseUrl/?_type=menuData&_tag=$endpoint"
            DetectedWebEngine.ZTE_LEGACY_GCH -> "$baseUrl/getpage.gch?pid=1002&nextpage=$endpoint"
            DetectedWebEngine.HUAWEI_ASP -> "$baseUrl/html/bbsp/common/$endpoint"
            DetectedWebEngine.FIBERHOME_BOA -> "$baseUrl/boaform/$endpoint"
            DetectedWebEngine.GENERIC_HTTP -> "$baseUrl/$endpoint"
        }

        return try {
            val formBuilder = FormBody.Builder()
            params.forEach { (k, v) -> formBuilder.add(k, v) }

            val request = Request.Builder()
                .url(targetUrl)
                .post(formBuilder.build())
                .header("User-Agent", BROWSER_UA)
                .header("Referer", "$baseUrl/")
                .header("Origin", baseUrl)
                .build()

            client.newCall(request).execute().use { response ->
                when {
                    response.isSuccessful || response.code in 200..399 ->
                        BridgeResult.Success(OperationMode.LIVE_API, response.code)
                    response.code == 403 -> BridgeResult.Failure(
                        "Aksi ditolak router (HTTP 403). Akun 'user' biasanya tidak memiliki izin ubah/reboot—gunakan akun superadmin atau Mode Simulasi."
                    )
                    response.code == 404 -> BridgeResult.Failure(
                        "Endpoint firmware berbeda pada versi ONT ini (HTTP 404). Gunakan Mode Simulasi untuk uji fitur ini."
                    )
                    else -> BridgeResult.Failure(
                        "Router $cleanIp merespons HTTP ${response.code}."
                    )
                }
            }
        } catch (e: IOException) {
            BridgeResult.Failure(
                "Gagal menjangkau $cleanIp (${e.localizedMessage ?: "Timeout"}). Pastikan HP terhubung ke WiFi MyRepublic."
            )
        }
    }

    private fun extractZteLoginToken(html: String): String {
        val patterns = listOf(
            Regex("""getObj\(\s*["']Frm_Logintoken["']\s*\)\.value\s*=\s*["']([^"']*)["']"""),
            Regex("""Frm_Logintoken["']?[^>]*value=["']([^"']*)["']"""),
            Regex("""_sessionTmpToken\s*=\s*["']([^"']*)["']"""),
        )
        for (regex in patterns) {
            val match = regex.find(html)?.groupValues?.getOrNull(1)?.trim()
            if (!match.isNullOrEmpty()) return match
        }
        return ""
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    suspend fun probePingOnce(
        mode: OperationMode,
        target: String,
    ): Result<Double> = withContext(Dispatchers.IO) {
        if (mode == OperationMode.SIMULATION) {
            delay(420L)
            val basePing = when (target) {
                "192.168.1.1", "192.168.100.1" -> 1.2
                "sg-gw.myrepublic.net.id" -> 14.5
                else -> 18.2
            }
            val ms = basePing + Random.nextDouble(0.3, 4.5)
            return@withContext Result.success(ms)
        }

        try {
            val ports = when (target) {
                "8.8.8.8", "1.1.1.1" -> listOf(53, 443)
                "192.168.1.1", "192.168.100.1" -> listOf(80, 443)
                else -> listOf(443, 80)
            }
            var measuredMs: Double? = null
            for (port in ports) {
                try {
                    val nanos = measureNanoTime {
                        Socket().use { socket ->
                            socket.connect(InetSocketAddress(target, port), 2500)
                        }
                    }
                    measuredMs = nanos / 1_000_000.0
                    break
                } catch (_: IOException) {
                    // Try next port or fall back to InetAddress.isReachable
                }
            }
            if (measuredMs != null) {
                Result.success(measuredMs)
            } else {
                var reachable = false
                val nanos = measureNanoTime {
                    reachable = InetAddress.getByName(target).isReachable(2500)
                }
                if (reachable) {
                    Result.success(nanos / 1_000_000.0)
                } else {
                    Result.failure(IOException("Request timeout untuk $target"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        private const val BROWSER_UA =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
    }
}
