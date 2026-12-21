package ru.alexender.waterwatch

import android.app.Application
import android.content.Context
import io.appmetrica.analytics.AppMetrica
import io.appmetrica.analytics.AppMetricaConfig

class WaterWatchApp : Application() {
    private var activated = false
    override fun onCreate() {
        super.onCreate()
        if (hasConsent()) setAnalytics(true)
    }

    fun hasConsent() = getSharedPreferences("settings", Context.MODE_PRIVATE)
        .getBoolean("analytics", false)

    fun setAnalytics(enabled: Boolean) {
        getSharedPreferences("settings", Context.MODE_PRIVATE).edit()
            .putBoolean("analytics", enabled).apply()
        if (BuildConfig.APPMETRICA_KEY.isBlank()) return
        if (enabled && !activated) {
            val config = AppMetricaConfig.newConfigBuilder(BuildConfig.APPMETRICA_KEY).build()
            AppMetrica.activate(this, config)
            activated = true
        }
        if (activated) AppMetrica.setDataSendingEnabled(enabled)
    }

    fun event(name: String): Boolean {
        if (!activated || !hasConsent()) return false
        AppMetrica.reportEvent(name)
        return true
    }
}
