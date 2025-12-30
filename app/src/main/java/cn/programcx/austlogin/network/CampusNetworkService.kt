package cn.programcx.austlogin.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.coroutines.resume

/**
 * 校园网登录服务
 * 强制使用WiFi网络发送请求，即使WiFi没有互联网连接
 */
class CampusNetworkService(private val context: Context) {

    companion object {
        private const val DEFAULT_SERVER_IP = "10.255.0.19"
        private const val CONNECTION_TIMEOUT = 10000
        private const val READ_TIMEOUT = 10000
        private const val WIFI_NETWORK_TIMEOUT = 8000L
    }

    data class LoginResult(
        val isSuccess: Boolean,
        val message: String,
        val rawResponse: String = ""
    )

    /**
     * 执行登录请求，强制使用WiFi网络（即使WiFi没有互联网）
     */
    suspend fun login(
        username: String,
        password: String,
        serverIp: String = DEFAULT_SERVER_IP
    ): LoginResult = withContext(Dispatchers.IO) {
        try {
            // 强制获取WiFi网络（不要求有互联网连接）
            val wifiNetwork = getWifiNetworkForced()
            if (wifiNetwork == null) {
                return@withContext LoginResult(false, "未连接到WiFi网络，请先连接WiFi")
            }

            // 绑定当前进程到WiFi网络，确保所有请求都通过WiFi
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            connectivityManager.bindProcessToNetwork(wifiNetwork)

            try {
                // 构建登录URL
                val encodedUsername = URLEncoder.encode(username, "UTF-8")
                val encodedPassword = URLEncoder.encode(password, "UTF-8")
                val loginUrl = "http://$serverIp/drcom/login?callback=dr1003" +
                        "&DDDDD=$encodedUsername" +
                        "&upass=$encodedPassword" +
                        "&0MKKey=123456" +
                        "&R1=0&R3=0&R6=0&para=00&v6ip=&v=6493"

                // 使用绑定的WiFi网络发送请求
                val url = URL(loginUrl)
                val connection = wifiNetwork.openConnection(url) as HttpURLConnection

                connection.apply {
                    requestMethod = "GET"
                    connectTimeout = CONNECTION_TIMEOUT
                    readTimeout = READ_TIMEOUT
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36")
                    setRequestProperty("Accept", "*/*")
                    setRequestProperty("Accept-Encoding", "gzip, deflate")
                    setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8")
                    setRequestProperty("Referer", "http://$serverIp/a79.htm")
                }

                val responseCode = connection.responseCode
                val response = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream.bufferedReader().use { it.readText() }
                } else {
                    ""
                }

                connection.disconnect()

                // 解析响应
                parseLoginResponse(responseCode, response)
            } finally {
                // 解绑网络，恢复系统默认行为
                connectivityManager.bindProcessToNetwork(null)
            }

        } catch (e: Exception) {
            LoginResult(false, "登录失败: ${e.message ?: "未知错误"}")
        }
    }

    /**
     * 检测网络连通性（通过WiFi）
     */
    suspend fun checkInternetConnection(): Boolean = withContext(Dispatchers.IO) {
        try {
            val wifiNetwork = getWifiNetworkForced() ?: return@withContext false
            
            val url = URL("https://www.baidu.com")
            val connection = wifiNetwork.openConnection(url) as HttpURLConnection
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.requestMethod = "HEAD"
            
            val responseCode = connection.responseCode
            connection.disconnect()
            
            responseCode == HttpURLConnection.HTTP_OK
        } catch (e: Exception) {
            false
        }
    }

    /**
     * 强制获取WiFi网络，即使它没有互联网连接
     * 这是关键方法，用于解决系统自动切换到移动数据的问题
     */
    private suspend fun getWifiNetworkForced(): Network? {
        return withTimeoutOrNull(WIFI_NETWORK_TIMEOUT) {
            suspendCancellableCoroutine { continuation ->
                val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

                // 首先尝试从所有网络中找到WiFi网络
                val allNetworks = connectivityManager.allNetworks
                for (network in allNetworks) {
                    val capabilities = connectivityManager.getNetworkCapabilities(network)
                    if (capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true) {
                        continuation.resume(network)
                        return@suspendCancellableCoroutine
                    }
                }

                // 如果没找到，请求一个WiFi网络（不要求有互联网验证）
                val request = NetworkRequest.Builder()
                    .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                    // 不添加 NET_CAPABILITY_INTERNET 和 NET_CAPABILITY_VALIDATED
                    // 这样即使WiFi没有互联网也能获取到
                    .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()

                val callback = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        try {
                            connectivityManager.unregisterNetworkCallback(this)
                        } catch (_: Exception) {}
                        continuation.resume(network)
                    }

                    override fun onUnavailable() {
                        try {
                            connectivityManager.unregisterNetworkCallback(this)
                        } catch (_: Exception) {}
                        continuation.resume(null)
                    }
                }

                try {
                    connectivityManager.requestNetwork(request, callback, 5000)
                } catch (e: Exception) {
                    continuation.resume(null)
                }

                continuation.invokeOnCancellation {
                    try {
                        connectivityManager.unregisterNetworkCallback(callback)
                    } catch (_: Exception) {}
                }
            }
        }
    }

    /**
     * 检查是否有WiFi连接（不管有没有互联网）
     */
    fun isWifiAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val allNetworks = connectivityManager.allNetworks
        for (network in allNetworks) {
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            if (capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true) {
                return true
            }
        }
        return false
    }

    /**
     * 解析登录响应
     */
    private fun parseLoginResponse(responseCode: Int, response: String): LoginResult {
        if (responseCode != HttpURLConnection.HTTP_OK) {
            return LoginResult(false, "服务器响应错误: $responseCode", response)
        }

        return when {
            response.contains("\"result\":1") || response.contains("success") -> {
                LoginResult(true, "登录成功", response)
            }
            response.contains("\"result\":0") -> {
                when {
                    response.contains("userid error") || response.contains("用户名错误") -> {
                        LoginResult(false, "用户名错误", response)
                    }
                    response.contains("passwd error") || response.contains("密码错误") -> {
                        LoginResult(false, "密码错误", response)
                    }
                    response.contains("already online") || response.contains("已在线") -> {
                        LoginResult(true, "已在线，无需重复登录", response)
                    }
                    else -> {
                        LoginResult(false, "登录失败", response)
                    }
                }
            }
            response.contains("already online") || response.contains("已在线") -> {
                LoginResult(true, "已在线，无需重复登录", response)
            }
            else -> {
                // 有时候登录成功但返回的格式不同，尝试检测
                if (response.isNotEmpty() && !response.contains("error") && !response.contains("fail")) {
                    LoginResult(true, "登录请求已发送", response)
                } else {
                    LoginResult(false, "未知响应: ${response.take(100)}", response)
                }
            }
        }
    }

    /**
     * 断开校园网连接（注销）
     */
    suspend fun logout(serverIp: String = DEFAULT_SERVER_IP): LoginResult = withContext(Dispatchers.IO) {
        try {
            // 强制获取WiFi网络
            val wifiNetwork = getWifiNetworkForced()
            if (wifiNetwork == null) {
                return@withContext LoginResult(false, "未连接到WiFi网络")
            }

            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            connectivityManager.bindProcessToNetwork(wifiNetwork)

            try {
                // 构建注销URL
                val timestamp = System.currentTimeMillis()
                val logoutUrl = "http://$serverIp/drcom/logout?callback=dr1002&v=$timestamp"

                val url = URL(logoutUrl)
                val connection = wifiNetwork.openConnection(url) as HttpURLConnection

                connection.apply {
                    requestMethod = "GET"
                    connectTimeout = CONNECTION_TIMEOUT
                    readTimeout = READ_TIMEOUT
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36")
                    setRequestProperty("Accept", "*/*")
                    setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9")
                    setRequestProperty("Referer", "http://$serverIp/")
                }

                val responseCode = connection.responseCode
                val response = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream.bufferedReader().use { it.readText() }
                } else {
                    ""
                }

                connection.disconnect()

                // 解析注销响应
                parseLogoutResponse(responseCode, response)
            } finally {
                connectivityManager.bindProcessToNetwork(null)
            }

        } catch (e: Exception) {
            LoginResult(false, "断开连接失败: ${e.message ?: "未知错误"}")
        }
    }

    /**
     * 解析注销响应
     */
    private fun parseLogoutResponse(responseCode: Int, response: String): LoginResult {
        if (responseCode != HttpURLConnection.HTTP_OK) {
            return LoginResult(false, "服务器响应错误: $responseCode", response)
        }

        return when {
            response.contains("\"result\":1") || response.contains("success") -> {
                LoginResult(true, "已断开连接", response)
            }
            response.contains("\"result\":0") -> {
                // 可能已经是离线状态
                if (response.contains("not online") || response.contains("不在线")) {
                    LoginResult(true, "当前未登录", response)
                } else {
                    LoginResult(false, "断开连接失败", response)
                }
            }
            else -> {
                // 尝试判断是否成功
                if (response.isNotEmpty() && !response.contains("error") && !response.contains("fail")) {
                    LoginResult(true, "已发送断开请求", response)
                } else {
                    LoginResult(false, "未知响应: ${response.take(100)}", response)
                }
            }
        }
    }
}
