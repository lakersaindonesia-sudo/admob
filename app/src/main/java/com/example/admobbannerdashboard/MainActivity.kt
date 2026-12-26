package com.example.admobbannerdashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.example.admobbannerdashboard.data.AdConfigRepository
import com.example.admobbannerdashboard.ui.DashboardScreen
import com.example.admobbannerdashboard.ui.theme.AdMobBannerDashboardTheme
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private var isSdkReady by mutableStateOf(false)
    private var sdkStatusMessage by mutableStateOf("Menginisialisasi Google Mobile Ads SDK...")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = AdConfigRepository(applicationContext)

        lifecycleScope.launch(Dispatchers.IO) {
            MobileAds.initialize(this@MainActivity) { initializationStatus ->
                val adapterCount = initializationStatus.adapterStatusMap.size
                lifecycleScope.launch {
                    withContext(Dispatchers.Main) {
                        isSdkReady = true
                        sdkStatusMessage = "$adapterCount adapter aktif."
                    }
                }
            }
        }

        setContent {
            AdMobBannerDashboardTheme {
                DashboardScreen(
                    repository = repository,
                    isSdkReady = isSdkReady,
                    sdkStatusMessage = sdkStatusMessage
                )
            }
        }
    }
}
