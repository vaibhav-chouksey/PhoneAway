package com.example.phoneaway.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.phoneaway.data.preferences.UserPreferences
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var userPreferences: UserPreferences

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            CoroutineScope(Dispatchers.IO).launch {
                val wasTracking = userPreferences.isTrackingEnabled.first()
                if (wasTracking) {
                    val serviceIntent = Intent(context, PhoneAwayService::class.java).apply {
                        action = PhoneAwayService.ACTION_START
                    }
                    context.startForegroundService(serviceIntent)
                }
            }
        }
    }
}
