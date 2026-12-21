package io.github.linwinfan.openbox.data

/**
 * store.json 反序列化模型（Gson 反射赋值，字段全部可空以容忍缺省）。
 * 结构参考 z0brk/netamade-releases 的 appstore.json，并扩展开源应用字段。
 */
data class StoreIndex(
    val updatedAt: String? = null,
    val notice: String? = null,
    val categories: List<String> = emptyList(),
    val apps: List<AppEntry> = emptyList(),
)

data class AppEntry(
    val id: String? = null,
    val name: String? = null,
    val category: String? = null,
    val summary: String? = null,
    val description: String? = null,
    val license: String? = null,
    /** 源码仓库地址 */
    val source: String? = null,
    /** 应用主页 */
    val homepage: String? = null,
    val versionName: String? = null,
    val versionCode: Long? = null,
    /** 应用包名（用于判断是否已安装） */
    @com.google.gson.annotations.SerializedName("package")
    val pkgName: String? = null,
    /** 要求的最低 Android API，用于提示不兼容设备 */
    val minSdk: Int? = null,
    /** 图标：绝对 URL，或相对 store.json 所在目录的路径 */
    val icon: String? = null,
    /** APK 下载地址（绝对 URL） */
    val apk: String? = null,
    /** 可选：下载后校验 */
    val md5: String? = null,
    val size: Long? = null,
    val addedAt: String? = null,
) {
    /** 稳定标识：优先 id，退化用 name */
    val stableId: String get() = id?.takeIf { it.isNotBlank() } ?: name.orEmpty()
    val displayName: String get() = name?.takeIf { it.isNotBlank() } ?: stableId
}

/** 把 store.json 里相对路径的图标解析成绝对 URL */
fun resolveIconUrl(icon: String?, storeJsonUrl: String?): String? {
    val raw = icon?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (raw.startsWith("http://") || raw.startsWith("https://")) return raw
    val base = storeJsonUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    // store.json 所在目录作为基准
    val dir = base.substringBeforeLast('/', missingDelimiterValue = "")
    if (dir.isEmpty()) return null
    return dir + "/" + raw.trimStart('/')
}
