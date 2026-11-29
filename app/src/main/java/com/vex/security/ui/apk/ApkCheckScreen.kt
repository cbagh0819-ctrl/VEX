package com.vex.security.ui.apk

import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vex.security.repository.ThreatRepository
import com.vex.security.scanner.ApkScanManager
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexPlumVerticalDivider
import com.vex.security.ui.components.VexPrimaryButton
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexHairlineLight
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlum
import com.vex.security.ui.theme.VexPlumSurfaceAlt
import com.vex.security.ui.theme.VexTextDark
import com.vex.security.ui.theme.VexTextMuted
import com.vex.security.ui.theme.VexWhite
import com.vex.security.utils.DeviceIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class InstalledAppUiItem(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val permissionCount: Int,
    val packageInfo: PackageInfo,
    val iconBitmap: Bitmap?
)

internal fun drawableToBitmap(drawable: Drawable): Bitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
        return drawable.bitmap
    }
    val w = drawable.intrinsicWidth.coerceAtLeast(64)
    val h = drawable.intrinsicHeight.coerceAtLeast(64)
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}

@Composable
fun ApkCheckScreen(
    onBack: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = APK FILE SCAN, 1 = INSTALLED APPS
    var installedApps by remember { mutableStateOf<List<InstalledAppUiItem>>(emptyList()) }
    var isLoadingApps by remember { mutableStateOf(true) }
    var isScanningApk by remember { mutableStateOf(false) }
    var scanningPkg by remember { mutableStateOf<String?>(null) }
    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        installedApps = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            packages.mapNotNull { pkg ->
                val appInfo = pkg.applicationInfo ?: return@mapNotNull null
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                if (isSystem && pkg.packageName != context.packageName) return@mapNotNull null
                val appName = runCatching { appInfo.loadLabel(pm).toString() }.getOrDefault(pkg.packageName)
                val iconBmp = runCatching { drawableToBitmap(appInfo.loadIcon(pm)) }.getOrNull()
                InstalledAppUiItem(
                    packageName = pkg.packageName,
                    appName = appName,
                    versionName = pkg.versionName ?: "1.0",
                    permissionCount = pkg.requestedPermissions?.size ?: 0,
                    packageInfo = pkg,
                    iconBitmap = iconBmp
                )
            }.sortedBy { it.appName.lowercase() }
        }
        isLoadingApps = false
    }

    val apkPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isScanningApk = true
                val result = ApkScanManager.scan(context, uri)
                withContext(Dispatchers.IO) {
                    runCatching {
                        ThreatRepository.sendThreatEvent(
                            context = context,
                            deviceId = DeviceIdentity.getDeviceId(context),
                            threatType = "APK_TROJAN_CHECK",
                            riskScore = result.riskScore,
                            riskLevel = result.riskLevel,
                            action = result.action,
                            status = if (result.riskScore >= 50) "OPEN" else "RESOLVED",
                            indicators = result.indicators,
                            source = result.packageName ?: result.metadata.fileName,
                            explanation = result.explanation.reasons.firstOrNull() ?: "",
                            recommendation = result.explanation.recommendation
                        )
                    }
                }
                isScanningApk = false
                onOpenDetail()
            }
        }
    }

    val filteredApps = remember(installedApps, searchQuery) {
        if (searchQuery.isBlank()) installedApps
        else installedApps.filter {
            it.appName.contains(searchQuery, ignoreCase = true) ||
                it.packageName.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        VexSubScreenHeader(
            title = "APK & APP",
            accentWord = "CHECK",
            subtitle = "Deep Permission & Certificate Trojan Inspector",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Segmented Pill Toggle
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = VexPlum,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("APK FILE SCAN", "INSTALLED APPS").forEachIndexed { idx, label ->
                            val selected = selectedTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) VexCrimson else VexPlum)
                                    .clickable { selectedTab = idx }
                                    .padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) VexWhite else VexLavender,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Hero APK Drop Card (Shown primarily on Tab 0)
            if (selectedTab == 0) {
                item {
                    VexPlumCard(
                        cornerRadius = 22.dp,
                        showWaveGlow = true,
                        waveColor = VexCrimson
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = VexPlumSurfaceAlt,
                                    border = BorderStroke(2.dp, VexCrimson),
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Android,
                                            contentDescription = null,
                                            tint = VexWhite,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(14.dp))
                                VexPlumVerticalDivider(height = 54.dp)
                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "SCAN ANY APK PACKAGE",
                                        color = VexWhite,
                                        fontWeight = FontWeight.Black,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Audit sideloaded APKs for Accessibility abuse, hidden overlays, & SMS hijack.",
                                        color = VexLavender,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            VexPrimaryButton(
                                text = if (isScanningApk) "ANALYZING APK..." else "CHOOSE APK FROM STORAGE",
                                icon = Icons.Default.FileOpen,
                                enabled = !isScanningApk,
                                onClick = {
                                    apkPicker.launch(
                                        arrayOf(
                                            "application/vnd.android.package-archive",
                                            "application/octet-stream",
                                            "*/*"
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // INSTALLED APPS Header + Search Toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INSTALLED APPS (${filteredApps.size})",
                        color = VexTextDark,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 14.sp
                    )

                    Surface(
                        shape = CircleShape,
                        color = VexPlum,
                        modifier = Modifier.size(36.dp)
                    ) {
                        IconButton(
                            onClick = {
                                searchVisible = !searchVisible
                                if (!searchVisible) searchQuery = ""
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (searchVisible) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = "Search Installed Apps",
                                tint = VexWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (searchVisible) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search package or app name...", color = VexTextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VexCrimson,
                            unfocusedBorderColor = VexHairlineLight,
                            focusedTextColor = VexTextDark,
                            unfocusedTextColor = VexTextDark
                        )
                    )
                }
            }

            if (isLoadingApps) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = VexCrimson)
                    }
                }
            } else {
                items(filteredApps, key = { it.packageName }) { app ->
                    VexPlumCard(cornerRadius = 18.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = VexPlumSurfaceAlt,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (app.iconBitmap != null) {
                                        Image(
                                            bitmap = app.iconBitmap.asImageBitmap(),
                                            contentDescription = app.appName,
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Android,
                                            contentDescription = null,
                                            tint = VexWhite,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))
                            VexPlumVerticalDivider(height = 40.dp)
                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.appName,
                                    color = VexWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.packageName,
                                    color = VexLavender,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "v${app.versionName} • ${app.permissionCount} perms",
                                    color = VexLavender.copy(alpha = 0.75f),
                                    fontSize = 10.5.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            val isCurrentScanning = scanningPkg == app.packageName
                            Button(
                                onClick = {
                                    scope.launch {
                                        scanningPkg = app.packageName
                                        val res = withContext(Dispatchers.IO) {
                                            ApkScanManager.scanInstalledPackage(context, app.packageInfo)
                                        }
                                        withContext(Dispatchers.IO) {
                                            runCatching {
                                                ThreatRepository.sendThreatEvent(
                                                    context = context,
                                                    deviceId = DeviceIdentity.getDeviceId(context),
                                                    threatType = "APK_TROJAN_CHECK",
                                                    riskScore = res.riskScore,
                                                    riskLevel = res.riskLevel,
                                                    action = res.action,
                                                    status = if (res.riskScore >= 50) "OPEN" else "RESOLVED",
                                                    indicators = res.indicators,
                                                    source = app.packageName,
                                                    explanation = res.explanation.reasons.firstOrNull() ?: "",
                                                    recommendation = res.explanation.recommendation
                                                )
                                            }
                                        }
                                        scanningPkg = null
                                        onOpenDetail()
                                    }
                                },
                                enabled = scanningPkg == null,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = VexCrimson),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(
                                    text = if (isCurrentScanning) "..." else "SCAN",
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 11.sp,
                                    color = VexWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
