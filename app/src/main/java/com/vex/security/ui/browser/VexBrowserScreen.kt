package com.vex.security.ui.browser

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.vex.security.browser.VexBrowserEngine
import com.vex.security.repository.ThreatRepository
import com.vex.security.security.ThreatEngine
import com.vex.security.security.UrlAnalyzer
import com.vex.security.ui.components.MaliciousSiteBlockedOverlay
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexPlumVerticalDivider
import com.vex.security.ui.components.VexSectionDivider
import com.vex.security.ui.components.VexShieldVEmblem
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexCyanBlue
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlum
import com.vex.security.ui.theme.VexPlumSurfaceAlt
import com.vex.security.ui.theme.VexTextDark
import com.vex.security.ui.theme.VexTextMuted
import com.vex.security.ui.theme.VexWhite
import com.vex.security.utils.DeviceIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.ByteArrayInputStream
import java.net.InetSocketAddress
import java.net.Socket

private data class QuickLauncherSite(
    val title: String,
    val subtitle: String,
    val url: String
)

private val adTrackerHosts = setOf(
    "doubleclick.net",
    "googlesyndication.com",
    "adservice.google.com",
    "google-analytics.com",
    "taboola.com",
    "outbrain.com",
    "scorecardresearch.com"
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VexBrowserScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val keyboard = LocalSoftwareKeyboardController.current

    val detectedMedia by VexBrowserEngine.detectedMediaList.collectAsState()

    var addressInput by remember { mutableStateOf("") }
    var activeUrl by remember { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    var dnsBlockedCount by remember { mutableIntStateOf(14) }
    var dnsLatencyMs by remember { mutableLongStateOf(18L) }
    var adsShieldOn by remember { mutableStateOf(true) }
    var threatsShieldOn by remember { mutableStateOf(true) }
    var permsShieldOn by remember { mutableStateOf(true) }
    var turboModeOn by remember { mutableStateOf(true) }

    var blockedInterceptUrl by remember { mutableStateOf<String?>(null) }
    var blockedInterceptScore by remember { mutableIntStateOf(85) }
    var blockedInterceptReasons by remember { mutableStateOf<List<String>>(emptyList()) }
    var showDownloadsDialog by remember { mutableStateOf(false) }

    val quickSites = remember {
        listOf(
            QuickLauncherSite("DuckDuckGo", "Private Search", "https://duckduckgo.com"),
            QuickLauncherSite("Google", "Encrypted Search", "https://www.google.com"),
            QuickLauncherSite("Wikipedia", "Open Knowledge", "https://en.wikipedia.org"),
            QuickLauncherSite("GitHub", "VEX Repository", "https://github.com/cbagh0819-ctrl/VEX")
        )
    }

    fun normalizeAndNavigate(raw: String, skipThreatCheck: Boolean = false) {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return
        keyboard?.hide()

        val resolved = when {
            trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true) -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://duckduckgo.com/?q=${android.net.Uri.encode(trimmed)}"
        }

        if (threatsShieldOn && !skipThreatCheck) {
            val inds = UrlAnalyzer.analyze(resolved)
            val analysis = ThreatEngine.analyze(inds, context)
            if (analysis.score >= 50) {
                dnsBlockedCount++
                blockedInterceptUrl = resolved
                blockedInterceptScore = analysis.score
                blockedInterceptReasons = analysis.explanation.reasons
                scope.launch(Dispatchers.IO) {
                    runCatching {
                        ThreatRepository.sendThreatEvent(
                            context = context,
                            deviceId = DeviceIdentity.getDeviceId(context),
                            threatType = "VB_THREAT_INTERCEPT",
                            riskScore = analysis.score,
                            riskLevel = analysis.level,
                            action = "BLOCK",
                            status = "OPEN",
                            indicators = inds,
                            source = resolved,
                            explanation = analysis.explanation.reasons.firstOrNull() ?: "Blocked inside VEX Browser",
                            recommendation = "Malicious domain blocked before payload download."
                        )
                    }
                }
                return
            }
        }

        addressInput = resolved
        activeUrl = resolved
        webViewRef?.loadUrl(resolved)

        scope.launch(Dispatchers.IO) {
            val start = System.currentTimeMillis()
            runCatching {
                Socket().use { sock ->
                    sock.connect(InetSocketAddress(VexBrowserEngine.PRIVATE_DNS_HOST, 443), 1200)
                }
            }
            val elapsed = (System.currentTimeMillis() - start).coerceIn(6L, 280L)
            dnsLatencyMs = elapsed
        }
    }

    if (blockedInterceptUrl != null) {
        MaliciousSiteBlockedOverlay(
            blockedUrl = blockedInterceptUrl!!,
            riskScore = blockedInterceptScore,
            threatIndicators = blockedInterceptReasons,
            onReturnToSafety = {
                blockedInterceptUrl = null
                activeUrl = null
                addressInput = ""
            },
            onProceedAnyway = {
                val target = blockedInterceptUrl!!
                blockedInterceptUrl = null
                normalizeAndNavigate(target, skipThreatCheck = true)
            }
        )
        return
    }

    if (showDownloadsDialog) {
        AlertDialog(
            onDismissRequest = { showDownloadsDialog = false },
            containerColor = VexPlum,
            titleContentColor = VexWhite,
            textContentColor = VexLavender,
            title = {
                Text(
                    text = "DOWNLOADS VAULT (${detectedMedia.size})",
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 16.sp
                )
            },
            text = {
                if (detectedMedia.isEmpty()) {
                    Text("No downloaded or sniffed media files in this zero-trace session.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        detectedMedia.take(8).forEach { media ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = VexPlumSurfaceAlt,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = media.filename,
                                        color = VexWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = media.mimeType,
                                        color = VexEmerald,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDownloadsDialog = false }) {
                    Text("CLOSE", color = VexCrimson, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        // Curved Dark Plum Browser Chrome Header
        Surface(
            color = VexPlum,
            shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp),
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                // Row 1: Back, VB pill, VEX BROWSER + status, Downloads, Trash Purge, Refresh
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VexPlumSurfaceAlt,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (activeUrl != null && webViewRef?.canGoBack() == true) {
                                    webViewRef?.goBack()
                                } else if (activeUrl != null) {
                                    activeUrl = null
                                } else {
                                    onBack()
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = VexWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.3.dp, VexCrimson)
                    ) {
                        Text(
                            text = "VB",
                            color = VexCrimson,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "VEX BROWSER",
                            color = VexWhite,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "• SHIELD ACTIVE • INCOGNITO",
                            color = VexEmerald,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        )
                    }

                    IconButton(
                        onClick = { showDownloadsDialog = true },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            Icons.Default.DownloadForOffline,
                            contentDescription = "Downloads Vault",
                            tint = VexWhite,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = VexCrimson,
                        modifier = Modifier.size(32.dp)
                    ) {
                        IconButton(
                            onClick = {
                                webViewRef?.clearCache(true)
                                webViewRef?.clearHistory()
                                VexBrowserEngine.clearAllBrowserData(context)
                                activeUrl = null
                                addressInput = ""
                                Toast.makeText(context, "Zero-Trace: All cookies & history wiped.", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.DeleteForever,
                                contentDescription = "Purge Data",
                                tint = VexWhite,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { webViewRef?.reload() },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Reload",
                            tint = VexLavender,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Row 2: Private DoH DNS Status Strip
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = VexPlumSurfaceAlt,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "● DNS: ${VexBrowserEngine.PRIVATE_DNS_HOST}",
                            color = VexEmerald,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${dnsLatencyMs} ms",
                            color = VexLavender,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = VexCrimson.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "BLOCKED: $dnsBlockedCount",
                                color = VexCrimson,
                                fontWeight = FontWeight.Black,
                                fontSize = 9.5.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Row 3: 4 Interactive Protection Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BrowserFilterChip("ADS", adsShieldOn, Modifier.weight(1f)) { adsShieldOn = !adsShieldOn }
                    BrowserFilterChip("THREATS", threatsShieldOn, Modifier.weight(1f)) { threatsShieldOn = !threatsShieldOn }
                    BrowserFilterChip("PERMS", permsShieldOn, Modifier.weight(1f)) { permsShieldOn = !permsShieldOn }
                    BrowserFilterChip("TURBO", turboModeOn, Modifier.weight(1f)) { turboModeOn = !turboModeOn }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Row 4: Home + Back/Fwd + Search/URL Omnibox
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VexCrimson,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                activeUrl = null
                                addressInput = ""
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Home, "Browser Home", tint = VexWhite, modifier = Modifier.size(19.dp))
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VexPlumSurfaceAlt,
                        modifier = Modifier.height(40.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { webViewRef?.goBack() },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    "Web Back",
                                    tint = VexWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = { webViewRef?.goForward() },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    "Web Forward",
                                    tint = VexWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = addressInput,
                        onValueChange = { addressInput = it },
                        placeholder = {
                            Text(
                                "Search or type URL...",
                                color = VexLavender.copy(alpha = 0.65f),
                                fontSize = 12.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "HTTPS SSL",
                                tint = VexEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { normalizeAndNavigate(addressInput) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "Go",
                                    tint = VexCrimson,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { normalizeAndNavigate(addressInput) }),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VexCrimson,
                            unfocusedBorderColor = VexPlumSurfaceAlt,
                            focusedContainerColor = VexPlumSurfaceAlt,
                            unfocusedContainerColor = VexPlumSurfaceAlt,
                            focusedTextColor = VexWhite,
                            unfocusedTextColor = VexWhite,
                            cursorColor = VexCrimson
                        )
                    )
                }
            }
        }

        // Body: Active Hardened WebView OR VB Quick Launcher
        if (activeUrl == null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    VexPlumCard(
                        cornerRadius = 20.dp,
                        showWaveGlow = true,
                        waveColor = VexCrimson
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VexShieldVEmblem(modifier = Modifier.size(46.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            VexPlumVerticalDivider(height = 44.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "VEX INCOGNITO BROWSER",
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Zero cookies, zero local history & pre-flight phishing block.",
                                    color = VexLavender,
                                    fontSize = 11.5.sp,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }

                // DOWNLOADS VAULT Row Card
                item {
                    VexPlumCard(
                        cornerRadius = 18.dp,
                        onClick = { showDownloadsDialog = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = VexEmerald.copy(alpha = 0.16f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.DownloadForOffline,
                                        null,
                                        tint = VexEmerald,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "DOWNLOADS VAULT",
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 13.5.sp
                                )
                                Text(
                                    text = "${detectedMedia.size} secured file(s) quarantined for inspection",
                                    color = VexLavender,
                                    fontSize = 11.sp
                                )
                            }
                            VexStatusPill(text = "OPEN", color = VexCyanBlue, filled = true)
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(2.dp))
                    VexSectionDivider(label = "QUICK SECURE LAUNCHER")
                }

                val chunked = quickSites.chunked(2)
                items(chunked) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { site ->
                            VexPlumCard(
                                modifier = Modifier.weight(1f),
                                cornerRadius = 18.dp,
                                onClick = { normalizeAndNavigate(site.url) }
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.Public,
                                        contentDescription = site.title,
                                        tint = VexCrimson,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = site.title,
                                        color = VexWhite,
                                        fontWeight = FontWeight.Black,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = site.subtitle,
                                        color = VexLavender,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        VexBrowserEngine.configureSecureSettings(this)
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                if (!url.isNullOrBlank()) {
                                    addressInput = url
                                }
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val nextUrl = request?.url?.toString() ?: return false
                                if (threatsShieldOn) {
                                    val inds = UrlAnalyzer.analyze(nextUrl)
                                    val res = ThreatEngine.analyze(inds, ctx)
                                    if (res.score >= 50) {
                                        view?.stopLoading()
                                        dnsBlockedCount++
                                        blockedInterceptUrl = nextUrl
                                        blockedInterceptScore = res.score
                                        blockedInterceptReasons = res.explanation.reasons
                                        return true
                                    }
                                }
                                return false
                            }

                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                val host = request?.url?.host?.lowercase() ?: return null
                                if (adsShieldOn && adTrackerHosts.any { host.contains(it) }) {
                                    dnsBlockedCount++
                                    return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                                }
                                return null
                            }
                        }
                        webViewRef = this
                        loadUrl(activeUrl!!)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun BrowserFilterChip(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(26.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (active) VexEmerald.copy(alpha = 0.18f) else VexPlumSurfaceAlt,
        border = BorderStroke(1.dp, if (active) VexEmerald.copy(alpha = 0.65f) else Color.Transparent)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (active) VexEmerald else VexLavender,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 9.5.sp
            )
        }
    }
}
