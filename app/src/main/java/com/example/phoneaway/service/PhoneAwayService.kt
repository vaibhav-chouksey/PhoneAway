package com.example.phoneaway.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.phoneaway.MainActivity
import com.example.phoneaway.R
import com.example.phoneaway.data.db.PhoneAwayDao
import com.example.phoneaway.data.db.PhoneAwaySession
import com.example.phoneaway.data.preferences.UserPreferences
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@AndroidEntryPoint
class PhoneAwayService : Service() {

    @Inject lateinit var dao: PhoneAwayDao
    @Inject lateinit var userPreferences: UserPreferences

    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var timerJob: Job? = null
    private var phoneUseTimerJob: Job? = null

    private val _elapsedSeconds = MutableStateFlow(0L)
    val elapsedSeconds: StateFlow<Long> = _elapsedSeconds.asStateFlow()

    private val _isPhoneAway = MutableStateFlow(false)
    val isPhoneAway: StateFlow<Boolean> = _isPhoneAway.asStateFlow()

    private val _lastSessionDuration = MutableStateFlow(0L)
    val lastSessionDuration: StateFlow<Long> = _lastSessionDuration.asStateFlow()

    private val _phoneUseSeconds = MutableStateFlow(0L)
    val phoneUseSeconds: StateFlow<Long> = _phoneUseSeconds.asStateFlow()

    // Mutex prevents race condition: onScreenOff sets currentSessionId asynchronously
    // while onUserPresent reads it synchronously. Locking both operations is safe.
    private val sessionMutex = Mutex()
    private var currentSessionId: Long? = null
    private var screenOffTimestamp: Long = 0L
    private var warningShown = false

    companion object {
        const val CHANNEL_ID = "phone_away_tracking"
        const val CHANNEL_NAME = "Phone Away Tracking"
        const val WARNING_CHANNEL_ID = "phone_away_warning"
        const val WARNING_CHANNEL_NAME = "Phone Usage Warning"
        const val NOTIFICATION_ID = 1
        const val WARNING_NOTIFICATION_ID = 2

        const val ACTION_START = "com.example.phoneaway.START"
        const val ACTION_STOP = "com.example.phoneaway.STOP"
    }

    inner class LocalBinder : Binder() {
        fun getService(): PhoneAwayService = this@PhoneAwayService
    }

    private val binder = LocalBinder()

    override fun onBind(intent: Intent?): IBinder = binder

    private val screenStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> onScreenOff()
                Intent.ACTION_USER_PRESENT -> onUserPresent()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        // Bug fix #4: RECEIVER_NOT_EXPORTED required on API 33+ for non-system broadcasts
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenStateReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(screenStateReceiver, filter)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
        }
        startForeground(NOTIFICATION_ID, createIdleNotification())
        return START_STICKY
    }

    private fun onScreenOff() {
        // Stop phone-use timer
        phoneUseTimerJob?.cancel()
        _phoneUseSeconds.value = 0L
        warningShown = false

        // Start phone-away tracking
        _isPhoneAway.value = true
        _elapsedSeconds.value = 0L
        screenOffTimestamp = System.currentTimeMillis()

        // Bug fix #2: Use mutex so onUserPresent always sees a valid currentSessionId
        // even if the user unlocks very quickly after locking.
        serviceScope.launch {
            sessionMutex.withLock {
                val category = userPreferences.selectedCategory.first()
                val session = PhoneAwaySession(
                    startTime = screenOffTimestamp,
                    category = category
                )
                currentSessionId = dao.insertSession(session)
            }
        }

        // Start counting
        timerJob = serviceScope.launch {
            while (true) {
                delay(1000)
                // Use atomic update pattern
                _elapsedSeconds.update { it + 1L }
            }
        }

        // Update notification to show chronometer
        val notification = createTrackingNotification()
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(NOTIFICATION_ID, notification)
    }

    private fun onUserPresent() {
        // Stop phone-away timer
        timerJob?.cancel()
        val duration = _elapsedSeconds.value
        _isPhoneAway.value = false

        // Bug fix #2: Acquire mutex to guarantee currentSessionId was fully written by onScreenOff.
        serviceScope.launch {
            sessionMutex.withLock {
                val sessionId = currentSessionId
                if (sessionId != null && duration > 0) {
                    dao.endSession(sessionId, System.currentTimeMillis())
                    userPreferences.setLastSessionDuration(duration)
                    _lastSessionDuration.value = duration
                }
                currentSessionId = null
            }
        }

        // Reset elapsed and show idle notification
        _elapsedSeconds.value = 0L
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(NOTIFICATION_ID, createIdleNotification())

        // Start phone-use timer (to warn user if they use phone too long)
        _phoneUseSeconds.value = 0L
        warningShown = false
        phoneUseTimerJob = serviceScope.launch {
            while (true) {
                delay(1000)
                _phoneUseSeconds.update { it + 1L }
                checkPhoneUseWarning()
            }
        }
    }

    private suspend fun checkPhoneUseWarning() {
        if (warningShown) return
        val goal = dao.getActiveGoal().firstOrNull() ?: return
        val warningSeconds = goal.warningAfterMinutes * 60L
        if (_phoneUseSeconds.value >= warningSeconds) {
            warningShown = true
            showPhoneUseWarning(_phoneUseSeconds.value)
        }
    }

    private fun showPhoneUseWarning(seconds: Long) {
        val minutes = seconds / 60
        val notification = NotificationCompat.Builder(this, WARNING_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_warning)
            .setContentTitle("\u23F0 Time to take a break!")
            .setContentText("You've been on your phone for $minutes min. Put it down!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(createPendingIntent())
            .build()
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(WARNING_NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannels() {
        val trackingChannel = NotificationChannel(
            CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows phone away tracking status"
        }
        val warningChannel = NotificationChannel(
            WARNING_CHANNEL_ID, WARNING_CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Warns when you use phone too long"
        }
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(trackingChannel)
        nm.createNotificationChannel(warningChannel)
    }

    private fun createIdleNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_phone_away)
            .setContentTitle("PhoneAway")
            .setContentText("Tracking active \u2022 Put your phone down to start")
            .setOngoing(true)
            .setContentIntent(createPendingIntent())
            .addAction(
                R.drawable.ic_stop,
                "Stop",
                createStopPendingIntent()
            )
            .build()
    }

    private fun createTrackingNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_phone_away)
            .setContentTitle("\uD83C\uDF1F Phone is away!")
            .setUsesChronometer(true)
            .setChronometerCountDown(false)
            .setWhen(screenOffTimestamp)
            .setShowWhen(true)
            .setOngoing(true)
            .setContentIntent(createPendingIntent())
            .build()
    }

    private fun createPendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createStopPendingIntent(): PendingIntent {
        val intent = Intent(this, PhoneAwayService::class.java).apply {
            action = ACTION_STOP
        }
        return PendingIntent.getService(
            this, 1, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        timerJob?.cancel()
        phoneUseTimerJob?.cancel()
        try {
            unregisterReceiver(screenStateReceiver)
        } catch (_: IllegalArgumentException) {}
        // Bug fix #1: Save tracking state BEFORE cancelling the scope.
        // Previously, serviceScope.launch after serviceScope.cancel() silently did nothing.
        runBlocking {
            userPreferences.setTrackingEnabled(false)
        }
        serviceScope.cancel()
    }
}
