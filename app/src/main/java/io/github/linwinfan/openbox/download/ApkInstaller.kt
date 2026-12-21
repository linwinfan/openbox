package io.github.linwinfan.openbox.download

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * 调起系统安装器安装下载好的 APK；以及打开源码仓库/主页链接。
 */
object ApkInstaller {

    fun install(context: Context, apk: File): Boolean = try {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apk,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }

    fun openUrl(context: Context, url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        return try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    /** 已安装时返回已装版本号，未安装返回 null */
    fun installedVersionName(context: Context, packageName: String?): String? {
        if (packageName.isNullOrBlank()) return null
        return try {
            val pm = context.packageManager
            val info = pm.getPackageInfo(packageName, 0)
            info.versionName
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }
}
