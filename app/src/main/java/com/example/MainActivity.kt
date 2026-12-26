package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.AppDrawerOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LauncherMenuDialog
import com.example.ui.screens.LogoPickerDialog
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.ThemePickerDialog
import com.example.ui.screens.WidgetManagerDialog
import com.example.ui.state.ActiveOverlay
import com.example.ui.state.LauncherViewModel
import com.example.ui.theme.HyprRiceTheme
import com.example.ui.theme.RiceTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels {
        val app = application as HyprRiceApplication
        LauncherViewModel.Factory(app, app.container)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        setContent {
            val config by viewModel.config.collectAsStateWithLifecycle()
            val stats by viewModel.systemStats.collectAsStateWithLifecycle()
            val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
            val filteredApps by viewModel.filteredApps.collectAsStateWithLifecycle()
            val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
            val mediaState by viewModel.mediaState.collectAsStateWithLifecycle()
            val overlay by viewModel.overlay.collectAsStateWithLifecycle()
            val notesSaved by viewModel.notesSavedFlash.collectAsStateWithLifecycle()
            val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

            val btPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                viewModel.refreshNow()
                if (granted) {
                    viewModel.openBluetoothSettings()
                }
            }

            val pinnedApps = remember(installedApps, config.pinnedPackages) {
                config.pinnedPackages.mapNotNull { pkg ->
                    installedApps.firstOrNull { it.packageName == pkg }
                }
            }

            HyprRiceTheme(
                themeId = config.themeId,
                fontId = config.fontId,
                glassAlpha = config.glassAlpha,
                cornerRadiusDp = config.cornerRadiusDp
            ) {
                val palette = RiceTheme.palette

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        // Subtle translucent tint over the real Android system wallpaper
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    palette.crust.copy(alpha = config.wallpaperDimAlpha * 0.85f),
                                    palette.base.copy(alpha = config.wallpaperDimAlpha),
                                    palette.crust.copy(alpha = (config.wallpaperDimAlpha + 0.08f).coerceAtMost(0.85f))
                                )
                            )
                        )
                ) {
                    HomeScreen(
                        config = config,
                        stats = stats,
                        mediaState = mediaState,
                        pinnedApps = pinnedApps,
                        notesSaved = notesSaved,
                        onMenuClick = { viewModel.openOverlay(ActiveOverlay.LAUNCHER_MENU) },
                        onLongPressHome = { viewModel.openOverlay(ActiveOverlay.LAUNCHER_MENU) },
                        onWorkspaceSelect = viewModel::selectWorkspace,
                        onWifiClick = viewModel::openWifiSettings,
                        onBluetoothClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                                ContextCompat.checkSelfPermission(
                                    this@MainActivity,
                                    Manifest.permission.BLUETOOTH_CONNECT
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                btPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                            } else {
                                viewModel.openBluetoothSettings()
                            }
                        },
                        onNeofetchLogoClick = { viewModel.openOverlay(ActiveOverlay.LOGO_PICKER) },
                        onNotesChange = viewModel::onNotesChanged,
                        onNotesSave = viewModel::saveNotesImmediately,
                        onMediaPrevious = viewModel::mediaPrevious,
                        onMediaPlayPause = viewModel::mediaPlayPause,
                        onMediaNext = viewModel::mediaNext,
                        onGrantMediaAccess = viewModel::openNotificationAccessSettings,
                        onLaunchApp = viewModel::launchApp,
                        onOpenDrawer = { viewModel.openOverlay(ActiveOverlay.APP_DRAWER) },
                        onOpenWidgetManager = { viewModel.openOverlay(ActiveOverlay.WIDGET_MANAGER) }
                    )

                    // App Drawer Overlay
                    AnimatedVisibility(
                        visible = overlay == ActiveOverlay.APP_DRAWER,
                        enter = fadeIn() + slideInVertically { it / 6 },
                        exit = fadeOut() + slideOutVertically { it / 6 }
                    ) {
                        AppDrawerOverlay(
                            apps = filteredApps,
                            pinnedPackages = config.pinnedPackages,
                            searchQuery = searchQuery,
                            onSearchQueryChange = viewModel::onSearchQueryChange,
                            onLaunchApp = viewModel::launchApp,
                            onTogglePin = viewModel::toggleDockPin,
                            onAppInfo = viewModel::openAppInfo,
                            onRefresh = viewModel::refreshInstalledApps,
                            onDismiss = viewModel::closeOverlay
                        )
                    }

                    // Settings Overlay
                    AnimatedVisibility(
                        visible = overlay == ActiveOverlay.SETTINGS,
                        enter = fadeIn() + slideInVertically { it / 8 },
                        exit = fadeOut() + slideOutVertically { it / 8 }
                    ) {
                        SettingsSheet(
                            config = config,
                            hasNotificationAccess = mediaState.hasNotificationAccess,
                            onSelectFont = viewModel::selectFont,
                            onGlassAlphaChange = viewModel::setGlassAlpha,
                            onWallpaperDimChange = viewModel::setWallpaperDimAlpha,
                            onCornerRadiusChange = viewModel::setCornerRadiusDp,
                            onOpenThemePicker = { viewModel.openOverlay(ActiveOverlay.THEME_PICKER) },
                            onOpenLogoPicker = { viewModel.openOverlay(ActiveOverlay.LOGO_PICKER) },
                            onOpenDefaultHome = viewModel::openDefaultHomeSettings,
                            onOpenNotificationAccess = viewModel::openNotificationAccessSettings,
                            onRefreshApps = viewModel::refreshInstalledApps,
                            onDismiss = viewModel::closeOverlay
                        )
                    }

                    // Popup Dialogs
                    when (overlay) {
                        ActiveOverlay.LAUNCHER_MENU -> LauncherMenuDialog(
                            onWidgetsClick = { viewModel.openOverlay(ActiveOverlay.WIDGET_MANAGER) },
                            onThemeClick = { viewModel.openOverlay(ActiveOverlay.THEME_PICKER) },
                            onLogoClick = { viewModel.openOverlay(ActiveOverlay.LOGO_PICKER) },
                            onSettingsClick = { viewModel.openOverlay(ActiveOverlay.SETTINGS) },
                            onDismiss = viewModel::closeOverlay
                        )

                        ActiveOverlay.THEME_PICKER -> ThemePickerDialog(
                            currentTheme = config.themeId,
                            onSelectTheme = viewModel::selectTheme,
                            onDismiss = viewModel::closeOverlay
                        )

                        ActiveOverlay.LOGO_PICKER -> LogoPickerDialog(
                            currentLogo = config.neofetchLogo,
                            onSelectLogo = viewModel::selectNeofetchLogo,
                            onDismiss = viewModel::closeOverlay
                        )

                        ActiveOverlay.WIDGET_MANAGER -> WidgetManagerDialog(
                            config = config,
                            onToggleWidget = viewModel::setWidgetVisible,
                            onAssignWorkspace = viewModel::setWidgetWorkspace,
                            onToggleShowAllWs1 = viewModel::setShowAllOnWorkspaceOne,
                            onDismiss = viewModel::closeOverlay
                        )

                        else -> Unit
                    }

                    // Terminal notification toast pill
                    StatusToastPill(
                        message = statusMessage,
                        onDismiss = viewModel::clearStatusMessage,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(bottom = 86.dp)
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshNow()
        viewModel.refreshInstalledApps()
    }
}

@Composable
private fun StatusToastPill(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RiceTheme.palette

    LaunchedEffect(message) {
        if (message != null) {
            delay(2_200L)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        val shape = RoundedCornerShape(10.dp)
        Box(
            modifier = Modifier
                .clip(shape)
                .background(palette.crust.copy(alpha = 0.94f), shape)
                .border(1.dp, palette.primary.copy(alpha = 0.65f), shape)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = message.orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                color = palette.primary
            )
        }
    }
}
