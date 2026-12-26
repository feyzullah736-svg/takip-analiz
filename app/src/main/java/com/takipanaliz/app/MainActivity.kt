package com.takipanaliz.app

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.takipanaliz.app.data.OpenProfileMode
import com.takipanaliz.app.ui.TakipAnalizScreen
import com.takipanaliz.app.ui.theme.TakipAnalizTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsState()
            val snackbarHostState = remember { SnackbarHostState() }

            val zipPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri: Uri? ->
                uri?.let { viewModel.importZip(it) }
            }

            val jsonPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenMultipleDocuments()
            ) { uris: List<Uri> ->
                if (uris.isNotEmpty()) {
                    viewModel.importJsonFiles(uris)
                }
            }

            var pendingDailyEnable by remember { mutableStateOf(false) }

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted && pendingDailyEnable) {
                    viewModel.updateDailyReminder(true)
                } else if (!granted && pendingDailyEnable) {
                    viewModel.updateDailyReminder(false)
                }
                pendingDailyEnable = false
            }

            LaunchedEffect(Unit) {
                viewModel.events.collect { event ->
                    when (event) {
                        // Bildirim çubuğu sonraki profilin açılmasını bekletmesin.
                        is UiEvent.Message -> launch {
                            val result = snackbarHostState.showSnackbar(
                                message = event.text,
                                actionLabel = if (event.undoUsername != null) "Geri Al" else null,
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed && event.undoUsername != null) {
                                viewModel.toggleUnfollowed(event.undoUsername, fromQueue = false)
                            }
                        }
                        is UiEvent.Error -> {
                            snackbarHostState.showSnackbar(
                                message = event.text,
                                duration = SnackbarDuration.Long
                            )
                        }
                        is UiEvent.OpenProfile -> openInstagramProfile(
                            username = event.username,
                            mode = viewModel.uiState.value.settings.openProfileMode
                        )
                    }
                }
            }

            TakipAnalizTheme(themeMode = state.settings.themeMode) {
                TakipAnalizScreen(
                    state = state,
                    snackbarHostState = snackbarHostState,
                    onPickZip = {
                        zipPicker.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream"))
                    },
                    onPickJson = {
                        jsonPicker.launch(arrayOf("application/json", "text/plain", "*/*"))
                    },
                    onLoadSample = { viewModel.loadSampleData() },
                    onSelectTab = viewModel::selectTab,
                    onSelectFilter = viewModel::selectFilter,
                    onSelectSort = viewModel::selectSort,
                    onSearchChange = viewModel::updateSearch,
                    onOpenProfile = viewModel::openProfile,
                    onToggleUnfollowed = viewModel::toggleUnfollowed,
                    onToggleWhitelist = viewModel::toggleWhitelist,
                    onOpenNextInQueue = viewModel::openNextInQueue,
                    onSkipQueue = viewModel::skipActiveQueueAccount,
                    onDismissQueue = viewModel::dismissActiveQueue,
                    onDailyLimitChange = viewModel::updateDailyLimit,
                    onOpenProfileModeChange = viewModel::updateOpenProfileMode,
                    onDailyReminderToggle = { enable ->
                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                viewModel.updateDailyReminder(true)
                            } else {
                                pendingDailyEnable = true
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            viewModel.updateDailyReminder(enable)
                        }
                    },
                    onRefreshReminderChange = { days ->
                        if (days > 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (!granted) {
                                pendingDailyEnable = false
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                        viewModel.updateRefreshReminderDays(days)
                    },
                    onThemeModeChange = viewModel::updateThemeMode,
                    onResetDailyCount = viewModel::resetDailyCount,
                    onClearAllData = viewModel::clearAllData
                )
            }
        }
    }

    private fun openInstagramProfile(username: String, mode: OpenProfileMode) {
        val clean = username.trim().removePrefix("@")
        val profileWebUri = Uri.parse("https://www.instagram.com/$clean/")

        when (mode) {
            OpenProfileMode.INSTAGRAM_APP -> {
                val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse("http://instagram.com/_u/$clean")).apply {
                    setPackage("com.instagram.android")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    startActivity(appIntent)
                } catch (_: ActivityNotFoundException) {
                    val webIntent = Intent(Intent.ACTION_VIEW, profileWebUri).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { startActivity(webIntent) }
                }
            }
            OpenProfileMode.CHOOSER -> {
                val viewIntent = Intent(Intent.ACTION_VIEW, profileWebUri)
                val chooser = Intent.createChooser(viewIntent, "@$clean profilini şununla aç").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { startActivity(chooser) }
            }
            OpenProfileMode.BROWSER -> {
                val dummyBrowserQuery = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                }
                val browserPackage = packageManager.queryIntentActivities(dummyBrowserQuery, 0)
                    .mapNotNull { it.activityInfo?.packageName }
                    .firstOrNull { it != "com.instagram.android" }

                val browserIntent = Intent(Intent.ACTION_VIEW, profileWebUri).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                    if (browserPackage != null) setPackage(browserPackage)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { startActivity(browserIntent) }
            }
        }
    }
}
