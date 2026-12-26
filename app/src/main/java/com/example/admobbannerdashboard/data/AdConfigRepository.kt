package com.example.admobbannerdashboard.data

import android.content.Context
import android.content.SharedPreferences

enum class BannerSizeOption(
    val label: String,
    val description: String
) {
    ADAPTIVE_LARGE(
        label = "Adaptive Large",
        description = "Direkomendasikan Google (SDK 25+)"
    ),
    BANNER(
        label = "Banner",
        description = "Standar 320 x 50 dp"
    ),
    LARGE_BANNER(
        label = "Large Banner",
        description = "Tinggi 320 x 100 dp"
    ),
    MEDIUM_RECTANGLE(
        label = "Medium Rect",
        description = "Kotak 300 x 250 dp"
    )
}

data class AdDashboardConfig(
    val bannerAdUnitId: String = DEFAULT_USER_BANNER_ID,
    val interstitialAdUnitId: String = DEFAULT_USER_INTERSTITIAL_ID,
    val bannerSize: BannerSizeOption = BannerSizeOption.ADAPTIVE_LARGE,
    val useTestAd: Boolean = true,
    val autoLoadOnStart: Boolean = true,
    val testDeviceId: String = ""
) {
    val effectiveBannerUnitId: String
        get() = if (useTestAd) {
            when (bannerSize) {
                BannerSizeOption.ADAPTIVE_LARGE -> TEST_ADAPTIVE_BANNER_ID
                else -> TEST_FIXED_BANNER_ID
            }
        } else {
            bannerAdUnitId.trim()
        }

    val effectiveInterstitialUnitId: String
        get() = if (useTestAd) {
            TEST_INTERSTITIAL_ID
        } else {
            interstitialAdUnitId.trim()
        }

    companion object {
        // ID Produksi milik pengguna
        const val USER_APP_ID = "ca-app-pub-2522137776939124~6394895521"
        const val DEFAULT_USER_BANNER_ID = "ca-app-pub-2522137776939124/2630589538"
        const val DEFAULT_USER_INTERSTITIAL_ID = "ca-app-pub-2522137776939124/8254772104"

        // ID Test Resmi Google (aman untuk pengujian development)
        const val TEST_ADAPTIVE_BANNER_ID = "ca-app-pub-3940256099942544/9214589741"
        const val TEST_FIXED_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
        const val TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"

        private val AD_UNIT_REGEX = Regex("^ca-app-pub-\\d{16}/\\d{10}$")

        fun isValidAdUnitId(id: String): Boolean = AD_UNIT_REGEX.matches(id.trim())
    }
}

class AdConfigRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadConfig(): AdDashboardConfig {
        val sizeName = prefs.getString(KEY_BANNER_SIZE, BannerSizeOption.ADAPTIVE_LARGE.name)
        val size = BannerSizeOption.entries.find { it.name == sizeName }
            ?: BannerSizeOption.ADAPTIVE_LARGE

        return AdDashboardConfig(
            bannerAdUnitId = prefs.getString(KEY_BANNER_ID, AdDashboardConfig.DEFAULT_USER_BANNER_ID)
                ?: AdDashboardConfig.DEFAULT_USER_BANNER_ID,
            interstitialAdUnitId = prefs.getString(KEY_INTERSTITIAL_ID, AdDashboardConfig.DEFAULT_USER_INTERSTITIAL_ID)
                ?: AdDashboardConfig.DEFAULT_USER_INTERSTITIAL_ID,
            bannerSize = size,
            useTestAd = prefs.getBoolean(KEY_USE_TEST_AD, true),
            autoLoadOnStart = prefs.getBoolean(KEY_AUTO_LOAD, true),
            testDeviceId = prefs.getString(KEY_TEST_DEVICE_ID, "") ?: ""
        )
    }

    fun saveConfig(config: AdDashboardConfig) {
        prefs.edit()
            .putString(KEY_BANNER_ID, config.bannerAdUnitId.trim())
            .putString(KEY_INTERSTITIAL_ID, config.interstitialAdUnitId.trim())
            .putString(KEY_BANNER_SIZE, config.bannerSize.name)
            .putBoolean(KEY_USE_TEST_AD, config.useTestAd)
            .putBoolean(KEY_AUTO_LOAD, config.autoLoadOnStart)
            .putString(KEY_TEST_DEVICE_ID, config.testDeviceId.trim())
            .apply()
    }

    fun resetConfig(): AdDashboardConfig {
        val defaults = AdDashboardConfig()
        saveConfig(defaults)
        return defaults
    }

    companion object {
        private const val PREFS_NAME = "admob_banner_dashboard_prefs"
        private const val KEY_BANNER_ID = "banner_ad_unit_id"
        private const val KEY_INTERSTITIAL_ID = "interstitial_ad_unit_id"
        private const val KEY_BANNER_SIZE = "banner_size"
        private const val KEY_USE_TEST_AD = "use_test_ad"
        private const val KEY_AUTO_LOAD = "auto_load_on_start"
        private const val KEY_TEST_DEVICE_ID = "test_device_id"
    }
}
