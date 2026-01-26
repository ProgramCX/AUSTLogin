package cn.programcx.austlogin.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.wifi.WifiManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import cn.programcx.austlogin.R
import cn.programcx.austlogin.data.model.LogActionType
import cn.programcx.austlogin.data.model.LoginLog
import cn.programcx.austlogin.data.repository.LoginRepository
import cn.programcx.austlogin.util.WifiUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * WiFi状态变化广播接收器
 * 用于监听WiFi连接状态变化并触发自动登录
 */
class WifiStateReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "WifiStateReceiver"
        private const val CHANNEL_ID = "auto_login_channel"
        private const val NOTIFICATION_ID = 1001
    }
    
    private val receiverScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            WifiManager.NETWORK_STATE_CHANGED_ACTION,
            "android.net.conn.CONNECTIVITY_CHANGE" -> {
                Log.d(TAG, "WiFi状态变化")
                // WiFi状态变化时的处理逻辑
                val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
                val wifiInfo = wifiManager.connectionInfo
                if (wifiInfo != null && wifiInfo.networkId != -1) {
                    Log.d(TAG, "WiFi已连接，准备触发自动登录检查")
                    // 使用 LoginRepository 执行自动登录检查
                    performAutoLoginCheck(context)
                } else {
                    Log.d(TAG, "WiFi未连接")
                }

            }
        }
    }
    
    /**
     * 使用 LoginRepository 执行自动登录检查
     */
    private fun performAutoLoginCheck(context: Context) {
        receiverScope.launch {
            try {
                val loginRepository = LoginRepository.getInstance(context)
                val result = loginRepository.checkAndPerformAutoLogin()
                
                if (result != null) {
                    // 记录日志
                    val wifiInfo = WifiUtils.getCurrentWifiInfo(context)
                    val settings = loginRepository.getSettings()
                    
                    val log = LoginLog(
                        wifiSsid = wifiInfo?.ssid ?: "未知",
                        wifiBssid = wifiInfo?.bssid ?: "",
                        isSuccess = result.isSuccess,
                        message = "[自动登录] ${result.message}",
                        actionType = LogActionType.LOGIN
                    )
                    loginRepository.addLoginLog(log, settings.maxLogCount)
                    
                    Log.d(TAG, "自动登录${if (result.isSuccess) "成功" else "失败"}: ${result.message}")
                    
                    // 根据设置决定是否显示通知
                    if (settings.showNotification) {
                        showAutoLoginNotification(
                            context,
                            result.isSuccess,
                            wifiInfo?.ssid ?: "未知",
                            result.message
                        )
                    }
                } else {
                    Log.d(TAG, "当前WiFi不需要自动登录")
                }
            } catch (e: Exception) {
                Log.e(TAG, "自动登录检查失败: ${e.message}", e)
            }
        }
    }
    
    /**
     * 创建通知渠道（Android 8.0+）
     */
    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "自动登录通知",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "显示自动登录的结果通知"
            }
            val notificationManager = context.getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    /**
     * 显示自动登录通知
     */
    private fun showAutoLoginNotification(
        context: Context,
        isSuccess: Boolean,
        ssid: String,
        message: String
    ) {
        createNotificationChannel(context)
        
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        val title = if (isSuccess) "自动登录成功" else "自动登录失败"
        val icon = if (isSuccess) android.R.drawable.ic_dialog_info else android.R.drawable.ic_dialog_alert
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(icon)
            .setContentTitle(title)
            .setContentText("WiFi: $ssid - $message")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}
