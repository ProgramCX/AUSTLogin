package cn.programcx.austlogin.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 运营商通道枚举
 */
enum class IspType(val displayName: String, val suffix: String) {
    CAMPUS_FREE("校内免费资源", ""),      // 不加后缀
    TELECOM("电信", "@aust"),             // @aust
    MOBILE("移动", "@cmcc"),              // @cmcc
    UNICOM("联通", "@unicom")             // @unicom
}

/**
 * 用户凭证
 */
data class UserCredentials(
    val username: String = "",
    val password: String = "",
    val isLoggedIn: Boolean = false,
    val ispType: IspType = IspType.TELECOM  // 默认电信
)

/**
 * 自动登录的WiFi配置
 */
data class WifiConfig(
    val ssid: String,
    val bssid: String = "", // MAC地址，用于区分同名WiFi
    val isEnabled: Boolean = true,
    val addedTime: Long = System.currentTimeMillis()
)

/**
 * 日志操作类型
 */
enum class LogActionType(val displayName: String) {
    LOGIN("登录"),
    DISCONNECT("断开连接")
}

/**
 * 登录日志
 */
data class LoginLog(
    val id: Long = System.currentTimeMillis(),
    val timestamp: Long = System.currentTimeMillis(),
    val wifiSsid: String,
    val wifiBssid: String = "",
    val isSuccess: Boolean,
    val message: String,
    val actionType: LogActionType = LogActionType.LOGIN
) {
    fun getFormattedTime(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    
    fun getFormattedDate(): String {
        val sdf = SimpleDateFormat("MM-dd", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    
    fun getFormattedTimeOnly(): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}

/**
 * 应用设置
 */
data class AppSettings(
    val themeColor: ThemeColor = ThemeColor.BLUE,
    val darkMode: DarkMode = DarkMode.SYSTEM,
    val autoLoginEnabled: Boolean = true,
    val showNotification: Boolean = true,
    val loginServerIp: String = "10.255.0.19",
    val maxLogCount: Int = 100
)

/**
 * 主题颜色枚举
 */
enum class ThemeColor(val displayName: String) {
    BLUE("现代蓝"),
    PURPLE("典雅紫"),
    GREEN("清新绿"),
    ORANGE("活力橙"),
    PINK("浪漫粉"),
    TEAL("青碧色")
}

/**
 * 深色模式枚举
 */
enum class DarkMode(val displayName: String) {
    LIGHT("浅色模式"),
    DARK("深色模式"),
    SYSTEM("跟随系统")
}

/**
 * 登录状态
 */
sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val message: String) : LoginState()
    data class Error(val message: String) : LoginState()
}
