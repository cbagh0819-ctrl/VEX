package com.vex.security.security

import android.content.Context
import android.content.SharedPreferences

/**
 * Persistent SharedPreferences store for VEX user-configurable security settings.
 */
object VexSettingsPrefs {
    private const val PREFS_NAME = "vex_settings_prefs"

    private const val KEY_REALTIME_MONITOR = "realtime_monitor_enabled"
    private const val KEY_USB_SHIELD = "usb_attack_shield_enabled"
    private const val KEY_AUTO_USB_SCAN = "auto_usb_scan_enabled"
    private const val KEY_ALARM_SOUND = "alarm_sound_enabled"
    private const val KEY_MALWARE_ALERTS = "malware_alerts_enabled"
    private const val KEY_HIGH_RISK_ALERTS = "high_risk_alerts_enabled"
    private const val KEY_PRIVACY_STANDALONE = "privacy_standalone_enabled"
    private const val KEY_AUTO_SCAN_INTERVAL = "auto_scan_interval_hours"

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isRealtimeMonitorEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_REALTIME_MONITOR, true)

    fun setRealtimeMonitorEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_REALTIME_MONITOR, enabled).apply()
    }

    fun isUsbShieldEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_USB_SHIELD, true)

    fun setUsbShieldEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_USB_SHIELD, enabled).apply()
    }

    fun isAutoUsbScanEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_AUTO_USB_SCAN, true)

    fun setAutoUsbScanEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_AUTO_USB_SCAN, enabled).apply()
    }

    fun isAlarmSoundEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ALARM_SOUND, true)

    fun setAlarmSoundEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ALARM_SOUND, enabled).apply()
    }

    fun isMalwareAlertsEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_MALWARE_ALERTS, true)

    fun setMalwareAlertsEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_MALWARE_ALERTS, enabled).apply()
    }

    fun isHighRiskAlertsEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_HIGH_RISK_ALERTS, true)

    fun setHighRiskAlertsEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_HIGH_RISK_ALERTS, enabled).apply()
    }

    fun isPrivacyStandaloneEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_PRIVACY_STANDALONE, true)

    fun setPrivacyStandaloneEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_PRIVACY_STANDALONE, enabled).apply()
    }

    fun getAutoScanIntervalHours(context: Context): Int =
        prefs(context).getInt(KEY_AUTO_SCAN_INTERVAL, 6)

    fun setAutoScanIntervalHours(context: Context, hours: Int) {
        prefs(context).edit().putInt(KEY_AUTO_SCAN_INTERVAL, hours.coerceIn(1, 24)).apply()
    }
}
