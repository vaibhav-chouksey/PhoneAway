package com.example.phoneaway.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.phoneaway.data.preferences.UserPreferences
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var userPreferences: UserPreferences

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        // Bug fix #3: Use goAsync() to prevent the system from killing the process
        // before our coroutine completes. Without this, startForegroundService may
        // never be called if the process is killed first.
        val pendingResult = goAsync()
        kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
            try {
                val wasTracking = userPreferences.isTrackingEnabled.first()
                if (wasTracking) {
                    withContext(Dispatchers.Main) {
                        val serviceIntent = Intent(context, PhoneAwayService::class.java).apply {
                            action = PhoneAwayService.ACTION_START
                        }
                        try {
                            context.startForegroundService(serviceIntent)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
