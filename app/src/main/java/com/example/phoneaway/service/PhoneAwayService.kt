package com.example.phoneaway.service

import android.app.AlarmManager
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
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.example.phoneaway.MainActivity
import com.example.phoneaway.R
import com.example.phoneaway.data.db.PhoneAwayDao
import com.example.phoneaway.data.db.PhoneAwaySession
import com.example.phoneaway.data.db.PhoneUseSession
import com.example.phoneaway.data.db.AppUsageDetail
import com.example.phoneaway.data.preferences.UserPreferences
import com.example.phoneaway.widget.PhoneAwayWidget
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Calendar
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
    private var uptimeStartTimestamp: Long = 0L
    private var keyguardCheckJob: Job? = null

    // Repeating warnings: tracks seconds-into-uptime at which last warning fired.
    // Reset to 0 on each screen-off (phone picked up starts fresh).
    private var lastWarnedAtSeconds: Long = 0L

    // Cached today stats for notification (refreshed every NOTIF_UPDATE_INTERVAL_SEC)
    private var cachedTodayTotalSeconds: Long  = 0L
    private var cachedTodaySessionCount: Int   = 0
    private var cachedTodayLongestSeconds: Long = 0L
    private var cachedDailyGoalSeconds: Long   = 0L   // computed from activeGoal.dailyTargetMinutes * 60

    companion object {
        const val CHANNEL_ID = "phone_away_tracking"
        const val CHANNEL_NAME = "Phone Away Tracking"
        const val WARNING_CHANNEL_ID = "phone_away_warning"
        const val WARNING_CHANNEL_NAME = "Phone Usage Warning"
        const val NOTIFICATION_ID = 1
        const val WARNING_NOTIFICATION_ID = 100 // Dynamic range starts from 100 + mins
        const val COMPLETION_NOTIFICATION_ID = 2

        const val ACTION_START = "com.example.phoneaway.START"
        const val ACTION_STOP = "com.example.phoneaway.STOP"
        const val ACTION_RESTART = "com.example.phoneaway.RESTART"
        const val ACTION_IGNORE_SESSION = "com.example.phoneaway.IGNORE_SESSION"
        const val EXTRA_SESSION_ID = "com.example.phoneaway.EXTRA_SESSION_ID"
        const val NOTIF_UPDATE_INTERVAL_SEC = 60L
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
                Intent.ACTION_SCREEN_ON -> {
                    val km = getSystemService(Context.KEYGUARD_SERVICE) as android.app.KeyguardManager
                    if (!km.isKeyguardLocked) {
                        onUserPresent()
                    } else {
                        keyguardCheckJob?.cancel()
                        keyguardCheckJob = serviceScope.launch {
                            for (i in 1..10) {
                                delay(500)
                                if (!km.isKeyguardLocked) {
                                    withContext(Dispatchers.Main) {
                                        onUserPresent()
                                    }
                                    break
                                }
                            }
                        }
                    }
                    pushWidgetUpdate()
                }
                Intent.ACTION_USER_PRESENT -> onUserPresent()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenStateReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(screenStateReceiver, filter)
        }
        initializeTrackingState()
    }

    private fun initializeTrackingState() {
        serviceScope.launch {
            val isEnabled = userPreferences.isTrackingEnabled.first()
            if (!isEnabled) return@launch

            // Refresh stats once on startup
            refreshStatsCache()

            val pm = getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
            val km = getSystemService(Context.KEYGUARD_SERVICE) as android.app.KeyguardManager
            val isScreenInteractive = pm.isInteractive
            val isLocked = km.isKeyguardLocked

            withContext(Dispatchers.Main) {
                if (!isScreenInteractive || isLocked) {
                    // Device is locked or screen is off. Start away tracking!
                    if (!_isPhoneAway.value) {
                        onScreenOff()
                    }
                } else {
                    // Device is unlocked and screen is on. Start phone-use timer!
                    _isPhoneAway.value = false
                    _elapsedSeconds.value = 0L
                    uptimeStartTimestamp = System.currentTimeMillis()

                    // Show idle notification
                    val nm = getSystemService(NotificationManager::class.java)
                    nm.notify(NOTIFICATION_ID, createIdleNotification())

                    // Start phone-use timer
                    startPhoneUseTimer()
                    pushWidgetUpdate()
                }
            }
        }
    }

    private fun startPhoneUseTimer(initialSeconds: Long = 0L) {
        phoneUseTimerJob?.cancel()
        _phoneUseSeconds.value = initialSeconds
        lastWarnedAtSeconds = 0L
        phoneUseTimerJob = serviceScope.launch {
            var secondsSinceWidgetUpdate = 0L
            while (true) {
                delay(1000)
                _phoneUseSeconds.update { it + 1L }
                secondsSinceWidgetUpdate++

                checkPhoneUseWarning()

                if (secondsSinceWidgetUpdate >= NOTIF_UPDATE_INTERVAL_SEC) {
                    secondsSinceWidgetUpdate = 0L
                    updateUptimeInNotification()
                    pushWidgetUpdate()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                // Write on an independent IO scope — must NOT use runBlocking here because
                // onStartCommand runs on the main thread; blocking it causes an ANR on any
                // pending MotionEvent in the Activity (10-second dispatch timeout).
                CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
                    sessionMutex.withLock {
                        val sessionId = currentSessionId
                        if (sessionId != null && _elapsedSeconds.value > 0) {
                            val endTime = System.currentTimeMillis()
                            dao.endSession(sessionId, endTime)
                        }
                        currentSessionId = null
                    }
                    userPreferences.setTrackingEnabled(false)
                    withContext(Dispatchers.Main) {
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                }
                return START_NOT_STICKY
            }
            ACTION_IGNORE_SESSION -> {
                val sessionId = intent.getLongExtra(EXTRA_SESSION_ID, -1L)
                val nm = getSystemService(NotificationManager::class.java)
                nm.cancel(COMPLETION_NOTIFICATION_ID)
                CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
                    if (sessionId != -1L) {
                        dao.deleteSession(sessionId)
                        val lastId = userPreferences.lastSessionId.first()
                        if (lastId == sessionId) {
                            userPreferences.setShowWelcomeBack(false)
                        }
                    }
                    val isEnabled = userPreferences.isTrackingEnabled.first()
                    if (!isEnabled) {
                        stopSelf()
                    }
                }
                return START_NOT_STICKY
            }
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    createIdleNotification(),
                    android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIFICATION_ID, createIdleNotification())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return START_REDELIVER_INTENT
    }

    private fun onScreenOff() {
        if (_isPhoneAway.value) {
            // Already in screen-off/away state. Do nothing.
            return
        }
        val startTime = uptimeStartTimestamp
        val endTime = System.currentTimeMillis()
        val uptimeSessionSeconds = _phoneUseSeconds.value

        keyguardCheckJob?.cancel()
        keyguardCheckJob = null
        uptimeStartTimestamp = 0L

        // Stop phone-use timer
        phoneUseTimerJob?.cancel()
        _phoneUseSeconds.value = 0L
        lastWarnedAtSeconds = 0L

        if (uptimeSessionSeconds > 0) {
            serviceScope.launch {
                userPreferences.addUptimeSeconds(uptimeSessionSeconds)
                if (startTime > 0L) {
                    val useSession = PhoneUseSession(
                        startTime = startTime,
                        endTime = endTime,
                        durationSeconds = uptimeSessionSeconds
                    )
                    val sessionId = dao.insertUseSession(useSession)
                    if (hasUsageStatsPermission(this@PhoneAwayService)) {
                        val appUsage = getAppUsageDuring(startTime, endTime)
                        val details = appUsage.map { (pkg, durationMs) ->
                            AppUsageDetail(
                                sessionId = sessionId,
                                packageName = pkg,
                                appName = getAppName(this@PhoneAwayService, pkg),
                                durationSeconds = durationMs / 1000L
                            )
                        }
                        if (details.isNotEmpty()) {
                            dao.insertAppUsageDetails(details)
                        }
                    }
                }
            }
        }

        // Start/resume phone-away tracking
        serviceScope.launch {
            val lastSession = dao.getLastCompletedSession().first()
            val now = System.currentTimeMillis()
            var resumeId: Long? = null
            var previousDurationMs = 0L

            if (lastSession != null && lastSession.endTime != null) {
                val timeSinceEnd = now - lastSession.endTime
                if (timeSinceEnd < 60_000L) {
                    resumeId = lastSession.id
                    val startTime = lastSession.startTime
                    val endTime = lastSession.endTime
                    previousDurationMs = endTime - startTime
                }
            }

            _isPhoneAway.value = true
            _elapsedSeconds.value = previousDurationMs / 1000L

            if (resumeId != null) {
                val newStartTime = now - previousDurationMs
                sessionMutex.withLock {
                    currentSessionId = resumeId
                    dao.resumeSession(resumeId, newStartTime)
                }
                screenOffTimestamp = newStartTime
            } else {
                screenOffTimestamp = now
                sessionMutex.withLock {
                    val category = userPreferences.selectedCategory.first()
                    val session = PhoneAwaySession(
                        startTime = screenOffTimestamp,
                        category = category
                    )
                    currentSessionId = dao.insertSession(session)
                }
            }

            // Refresh stats cache, update notification and widget
            refreshStatsCache()
            updateTrackingNotification()
            pushWidgetUpdate()

            // Start timer counting
            timerJob?.cancel()
            timerJob = serviceScope.launch {
                var secondsSinceStatsUpdate = 0L
                while (true) {
                    delay(1000)
                    _elapsedSeconds.update { it + 1L }
                    secondsSinceStatsUpdate++

                    if (secondsSinceStatsUpdate >= NOTIF_UPDATE_INTERVAL_SEC) {
                        secondsSinceStatsUpdate = 0L
                        refreshStatsCache()
                        updateTrackingNotification()
                        pushWidgetUpdate()
                    }
                }
            }
        }
    }

    private fun onUserPresent() {
        if (!_isPhoneAway.value) {
            // Already in screen-on state. Do nothing.
            return
        }
        keyguardCheckJob?.cancel()
        keyguardCheckJob = null
        uptimeStartTimestamp = System.currentTimeMillis()

        // Stop phone-away timer
        timerJob?.cancel()
        val duration = _elapsedSeconds.value
        _isPhoneAway.value = false

        serviceScope.launch {
            sessionMutex.withLock {
                val sessionId = currentSessionId
                if (sessionId != null && duration > 0) {
                    val endTime = System.currentTimeMillis()
                    dao.endSession(sessionId, endTime)
                    userPreferences.setLastSessionDuration(duration)
                    userPreferences.setLastSessionId(sessionId)
                    userPreferences.setShowWelcomeBack(true)
                    _lastSessionDuration.value = duration
                    
                    showCompletionNotification(sessionId, duration)
                }
                currentSessionId = null
            }
        }

        // Reset elapsed and show idle notification
        _elapsedSeconds.value = 0L
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(NOTIFICATION_ID, createIdleNotification())

        // Start phone-use timer (to warn user if they use phone too long)
        startPhoneUseTimer()
    }

    private suspend fun checkPhoneUseWarning() {
        val goal = dao.getActiveGoal().firstOrNull() ?: return
        val warningIntervalSeconds = goal.warningAfterMinutes * 60L
        if (warningIntervalSeconds <= 0) return

        val currentUseSeconds = _phoneUseSeconds.value
        if (currentUseSeconds - lastWarnedAtSeconds >= warningIntervalSeconds) {
            lastWarnedAtSeconds = currentUseSeconds
            showPhoneUseWarning(currentUseSeconds)
        }
    }

    private fun showPhoneUseWarning(seconds: Long) {
        val minutes = seconds / 60
        val notification = NotificationCompat.Builder(this, WARNING_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_warning)
            .setContentTitle("⚠️ You've been on your phone for ${minutes}m!")
            .setContentText("Put it down to keep your streak going.")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("You've been using your phone continuously for $minutes minutes. " +
                         "Lock the screen and put it down to log an away session!"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(createPendingIntent())
            .build()
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(WARNING_NOTIFICATION_ID + (seconds / 60).toInt(), notification)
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
        val uptimeText = if (_phoneUseSeconds.value > 0)
            "📱 Using for ${_phoneUseSeconds.value / 60}m • Put phone down to start"
        else
            getString(R.string.notif_idle_text)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_phone_away)
            .setContentTitle("PhoneAway")
            .setContentText(uptimeText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(createPendingIntent())
            .addAction(R.drawable.ic_stop, getString(R.string.notif_stop_action), createStopPendingIntent())
            .build()
            .also { it.flags = it.flags or Notification.FLAG_NO_CLEAR }
    }

    private fun createTrackingNotification(): Notification {
        return try {
            val elapsedMillis = System.currentTimeMillis() - screenOffTimestamp
            val chronoBase = android.os.SystemClock.elapsedRealtime() - elapsedMillis
            val collapsedViews = RemoteViews(packageName, R.layout.notification_tracking_collapsed).apply {
                setChronometer(R.id.chrono_away, chronoBase, null, true)
                setTextViewText(R.id.tv_uptime_time, formatUptimeSeconds(_phoneUseSeconds.value))
            }

            val expandedViews = buildExpandedRemoteViews()

            NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_phone_away)
                .setContentTitle(getString(R.string.notif_tracking_title))
                .setCustomContentView(collapsedViews)
                .setCustomBigContentView(expandedViews)
                .setStyle(NotificationCompat.DecoratedCustomViewStyle())
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(createPendingIntent())
                .build()
                .also { notification ->
                    notification.flags = notification.flags or Notification.FLAG_NO_CLEAR
                }
        } catch (e: Exception) {
            e.printStackTrace()
            val elapsedSec = (System.currentTimeMillis() - screenOffTimestamp) / 1000L
            val awayText = "📴 Away: ${formatUptimeSeconds(elapsedSec)} • 📱 Uptime: ${formatUptimeSeconds(_phoneUseSeconds.value)}"
            NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_phone_away)
                .setContentTitle(getString(R.string.notif_tracking_title))
                .setContentText(awayText)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(createPendingIntent())
                .addAction(R.drawable.ic_stop, getString(R.string.notif_stop_action), createStopPendingIntent())
                .build()
                .also { it.flags = it.flags or Notification.FLAG_NO_CLEAR }
        }
    }

    private fun buildExpandedRemoteViews(): RemoteViews {
        val elapsedMillis = System.currentTimeMillis() - screenOffTimestamp
        val chronoBase = android.os.SystemClock.elapsedRealtime() - elapsedMillis
        return RemoteViews(packageName, R.layout.notification_tracking_expanded).apply {
            setChronometer(R.id.chrono_away_exp, chronoBase, null, true)
            setTextViewText(R.id.tv_uptime_exp, formatUptimeSeconds(_phoneUseSeconds.value))
            setTextViewText(R.id.tv_chip_today, "Today ${formatDurationShort(cachedTodayTotalSeconds)}")
            setTextViewText(R.id.tv_chip_sessions, "${cachedTodaySessionCount} sessions")

            val goalProgress = if (cachedDailyGoalSeconds > 0) {
                ((cachedTodayTotalSeconds * 100f) / cachedDailyGoalSeconds).toInt().coerceIn(0, 100)
            } else 0
            setTextViewText(R.id.tv_chip_goal, "Goal $goalProgress%")
            setProgressBar(R.id.pb_goal, 100, goalProgress, false)

            val remainSeconds = (cachedDailyGoalSeconds - cachedTodayTotalSeconds).coerceAtLeast(0L)
            val goalLabel = if (goalProgress >= 100) "✅ Daily goal reached!"
                            else "🎯 ${remainSeconds / 60} min to goal"
            setTextViewText(R.id.tv_goal_label, goalLabel)

            setOnClickPendingIntent(R.id.btn_stop, createStopPendingIntent())
        }
    }

    private fun updateTrackingNotification() {
        val nm = getSystemService(NotificationManager::class.java) ?: return
        val notification = try {
            val elapsedMillis = System.currentTimeMillis() - screenOffTimestamp
            val chronoBase = android.os.SystemClock.elapsedRealtime() - elapsedMillis
            val collapsedViews = RemoteViews(packageName, R.layout.notification_tracking_collapsed).apply {
                setChronometer(R.id.chrono_away, chronoBase, null, true)
                setTextViewText(R.id.tv_uptime_time, formatUptimeSeconds(_phoneUseSeconds.value))
            }
            val expandedViews = buildExpandedRemoteViews()

            NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_phone_away)
                .setContentTitle(getString(R.string.notif_tracking_title))
                .setCustomContentView(collapsedViews)
                .setCustomBigContentView(expandedViews)
                .setStyle(NotificationCompat.DecoratedCustomViewStyle())
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(createPendingIntent())
                .build()
                .also { it.flags = it.flags or Notification.FLAG_NO_CLEAR }
        } catch (e: Exception) {
            e.printStackTrace()
            val elapsedSec = (System.currentTimeMillis() - screenOffTimestamp) / 1000L
            val awayText = "📴 Away: ${formatUptimeSeconds(elapsedSec)} • 📱 Uptime: ${formatUptimeSeconds(_phoneUseSeconds.value)}"
            NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_phone_away)
                .setContentTitle(getString(R.string.notif_tracking_title))
                .setContentText(awayText)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(createPendingIntent())
                .addAction(R.drawable.ic_stop, getString(R.string.notif_stop_action), createStopPendingIntent())
                .build()
                .also { it.flags = it.flags or Notification.FLAG_NO_CLEAR }
        }

        nm.notify(NOTIFICATION_ID, notification)
    }

    private fun updateUptimeInNotification() {
        val nm = getSystemService(NotificationManager::class.java)
        if (!_isPhoneAway.value) {
            nm.notify(NOTIFICATION_ID, createIdleNotification())
        } else {
            updateTrackingNotification()
        }
    }

    private suspend fun refreshStatsCache() {
        val todayMidnight = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val goal = dao.getActiveGoal().firstOrNull()
        val category = goal?.category ?: "GENERAL"

        cachedTodayTotalSeconds  = dao.getTotalDurationSince(todayMidnight, category).firstOrNull() ?: 0L
        cachedTodaySessionCount  = dao.getSessionCountSince(todayMidnight, category).firstOrNull() ?: 0
        cachedTodayLongestSeconds = dao.getLongestSessionSince(todayMidnight, category).firstOrNull() ?: 0L
        cachedDailyGoalSeconds   = (goal?.dailyTargetMinutes ?: 0) * 60L
    }

    private fun pushWidgetUpdate() {
        serviceScope.launch {
            val cumulativeUptime = userPreferences.todayUptimeSeconds.first()
            val totalUptime = cumulativeUptime + _phoneUseSeconds.value
            userPreferences.setWidgetState(
                awaySeconds   = _elapsedSeconds.value,
                uptimeSeconds = _phoneUseSeconds.value,
                todayTotal    = cachedTodayTotalSeconds,
                sessionCount  = cachedTodaySessionCount,
                goalSeconds   = cachedDailyGoalSeconds,
                todayUptimeSeconds = totalUptime,
                isScreenOff   = _isPhoneAway.value,
                screenOffTimestamp = screenOffTimestamp,
                uptimeStartTimestamp = uptimeStartTimestamp
            )
            PhoneAwayWidget.updateAll(this@PhoneAwayService)
        }
    }

    private fun showCompletionNotification(sessionId: Long, durationSeconds: Long) {
        serviceScope.launch {
            val category = userPreferences.selectedCategory.first()
            val durationText = formatDuration(durationSeconds)
            
            // Inflate collapsed layout
            val collapsedViews = RemoteViews(packageName, R.layout.notification_completed_collapsed).apply {
                setTextViewText(R.id.tv_completed_duration, durationText)
                setTextViewText(R.id.tv_completed_category, "Category: ${category.uppercase()}")
            }
            
            // Inflate expanded layout
            val quotes = listOf(
                "Great job! You stayed away and got things done.",
                "Focus is a superpower. You're building it!",
                "Another successful session. Keep it up!",
                "Productivity is about focus, not busyness."
            )
            val randomQuote = quotes.random()
            
            val expandedViews = RemoteViews(packageName, R.layout.notification_completed_expanded).apply {
                setTextViewText(R.id.tv_completed_duration_exp, durationText)
                setTextViewText(R.id.tv_completed_category_exp, category.uppercase())
                setTextViewText(R.id.tv_completed_quote, "\"$randomQuote\"")
                
                // Customize Button starts MainActivity
                val customizeIntent = Intent(this@PhoneAwayService, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val customizePendingIntent = PendingIntent.getActivity(
                    this@PhoneAwayService, 10, customizeIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.btn_customize, customizePendingIntent)
                
                // Ignore Button starts Service with ACTION_IGNORE_SESSION and EXTRA_SESSION_ID
                val ignoreIntent = Intent(this@PhoneAwayService, PhoneAwayService::class.java).apply {
                    action = ACTION_IGNORE_SESSION
                    putExtra(EXTRA_SESSION_ID, sessionId)
                }
                val ignorePendingIntent = PendingIntent.getService(
                    this@PhoneAwayService, 11, ignoreIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.btn_ignore, ignorePendingIntent)
            }
            
            val notification = NotificationCompat.Builder(this@PhoneAwayService, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_phone_away)
                .setContentTitle("Focus Session Completed!")
                .setCustomContentView(collapsedViews)
                .setCustomBigContentView(expandedViews)
                .setStyle(NotificationCompat.DecoratedCustomViewStyle())
                .setAutoCancel(true)
                .setContentIntent(createPendingIntent())
                .build()
                
            val nm = getSystemService(NotificationManager::class.java)
            nm.notify(COMPLETION_NOTIFICATION_ID, notification)
        }
    }

    private fun formatDuration(seconds: Long): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return if (h > 0) "%02d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        // Schedule an alarm 1 second later to restart the service if tracking is enabled
        val restartIntent = Intent(this, PhoneAwayService::class.java).apply {
            action = ACTION_START
        }
        val pi = PendingIntent.getService(
            this, 2, restartIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val am = getSystemService(AlarmManager::class.java)
        // Use setAndAllowWhileIdle to avoid requiring SCHEDULE_EXACT_ALARM permission on Android 13+
        if (am != null) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 1000L, pi)
        }
    }

    private fun formatUptimeSeconds(seconds: Long): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return if (h > 0) "%02d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
    }

    private fun formatDurationShort(seconds: Long): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        return when {
            h > 0  -> "${h}h ${m}m"
            m > 0  -> "${m}m"
            else   -> "${seconds}s"
        }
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
        // DO NOT call setTrackingEnabled(false) here.
        // onDestroy is called for BOTH user-stop AND system kills.
        // Clearing the flag here prevents BootReceiver and WatchdogWorker from restarting tracking.
        // The flag is only cleared in the ACTION_STOP handler (user-initiated stop).
        serviceScope.cancel()
    }

    private fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        }
        return mode == android.app.AppOpsManager.MODE_ALLOWED
    }

    private fun getAppUsageDuring(startTime: Long, endTime: Long): Map<String, Long> {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager
        val events = try {
            usm.queryEvents(startTime, endTime)
        } catch (e: Exception) {
            return emptyMap()
        }
        val event = android.app.usage.UsageEvents.Event()
        val appDurations = mutableMapOf<String, Long>()
        val lastEventTime = mutableMapOf<String, Long>()

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val pkg = event.packageName
            val time = event.timeStamp
            val type = event.eventType

            if (type == android.app.usage.UsageEvents.Event.ACTIVITY_RESUMED) {
                lastEventTime[pkg] = time
            } else if (type == android.app.usage.UsageEvents.Event.ACTIVITY_PAUSED || 
                       type == android.app.usage.UsageEvents.Event.ACTIVITY_STOPPED) {
                val start = lastEventTime[pkg]
                if (start != null) {
                    val dur = time - start
                    if (dur > 0) {
                        appDurations[pkg] = (appDurations[pkg] ?: 0L) + dur
                    }
                    lastEventTime.remove(pkg)
                }
            }
        }
        for ((pkg, start) in lastEventTime) {
            val dur = endTime - start
            if (dur > 0) {
                appDurations[pkg] = (appDurations[pkg] ?: 0L) + dur
            }
        }

        val ignoredPackages = setOf("android", "com.android.systemui", packageName)
        return appDurations.filterKeys { it !in ignoredPackages && !it.contains("launcher") }
    }

    private fun getAppName(context: Context, packageName: String): String {
        val pm = context.packageManager
        return try {
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        } catch (e: Exception) {
            packageName.substringAfterLast('.')
        }
    }
}
