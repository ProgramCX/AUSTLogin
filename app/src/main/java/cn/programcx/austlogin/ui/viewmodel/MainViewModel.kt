package cn.programcx.austlogin.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cn.programcx.austlogin.data.model.*
import cn.programcx.austlogin.data.repository.LoginRepository
import cn.programcx.austlogin.network.AppUpdateService
import cn.programcx.austlogin.network.VersionInfo
import cn.programcx.austlogin.util.WifiUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val loginRepository = LoginRepository.getInstance(application)
    private val appUpdateService = AppUpdateService(application)

    // 用户凭证
    val userCredentials: StateFlow<UserCredentials> = loginRepository.userCredentials
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserCredentials())

    // 应用设置
    val appSettings: StateFlow<AppSettings> = loginRepository.appSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    // WiFi配置列表
    val wifiConfigs: StateFlow<List<WifiConfig>> = loginRepository.wifiConfigs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 登录日志
    val loginLogs: StateFlow<List<LoginLog>> = loginRepository.loginLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 登录状态
    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    // 当前WiFi信息
    private val _currentWifiInfo = MutableStateFlow<WifiUtils.WifiConnectionInfo?>(null)
    val currentWifiInfo: StateFlow<WifiUtils.WifiConnectionInfo?> = _currentWifiInfo.asStateFlow()

    // WiFi是否有互联网连接
    private val _hasInternet = MutableStateFlow(false)
    val hasInternet: StateFlow<Boolean> = _hasInternet.asStateFlow()

    private val _hasNewVersion = MutableStateFlow(false)
    val hasNewVersion: StateFlow<Boolean> = _hasNewVersion.asStateFlow()

    private val _newVersionInfo = MutableStateFlow<VersionInfo?>(null)
    val newVersionInfo: StateFlow<VersionInfo?> = _newVersionInfo.asStateFlow()

    init {
        refreshWifiInfo()
        startRefreshing()
        checkForAppUpdate()
    }

    /**
     * 刷新WiFi信息
     */
    fun refreshWifiInfo() {
        _currentWifiInfo.value = WifiUtils.getCurrentWifiInfo(getApplication())
        _hasInternet.value = WifiUtils.isWifiHasInternet(getApplication())
    }

    /**
     * 登录成功后延迟重试刷新WiFi状态
     * 系统检测网络状态变化需要时间，因此多次尝试刷新
     */
    private fun refreshWifiInfoWithRetry() {
        viewModelScope.launch {
            // 立即刷新一次
            refreshWifiInfo()
            
            // 如果还没有互联网，延迟重试几次
            val retryDelays = listOf(500L, 1000L, 2000L, 3000L, 5000L , 10000L) // 重试间隔（毫秒）
            for (delayMs in retryDelays) {
                if (_hasInternet.value) break // 已检测到互联网，停止重试
                delay(delayMs)
                refreshWifiInfo()
            }
        }
    }

    /**
     * 检查应用更新
     */
    private fun checkForAppUpdate() {
        viewModelScope.launch {
            val isUpdateNeeded = appUpdateService.checkUpdateNeeded()

            // 需要更新则获取最新版本信息
            if (isUpdateNeeded) {
                val versionInfo = appUpdateService.getLatestVersionInfo()
                _newVersionInfo.value = versionInfo
            }

            _hasNewVersion.value = isUpdateNeeded
        }
    }



    /**
     * 执行登录（先断开再登录）
     */
    fun login(username: String, password: String, ispType: IspType = IspType.TELECOM) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            
            val result = loginRepository.performLogin(username, password, ispType)
            
            if (result.isSuccess) {
                // 保存凭证（包含运营商类型）
                loginRepository.saveUserCredentials(
                    UserCredentials(username, password, true, ispType)
                )
                _loginState.value = LoginState.Success(result.message)
                
                // 登录成功后延迟刷新WiFi状态（网络状态变化需要时间）
                refreshWifiInfoWithRetry()
                
                // 添加日志
                val wifiInfo = _currentWifiInfo.value
                addLoginLog(
                    wifiSsid = wifiInfo?.ssid ?: "未知",
                    wifiBssid = wifiInfo?.bssid ?: "",
                    isSuccess = true,
                    message = result.message
                )
            } else {
                _loginState.value = LoginState.Error(result.message)
                
                // 添加日志
                val wifiInfo = _currentWifiInfo.value
                addLoginLog(
                    wifiSsid = wifiInfo?.ssid ?: "未知",
                    wifiBssid = wifiInfo?.bssid ?: "",
                    isSuccess = false,
                    message = result.message
                )
            }
        }
    }

    /**
     * 使用保存的凭证登录
     */
    fun loginWithSavedCredentials() {
        viewModelScope.launch {
            val credentials = userCredentials.value
            if (credentials.username.isNotEmpty() && credentials.password.isNotEmpty()) {
                login(credentials.username, credentials.password, credentials.ispType)
            } else {
                _loginState.value = LoginState.Error("未保存登录凭证")
            }
        }
    }

    /**
     * 手动登录（用于主界面的快速登录按钮）
     */
    fun manualLogin() {
        loginWithSavedCredentials()
    }

    /**
     * 断开校园网连接
     */
    fun disconnectNetwork() {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            
            val result = loginRepository.performLogout()
            
            if (result.isSuccess) {
                _loginState.value = LoginState.Success(result.message)
                
                // 断开后刷新WiFi状态
                refreshWifiInfoWithRetry()
                
                // 添加日志
                val wifiInfo = _currentWifiInfo.value
                addLoginLog(
                    wifiSsid = wifiInfo?.ssid ?: "未知",
                    wifiBssid = wifiInfo?.bssid ?: "",
                    isSuccess = true,
                    message = result.message,
                    actionType = LogActionType.DISCONNECT
                )
            } else {
                _loginState.value = LoginState.Error(result.message)
                
                // 添加日志
                val wifiInfo = _currentWifiInfo.value
                addLoginLog(
                    wifiSsid = wifiInfo?.ssid ?: "未知",
                    wifiBssid = wifiInfo?.bssid ?: "",
                    isSuccess = false,
                    message = result.message,
                    actionType = LogActionType.DISCONNECT
                )
            }
        }
    }

    /**
     * 切换运营商通道并重新登录
     */
    fun switchIspAndLogin(ispType: IspType) {
        viewModelScope.launch {
            val credentials = userCredentials.value
            if (credentials.username.isNotEmpty() && credentials.password.isNotEmpty()) {
                // 先保存新的运营商类型
                loginRepository.saveUserCredentials(
                    credentials.copy(ispType = ispType)
                )
                // 使用新通道登录（login方法内部会先断开再登录）
                login(credentials.username, credentials.password, ispType)
            } else {
                _loginState.value = LoginState.Error("未保存登录凭证")
            }
        }
    }

    /**
     * 登出
     */
    fun logout() {
        viewModelScope.launch {
            loginRepository.saveUserCredentials(
                userCredentials.value.copy(isLoggedIn = false)
            )
            _loginState.value = LoginState.Idle
        }
    }

    /**
     * 清除登录状态
     */
    fun clearLoginState() {
        _loginState.value = LoginState.Idle
    }

    /**
     * 更新用户凭证
     */
    fun updateCredentials(username: String, password: String) {
        viewModelScope.launch {
            loginRepository.saveUserCredentials(
                UserCredentials(username, password, userCredentials.value.isLoggedIn)
            )
        }
    }

    /**
     * 更新应用设置
     */
    fun updateSettings(settings: AppSettings) {
        viewModelScope.launch {
            loginRepository.saveAppSettings(settings)
        }
    }

    /**
     * 添加WiFi配置
     */
    fun addWifiConfig(ssid: String, bssid: String = "") {
        viewModelScope.launch {
            loginRepository.addWifiConfig(WifiConfig(ssid, bssid))
        }
    }

    /**
     * 添加当前WiFi到自动登录列表
     */
    fun addCurrentWifiConfig() {
        val wifiInfo = _currentWifiInfo.value ?: return
        addWifiConfig(wifiInfo.ssid, wifiInfo.bssid)
    }

    /**
     * 移除WiFi配置
     */
    fun removeWifiConfig(config: WifiConfig) {
        viewModelScope.launch {
            loginRepository.removeWifiConfig(config)
        }
    }

    /**
     * 更新WiFi配置
     */
    fun updateWifiConfig(config: WifiConfig) {
        viewModelScope.launch {
            loginRepository.updateWifiConfig(config)
        }
    }

    /**
     * 添加登录日志
     */
    private fun addLoginLog(
        wifiSsid: String,
        wifiBssid: String,
        isSuccess: Boolean,
        message: String,
        actionType: LogActionType = LogActionType.LOGIN
    ) {
        viewModelScope.launch {
            val log = LoginLog(
                wifiSsid = wifiSsid,
                wifiBssid = wifiBssid,
                isSuccess = isSuccess,
                message = message,
                actionType = actionType
            )
            loginRepository.addLoginLog(log, appSettings.value.maxLogCount)
        }
    }

    /**
     * 清除所有日志
     */
    fun clearLogs() {
        viewModelScope.launch {
            loginRepository.clearLoginLogs()
        }
    }

    /**
     * 检查是否应该自动登录当前WiFi
     * 使用 LoginRepository 统一的逻辑
     */
    fun shouldAutoLogin(): Boolean {
        val wifiInfo = _currentWifiInfo.value ?: return false
        val configs = wifiConfigs.value
        val settings = appSettings.value
        
        if (!settings.autoLoginEnabled) return false
        
        return configs.any { config ->
            config.isEnabled && 
            config.ssid == wifiInfo.ssid &&
            (config.bssid.isEmpty() || config.bssid == wifiInfo.bssid)
        }
    }

    /**
     * 执行自动登录检查
     */
    fun checkAndAutoLogin() {
        if (shouldAutoLogin()) {
            loginWithSavedCredentials()
        }
    }

    fun startRefreshing() {
        viewModelScope.launch {
            while (true) {
               refreshWifiInfo()
                delay(1_000)
            }
        }
    }
}
