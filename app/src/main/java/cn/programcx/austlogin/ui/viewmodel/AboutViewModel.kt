package cn.programcx.austlogin.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import cn.programcx.austlogin.network.AppUpdateService
import cn.programcx.austlogin.network.VersionInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AboutViewModel(application: Application):AndroidViewModel(application) {
    private val appContext = application.applicationContext

    // 是否有新版本
    private val _hasNewVersion = MutableStateFlow(false)
    val hasNewVersion = _hasNewVersion.asStateFlow()

    private val _latestVersionInfo = MutableStateFlow<VersionInfo?>(null)
    var latestVersionInfo = _latestVersionInfo.asStateFlow()

    private val appUpdateService = AppUpdateService(appContext)

    private val _startUpdateServ = MutableLiveData<Boolean>(false)
    val startUpdateServ: MutableLiveData<Boolean> = _startUpdateServ

    //检查是否有新版本
     fun checkForUpdates() {
         viewModelScope.launch {
             _hasNewVersion.value = appUpdateService.checkUpdateNeeded()
             if(_hasNewVersion.value) {
                 _latestVersionInfo.value = appUpdateService.getLatestVersionInfo()
             }
         }

    }

    // 通知 Activity 启动更新服务
    fun startUpdateService() {
        _startUpdateServ.value = true
    }

    fun jumpToWebsite(){
        val intent = android.content.Intent(
            android.content.Intent.ACTION_VIEW,
            android.net.Uri.parse("https://austlogin.programcx.cn")
        )
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        appContext.startActivity(intent)
    }

    init {
        checkForUpdates()
    }

}