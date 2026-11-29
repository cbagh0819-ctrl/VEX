package com.vex.security.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.vex.security.ui.apk.ApkCheckScreen
import com.vex.security.ui.apk.AppScanDetailScreen
import com.vex.security.ui.browser.VexBrowserScreen
import com.vex.security.ui.components.VexBottomNavBar
import com.vex.security.ui.dashboard.SocDashboardScreen
import com.vex.security.ui.home.HomeScreen
import com.vex.security.ui.locker.VexLockerScreen
import com.vex.security.ui.reports.ThreatListScreen
import com.vex.security.ui.scanner.AiPhotoCheckScreen
import com.vex.security.ui.scanner.AiVideoCheckScreen
import com.vex.security.ui.scanner.CameraScanScreen
import com.vex.security.ui.scanner.FileScanScreen
import com.vex.security.ui.scanner.NoMetadataCheckScreen
import com.vex.security.ui.scanner.PhoneCheckScreen
import com.vex.security.ui.scanner.QrCheckScreen
import com.vex.security.ui.scanner.UrlScanScreen
import com.vex.security.ui.settings.SettingsScreen
import com.vex.security.ui.telecom.BombShieldScreen
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.usb.UsbOtgCheckScreen
import com.vex.security.ui.wifi.WifiCheckScreen

@Composable
fun MainScreen() {
    val backStack = remember { mutableStateListOf("home") }
    var scannedQrPayload by remember { mutableStateOf<String?>(null) }

    val currentRoute = backStack.lastOrNull() ?: "home"
    val rootTabs = remember { setOf("home", "browser", "bomb_shield", "dashboard", "settings") }

    fun navigateTo(route: String) {
        if (route == currentRoute) return
        if (route in rootTabs) {
            backStack.clear()
            if (route != "home") {
                backStack.add("home")
            }
            backStack.add(route)
        } else {
            backStack.add(route)
        }
    }

    fun popBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    BackHandler(enabled = backStack.size > 1) {
        popBack()
    }

    val showBottomBar = currentRoute != "camera_scan"

    Scaffold(
        containerColor = VexCanvas,
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            if (showBottomBar) {
                VexBottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { tabRoute -> navigateTo(tabRoute) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentRoute) {
                "home" -> HomeScreen(
                    onNavigate = { route -> navigateTo(route) }
                )
                "phone_check" -> PhoneCheckScreen(
                    onBack = { popBack() },
                    onNavigate = { route -> navigateTo(route) }
                )
                "apk_check" -> ApkCheckScreen(
                    onBack = { popBack() },
                    onOpenDetail = { navigateTo("app_scan_detail") }
                )
                "app_scan_detail" -> AppScanDetailScreen(
                    onBack = { popBack() }
                )
                "qr_check" -> QrCheckScreen(
                    initialPayload = scannedQrPayload,
                    onBack = {
                        scannedQrPayload = null
                        popBack()
                    },
                    onOpenCamera = { navigateTo("camera_scan") }
                )
                "camera_scan" -> CameraScanScreen(
                    onQrDetected = { payload ->
                        scannedQrPayload = payload
                        popBack()
                    },
                    onBack = { popBack() }
                )
                "ai_photo_check" -> AiPhotoCheckScreen(
                    onBack = { popBack() }
                )
                "ai_video_check" -> AiVideoCheckScreen(
                    onBack = { popBack() }
                )
                "wifi_check" -> WifiCheckScreen(
                    onBack = { popBack() }
                )
                "usb_otg_check" -> UsbOtgCheckScreen(
                    onBack = { popBack() },
                    onOpenSettings = { navigateTo("settings") }
                )
                "no_metadata_check" -> NoMetadataCheckScreen(
                    onBack = { popBack() }
                )
                "file_scan" -> FileScanScreen(
                    onBack = { popBack() }
                )
                "url_scan" -> UrlScanScreen(
                    onBack = { popBack() }
                )
                "bomb_shield" -> BombShieldScreen(
                    onBack = { popBack() }
                )
                "browser" -> VexBrowserScreen(
                    onBack = { popBack() }
                )
                "vex_locker" -> VexLockerScreen(
                    onBack = { popBack() }
                )
                "dashboard" -> SocDashboardScreen(
                    onBack = { popBack() },
                    onNavigate = { route -> navigateTo(route) }
                )
                "reports" -> ThreatListScreen(
                    onBack = { popBack() }
                )
                "settings" -> SettingsScreen(
                    onBack = { popBack() },
                    onOpenReports = { navigateTo("reports") }
                )
                else -> HomeScreen(
                    onNavigate = { route -> navigateTo(route) }
                )
            }
        }
    }
}
