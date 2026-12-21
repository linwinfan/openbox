package io.github.linwinfan.openbox.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.linwinfan.openbox.data.AppEntry
import io.github.linwinfan.openbox.download.ApkInstaller

/**
 * 应用详情 + 下载/安装操作弹层。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailSheet(
    app: AppEntry,
    downloadState: MainViewModel.DlState,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
    onInstall: () -> Unit,
    onOpenUrl: (String?) -> Unit,
) {
    val context = LocalContext.current
    val installedVersion = remember(app.pkgName) {
        ApkInstaller.installedVersionName(context, app.pkgName)
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 40.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIcon(app = app, size = 64.dp)
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(app.displayName, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        app.category?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        app.versionName?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                "v$it",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            app.summary?.takeIf { it.isNotBlank() }?.let {
                Spacer(Modifier.height(16.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
            app.description?.takeIf { it.isNotBlank() }?.let {
                Spacer(Modifier.height(8.dp))
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(16.dp))
            app.license?.takeIf { it.isNotBlank() }?.let { MetaLine("许可证", it) }
            app.size?.let { MetaLine("大小", it.humanBytes()) }
            app.minSdk?.let { MetaLine("最低系统", apiLabel(it)) }
            installedVersion?.let { MetaLine("已安装", "v$it（可覆盖安装）") }

            Spacer(Modifier.height(20.dp))

            when (downloadState) {
                is MainViewModel.DlState.Idle -> {
                    Button(
                        onClick = onDownload,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (installedVersion != null) "下载新版本" else "下载")
                    }
                }

                is MainViewModel.DlState.Downloading -> {
                    val done = downloadState.done
                    val total = downloadState.total
                    val barModifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                    if (total > 0) {
                        val fraction = done.toFloat() / total
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = barModifier,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "下载中 ${(fraction * 100).toInt()}%　${done.humanBytes()} / ${total.humanBytes()}",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        LinearProgressIndicator(modifier = barModifier)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "下载中…",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                is MainViewModel.DlState.Verifying -> {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "正在校验完整性…",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                is MainViewModel.DlState.Ready -> {
                    Button(
                        onClick = onInstall,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("安装")
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "下载完成，已通过校验",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                is MainViewModel.DlState.Error -> {
                    Text(
                        downloadState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onDownload,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("重新下载")
                    }
                }
            }

            if (!app.source.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { onOpenUrl(app.source) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.Code, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("源码仓库")
                }
            }
            if (!app.homepage.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { onOpenUrl(app.homepage) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("应用主页")
                }
            }
        }
    }
}

@Composable
private fun MetaLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(72.dp),
        )
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun Long.humanBytes(): String {
    val kb = 1024.0
    val mb = kb * 1024
    val gb = mb * 1024
    return when {
        this >= gb -> "%.2f GB".format(this / gb)
        this >= mb -> "%.1f MB".format(this / mb)
        this >= kb -> "%.1f KB".format(this / kb)
        else -> "$this B"
    }
}

private fun apiLabel(api: Int): String = when (api) {
    21 -> "Android 5.0"
    22 -> "Android 5.1"
    23 -> "Android 6.0"
    24 -> "Android 7.0"
    26 -> "Android 8.0"
    27 -> "Android 8.1"
    28 -> "Android 9"
    29 -> "Android 10"
    30 -> "Android 11"
    31 -> "Android 12"
    32 -> "Android 12L"
    33 -> "Android 13"
    34 -> "Android 14"
    35 -> "Android 15"
    36 -> "Android 16"
    else -> "API $api"
}
