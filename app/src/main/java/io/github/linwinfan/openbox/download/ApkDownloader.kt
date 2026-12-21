package io.github.linwinfan.openbox.download

import io.github.linwinfan.openbox.data.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.security.MessageDigest

/**
 * APK 下载器：流式写入临时文件 → 可选 MD5 校验 → 原子改名。
 */
class ApkDownloader(private val client: OkHttpClient) {

    sealed interface Event {
        data class Progress(val done: Long, val total: Long) : Event
        data object Verifying : Event
        data class Done(val file: File) : Event
        data class Failed(val message: String) : Event
    }

    suspend fun download(
        app: AppEntry,
        destDir: File,
        onEvent: (Event) -> Unit,
    ): File? = withContext(Dispatchers.IO) {
        val apkUrl = app.apk?.takeIf { it.isNotBlank() }
            ?: return@withContext run {
                onEvent(Event.Failed("该应用缺少下载地址"))
                null
            }
        val tmp = File(destDir, "${app.stableId}.apk.tmp")
        val target = File(destDir, "${app.stableId}.apk")
        try {
            destDir.mkdirs()
            target.delete()
            val request = Request.Builder().url(apkUrl).build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    onEvent(Event.Failed("下载失败：HTTP ${resp.code}"))
                    return@withContext null
                }
                val body = resp.body
                    ?: return@withContext run {
                        onEvent(Event.Failed("下载失败：响应体为空"))
                        null
                    }
                val total = if (body.contentLength() > 0) body.contentLength() else -1L
                tmp.outputStream().use { out ->
                    body.byteStream().use { input ->
                        val buf = ByteArray(16 * 1024)
                        var done = 0L
                        var lastEmit = 0L
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            out.write(buf, 0, n)
                            done += n
                            val now = System.currentTimeMillis()
                            if (now - lastEmit >= 120) {
                                lastEmit = now
                                onEvent(Event.Progress(done, total))
                            }
                        }
                        onEvent(Event.Progress(done, total))
                    }
                }
            }
            // MD5 校验（索引里声明了才校验）
            val expected = app.md5?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
            if (expected != null) {
                onEvent(Event.Verifying)
                val actual = md5OfFile(tmp)
                if (actual != expected) {
                    tmp.delete()
                    onEvent(Event.Failed("MD5 校验失败（期望 $expected，实际 $actual）"))
                    return@withContext null
                }
            }
            if (!tmp.renameTo(target)) {
                tmp.delete()
                onEvent(Event.Failed("保存失败：无法写入下载目录"))
                return@withContext null
            }
            onEvent(Event.Done(target))
            target
        } catch (e: Exception) {
            runCatching { tmp.delete() }
            onEvent(Event.Failed(e.message ?: e.javaClass.simpleName))
            null
        }
    }

    private fun md5OfFile(file: File): String {
        val md = MessageDigest.getInstance("MD5")
        file.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }
}
