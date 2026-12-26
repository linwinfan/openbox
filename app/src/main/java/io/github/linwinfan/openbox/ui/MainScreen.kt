package io.github.linwinfan.openbox.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import io.github.linwinfan.openbox.BuildConfig
import io.github.linwinfan.openbox.ads.Ads
import io.github.linwinfan.openbox.data.AppEntry
import io.github.linwinfan.openbox.data.resolveIconUrl
import io.github.linwinfan.openbox.download.ApkInstaller

/**
 * 主视图：搜索 + 分类筛选 + 应用网格；点按进入详情弹层下载。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val category by viewModel.category.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var detailApp by remember { mutableStateOf<AppEntry?>(null) }

    // AdMob：预加载插屏；某个应用下载完成后展示一次插屏
    LaunchedEffect(Unit) { Ads.preloadInterstitial(context) }
    val adShown = remember { mutableSetOf<String>() }
    LaunchedEffect(downloads) {
        downloads.forEach { (id, st) ->
            if (st is MainViewModel.DlState.Ready && adShown.add(id)) {
                context.findActivity()?.let { Ads.showInterstitial(it) }
            }
        }
    }

    val index = uiState.index
    val allApps = index?.apps.orEmpty()
    val categories = index?.categories.orEmpty()

    val visibleApps = remember(allApps, query, category) {
        val q = query.trim().lowercase()
        allApps.filter { app ->
            (category == null || app.category == category) &&
                (q.isEmpty() ||
                    app.displayName.lowercase().contains(q) ||
                    app.summary?.lowercase()?.contains(q) == true)
        }
    }

    Scaffold(
        bottomBar = { AdMobBanner() },
        topBar = {
            TopAppBar(
                title = { Text("开源百宝箱") },
                actions = {
                    if (uiState.offline && index != null) {
                        Text(
                            "离线缓存",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 4.dp),
                        )
                    }
                    IconButton(onClick = viewModel::refresh, enabled = !uiState.loading) {
                        Icon(Icons.Filled.Refresh, contentDescription = "刷新")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            index?.notice?.takeIf { it.isNotBlank() }?.let { notice ->
                Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        notice,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("搜索应用名称…") },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "清空")
                        }
                    }
                },
            )

            if (categories.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        FilterChip(
                            selected = category == null,
                            onClick = { viewModel.onCategoryChange(null) },
                            label = { Text("全部") },
                        )
                    }
                    items(categories) { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { viewModel.onCategoryChange(if (category == c) null else c) },
                            label = { Text(c) },
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            when {
                uiState.loading && index == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text("正在加载应用列表…", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                index == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(48.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Text("加载应用列表失败", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                uiState.loadError ?: "未知错误",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = viewModel::refresh) { Text("重试") }
                        }
                    }
                }

                visibleApps.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (allApps.isEmpty()) "商店索引为空" else "没有匹配的应用",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 116.dp),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(visibleApps, key = { it.stableId }) { app ->
                            AppCard(app = app, onClick = { detailApp = app })
                        }
                    }
                }
            }
        }
    }

    detailApp?.let { app ->
        AppDetailSheet(
            app = app,
            downloadState = downloads[app.stableId] ?: MainViewModel.DlState.Idle,
            onDismiss = { detailApp = null },
            onDownload = { viewModel.startDownload(app) },
            onInstall = { viewModel.install(app) },
            onOpenUrl = { url -> ApkInstaller.openUrl(context, url) },
        )
    }
}

@Composable
private fun AppCard(app: AppEntry, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 6.dp),
        ) {
            AppIcon(app = app, size = 52.dp)
            Spacer(Modifier.height(8.dp))
            Text(
                app.displayName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (!app.versionName.isNullOrBlank()) {
                Text(
                    app.versionName,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun AppIcon(app: AppEntry, size: Dp) {
    val iconUrl = remember(app.icon, BuildConfig.STORE_JSON_URL) {
        resolveIconUrl(app.icon, BuildConfig.STORE_JSON_URL)
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (iconUrl != null) {
            AsyncImage(
                model = iconUrl,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                error = ColorPainter(Color(0xFF00695C)),
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color(0xFF00695C)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    app.displayName.take(1).ifEmpty { "?" },
                    color = Color.White,
                    fontSize = (size.value / 2).sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/** 从 Compose LocalContext 中取出宿主 Activity（用于展示插屏广告） */
private fun Context.findActivity(): Activity? {
    var c: Context = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}
