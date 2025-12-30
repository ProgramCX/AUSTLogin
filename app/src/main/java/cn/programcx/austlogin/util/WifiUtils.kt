package cn.programcx.austlogin.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import androidx.core.content.ContextCompat

/**
 * WiFi工具类
 * 支持检测没有互联网连接的WiFi
 */
object WifiUtils {

    /**
     * 获取当前连接的WiFi信息（即使WiFi没有互联网也能获取）
     */
    fun getCurrentWifiInfo(context: Context): WifiConnectionInfo? {
        // 检查权限
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
            return null
        }

        // 先检查是否有WiFi网络连接（不管有没有互联网）
        if (!isWifiConnected(context)) {
            return null
        }

        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val wifiInfo = wifiManager.connectionInfo ?: return null

        val ssid = wifiInfo.ssid?.removeSurrounding("\"") ?: return null
        if (ssid == "<unknown ssid>" || ssid.isEmpty()) {
            return null
        }

        return WifiConnectionInfo(
            ssid = ssid,
            bssid = wifiInfo.bssid ?: "",
            rssi = wifiInfo.rssi,
            linkSpeed = wifiInfo.linkSpeed
        )
    }

    /**
     * 检查是否连接到WiFi（即使WiFi没有互联网也返回true）
     */
    fun isWifiConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        // 遍历所有网络，查找WiFi网络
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
     * 检查WiFi是否有互联网连接
     */
    fun isWifiHasInternet(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        val allNetworks = connectivityManager.allNetworks
        for (network in allNetworks) {
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            if (capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true) {
                // 检查是否有互联网能力和已验证
                return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                       capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            }
        }
        return false
    }

    /**
     * 获取WiFi信号强度描述
     */
    fun getSignalStrengthDescription(rssi: Int): String {
        return when {
            rssi >= -50 -> "极强"
            rssi >= -60 -> "强"
            rssi >= -70 -> "中等"
            rssi >= -80 -> "弱"
            else -> "极弱"
        }
    }

    /**
     * 获取WiFi连接状态描述
     */
    fun getWifiStatusDescription(context: Context): String {
        return when {
            !isWifiConnected(context) -> "未连接WiFi"
            isWifiHasInternet(context) -> "已连接（有网络）"
            else -> "已连接（无网络）"
        }
    }

    /**
     * WiFi连接信息
     */
    data class WifiConnectionInfo(
        val ssid: String,
        val bssid: String,
        val rssi: Int,
        val linkSpeed: Int
    )
}
