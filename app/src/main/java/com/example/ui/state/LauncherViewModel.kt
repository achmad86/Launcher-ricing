package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.media.MediaStateStore
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherConfig
import com.example.data.model.MediaPlaybackState
import com.example.data.model.NeofetchLogo
import com.example.data.model.SystemStats
import com.example.data.model.WidgetType
import com.example.ui.theme.RiceFontId
import com.example.ui.theme.RiceThemeId
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class ActiveOverlay {
    NONE,
    APP_DRAWER,
    LAUNCHER_MENU,
    SETTINGS,
    WIDGET_MANAGER,
    LOGO_PICKER,
    THEME_PICKER
}

class LauncherViewModel(
    application: Application,
    private val container: AppContainer
) : AndroidViewModel(application) {

    private val _activeWorkspace = MutableStateFlow(1)

    val config: StateFlow<LauncherConfig> = combine(
        container.preferencesRepository.configFlow,
        _activeWorkspace
    ) { saved, workspace ->
        saved.copy(activeWorkspace = workspace)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherConfig()
    )

    private val _systemStats = MutableStateFlow(container.systemStatsRepository.snapshot())
    val systemStats: StateFlow<SystemStats> = _systemStats.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredApps: StateFlow<List<InstalledApp>> = combine(
        _installedApps,
        _searchQuery
    ) { apps, query ->
        val q = query.trim()
        if (q.isEmpty()) apps
        else apps.filter {
            it.label.contains(q, ignoreCase = true) ||
                it.packageName.contains(q, ignoreCase = true)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val mediaState: StateFlow<MediaPlaybackState> = MediaStateStore.state

    private val _overlay = MutableStateFlow(ActiveOverlay.NONE)
    val overlay: StateFlow<ActiveOverlay> = _overlay.asStateFlow()

    private val _notesSavedFlash = MutableStateFlow(true)
    val notesSavedFlash: StateFlow<Boolean> = _notesSavedFlash.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var saveNotesJob: Job? = null

    init {
        refreshInstalledApps()
        startSystemPolling()
    }

    private fun startSystemPolling() {
        viewModelScope.launch {
            while (isActive) {
                _systemStats.value = container.systemStatsRepository.snapshot()
                MediaStateStore.refresh(getApplication())
                delay(2_500L)
            }
        }
    }

    fun refreshNow() {
        _systemStats.value = container.systemStatsRepository.snapshot()
        MediaStateStore.refresh(getApplication())
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = container.appRepository.loadInstalledApps()
            _installedApps.value = apps
            val defaults = container.appRepository.pickDefaultDockPackages(apps)
            container.preferencesRepository.setPinnedPackagesIfEmpty(defaults)
        }
    }

    fun selectWorkspace(workspace: Int) {
        _activeWorkspace.value = workspace.coerceIn(1, 4)
    }

    fun openOverlay(target: ActiveOverlay) {
        _overlay.value = target
    }

    fun closeOverlay() {
        _overlay.value = ActiveOverlay.NONE
        _searchQuery.value = ""
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun launchApp(app: InstalledApp) {
        val ok = container.appRepository.launchApp(app)
        if (!ok) {
            showToast("Failed to exec ${app.label}")
        } else if (_overlay.value == ActiveOverlay.APP_DRAWER) {
            closeOverlay()
        }
    }

    fun openAppInfo(packageName: String) {
        container.appRepository.openAppInfo(packageName)
    }

    fun toggleDockPin(packageName: String) {
        viewModelScope.launch {
            container.preferencesRepository.togglePinnedPackage(packageName)
            showToast("Updated dock pins")
        }
    }

    fun selectTheme(themeId: RiceThemeId) {
        viewModelScope.launch {
            container.preferencesRepository.setTheme(themeId)
            showToast("theme -> ${themeId.displayName}")
        }
    }

    fun selectFont(fontId: RiceFontId) {
        viewModelScope.launch {
            container.preferencesRepository.setFont(fontId)
            showToast("font -> ${fontId.displayName}")
        }
    }

    fun selectNeofetchLogo(logo: NeofetchLogo) {
        viewModelScope.launch {
            container.preferencesRepository.setNeofetchLogo(logo)
            showToast("logo -> ${logo.displayName}")
        }
    }

    fun setGlassAlpha(alpha: Float) {
        viewModelScope.launch {
            container.preferencesRepository.setGlassAlpha(alpha)
        }
    }

    fun setWallpaperDimAlpha(alpha: Float) {
        viewModelScope.launch {
            container.preferencesRepository.setWallpaperDimAlpha(alpha)
        }
    }

    fun setCornerRadiusDp(radius: Int) {
        viewModelScope.launch {
            container.preferencesRepository.setCornerRadiusDp(radius)
        }
    }

    fun setWidgetVisible(type: WidgetType, visible: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.setWidgetVisible(type, visible)
        }
    }

    fun setWidgetWorkspace(type: WidgetType, workspace: Int) {
        viewModelScope.launch {
            container.preferencesRepository.setWidgetWorkspace(type, workspace)
        }
    }

    fun setShowAllOnWorkspaceOne(showAll: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.setShowAllOnWorkspaceOne(showAll)
        }
    }

    fun onNotesChanged(newText: String) {
        _notesSavedFlash.value = false
        saveNotesJob?.cancel()
        saveNotesJob = viewModelScope.launch {
            delay(450L)
            container.preferencesRepository.saveNotes(newText)
            _notesSavedFlash.value = true
        }
    }

    fun saveNotesImmediately(text: String) {
        saveNotesJob?.cancel()
        viewModelScope.launch {
            container.preferencesRepository.saveNotes(text)
            _notesSavedFlash.value = true
            showToast("[ Wrote ${text.lines().size} lines to ~/notes.txt ]")
        }
    }

    fun mediaPlayPause() = MediaStateStore.togglePlayPause(getApplication())
    fun mediaNext() = MediaStateStore.skipNext(getApplication())
    fun mediaPrevious() = MediaStateStore.skipPrevious(getApplication())

    fun openNotificationAccessSettings() {
        container.appRepository.openNotificationListenerSettings()
    }

    fun openDefaultHomeSettings() {
        container.appRepository.openDefaultHomeSettings()
    }

    fun openWifiSettings() {
        container.appRepository.openWifiSettings()
    }

    fun openBluetoothSettings() {
        container.appRepository.openBluetoothSettings()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private fun showToast(message: String) {
        _statusMessage.value = message
    }

    class Factory(
        private val application: Application,
        private val container: AppContainer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LauncherViewModel(application, container) as T
        }
    }
}
