package com.abra

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.abra.data.monetization.CurrentActivityHolder
import com.abra.domain.monetization.usecase.RefreshAdConsentInfoUseCase
import com.abra.domain.monetization.usecase.RequestAdConsentUseCase
import com.abra.monetization.AdInterstitialCoordinator
import com.abra.monetization.ListeningSessionTracker
import com.abra.presentation.monetization.BannerAdCompositor
import com.abra.presentation.navigation.ListenSessionCallbacks
import com.abra.presentation.ui.AbraApp
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var currentActivityHolder: CurrentActivityHolder

    @Inject lateinit var refreshAdConsentInfo: RefreshAdConsentInfoUseCase

    @Inject lateinit var requestAdConsent: RequestAdConsentUseCase

    @Inject lateinit var bannerAdCompositor: BannerAdCompositor

    @Inject lateinit var listeningSessionTracker: ListeningSessionTracker

    @Inject lateinit var adInterstitialCoordinator: AdInterstitialCoordinator

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()
        val listenSessionCallbacks =
            ListenSessionCallbacks(
                onEnterListenTab = { listeningSessionTracker.onEnterListenTab() },
                onExitListenTab = {
                    lifecycleScope.launch {
                        adInterstitialCoordinator.onListenTabExit()
                    }
                },
                onPlaybackUpdate = { listeningSessionTracker.onPlaybackUpdate(it) },
            )
        setContent {
            AbraApp(
                bannerAdCompositor = bannerAdCompositor,
                listenSessionCallbacks = listenSessionCallbacks,
            )
        }
    }

    override fun onResume() {
        super.onResume()
        currentActivityHolder.setActivity(this)
        lifecycleScope.launch {
            refreshAdConsentInfo()
            requestAdConsent()
        }
    }

    override fun onPause() {
        currentActivityHolder.setActivity(null)
        super.onPause()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
