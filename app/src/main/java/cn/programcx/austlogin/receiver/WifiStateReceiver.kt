package cn.programcx.austlogin.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.wifi.WifiManager
import android.util.Log

/**
 * WiFi状态变化广播接收器
 * 用于监听WiFi连接状态变化并触发自动登录
 */
class WifiStateReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "WifiStateReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            WifiManager.NETWORK_STATE_CHANGED_ACTION,
            "android.net.conn.CONNECTIVITY_CHANGE" -> {
                Log.d(TAG, "WiFi状态变化")
                // WiFi状态变化时的处理逻辑
                // 可以在这里触发自动登录检查
            }
        }
    }
}
