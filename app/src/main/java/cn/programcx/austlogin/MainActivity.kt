package cn.programcx.austlogin

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.programcx.austlogin.data.model.LoginState
import cn.programcx.austlogin.network.ApkDownloadService
import cn.programcx.austlogin.receiver.WifiStateReceiver
import cn.programcx.austlogin.ui.screens.*
import cn.programcx.austlogin.ui.theme.AUSTLoginTheme
import cn.programcx.austlogin.ui.viewmodel.AboutViewModel
import cn.programcx.austlogin.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // 权限请求结果处理
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 请求必要权限
        requestNecessaryPermissions()

        setContent {
            val viewModel: MainViewModel = viewModel()
            val aboutViewModel: AboutViewModel = viewModel()
            val appSettings by viewModel.appSettings.collectAsState()
            val userCredentials by viewModel.userCredentials.collectAsState()
            val loginState by viewModel.loginState.collectAsState()

            val windowSizeClass = calculateWindowSizeClass(this)

            var updateDialogVisibility by remember { mutableStateOf(false) }
            var showBatteryOptimizationDialog by remember { mutableStateOf(false) }
            val newVersionAvailable by viewModel.hasNewVersion.collectAsState()
            val updateVersionInfo by viewModel.newVersionInfo.collectAsState()
            LaunchedEffect(newVersionAvailable){
                if (newVersionAvailable){
                    updateDialogVisibility = true
                }
            }
            
            // 检查是否需要显示电池优化对话框
            LaunchedEffect(Unit) {
                if (shouldShowBatteryOptimizationDialog()) {
                    showBatteryOptimizationDialog = true
                }
            }
            AUSTLoginTheme(
                themeColor = appSettings.themeColor,
                darkMode = appSettings.darkMode
            ) {
                // 根据登录状态显示不同界面
                if (!userCredentials.isLoggedIn && loginState !is LoginState.Success) {
                    LoginScreen(
                        loginState = loginState,
                        onLogin = { username, password, ispType ->
                            viewModel.login(username, password, ispType)
                        },
                        onClearState = { viewModel.clearLoginState() },
                        initialUsername = userCredentials.username,
                        initialPassword = userCredentials.password,
                        initialIspType = userCredentials.ispType
                    )
                } else {
                    MainAppContent(
                        viewModel = viewModel,
                        aboutViewModel = aboutViewModel,
                        windowWidthSizeClass = windowSizeClass.widthSizeClass
                    )
                }

                // 更新对话框
                if (updateDialogVisibility) {
                    AlertDialog(
                        onDismissRequest = { updateDialogVisibility = false },
                        title = { Text(text = "新版本 ${updateVersionInfo?.version} 来袭") },
                        text = { Text("新版本 ${updateVersionInfo?.version} 已发布！" +
                                "\n发布时间：${updateVersionInfo?.releaseDate}" +
                                "\n主要更新内容：" +
                                "\n${updateVersionInfo?.content}\n" +
                                "\n是否更新？") },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    startUpdateService()
                                    updateDialogVisibility = false
                                }
                            ) {
                                Text("立即更新", color = MaterialTheme.colorScheme.primary)
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    updateDialogVisibility = false
                                }
                            ) {
                                Text("稍后更新")
                            }
                        },
                    )
                }
                
                // 电池优化豁免对话框
                if (showBatteryOptimizationDialog) {
                    AlertDialog(
                        onDismissRequest = { showBatteryOptimizationDialog = false },
                        title = { Text(text = "允许后台运行") },
                        text = { 
                            Text(
                                "为了确保自动登录功能正常工作，需要允许应用在后台持续运行。\n\n" +
                                "请在接下来的设置页面中选择\"允许\"或\"拒绝\"，否则系统可能会在省电模式下终止应用，导致无法自动登录校园网。"
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showBatteryOptimizationDialog = false
                                    openBatteryOptimizationSettings()
                                }
                            ) {
                                Text("去设置", color = MaterialTheme.colorScheme.primary)
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    showBatteryOptimizationDialog = false
                                    markBatteryOptimizationRequested()
                                }
                            ) {
                                Text("暂不设置")
                            }
                        },
                    )
                }
            }
        }

        val receiver = WifiStateReceiver()
        val intentFilter = IntentFilter(WifiManager.NETWORK_STATE_CHANGED_ACTION)
        registerReceiver(receiver, intentFilter)

        //监听 LiveData 是否需要启动更新服务
        val aboutViewModel = ViewModelProvider(this)[AboutViewModel::class.java]
        aboutViewModel.startUpdateServ.observe(this) { shouldStart ->
            if (shouldStart) {
                startUpdateService()
                // 重置状态，防止重复启动
                aboutViewModel.startUpdateServ.value = false
            }
        }

    }

    private fun requestNecessaryPermissions() {
        val permissionsToRequest = mutableListOf<String>()

        // 位置权限（获取WiFi信息需要）
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        // 通知权限（Android 13+）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }
    
    /**
     * 检查是否需要显示电池优化对话框
     */
    private fun shouldShowBatteryOptimizationDialog(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            val packageName = packageName
            
            // 如果已经豁免，不需要显示
            if (powerManager.isIgnoringBatteryOptimizations(packageName)) {
                return false
            }
            
            // 检查是否是首次请求
            val prefs = getSharedPreferences("battery_optimization", Context.MODE_PRIVATE)
            return !prefs.getBoolean("has_requested", false)
        }
        return false
    }
    
    /**
     * 标记已请求过电池优化豁免
     */
    private fun markBatteryOptimizationRequested() {
        val prefs = getSharedPreferences("battery_optimization", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("has_requested", true).apply()
    }
    
    /**
     * 打开电池优化设置页面
     */
    private fun openBatteryOptimizationSettings() {
        markBatteryOptimizationRequested()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            } catch (e: Exception) {
                // 如果直接请求失败，跳转到电池优化设置页面
                try {
                    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                    startActivity(intent)
                    Toast.makeText(this, "请在列表中找到并允许 AUSTLogin 忽略电池优化", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "无法打开电池优化设置", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun startUpdateService(){
        val intent = Intent(this, ApkDownloadService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }

    }
}

// 导航项数据类
data class NavigationItem(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

// 导航项列表
val navigationItems = listOf(
    NavigationItem(
        route = "home",
        title = "主页",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    NavigationItem(
        route = "logs",
        title = "日志",
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History
    ),
    NavigationItem(
        route = "settings",
        title = "设置",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(
    viewModel: MainViewModel,
    aboutViewModel: AboutViewModel,
    windowWidthSizeClass: WindowWidthSizeClass
) {
    var selectedRoute by remember { mutableStateOf("home") }
    var showAboutScreen by remember { mutableStateOf(false) }

    val wifiConfigs by viewModel.wifiConfigs.collectAsState()
    val currentWifiInfo by viewModel.currentWifiInfo.collectAsState()
    val loginState by viewModel.loginState.collectAsState()
    val loginLogs by viewModel.loginLogs.collectAsState()
    val userCredentials by viewModel.userCredentials.collectAsState()
    val appSettings by viewModel.appSettings.collectAsState()
    val hasInternet by viewModel.hasInternet.collectAsState()

    // 显示关于页面
    if (showAboutScreen) {
        AboutScreen(
            onNavigateBack = { showAboutScreen = false },
            viewModel = aboutViewModel
        )
        return
    }

    // 根据屏幕宽度决定使用哪种导航
    val useNavigationRail = windowWidthSizeClass != WindowWidthSizeClass.Compact

    if (useNavigationRail) {
        // 平板/横屏模式：使用 NavigationRail
        Row(modifier = Modifier.fillMaxSize()) {
            NavigationRail(
                modifier = Modifier.fillMaxHeight(),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
                ) {
                    navigationItems.forEach { item ->
                        NavigationRailItem(
                            selected = selectedRoute == item.route,
                            onClick = { selectedRoute = item.route },
                            icon = {
                                Icon(
                                    imageVector = if (selectedRoute == item.route) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = { Text(item.title) }
                        )
                    }
                }
            }

            // 内容区域
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = when (selectedRoute) {
                                    "home" -> "校园网登录"
                                    "logs" -> "登录日志"
                                    "settings" -> "设置"
                                    else -> "校园网登录"
                                }
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    NavigationContent(
                        selectedRoute = selectedRoute,
                        viewModel = viewModel,
                        wifiConfigs = wifiConfigs,
                        currentWifiInfo = currentWifiInfo,
                        loginState = loginState,
                        loginLogs = loginLogs,
                        userCredentials = userCredentials,
                        appSettings = appSettings,
                        hasInternet = hasInternet,
                        onNavigateToAbout = { showAboutScreen = true }
                    )
                }
            }
        }
    } else {
        // 手机竖屏模式：使用底部导航栏
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when (selectedRoute) {
                                "home" -> "校园网登录"
                                "logs" -> "登录日志"
                                "settings" -> "设置"
                                else -> "校园网登录"
                            }
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar {
                    navigationItems.forEach { item ->
                        NavigationBarItem(
                            selected = selectedRoute == item.route,
                            onClick = { selectedRoute = item.route },
                            icon = {
                                Icon(
                                    imageVector = if (selectedRoute == item.route) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = { Text(item.title) }
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                NavigationContent(
                    selectedRoute = selectedRoute,
                    viewModel = viewModel,
                    wifiConfigs = wifiConfigs,
                    currentWifiInfo = currentWifiInfo,
                    loginState = loginState,
                    loginLogs = loginLogs,
                    userCredentials = userCredentials,
                    appSettings = appSettings,
                    hasInternet = hasInternet,
                    onNavigateToAbout = { showAboutScreen = true }
                )
            }
        }
    }
}

@Composable
private fun NavigationContent(
    selectedRoute: String,
    viewModel: MainViewModel,
    wifiConfigs: List<cn.programcx.austlogin.data.model.WifiConfig>,
    currentWifiInfo: cn.programcx.austlogin.util.WifiUtils.WifiConnectionInfo?,
    loginState: LoginState,
    loginLogs: List<cn.programcx.austlogin.data.model.LoginLog>,
    userCredentials: cn.programcx.austlogin.data.model.UserCredentials,
    appSettings: cn.programcx.austlogin.data.model.AppSettings,
    hasInternet: Boolean,
    onNavigateToAbout: () -> Unit = {}
) {
    when (selectedRoute) {
        "home" -> {
            HomeScreen(
                wifiConfigs = wifiConfigs,
                currentWifiInfo = currentWifiInfo,
                loginState = loginState,
                hasInternet = hasInternet,
                userCredentials = userCredentials,
                onManualLogin = { viewModel.manualLogin() },
                onDisconnect = { viewModel.disconnectNetwork() },
                onAddCurrentWifi = { viewModel.addCurrentWifiConfig() },
                onRemoveWifiConfig = { viewModel.removeWifiConfig(it) },
                onToggleWifiConfig = { viewModel.updateWifiConfig(it) },
                onRefreshWifi = {
                    viewModel.refreshWifiInfo()
                    Toast.makeText(
                        viewModel.getApplication(),
                        "已刷新WiFi信息",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onSwitchIspAndLogin = { viewModel.switchIspAndLogin(it) }
            )
        }

        "logs" -> {
            LogsScreen(
                logs = loginLogs,
                onClearLogs = { viewModel.clearLogs() }
            )
        }

        "settings" -> {
            SettingsScreen(
                userCredentials = userCredentials,
                appSettings = appSettings,
                onUpdateCredentials = { username, password ->
                    viewModel.updateCredentials(username, password)
                },
                onUpdateSettings = { settings ->
                    viewModel.updateSettings(settings)
                },
                onLogout = { viewModel.logout() },
                onNavigateToAbout = onNavigateToAbout
            )
        }
    }
}