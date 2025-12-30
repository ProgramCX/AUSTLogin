package cn.programcx.austlogin

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.programcx.austlogin.data.model.LoginState
import cn.programcx.austlogin.ui.screens.*
import cn.programcx.austlogin.ui.theme.AUSTLoginTheme
import cn.programcx.austlogin.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // 权限请求结果处理
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // 请求必要权限
        requestNecessaryPermissions()

        setContent {
            val viewModel: MainViewModel = viewModel()
            val appSettings by viewModel.appSettings.collectAsState()
            val userCredentials by viewModel.userCredentials.collectAsState()
            val loginState by viewModel.loginState.collectAsState()
            
            val windowSizeClass = calculateWindowSizeClass(this)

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
                        windowWidthSizeClass = windowSizeClass.widthSizeClass
                    )
                }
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
            onNavigateBack = { showAboutScreen = false }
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
                onRefreshWifi = { viewModel.refreshWifiInfo() },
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