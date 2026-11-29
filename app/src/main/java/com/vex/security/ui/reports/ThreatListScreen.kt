package com.vex.security.ui.reports

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vex.security.repository.ThreatEventsRepository
import com.vex.security.ui.components.VexPlumCard
import com.vex.security.ui.components.VexStatusPill
import com.vex.security.ui.components.VexSubScreenHeader
import com.vex.security.ui.components.riskLevelColor
import com.vex.security.ui.theme.VexCanvas
import com.vex.security.ui.theme.VexCrimson
import com.vex.security.ui.theme.VexEmerald
import com.vex.security.ui.theme.VexLavender
import com.vex.security.ui.theme.VexPlum
import com.vex.security.ui.theme.VexPlumSurfaceAlt
import com.vex.security.ui.theme.VexWhite
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ReportFilter(val label: String) {
    ALL("ALL"),
    CRITICAL("CRITICAL"),
    BLOCKED("BLOCKED"),
    SAFE("SAFE")
}

@Composable
fun ThreatListScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(true) }
    var events by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var activeFilter by remember { mutableStateOf(ReportFilter.ALL) }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val dateFormatter = remember { SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault()) }

    fun loadReports() {
        scope.launch {
            isLoading = true
            events = runCatching { ThreatEventsRepository.getEvents(context) }.getOrDefault(emptyList())
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { loadReports() }

    val filteredEvents = remember(events, activeFilter) {
        events.filter { ev ->
            val level = (ev["risk_level"] as? String ?: "SAFE").uppercase()
            val action = (ev["action"] as? String ?: "ALLOW").uppercase()
            val score = (ev["risk_score"] as? Number)?.toInt() ?: 0
            when (activeFilter) {
                ReportFilter.ALL -> true
                ReportFilter.CRITICAL -> level == "QUARANTINE" || level == "CRITICAL" || score >= 75
                ReportFilter.BLOCKED -> level == "BLOCK" || action == "BLOCK"
                ReportFilter.SAFE -> level == "SAFE"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexCanvas)
    ) {
        VexSubScreenHeader(
            title = "SECURITY REPORTS",
            accentWord = "& HISTORY",
            subtitle = "Room-Persisted Offline Incident & Forensic Audit Log",
            onBack = onBack,
            trailing = {
                Surface(shape = CircleShape, color = VexCrimson) {
                    IconButton(
                        onClick = { if (!isLoading) loadReports() },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Reports",
                            tint = VexWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        )

        // Filter Pills Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ReportFilter.entries) { filter ->
                val selected = activeFilter == filter
                val pillLabel = if (filter == ReportFilter.ALL) "ALL (${events.size})" else filter.label
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) VexCrimson else VexPlum,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { activeFilter = filter }
                ) {
                    Text(
                        text = pillLabel,
                        color = VexWhite,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = VexCrimson)
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredEvents) { ev ->
                val evId = ev["event_id"] as? String ?: "${ev.hashCode()}"
                val type = (ev["threat_type"] as? String ?: "SECURITY_EVENT").replace('_', ' ')
                val level = (ev["risk_level"] as? String ?: "SAFE").uppercase()
                val action = (ev["action"] as? String ?: "ALLOW").uppercase()
                val score = (ev["risk_score"] as? Number)?.toInt() ?: 0
                val source = ev["source"] as? String ?: "On-Device Engine"
                val explanation = ev["explanation"] as? String ?: ""
                val recommendation = ev["recommendation"] as? String ?: ""
                val timestamp = (ev["timestamp"] as? Number)?.toLong() ?: System.currentTimeMillis()
                @Suppress("UNCHECKED_CAST")
                val indicators = (ev["indicators"] as? List<String>).orEmpty()

                val accent = riskLevelColor(level)
                val isExpanded = expandedId == evId

                VexPlumCard(
                    cornerRadius = 18.dp,
                    borderColor = accent.copy(alpha = 0.55f),
                    onClick = { expandedId = if (isExpanded) null else evId }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = accent.copy(alpha = 0.16f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (level == "SAFE") Icons.Default.VerifiedUser else if (score >= 50) Icons.Default.Shield else Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = type,
                                    color = VexWhite,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$source • ${dateFormatter.format(Date(timestamp))}",
                                    color = VexLavender,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Icon(
                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = VexLavender
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RISK SCORE: $score / 100",
                                color = accent,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.5.sp
                            )
                            VexStatusPill(
                                text = "$level • $action",
                                color = accent
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = VexPlumSurfaceAlt,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Default.Psychology,
                                                null,
                                                tint = accent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "AI THREAT INTELLIGENCE",
                                                color = accent,
                                                fontWeight = FontWeight.Black,
                                                fontStyle = FontStyle.Italic,
                                                fontSize = 11.sp
                                            )
                                        }
                                        if (explanation.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = explanation,
                                                color = VexWhite,
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp
                                            )
                                        }
                                        if (recommendation.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Action: $recommendation",
                                                color = VexLavender,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                        if (indicators.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Indicators: ${indicators.joinToString(", ")}",
                                                color = VexEmerald,
                                                fontSize = 10.5.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
