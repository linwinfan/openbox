package io.github.linwinfan.openbox.data

import android.content.Context
import com.google.gson.Gson
import io.github.linwinfan.openbox.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

/**
 * 商店索引加载：网络 → 本地缓存 → 内置种子，三级降级。
 * 仓库即后端：store.json 放在 GitHub 仓库里，raw 链接直连。
 */
class StoreRepository(
    private val context: Context,
    private val client: OkHttpClient,
) {
    sealed interface LoadResult {
        data class Network(val index: StoreIndex) : LoadResult
        data class Cache(val index: StoreIndex) : LoadResult
        data class Seed(val index: StoreIndex) : LoadResult
        data class Failed(val message: String) : LoadResult
    }

    private val storeUrl: String get() = BuildConfig.STORE_JSON_URL
    private val cacheFile: File get() = File(context.filesDir, "store-cache.json")

    suspend fun load(): LoadResult = withContext(Dispatchers.IO) {
        // 1. 网络
        if (storeUrl.isNotBlank()) {
            try {
                val request = Request.Builder().url(storeUrl).build()
                client.newCall(request).execute().use { resp ->
                    val body = resp.body?.string()
                    if (resp.isSuccessful && body != null) {
                        val index = Gson().fromJson(body, StoreIndex::class.java)
                        cacheFile.writeText(body)
                        return@withContext LoadResult.Network(index)
                    }
                }
            } catch (e: Exception) {
                // 落到缓存
                android.util.Log.w("OpenBox", "网络拉取索引失败，降级缓存/种子", e)
            }
        }
        // 2. 本地缓存
        try {
            if (cacheFile.exists()) {
                val index = Gson().fromJson(cacheFile.readText(), StoreIndex::class.java)
                return@withContext LoadResult.Cache(index)
            }
        } catch (_: Exception) {
        }
        // 3. 内置种子（随 APK 分发，保证离线也能看到初始列表）
        try {
            context.assets.open("store_seed.json").bufferedReader().use { reader ->
                val index = Gson().fromJson(reader.readText(), StoreIndex::class.java)
                return@withContext LoadResult.Seed(index)
            }
        } catch (e: Exception) {
            return@withContext LoadResult.Failed(e.message ?: "索引加载失败")
        }
    }
}
