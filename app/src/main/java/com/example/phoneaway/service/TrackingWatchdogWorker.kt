package com.example.phoneaway.service

import android.content.Context
import android.content.Intent
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.phoneaway.data.preferences.UserPreferences
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class TrackingWatchdogWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val userPreferences: UserPreferences,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val isEnabled = userPreferences.isTrackingEnabled.first()
        if (!isEnabled) return Result.success()

        // Check if service is already running
        if (!isServiceRunning()) {
            // Service was killed — restart it
            val intent = Intent(applicationContext, PhoneAwayService::class.java).apply {
                action = PhoneAwayService.ACTION_START
            }
            try {
                applicationContext.startForegroundService(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return Result.success()
    }

    private fun isServiceRunning(): Boolean {
        val am = applicationContext.getSystemService(Context.ACTIVITY_SERVICE)
                as android.app.ActivityManager
        @Suppress("DEPRECATION")
        return am.getRunningServices(Integer.MAX_VALUE).any {
            it.service.className == PhoneAwayService::class.java.name
        }
    }
}
