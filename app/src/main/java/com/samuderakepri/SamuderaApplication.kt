package com.samuderakepri

import android.app.Application
import android.util.Log
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SamuderaApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        initializeAdMobSafely()
    }

    private fun initializeAdMobSafely() {
        appScope.launch {
            try {
                MobileAds.initialize(this@SamuderaApplication) { initializationStatus ->
                    val summary = initializationStatus.adapterStatusMap.entries.joinToString { (adapter, status) ->
                        "$adapter=${status.initializationState.name}"
                    }
                    Log.i(TAG, "MobileAds initialized: $summary")
                }
            } catch (e: Throwable) {
                Log.w(TAG, "Gagal inisialisasi MobileAds SDK, aplikasi tetap berjalan normal.", e)
            }
        }
    }

    private companion object {
        const val TAG = "SamuderaAdMob"
    }
}
