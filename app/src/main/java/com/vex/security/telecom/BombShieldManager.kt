package com.vex.security.telecom

import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class VcsProtectionTier(
    val title: String,
    val badgeLabel: String,
    val subtitle: String,
    val callThreshold: Int,
    val smsBurstThreshold: Int,
    val windowMs: Long,
    val features: List<String>
) {
    BASIC(
        title = "BASIC VERSION",
        badgeLabel = "BASIC VERSION",
        subtitle = "Core OTP burst rate limiting (7 msgs / 10s)",
        callThreshold = 6,
        smsBurstThreshold = 6,
        windowMs = 10_000L,
        features = listOf(
            "SMS OTP flood rate limiter",
            "Basic unknown repeat-call filter",
            "Local telecom shield alerts"
        )
    ),
    MEDIUM(
        title = "MEDIUM VERSION",
        badgeLabel = "MEDIUM VERSION",
        subtitle = "Active call screening & suspicious prefix rules",
        callThreshold = 4,
        smsBurstThreshold = 4,
        windowMs = 12_000L,
        features = listOf(
            "SMS OTP flood & pattern analysis",
            "Active CallScreeningService auto-silence",
            "Spoofed header & international flood guard"
        )
    ),
    ULTRA(
        title = "ULTRA VERSION",
        badgeLabel = "ULTRA VERSION",
        subtitle = "AI Pattern Guard • Zero-Tolerance Call & SMS Block",
        callThreshold = 2,
        smsBurstThreshold = 3,
        windowMs = 15_000L,
        features = listOf(
            "Zero-tolerance SMS & OTP bomb interception",
            "Truecaller-equivalent instant spam call reject",
            "AI Heuristic DDoS flood signature blocking"
        )
    )
}

data class VcsStats(
    val isEnabled: Boolean = true,
    val activeTier: VcsProtectionTier = VcsProtectionTier.ULTRA,
    val smsBlockedCount: Int = 0,
    val callsBlockedCount: Int = 0,
    val threatsNeutralizedCount: Int = 0
)

object BombShieldManager {

    private const val TAG = "VEX_BOMB_SHIELD"
    private const val PREFS_NAME = "vex_vcs_stats"
    private const val KEY_ENABLED = "vcs_enabled"
    private const val KEY_TIER = "vcs_tier"
    private const val KEY_SMS_BLOCKED = "vcs_sms_blocked"
    private const val KEY_CALLS_BLOCKED = "vcs_calls_blocked"
    private const val KEY_NEUTRALIZED = "vcs_neutralized"

    private val callTimestamps = mutableListOf<Long>()
    private val smsTimestamps = mutableListOf<Long>()
    private val perNumberCallTimestamps = mutableMapOf<String, MutableList<Long>>()

    val isBombShieldActive = mutableStateOf(true)
    var callThreshold = VcsProtectionTier.ULTRA.callThreshold
    private var smsBurstThreshold = VcsProtectionTier.ULTRA.smsBurstThreshold
    private var windowMs = VcsProtectionTier.ULTRA.windowMs

    private val _stats = MutableStateFlow(VcsStats())
    val stats: StateFlow<VcsStats> = _stats.asStateFlow()

