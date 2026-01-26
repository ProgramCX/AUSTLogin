package cn.programcx.austlogin.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * 开机启动广播接收器
 * 用于开机后自动检查WiFi状态并尝试登录
 */
class BootReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "BootReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d(TAG, "设备启动完成，准备检查WiFi状态")
            // 开机后触发WiFi状态检查
            val wifiStateReceiver = WifiStateReceiver()
            wifiStateReceiver.onReceive(context, Intent().apply {
                action = "android.net.conn.CONNECTIVITY_CHANGE"
            })
            // 实际的自动登录逻辑由 WifiStateReceiver 处理
        }
    }
}
