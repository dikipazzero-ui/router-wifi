package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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
import java.util.concurrent.TimeUnit
import kotlin.random.Random
import kotlin.system.measureNanoTime

sealed class BridgeResult {
    data class Success(val mode: OperationMode, val httpStatus: Int = 200) : BridgeResult()
    data class Failure(val message: String) : BridgeResult()
}

class RouterBridge(private val context: Context) {

    private val cookieStore = mutableMapOf<String, List<Cookie>>()

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(4500, TimeUnit.MILLISECONDS)
        .readTimeout(4500, TimeUnit.MILLISECONDS)
        .writeTimeout(4500, TimeUnit.MILLISECONDS)
        .cookieJar(object : CookieJar {
            override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
                cookieStore[url.host] = cookies
            }

            override fun loadForRequest(url: HttpUrl): List<Cookie> {
                return cookieStore[url.host].orEmpty()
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

        val targetUrl = when (model) {
            OntModelProfile.ZTE -> "http://$cleanIp/getpage.gch?pid=1002&nextpage=$endpoint"
            OntModelProfile.HUAWEI -> "http://$cleanIp/html/bbsp/common/$endpoint"
            OntModelProfile.FIBERHOME -> "http://$cleanIp/boaform/$endpoint"
        }

        try {
            val formBuilder = FormBody.Builder()
            params.forEach { (k, v) -> formBuilder.add(k, v) }

            val request = Request.Builder()
                .url(targetUrl)
                .post(formBuilder.build())
                .header("Referer", "http://$cleanIp/")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code in 200..399) {
                    BridgeResult.Success(OperationMode.LIVE_API, response.code)
                } else {
                    BridgeResult.Failure("Router $cleanIp merespons HTTP ${response.code}. Periksa kredensial admin atau endpoint model ONT.")
                }
            }
        } catch (e: IOException) {
            BridgeResult.Failure(
                "Gagal menjangkau $cleanIp (${e.localizedMessage ?: "Timeout"}). Pastikan HP terhubung ke WiFi MyRepublic."
            )
        } catch (e: IllegalArgumentException) {
            BridgeResult.Failure("Format IP Gateway tidak valid: $gatewayIp")
        }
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
}
