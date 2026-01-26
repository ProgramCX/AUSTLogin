package cn.programcx.austlogin.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cn.programcx.austlogin.data.model.IspType
import cn.programcx.austlogin.data.model.LoginState
import cn.programcx.austlogin.data.model.UserCredentials
import cn.programcx.austlogin.data.model.WifiConfig
import cn.programcx.austlogin.util.WifiUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    wifiConfigs: List<WifiConfig>,
    currentWifiInfo: WifiUtils.WifiConnectionInfo?,
    loginState: LoginState,
    hasInternet: Boolean,
    userCredentials: UserCredentials,
    onManualLogin: () -> Unit,
    onDisconnect: () -> Unit,
    onAddCurrentWifi: () -> Unit,
    onRemoveWifiConfig: (WifiConfig) -> Unit,
    onToggleWifiConfig: (WifiConfig) -> Unit,
    onRefreshWifi: () -> Unit,
    onSwitchIspAndLogin: (IspType) -> Unit,
    modifier: Modifier = Modifier
) {
    val isLoading = loginState is LoginState.Loading

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            CurrentWifiCard(
                wifiInfo = currentWifiInfo,
                hasInternet = hasInternet,
                loginState = loginState,
                currentIspType = userCredentials.ispType,
                onManualLogin = onManualLogin,
                onDisconnect = onDisconnect,
                onRefresh = onRefreshWifi,
                onSwitchIspAndLogin = onSwitchIspAndLogin,
                isLoading = isLoading
            )
        }

        item {
            QuickActionsCard(
                currentWifiInfo = currentWifiInfo,
                wifiConfigs = wifiConfigs,
                onAddCurrentWifi = onAddCurrentWifi
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "自动登录WiFi列表",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${wifiConfigs.size} 个",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "自动登录使用通道: ${userCredentials.ispType.displayName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        if (wifiConfigs.isEmpty()) {
            item { EmptyWifiConfigCard() }
        } else {
            items(wifiConfigs, key = { "${it.ssid}_${it.bssid}" }) { config ->
                WifiConfigCard(
                    config = config,
                    isCurrentWifi = currentWifiInfo?.ssid == config.ssid,
                    currentIspType = userCredentials.ispType,
                    onToggle = { onToggleWifiConfig(config.copy(isEnabled = !config.isEnabled)) },
                    onRemove = { onRemoveWifiConfig(config) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }


    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrentWifiCard(
    wifiInfo: WifiUtils.WifiConnectionInfo?,
    hasInternet: Boolean,
    loginState: LoginState,
    currentIspType: IspType,
    onManualLogin: () -> Unit,
    onDisconnect: () -> Unit,
    onRefresh: () -> Unit,
    onSwitchIspAndLogin: (IspType) -> Unit,
    isLoading: Boolean
) {
    var showIspSelector by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val wifiStatusDescription = remember(wifiInfo) { WifiUtils.getWifiStatusDescription(context) }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (wifiInfo != null) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                        contentDescription = null,
                        tint = if (wifiInfo != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = "当前网络", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = "刷新")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (wifiInfo != null) {
                Column {
                    Text(text = wifiInfo.ssid, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "信号: ${WifiUtils.getSignalStrengthDescription(wifiInfo.rssi)} | ${wifiInfo.linkSpeed}Mbps",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    color = if (hasInternet) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (hasInternet) Icons.Filled.Cloud else Icons.Filled.CloudOff,
                            contentDescription = null,
                            tint = if (hasInternet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (hasInternet) "已连接互联网" else "WiFi无互联网（需要登录）",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (hasInternet) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.small) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SimCard, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "当前通道: ${currentIspType.displayName}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (loginState) {
                    is LoginState.Success -> {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.small) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = loginState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    is LoginState.Error -> {
                        Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = loginState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    else -> {}
                }

                ExposedDropdownMenuBox(expanded = showIspSelector, onExpandedChange = { if (!isLoading) showIspSelector = it }, modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = currentIspType.displayName,
                        onValueChange = {},
                        readOnly = true,
                        enabled = !isLoading,
                        label = { Text("切换通道并登录") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showIspSelector) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = showIspSelector, onDismissRequest = { showIspSelector = false }) {
                        IspType.values().forEach { ispType ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(ispType.displayName)
                                        if (ispType == currentIspType) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                },
                                onClick = {
                                    showIspSelector = false
                                    onSwitchIspAndLogin(ispType)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(onClick = onManualLogin, enabled = !isLoading, modifier = Modifier.fillMaxWidth()) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("处理中...")
                    } else {
                        Icon(Icons.Filled.Login, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (hasInternet) "重新登录" else "立即登录")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(onClick = onDisconnect, enabled = !isLoading && hasInternet, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.LinkOff, contentDescription = null, tint = if (!isLoading && hasInternet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (hasInternet) "断开连接" else "未连接网络")
                }
            } else {
                Text(text = wifiStatusDescription, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (!WifiUtils.isLocationEnabled(context)) "请开启手机定位服务后重试" else "请先连接校园WiFi后再进行登录",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun QuickActionsCard(currentWifiInfo: WifiUtils.WifiConnectionInfo?, wifiConfigs: List<WifiConfig>, onAddCurrentWifi: () -> Unit) {
    val context = LocalContext.current
    val isCurrentWifiAdded = currentWifiInfo?.let { wifi -> wifiConfigs.any { it.ssid == wifi.ssid } } ?: false
    val wifiStatusDescription = remember(currentWifiInfo) { WifiUtils.getWifiStatusDescription(context) }
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "快速操作", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(onClick = onAddCurrentWifi, enabled = currentWifiInfo != null && !isCurrentWifiAdded, modifier = Modifier.fillMaxWidth()) {
                Icon(imageVector = if (isCurrentWifiAdded) Icons.Filled.Check else Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = if (isCurrentWifiAdded) "当前WiFi已添加" else if (currentWifiInfo != null) "添加当前WiFi到自动登录" else wifiStatusDescription)
            }
        }
    }
}

@Composable
private fun WifiConfigCard(config: WifiConfig, isCurrentWifi: Boolean, currentIspType: IspType, onToggle: () -> Unit, onRemove: () -> Unit) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("删除确认") },
            text = { Text("确定要删除 ${config.ssid} 吗？") },
            confirmButton = { TextButton(onClick = { onRemove(); showDeleteDialog = false }) { Text("删除", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("取消") } }
        )
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(imageVector = Icons.Outlined.Wifi, contentDescription = null, tint = if (config.isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = config.ssid, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        if (isCurrentWifi) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.extraSmall) {
                                Text(text = "当前", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SimCard, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = currentIspType.displayName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (config.bssid.isNotEmpty()) {
                        Text(text = config.bssid, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = config.isEnabled, onCheckedChange = { onToggle() })
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "删除", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun EmptyWifiConfigCard() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = Icons.Outlined.WifiFind, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "暂无自动登录WiFi", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = "连接WiFi后点击上方按钮添加", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