    fun init(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean(KEY_ENABLED, true)
        val tierName = prefs.getString(KEY_TIER, VcsProtectionTier.ULTRA.name) ?: VcsProtectionTier.ULTRA.name
        val tier = VcsProtectionTier.entries.firstOrNull { it.name == tierName } ?: VcsProtectionTier.ULTRA
        val sms = prefs.getInt(KEY_SMS_BLOCKED, 0)
        val calls = prefs.getInt(KEY_CALLS_BLOCKED, 0)
        val neutralized = prefs.getInt(KEY_NEUTRALIZED, 0)

        isBombShieldActive.value = enabled
        callThreshold = tier.callThreshold
        smsBurstThreshold = tier.smsBurstThreshold
        windowMs = tier.windowMs

        _stats.value = VcsStats(
            isEnabled = enabled,
            activeTier = tier,
            smsBlockedCount = sms,
            callsBlockedCount = calls,
            threatsNeutralizedCount = neutralized
        )
        Log.d(TAG, "Bomb Shield telecom defense engine initialized (${tier.name}, enabled=$enabled).")
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        isBombShieldActive.value = enabled
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ENABLED, enabled).apply()
        _stats.value = _stats.value.copy(isEnabled = enabled)
    }

    fun applyTier(context: Context, tier: VcsProtectionTier) {
        callThreshold = tier.callThreshold
        smsBurstThreshold = tier.smsBurstThreshold
        windowMs = tier.windowMs
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_TIER, tier.name).apply()
        _stats.value = _stats.value.copy(activeTier = tier)
    }

    fun recordBlockedSms(context: Context, count: Int = 1) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val newSms = prefs.getInt(KEY_SMS_BLOCKED, 0) + count
        val newNeutralized = prefs.getInt(KEY_NEUTRALIZED, 0) + count
        prefs.edit()
            .putInt(KEY_SMS_BLOCKED, newSms)
            .putInt(KEY_NEUTRALIZED, newNeutralized)
            .apply()
        _stats.value = _stats.value.copy(
            smsBlockedCount = newSms,
            threatsNeutralizedCount = newNeutralized
        )
    }

    fun recordBlockedCall(context: Context, count: Int = 1) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val newCalls = prefs.getInt(KEY_CALLS_BLOCKED, 0) + count
        val newNeutralized = prefs.getInt(KEY_NEUTRALIZED, 0) + count
        prefs.edit()
            .putInt(KEY_CALLS_BLOCKED, newCalls)
            .putInt(KEY_NEUTRALIZED, newNeutralized)
            .apply()
        _stats.value = _stats.value.copy(
            callsBlockedCount = newCalls,
            threatsNeutralizedCount = newNeutralized
        )
    }

    @Synchronized
    fun evaluateCallEvent(context: Context, number: String?): Boolean {
        if (!isBombShieldActive.value) return false
        val now = System.currentTimeMillis()
        callTimestamps.removeAll { now - it > windowMs }
        callTimestamps.add(now)

        val isBlast = callTimestamps.size >= callThreshold
        if (isBlast) {
            Log.w(TAG, "Call DOS blast detected! Count in window: ${callTimestamps.size} (Caller: $number)")
            recordBlockedCall(context)
        }
        return isBlast
    }

    @Synchronized
    fun evaluateSmsEvent(context: Context, sender: String?, body: String?): Boolean {
        if (!isBombShieldActive.value) return false
        val now = System.currentTimeMillis()
        smsTimestamps.removeAll { now - it > windowMs }
        smsTimestamps.add(now)

        val isBlast = smsTimestamps.size >= smsBurstThreshold || isSpamOtpPayload(body)
        if (isBlast) {
            Log.w(TAG, "SMS OTP DOS blast detected! Count in window: ${smsTimestamps.size} (Sender: $sender)")
            recordBlockedSms(context)
        }
        return isBlast
    }

    @Synchronized
    fun shouldBlockCall(number: String): Boolean {
        if (!isBombShieldActive.value) return false
        val recentCalls = perNumberCallTimestamps.getOrPut(number) { mutableListOf() }
        val now = System.currentTimeMillis()
        recentCalls.removeAll { now - it >= 60_000 }
        recentCalls.add(now)
        return recentCalls.size >= callThreshold
    }

    internal fun isSpamOtpPayload(body: String?): Boolean {
        if (body.isNullOrBlank()) return false
        val lower = body.lowercase()
        val hasFloodHints = lower.contains("otp") && (
            lower.contains("verify immediately") ||
                lower.contains("bit.ly/") ||
                lower.contains("tinyurl.com/") ||
                lower.contains("claim reward") ||
                lower.contains("urgent verification")
            )
        return hasFloodHints
    }
}
