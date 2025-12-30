package cn.programcx.austlogin.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import cn.programcx.austlogin.data.model.AppSettings
import cn.programcx.austlogin.data.model.DarkMode
import cn.programcx.austlogin.data.model.IspType
import cn.programcx.austlogin.data.model.LoginLog
import cn.programcx.austlogin.data.model.ThemeColor
import cn.programcx.austlogin.data.model.UserCredentials
import cn.programcx.austlogin.data.model.WifiConfig
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "aust_login_prefs")

class DataStoreManager(private val context: Context) {
    
    private val gson = Gson()
    
    companion object {
        // User credentials keys
        private val USERNAME_KEY = stringPreferencesKey("username")
        private val PASSWORD_KEY = stringPreferencesKey("password")
        private val IS_LOGGED_IN_KEY = booleanPreferencesKey("is_logged_in")
        private val ISP_TYPE_KEY = stringPreferencesKey("isp_type")
        
        // Settings keys
        private val THEME_COLOR_KEY = stringPreferencesKey("theme_color")
        private val DARK_MODE_KEY = stringPreferencesKey("dark_mode")
        private val AUTO_LOGIN_ENABLED_KEY = booleanPreferencesKey("auto_login_enabled")
        private val SHOW_NOTIFICATION_KEY = booleanPreferencesKey("show_notification")
        private val LOGIN_SERVER_IP_KEY = stringPreferencesKey("login_server_ip")
        private val MAX_LOG_COUNT_KEY = intPreferencesKey("max_log_count")
        
        // WiFi configs key
        private val WIFI_CONFIGS_KEY = stringPreferencesKey("wifi_configs")
        
        // Login logs key
        private val LOGIN_LOGS_KEY = stringPreferencesKey("login_logs")
    }
    
    // ==================== User Credentials ====================
    
    val userCredentials: Flow<UserCredentials> = context.dataStore.data.map { prefs ->
        UserCredentials(
            username = prefs[USERNAME_KEY] ?: "",
            password = prefs[PASSWORD_KEY] ?: "",
            isLoggedIn = prefs[IS_LOGGED_IN_KEY] ?: false,
            ispType = try {
                IspType.valueOf(prefs[ISP_TYPE_KEY] ?: IspType.TELECOM.name)
            } catch (e: Exception) {
                IspType.TELECOM
            }
        )
    }
    
    suspend fun saveUserCredentials(credentials: UserCredentials) {
        context.dataStore.edit { prefs ->
            prefs[USERNAME_KEY] = credentials.username
            prefs[PASSWORD_KEY] = credentials.password
            prefs[IS_LOGGED_IN_KEY] = credentials.isLoggedIn
            prefs[ISP_TYPE_KEY] = credentials.ispType.name
        }
    }
    
    suspend fun clearUserCredentials() {
        context.dataStore.edit { prefs ->
            prefs[USERNAME_KEY] = ""
            prefs[PASSWORD_KEY] = ""
            prefs[IS_LOGGED_IN_KEY] = false
            prefs[ISP_TYPE_KEY] = IspType.TELECOM.name
        }
    }
    
    // ==================== App Settings ====================
    
