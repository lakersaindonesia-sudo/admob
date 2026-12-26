package com.example.admobbannerdashboard.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.admobbannerdashboard.data.BannerSizeOption
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

@Composable
fun BannerAdView(
    adUnitId: String,
    sizeOption: BannerSizeOption,
    loadVersion: Int,
    onEvent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current

    val adView = remember(adUnitId, sizeOption, loadVersion) {
        AdView(context).apply {
            this.adUnitId = adUnitId

            val adSize = when (sizeOption) {
                BannerSizeOption.ADAPTIVE_LARGE -> {
                    val adWidthDp = (configuration.screenWidthDp - 32).coerceAtLeast(320)
                    AdSize.getLargeAnchoredAdaptiveBannerAdSize(context, adWidthDp)
                }
                BannerSizeOption.BANNER -> AdSize.BANNER
                BannerSizeOption.LARGE_BANNER -> AdSize.LARGE_BANNER
                BannerSizeOption.MEDIUM_RECTANGLE -> AdSize.MEDIUM_RECTANGLE
            }
            setAdSize(adSize)

            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    onEvent("Banner berhasil dimuat (${sizeOption.label})")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    onEvent("Banner gagal [kode ${error.code}]: ${error.message}")
                }

                override fun onAdImpression() {
                    onEvent("Banner: impresi tercatat")
                }

                override fun onAdClicked() {
                    onEvent("Banner: diklik")
                }

                override fun onAdOpened() {
                    onEvent("Banner: overlay dibuka")
                }

                override fun onAdClosed() {
                    onEvent("Banner: overlay ditutup")
                }
            }

            loadAd(AdRequest.Builder().build())
        }
    }

    DisposableEffect(adView) {
        onDispose {
            adView.destroy()
        }
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(factory = { adView })
    }
}
