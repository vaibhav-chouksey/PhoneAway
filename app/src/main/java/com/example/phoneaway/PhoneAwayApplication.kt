package com.example.phoneaway

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.phoneaway.data.preferences.UserPreferences
import com.example.phoneaway.service.PhoneAwayService
import com.example.phoneaway.service.TrackingWatchdogWorker
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class PhoneAwayApplication : Application(), Configuration.Provider {

    @Inject lateinit var userPreferences: UserPreferences
    @Inject lateinit var workConfig: Configuration

    override val workManagerConfiguration: Configuration
        get() = workConfig

    // Persistent service connection held at Application scope
    // (never unbound while tracking — raises process priority)
    private var persistentConnection: ServiceConnection? = null

    override fun onCreate() {
        super.onCreate()
        // Schedule watchdog on IO thread — WorkManager's first-launch DB init is expensive
        // and must NOT block the main thread (causes Davey frames / ANR on startup).
        CoroutineScope(Dispatchers.IO).launch {
            scheduleWatchdog()
        }
        restoreTrackingIfNeeded()
    }

    /** Schedules the 15-minute WorkManager watchdog. */
    private fun scheduleWatchdog() {
        val request = PeriodicWorkRequestBuilder<TrackingWatchdogWorker>(15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "tracking_watchdog",
            ExistingPeriodicWorkPolicy.KEEP,   // don't replace if already scheduled
            request
        )
    }

    /** Re-binds the service persistently if tracking was active when app process died. */
    private fun restoreTrackingIfNeeded() {
        CoroutineScope(Dispatchers.IO).launch {
            val wasTracking = userPreferences.isTrackingEnabled.first()
            if (wasTracking) {
                withContext(Dispatchers.Main) {
                    bindServicePersistently()
                }
            }
        }
    }

    /**
     * Binds the service with BIND_IMPORTANT + BIND_AUTO_CREATE.
     * The Application-level binding (never unbound) signals to Android's LMK
     * that this process is "important" — it bumps to PERCEPTIBLE priority.
     * The UI-level binding in HomeViewModel is separate and only for live data.
     */
    fun bindServicePersistently() {
        if (persistentConnection != null) return   // already bound
        val conn = object : ServiceConnection {
            override fun onServiceConnected(n: ComponentName?, b: IBinder?) {}
            override fun onServiceDisconnected(n: ComponentName?) {
                persistentConnection = null  // allow re-bind next time
            }
        }
        val intent = Intent(this, PhoneAwayService::class.java)
        bindService(intent, conn, Context.BIND_AUTO_CREATE or Context.BIND_IMPORTANT)
        persistentConnection = conn
    }

    fun unbindServicePersistently() {
        persistentConnection?.let {
            try { unbindService(it) } catch (_: Exception) {}
            persistentConnection = null
        }
    }
}