    val appSettings: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            themeColor = try {
                ThemeColor.valueOf(prefs[THEME_COLOR_KEY] ?: ThemeColor.BLUE.name)
            } catch (e: Exception) {
                ThemeColor.BLUE
            },
            darkMode = try {
                DarkMode.valueOf(prefs[DARK_MODE_KEY] ?: DarkMode.SYSTEM.name)
            } catch (e: Exception) {
                DarkMode.SYSTEM
            },
            autoLoginEnabled = prefs[AUTO_LOGIN_ENABLED_KEY] ?: true,
            showNotification = prefs[SHOW_NOTIFICATION_KEY] ?: true,
            loginServerIp = prefs[LOGIN_SERVER_IP_KEY] ?: "10.255.0.19",
            maxLogCount = prefs[MAX_LOG_COUNT_KEY] ?: 100
        )
    }
    
    suspend fun saveAppSettings(settings: AppSettings) {
        context.dataStore.edit { prefs ->
            prefs[THEME_COLOR_KEY] = settings.themeColor.name
            prefs[DARK_MODE_KEY] = settings.darkMode.name
            prefs[AUTO_LOGIN_ENABLED_KEY] = settings.autoLoginEnabled
            prefs[SHOW_NOTIFICATION_KEY] = settings.showNotification
            prefs[LOGIN_SERVER_IP_KEY] = settings.loginServerIp
            prefs[MAX_LOG_COUNT_KEY] = settings.maxLogCount
        }
    }
    
    // ==================== WiFi Configs ====================
    
    val wifiConfigs: Flow<List<WifiConfig>> = context.dataStore.data.map { prefs ->
        val json = prefs[WIFI_CONFIGS_KEY] ?: "[]"
        try {
            val type = object : TypeToken<List<WifiConfig>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun saveWifiConfigs(configs: List<WifiConfig>) {
        context.dataStore.edit { prefs ->
            prefs[WIFI_CONFIGS_KEY] = gson.toJson(configs)
        }
    }
    
    suspend fun addWifiConfig(config: WifiConfig) {
        context.dataStore.edit { prefs ->
            val json = prefs[WIFI_CONFIGS_KEY] ?: "[]"
            val type = object : TypeToken<MutableList<WifiConfig>>() {}.type
            val configs: MutableList<WifiConfig> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            // 避免重复添加
            if (configs.none { it.ssid == config.ssid && it.bssid == config.bssid }) {
                configs.add(config)
                prefs[WIFI_CONFIGS_KEY] = gson.toJson(configs)
            }
        }
    }
    
    suspend fun removeWifiConfig(config: WifiConfig) {
        context.dataStore.edit { prefs ->
            val json = prefs[WIFI_CONFIGS_KEY] ?: "[]"
            val type = object : TypeToken<MutableList<WifiConfig>>() {}.type
            val configs: MutableList<WifiConfig> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            configs.removeAll { it.ssid == config.ssid && it.bssid == config.bssid }
            prefs[WIFI_CONFIGS_KEY] = gson.toJson(configs)
        }
    }
    
    suspend fun updateWifiConfig(config: WifiConfig) {
        context.dataStore.edit { prefs ->
            val json = prefs[WIFI_CONFIGS_KEY] ?: "[]"
            val type = object : TypeToken<MutableList<WifiConfig>>() {}.type
            val configs: MutableList<WifiConfig> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            val index = configs.indexOfFirst { it.ssid == config.ssid && it.bssid == config.bssid }
            if (index >= 0) {
                configs[index] = config
                prefs[WIFI_CONFIGS_KEY] = gson.toJson(configs)
            }
        }
    }
    
    // ==================== Login Logs ====================
    
    val loginLogs: Flow<List<LoginLog>> = context.dataStore.data.map { prefs ->
        val json = prefs[LOGIN_LOGS_KEY] ?: "[]"
        try {
            val type = object : TypeToken<List<LoginLog>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun addLoginLog(log: LoginLog, maxCount: Int = 100) {
        context.dataStore.edit { prefs ->
            val json = prefs[LOGIN_LOGS_KEY] ?: "[]"
            val type = object : TypeToken<MutableList<LoginLog>>() {}.type
            val logs: MutableList<LoginLog> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            logs.add(0, log) // 添加到开头
            // 限制日志数量
            while (logs.size > maxCount) {
                logs.removeAt(logs.size - 1)
            }
            prefs[LOGIN_LOGS_KEY] = gson.toJson(logs)
        }
    }
    
    suspend fun clearLoginLogs() {
        context.dataStore.edit { prefs ->
            prefs[LOGIN_LOGS_KEY] = "[]"
        }
    }
}
