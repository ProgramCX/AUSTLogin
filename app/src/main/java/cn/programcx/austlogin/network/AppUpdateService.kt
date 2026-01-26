package cn.programcx.austlogin.network

import android.content.Context
import android.util.Log
import cn.programcx.austlogin.BuildConfig
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import java.io.File
import java.util.UUID

data class LatestVersionResponse(
    val latestVersion: String,
    val downloadUrl: String
)

data class VersionInfo(
    val version: String,
    val releaseDate: String,
    val content: String
)

data class  ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T
)

class AppUpdateService(private val context: Context) {
    companion object {
        private const val BASIC_URL = "https://austlogin.programcx.cn"
        private const val UPDATE_CHECK_URL = "$BASIC_URL/api/version/latest"
        private const val UPDATE_INFO_URL = "$BASIC_URL/api/version/latest/updates"
        private const val UPDATE_APK_URL = "https://austlogin.programcx.cn/api/version/download"
        private val okHttpClient = OkHttpClient.Builder().build()
        val gson = Gson()
    }

    // 泛型解析 JSON 的通用函数
    inline fun <reified T> parseResponse(json: String): ApiResponse<T> {
        val type = object : TypeToken<ApiResponse<T>>() {}.type
        return gson.fromJson(json, type)
    }

    suspend fun checkUpdateNeeded(): Boolean = withContext(Dispatchers.IO) {
        try {

            val currentVersion = BuildConfig.VERSION_NAME
            Log.d("AppUpdateService", "Checking for updates. Current version: ${BuildConfig.VERSION_NAME}$")
            //发送网络请求获取最新版本信息
            okHttpClient.newCall(
                okhttp3.Request.Builder()
                    .url(UPDATE_CHECK_URL)
                    .get()
                    .build()
            ).execute().use { response ->
                if (!response.isSuccessful) return@withContext false
                val body = response.body?.string() ?: return@withContext false
                Log.d("AppUpdateService", "Raw update check response: $body")

                val apiResp = parseResponse<LatestVersionResponse>(body)
                val latestVersion = apiResp.data.latestVersion
                Log.d("AppUpdateService", "Current version: $currentVersion, Latest version: $latestVersion")
                // 比较版本号
                return@withContext latestVersion != currentVersion
            }
        }catch (e: Exception){
            Log.e("AppUpdateService", "Error checking for update", e)
            return@withContext false
        }
    }

    suspend fun getLatestVersionInfo(): VersionInfo? = withContext(Dispatchers.IO) {
        //发送网络请求获取最新版本信息

        try {
            okHttpClient.newCall(
                okhttp3.Request.Builder()
                    .url(UPDATE_INFO_URL)
                    .get()
                    .build()
            ).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val body = response.body?.string() ?: return@withContext null
                Log.d("AppUpdateService", "Raw version info response: $body")

                val apiResp = parseResponse<VersionInfo>(body)

                Log.d("AppUpdateService", "Parsed version info: ${apiResp.data}")
                return@withContext VersionInfo(
                    version = apiResp.data.version,
                    releaseDate = apiResp.data.releaseDate,
                    content = apiResp.data.content
                )
            }
        }catch (e: Exception){
            Log.e("AppUpdateService", "Error fetching version info", e)
            return@withContext null
        }


    }

    suspend fun downloadLatestApk(onDownloadProgress:(downloaded: Long,total: Long)->Unit,onSuccess:(downloadedFile: File)->Unit,onFailed:()->Unit) = withContext(Dispatchers.IO) {
        //发送网络请求下载最新APK
        try {
            val response = okHttpClient.newCall(
                okhttp3.Request.Builder()
                    .url(UPDATE_APK_URL)
                    .get()
                    .build()
            ).execute()

            if (!response.isSuccessful){
                onFailed()
                return@withContext
            }

            //处理APK下载逻辑
            val body = response.body ?: throw Exception("Empty response body")
            val contentLength = body.contentLength()  // 文件总大小

            val byteStream = body.byteStream()
            var bytesReadTotal = 0L
            var read = 0

            val apkFile = File(context.cacheDir, UUID.randomUUID().toString() + ".apk")
            val outputStream = apkFile.outputStream()
            val buffer = ByteArray(8 * 1024)

            try {
                while (byteStream.read(buffer).also { read = it } != -1) {
                    outputStream.write(buffer, 0, read)
                    bytesReadTotal += read
                    // 更新下载进度
                    onDownloadProgress(bytesReadTotal, contentLength)
                }
                outputStream.flush()
            } finally {
                outputStream.close()
                byteStream.close()
            }
            
            // 下载完成，调用成功回调
            onSuccess(apkFile)
        }catch (e: Exception){
            Log.e("AppUpdateService", "Download failed", e)
            onFailed()
        }
    }
}