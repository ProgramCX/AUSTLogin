# 快接安理大校园网

<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="120" alt="App Icon"/>
</p>

<p align="center">
  <strong>一款专为安徽理工大学校园网设计的自动登录工具</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-26%2B-green.svg" alt="API Level"/>
  <img src="https://img.shields.io/badge/Kotlin-1.9-blue.svg" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material3-purple.svg" alt="Compose"/>
  <img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="License"/>
</p>

## ✨ 功能特性

- 🔐 **一键登录** - 快速登录校园网，告别繁琐的网页认证
- 🔄 **自动登录** - 连接指定 WiFi 时自动完成认证，无需手动操作
- 📡 **多通道支持** - 支持校园网、中国移动、中国联通、中国电信等多种 ISP 通道
- 🎨 **Material You 设计** - 采用 Material Design 3，支持动态主题色
- 🌙 **深色模式** - 支持浅色/深色/跟随系统三种模式
- 📱 **自适应布局** - 完美适配手机和平板设备
- 🔔 **登录通知** - 自动登录时可选择显示通知提醒
- 📋 **登录日志** - 记录每次登录的详细信息，方便排查问题

## 📸 应用截图

<p align="center">
  <img src="screenshots/1.png" width="24%" />
  <img src="screenshots/2.jpg" width="24%" />
  <img src="screenshots/3.jpg" width="24%" />
  <img src="screenshots/4.jpg" width="24%" />
</p>

## 📦 下载安装

### 直接下载

前往 [Releases](https://github.com/ProgramCX/AUSTLogin/releases) 页面下载最新版本的 APK 文件。

### 从源码构建

```bash
# 克隆仓库
git clone https://github.com/ProgramCX/AUSTLogin.git

# 进入项目目录
cd AUSTLogin

# 构建 Release 版本
./gradlew assembleRelease
```

构建完成后，APK 文件位于 `app/release/` 目录下。

## 🚀 使用指南

### 首次使用

1. 安装并打开应用
2. 输入校园网账号和密码
3. 选择对应的 ISP 通道（校园网/移动/联通/电信）
4. 点击登录按钮完成认证

### 设置自动登录

1. 连接到校园 WiFi
2. 在主页点击「添加当前WiFi到自动登录」
3. 在设置中开启「自动登录」开关
4. 之后每次连接该 WiFi 将自动完成登录

### ISP 通道说明

| 通道 | 说明 |
|------|------|
| 校内免费资源 | 使用校园局域网出口，适合校内资源访问 |
| 中国移动 | 使用移动宽带出口 |
| 中国联通 | 使用联通宽带出口 |
| 中国电信 | 使用电信宽带出口 |

## 🔧 权限说明

| 权限 | 用途 |
|------|------|
| `ACCESS_FINE_LOCATION` | 获取当前连接的 WiFi 信息（Android 系统要求） |
| `ACCESS_WIFI_STATE` | 检测 WiFi 连接状态 |
| `INTERNET` | 发送登录请求 |
| `POST_NOTIFICATIONS` | 显示自动登录通知（Android 13+） |

## 🛠️ 技术栈

- **开发语言**: Kotlin
- **UI 框架**: Jetpack Compose + Material Design 3
- **架构模式**: MVVM
- **异步处理**: Kotlin Coroutines + Flow
- **数据存储**: DataStore Preferences
- **后台任务**: WorkManager
- **最低支持**: Android 8.0 (API 26)

## 📁 项目结构

```
app/src/main/java/cn/programcx/austlogin/
├── data/
│   ├── model/          # 数据模型
│   └── repository/     # 数据仓库
├── ui/
│   ├── screens/        # 界面
│   ├── theme/          # 主题配置
│   └── viewmodel/      # ViewModel
├── util/               # 工具类
└── MainActivity.kt     # 主 Activity
```

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 提交 Pull Request

## 📄 开源许可

本项目采用 [MIT License](LICENSE) 开源许可证。

## ⚠️ 免责声明

- 本应用仅供安徽理工大学师生学习交流使用
- 请勿将本应用用于任何违反校规校纪的行为
- 开发者不对因使用本应用造成的任何问题负责

## 📞 联系方式

- **开发者**: ProgramCX
- **邮箱**: programcx@qq.com
- **GitHub**: [@ProgramCX](https://github.com/ProgramCX)

---

<p align="center">
  如果这个项目对你有帮助，欢迎 ⭐ Star 支持一下！
</p>
