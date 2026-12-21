package io.github.linwinfan.openbox.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.linwinfan.openbox.data.AppEntry
import io.github.linwinfan.openbox.data.StoreIndex
import io.github.linwinfan.openbox.data.StoreRepository
import io.github.linwinfan.openbox.download.ApkDownloader
import io.github.linwinfan.openbox.download.ApkInstaller
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {

    data class UiState(
        val index: StoreIndex? = null,
        val loading: Boolean = false,
        /** 索引来自缓存或内置种子（离线提示用） */
        val offline: Boolean = false,
        val loadError: String? = null,
    )

    sealed interface DlState {
        data object Idle : DlState
        data class Downloading(val done: Long, val total: Long) : DlState
        data object Verifying : DlState
        data class Ready(val file: File) : DlState
        data class Error(val message: String) : DlState
    }

    private val httpClient = okhttp3.OkHttpClient.Builder()
        .connectTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
        // APK 通常较大、链路可能慢：读超时放宽到单次读取 2 分钟
        .readTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val repository = StoreRepository(application, httpClient)
    private val downloader = ApkDownloader(httpClient)

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _category = MutableStateFlow<String?>(null)
    val category: StateFlow<String?> = _category.asStateFlow()

    private val _downloads = MutableStateFlow<Map<String, DlState>>(emptyMap())
    val downloads: StateFlow<Map<String, DlState>> = _downloads.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, loadError = null) }
            when (val result = repository.load()) {
                is StoreRepository.LoadResult.Network -> _uiState.update {
                    it.copy(index = result.index, loading = false, offline = false)
                }
                is StoreRepository.LoadResult.Cache -> _uiState.update {
                    it.copy(index = result.index, loading = false, offline = true)
                }
                is StoreRepository.LoadResult.Seed -> _uiState.update {
                    it.copy(index = result.index, loading = false, offline = true)
                }
                is StoreRepository.LoadResult.Failed -> _uiState.update {
                    it.copy(loading = false, loadError = result.message)
                }
            }
        }
    }

    fun onQueryChange(q: String) {
        _query.value = q
    }

    fun onCategoryChange(c: String?) {
        _category.value = c
    }

    fun startDownload(app: AppEntry) {
        viewModelScope.launch {
            _downloads.update { it + (app.stableId to DlState.Downloading(0, -1)) }
            val dir = File(getApplication<Application>().filesDir, "downloads")
            val file = downloader.download(app, dir) { event ->
                when (event) {
                    is ApkDownloader.Event.Progress -> _downloads.update {
                        it + (app.stableId to DlState.Downloading(event.done, event.total))
                    }
                    is ApkDownloader.Event.Verifying -> _downloads.update {
                        it + (app.stableId to DlState.Verifying)
                    }
                    is ApkDownloader.Event.Failed -> _downloads.update {
                        it + (app.stableId to DlState.Error(event.message))
                    }
                    is ApkDownloader.Event.Done -> Unit
                }
            }
            if (file != null) {
                _downloads.update { it + (app.stableId to DlState.Ready(file)) }
            }
        }
    }

    fun install(app: AppEntry) {
        val st = _downloads.value[app.stableId]
        if (st is DlState.Ready) {
            ApkInstaller.install(getApplication(), st.file)
        }
    }
}
