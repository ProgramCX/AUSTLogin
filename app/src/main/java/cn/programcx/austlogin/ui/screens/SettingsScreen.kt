package cn.programcx.austlogin.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cn.programcx.austlogin.BuildConfig
import cn.programcx.austlogin.data.model.AppSettings
import cn.programcx.austlogin.data.model.DarkMode
import cn.programcx.austlogin.data.model.ThemeColor
import cn.programcx.austlogin.data.model.UserCredentials
import cn.programcx.austlogin.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    userCredentials: UserCredentials,
    appSettings: AppSettings,
    onUpdateCredentials: (String, String) -> Unit,
    onUpdateSettings: (AppSettings) -> Unit,
    onLogout: () -> Unit,
    onNavigateToAbout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showCredentialsDialog by remember { mutableStateOf(false) }
    var showServerDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showDarkModeDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    // 凭证编辑对话框
    if (showCredentialsDialog) {
        CredentialsDialog(
            currentUsername = userCredentials.username,
            currentPassword = userCredentials.password,
            onDismiss = { showCredentialsDialog = false },
            onConfirm = { username, password ->
                onUpdateCredentials(username, password)
                showCredentialsDialog = false
            }
        )
    }

    // 服务器设置对话框
    if (showServerDialog) {
        ServerSettingsDialog(
            currentIp = appSettings.loginServerIp,
            onDismiss = { showServerDialog = false },
            onConfirm = { ip ->
                onUpdateSettings(appSettings.copy(loginServerIp = ip))
                showServerDialog = false
            }
        )
    }

    // 主题颜色对话框
    if (showThemeDialog) {
        ThemeColorDialog(
            currentColor = appSettings.themeColor,
            onDismiss = { showThemeDialog = false },
            onConfirm = { color ->
                onUpdateSettings(appSettings.copy(themeColor = color))
                showThemeDialog = false
            }
        )
    }

    // 深色模式对话框
    if (showDarkModeDialog) {
        DarkModeDialog(
            currentMode = appSettings.darkMode,
            onDismiss = { showDarkModeDialog = false },
            onConfirm = { mode ->
                onUpdateSettings(appSettings.copy(darkMode = mode))
                showDarkModeDialog = false
            }
        )
    }

    // 退出登录对话框
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("退出登录") },
            text = { Text("确定要退出登录吗？退出后需要重新输入用户名和密码。") },
            confirmButton = {
                TextButton(onClick = {
                    onLogout()
                    showLogoutDialog = false
                }) {
                    Text("退出", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 用户信息卡片
        item {
            UserInfoCard(
                username = userCredentials.username,
                onClick = { showCredentialsDialog = true }
            )
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }

        // 设置分组：自动登录
        item {
            SettingsGroupTitle(title = "自动登录")
        }

        item {
            SwitchSettingsItem(
                icon = Icons.Outlined.AutoMode,
                title = "自动登录",
                subtitle = "连接到已添加的WiFi时自动登录",
                checked = appSettings.autoLoginEnabled,
                onCheckedChange = { onUpdateSettings(appSettings.copy(autoLoginEnabled = it)) }
            )
        }

        item {
            SwitchSettingsItem(
                icon = Icons.Outlined.Notifications,
                title = "登录通知",
                subtitle = "自动登录时显示通知",
                checked = appSettings.showNotification,
                onCheckedChange = { onUpdateSettings(appSettings.copy(showNotification = it)) }
            )
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }

        // 设置分组：外观
        item {
            SettingsGroupTitle(title = "外观")
        }

        item {
            ClickableSettingsItem(
                icon = Icons.Outlined.Palette,
                title = "主题颜色",
                subtitle = appSettings.themeColor.displayName,
                onClick = { showThemeDialog = true }
            )
        }

        item {
            ClickableSettingsItem(
                icon = Icons.Outlined.DarkMode,
                title = "深色模式",
                subtitle = appSettings.darkMode.displayName,
                onClick = { showDarkModeDialog = true }
            )
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }

        // 设置分组：高级
        item {
            SettingsGroupTitle(title = "高级设置")
        }

        item {
            ClickableSettingsItem(
                icon = Icons.Outlined.Dns,
                title = "登录服务器",
                subtitle = appSettings.loginServerIp,
                onClick = { showServerDialog = true }
            )
        }

        item {
            ClickableSettingsItem(
                icon = Icons.Outlined.Key,
                title = "修改凭证",
                subtitle = "修改登录用户名和密码",
                onClick = { showCredentialsDialog = true }
            )
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }

        // 设置分组：账户
        item {
            SettingsGroupTitle(title = "账户")
        }

        item {
            ClickableSettingsItem(
                icon = Icons.Outlined.Info,
                title = "关于",
                subtitle = "查看应用信息",
                onClick = { onNavigateToAbout() }
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLogoutDialog = true }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "退出登录",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // 关于信息
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "快接安理大校园网",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "版本 ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun UserInfoCard(
    username: String,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = username.ifEmpty { "未设置用户名" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "点击修改登录信息",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsGroupTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun SwitchSettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
private fun ClickableSettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CredentialsDialog(
    currentUsername: String,
    currentPassword: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var username by remember { mutableStateOf(currentUsername) }
    var password by remember { mutableStateOf(currentPassword) }
    var passwordVisible by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("修改登录凭证") },
        text = {
            Column {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("用户名") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("密码") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = null
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(username, password) },
                enabled = username.isNotBlank() && password.isNotBlank()
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun ServerSettingsDialog(
    currentIp: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var ip by remember { mutableStateOf(currentIp) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("登录服务器设置") },
        text = {
            OutlinedTextField(
                value = ip,
                onValueChange = { ip = it },
                label = { Text("服务器IP地址") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(ip) },
                enabled = ip.isNotBlank()
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun ThemeColorDialog(
    currentColor: ThemeColor,
    onDismiss: () -> Unit,
    onConfirm: (ThemeColor) -> Unit
) {
    var selectedColor by remember { mutableStateOf(currentColor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择主题颜色") },
        text = {
            Column {
                ThemeColor.entries.forEach { color ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable { selectedColor = color }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            shape = MaterialTheme.shapes.small,
                            color = getColorForTheme(color)
                        ) {}
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = color.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        if (selectedColor == color) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedColor) }) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun DarkModeDialog(
    currentMode: DarkMode,
    onDismiss: () -> Unit,
    onConfirm: (DarkMode) -> Unit
) {
    var selectedMode by remember { mutableStateOf(currentMode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("深色模式") },
        text = {
            Column {
                DarkMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable { selectedMode = mode }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (mode) {
                                DarkMode.LIGHT -> Icons.Outlined.LightMode
                                DarkMode.DARK -> Icons.Outlined.DarkMode
                                DarkMode.SYSTEM -> Icons.Outlined.SettingsBrightness
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = mode.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        if (selectedMode == mode) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedMode) }) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun getColorForTheme(themeColor: ThemeColor): Color {
    return when (themeColor) {
        ThemeColor.BLUE -> Blue40
        ThemeColor.PURPLE -> Purple40
        ThemeColor.GREEN -> Green40
        ThemeColor.ORANGE -> Orange40
        ThemeColor.PINK -> Pink40
        ThemeColor.TEAL -> Teal40
    }
}
