package cn.programcx.austlogin.network

import android.R
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import cn.programcx.austlogin.util.AppInstallUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class ApkDownloadService: Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val CHANNEL_ID = "apk_download_channel"
    private val NOTIFICATION_ID = 1
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        Log.d("ApkDownloadService", "Service created")
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("ApkDownloadService", "Service onStartCommand")
        
        // 前台服务必须先启动
        startForeground(NOTIFICATION_ID, getNotification(0))
        AppInstallUtil.checkInstallPermission(this){
            Toast.makeText(this, "请授予本app安装应用权限后返回", Toast.LENGTH_SHORT).show()
        }

        Toast.makeText(this, "开始下载最新版本APK...", Toast.LENGTH_SHORT).show()
        serviceScope.launch {
            downloadApk()
        }

        return START_NOT_STICKY
    }
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                "APK 下载",
                NotificationManager.IMPORTANCE_LOW
            )
            manager.createNotificationChannel(channel)
        }
    }

    private fun getNotification(progress: Int): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("正在下载最新版本APK")
            .setContentText("下载中 $progress%")
            .setSmallIcon(R.drawable.stat_sys_download)
            .setProgress(100, progress, false)
            .setOngoing(true)
            .build()
    }

    private suspend fun downloadApk() {
        val appUpdateService = AppUpdateService(this)
        var lastProgress = -1
        appUpdateService.downloadLatestApk(
            onSuccess = { downloadedFile ->
                Log.d("ApkDownloadService", "Download success: ${downloadedFile.absolutePath}")
                // 下载完成后停止前台服务
                mainHandler.post {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    // 显示下载完成通知
//                    showCompletionNotification("下载完成", "正在准备安装...")
                }

                // 安装APK
                AppInstallUtil.installApk(this, downloadedFile)
                stopSelf()
            },
            onFailed = {
                Log.e("ApkDownloadService", "Download failed")
                // 下载失败后停止前台服务和自身服务
                mainHandler.post {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    showCompletionNotification("下载失败", "请稍后重试")
                }
                stopSelf()
            },
            onDownloadProgress = { downloaded, total ->
                if (total > 0) {
                    val progress = (downloaded * 100 / total).toInt()
                    if (progress != lastProgress) {
                        lastProgress = progress
                        Log.d("ApkDownloadService", "Download progress: $progress%")
                        // 在主线程更新通知
                        mainHandler.post {
                            val notification = getNotification(progress)
                            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
                            manager.notify(NOTIFICATION_ID, notification)
                        }
                    }
                }
            }
        )
    }
    
    private fun showCompletionNotification(title: String, content: String) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.drawable.stat_sys_download_done)
            .setAutoCancel(true)
            .build()
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID + 1, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}