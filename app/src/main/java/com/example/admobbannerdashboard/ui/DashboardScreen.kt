package com.example.admobbannerdashboard.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.admobbannerdashboard.data.AdConfigRepository
import com.example.admobbannerdashboard.data.AdDashboardConfig
import com.example.admobbannerdashboard.data.BannerSizeOption
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    repository: AdConfigRepository,
    isSdkReady: Boolean,
    sdkStatusMessage: String
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val saved = remember { repository.loadConfig() }

    var bannerIdInput by remember { mutableStateOf(saved.bannerAdUnitId) }
    var interstitialIdInput by remember { mutableStateOf(saved.interstitialAdUnitId) }
    var selectedSize by remember { mutableStateOf(saved.bannerSize) }
    var useTestAd by remember { mutableStateOf(saved.useTestAd) }
    var autoLoadOnStart by remember { mutableStateOf(saved.autoLoadOnStart) }
    var testDeviceIdInput by remember { mutableStateOf(saved.testDeviceId) }

    var activeConfig by remember { mutableStateOf<AdDashboardConfig?>(null) }
    var loadVersion by remember { mutableIntStateOf(0) }
    var validationError by remember { mutableStateOf<String?>(null) }

    var loadedInterstitial by remember { mutableStateOf<InterstitialAd?>(null) }
    var isInterstitialLoading by remember { mutableStateOf(false) }

    val logs = remember { mutableStateListOf<String>() }
    val timeFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    fun addLog(message: String) {
        val timestamp = timeFormatter.format(Date())
        logs.add(0, "[$timestamp] $message")
        if (logs.size > 40) {
            logs.removeAt(logs.lastIndex)
        }
    }

    fun applyRequestConfiguration(testDeviceId: String) {
        val deviceList = if (testDeviceId.isNotBlank()) listOf(testDeviceId.trim()) else emptyList()
        val config = RequestConfiguration.Builder()
            .setTestDeviceIds(deviceList)
            .build()
        MobileAds.setRequestConfiguration(config)
    }

    fun loadInterstitial(adUnitId: String) {
        if (!isSdkReady) {
            addLog("SDK belum siap untuk memuat Interstisial.")
            return
        }
        if (isInterstitialLoading) return
        isInterstitialLoading = true
        addLog("Memuat Interstisial...")

        InterstitialAd.load(
            context,
            adUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    isInterstitialLoading = false
                    loadedInterstitial = ad
                    addLog("Interstisial siap ditampilkan.")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isInterstitialLoading = false
                    loadedInterstitial = null
                    addLog("Interstisial gagal [kode ${error.code}]: ${error.message}")
                }
            }
        )
    }

    fun showInterstitial() {
        val ad = loadedInterstitial
        if (ad == null) {
            addLog("Interstisial belum dimuat. Tekan Muat Interstisial terlebih dahulu.")
            return
        }
        if (activity == null) {
            addLog("Activity tidak ditemukan untuk menampilkan Interstisial.")
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                addLog("Interstisial ditampilkan.")
            }

            override fun onAdDismissedFullScreenContent() {
                loadedInterstitial = null
                addLog("Interstisial ditutup.")
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                loadedInterstitial = null
                addLog("Gagal tampil Interstisial: ${error.message}")
            }

            override fun onAdClicked() {
                addLog("Interstisial diklik.")
            }

            override fun onAdImpression() {
                addLog("Interstisial: impresi tercatat.")
            }
        }
        ad.show(activity)
    }

    LaunchedEffect(isSdkReady) {
        if (isSdkReady && saved.autoLoadOnStart && activeConfig == null) {
            applyRequestConfiguration(saved.testDeviceId)
            activeConfig = saved
            loadVersion++
            addLog("SDK siap. Memuat banner otomatis...")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Dashboard AdMob",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Banner & Interstitial · SDK 25.6.0",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Status SDK Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSdkReady) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.error
                            )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSdkReady) "SDK Siap Digunakan" else "Inisialisasi SDK...",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "App ID: ${AdDashboardConfig.USER_APP_ID}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = sdkStatusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isSdkReady) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Form Pengaturan Manual
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Pengaturan Iklan Manual",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mode Test Ad Resmi Google",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Matikan untuk memakai ID produksi Anda",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = useTestAd,
                            onCheckedChange = {
                                useTestAd = it
                                loadedInterstitial = null
                                validationError = null
                            }
                        )
                    }

                    OutlinedTextField(
                        value = if (useTestAd) {
                            if (selectedSize == BannerSizeOption.ADAPTIVE_LARGE)
                                AdDashboardConfig.TEST_ADAPTIVE_BANNER_ID
                            else
                                AdDashboardConfig.TEST_FIXED_BANNER_ID
                        } else {
                            bannerIdInput
                        },
                        onValueChange = {
                            bannerIdInput = it
                            validationError = null
                        },
                        enabled = !useTestAd,
                        label = { Text("Banner Ad Unit ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = if (useTestAd) AdDashboardConfig.TEST_INTERSTITIAL_ID else interstitialIdInput,
                        onValueChange = {
                            interstitialIdInput = it
                            validationError = null
                        },
                        enabled = !useTestAd,
                        label = { Text("Interstitial Ad Unit ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (validationError != null) {
                        Text(
                            text = validationError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Text(
                        text = "Ukuran Banner",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BannerSizeOption.entries.forEach { option ->
                            FilterChip(
                                selected = selectedSize == option,
                                onClick = { selectedSize = option },
                                label = { Text(option.label) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = testDeviceIdInput,
                        onValueChange = { testDeviceIdInput = it },
                        label = { Text("Test Device ID (opsional)") },
                        placeholder = { Text("Salin dari Logcat jika uji ID produksi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Muat banner otomatis saat dibuka",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = autoLoadOnStart,
                            onCheckedChange = { autoLoadOnStart = it }
                        )
                    }

                    Button(
                        onClick = {
                            if (!isSdkReady) {
                                addLog("SDK belum siap.")
                                return@Button
                            }
                            if (!useTestAd) {
                                if (!AdDashboardConfig.isValidAdUnitId(bannerIdInput)) {
                                    validationError = "Format Banner Ad Unit ID tidak valid."
                                    return@Button
                                }
                                if (!AdDashboardConfig.isValidAdUnitId(interstitialIdInput)) {
                                    validationError = "Format Interstitial Ad Unit ID tidak valid."
                                    return@Button
                                }
                            }

                            val newConfig = AdDashboardConfig(
                                bannerAdUnitId = bannerIdInput.trim(),
                                interstitialAdUnitId = interstitialIdInput.trim(),
                                bannerSize = selectedSize,
                                useTestAd = useTestAd,
                                autoLoadOnStart = autoLoadOnStart,
                                testDeviceId = testDeviceIdInput.trim()
                            )
                            repository.saveConfig(newConfig)
                            applyRequestConfiguration(newConfig.testDeviceId)
                            activeConfig = newConfig
                            loadVersion++
                            addLog("Pengaturan disimpan. Memuat banner ${newConfig.bannerSize.label}...")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simpan & Muat Banner")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val targetId = if (useTestAd) AdDashboardConfig.TEST_INTERSTITIAL_ID
                                else interstitialIdInput.trim()
                                if (!useTestAd && !AdDashboardConfig.isValidAdUnitId(targetId)) {
                                    validationError = "Format Interstitial Ad Unit ID tidak valid."
                                    return@OutlinedButton
                                }
                                applyRequestConfiguration(testDeviceIdInput)
                                loadInterstitial(targetId)
                            },
                            enabled = !isInterstitialLoading,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isInterstitialLoading) "Memuat..." else "Muat Interstisial")
                        }

                        Button(
                            onClick = { showInterstitial() },
                            enabled = loadedInterstitial != null,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Fullscreen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tampilkan")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = {
                                activeConfig = null
                                addLog("Banner dihapus dari layar.")
                            }
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Hapus Banner")
                        }

                        TextButton(
                            onClick = {
                                val defaults = repository.resetConfig()
                                bannerIdInput = defaults.bannerAdUnitId
                                interstitialIdInput = defaults.interstitialAdUnitId
                                selectedSize = defaults.bannerSize
                                useTestAd = defaults.useTestAd
                                autoLoadOnStart = defaults.autoLoadOnStart
                                testDeviceIdInput = defaults.testDeviceId
                                validationError = null
                                activeConfig = null
                                loadedInterstitial = null
                                addLog("Pengaturan direset ke default.")
                            }
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset")
                        }
                    }
                }
            }

            // Preview Banner Aktif
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Preview Banner Aktif",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    val current = activeConfig
                    if (current != null && isSdkReady) {
                        Text(
                            text = "ID aktif: ${current.effectiveBannerUnitId}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            BannerAdView(
                                adUnitId = current.effectiveBannerUnitId,
                                sizeOption = current.bannerSize,
                                loadVersion = loadVersion,
                                onEvent = { event -> addLog(event) },
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.background),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tekan "Simpan & Muat Banner" untuk menampilkan iklan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Log Event
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Log Event Iklan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (logs.isNotEmpty()) {
                            TextButton(onClick = { logs.clear() }) {
                                Text("Bersihkan")
                            }
                        }
                    }

                    if (logs.isEmpty()) {
                        Text(
                            text = "Belum ada aktivitas iklan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        logs.forEach { entry ->
                            Text(
                                text = entry,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Info Keamanan
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Saat menguji dengan mode Test Ad dimatikan (memakai ID produksi), masukkan Test Device ID Anda dari Logcat agar terhindar dari invalid traffic.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
