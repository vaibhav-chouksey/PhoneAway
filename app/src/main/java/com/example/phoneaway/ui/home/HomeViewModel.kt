package com.example.phoneaway.ui.home

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneaway.PhoneAwayApplication
import com.example.phoneaway.data.db.PhoneAwayDao
import com.example.phoneaway.data.db.PhoneAwaySession
import com.example.phoneaway.data.db.PhoneUseSession
import com.example.phoneaway.data.db.AppUsageAggregate
import com.example.phoneaway.data.db.UserGoal
import com.example.phoneaway.data.model.SessionCategory
import com.example.phoneaway.data.preferences.UserPreferences
import com.example.phoneaway.service.PhoneAwayService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class HomeUiState(
    val isTrackingActive: Boolean = false,
    val isPhoneAway: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val lastSessionDuration: Long = 0L,
    val lastSessionId: Long = -1L,
    val lastSessionCategory: String = "GENERAL",
    val showWelcomeBack: Boolean = false,
    val todayTotalSeconds: Long = 0L,
    val todaySessionCount: Int = 0,
    val todayLongestSeconds: Long = 0L,
    val recentSessions: List<PhoneAwaySession> = emptyList(),
    val activeGoal: UserGoal? = null,
    val selectedCategory: String = "GENERAL",
    val phoneUseSeconds: Long = 0L,
    val todayUptimeSeconds: Long = 0L,
    val appUsageAggregates: List<AppUsageAggregate> = emptyList(),
    val useSessions: List<PhoneUseSession> = emptyList(),
    val hasUsagePermission: Boolean = false,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: PhoneAwayDao,
    private val userPreferences: UserPreferences,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var service: PhoneAwayService? = null
    private var isBound = false

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val localBinder = binder as? PhoneAwayService.LocalBinder ?: return
            service = localBinder.getService()
            isBound = true
            observeServiceState()
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
            isBound = false
        }
    }

    init {
        observeDbState()
        checkUsagePermission()
    }

    fun bindToService() {
        val intent = Intent(context, PhoneAwayService::class.java)
        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    fun unbindFromService() {
        if (isBound) {
            context.unbindService(serviceConnection)
            isBound = false
        }
    }

    fun startTracking() {
        viewModelScope.launch {
            userPreferences.setTrackingEnabled(true)
        }
        val intent = Intent(context, PhoneAwayService::class.java).apply {
            action = PhoneAwayService.ACTION_START
        }
        context.startForegroundService(intent)
        // Also establish the application-level persistent binding
        (context.applicationContext as PhoneAwayApplication).bindServicePersistently()
        
        if (!isBound) bindToService()
        _uiState.value = _uiState.value.copy(isTrackingActive = true)
    }

    fun stopTracking() {
        viewModelScope.launch {
            userPreferences.setTrackingEnabled(false)
        }
        val intent = Intent(context, PhoneAwayService::class.java).apply {
            action = PhoneAwayService.ACTION_STOP
        }
        context.startService(intent)
        // Release the application-level binding
        (context.applicationContext as PhoneAwayApplication).unbindServicePersistently()

        if (isBound) {
            context.unbindService(serviceConnection)
            isBound = false
        }
        _uiState.value = _uiState.value.copy(isTrackingActive = false, isPhoneAway = false)
    }

    fun dismissWelcomeBack() {
        viewModelScope.launch {
            userPreferences.setShowWelcomeBack(false)
            _uiState.value = _uiState.value.copy(showWelcomeBack = false)
        }
    }

    fun updateLastSessionCategory(category: SessionCategory) {
        val id = _uiState.value.lastSessionId
        if (id != -1L) {
            viewModelScope.launch {
                dao.updateSessionCategory(id, category.name)
                _uiState.value = _uiState.value.copy(lastSessionCategory = category.name)
            }
        }
    }

    fun ignoreLastSession() {
        val id = _uiState.value.lastSessionId
        if (id != -1L) {
            viewModelScope.launch {
                dao.deleteSession(id)
                userPreferences.setShowWelcomeBack(false)
                userPreferences.setLastSessionId(-1L)
                _uiState.value = _uiState.value.copy(showWelcomeBack = false, lastSessionId = -1L)
            }
        }
    }

    fun checkUsagePermission() {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
        val mode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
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
        val hasPerm = mode == android.app.AppOpsManager.MODE_ALLOWED
        _uiState.value = _uiState.value.copy(hasUsagePermission = hasPerm)
    }

    fun setCategory(category: SessionCategory) {
        viewModelScope.launch {
            userPreferences.setSelectedCategory(category.name)
            _uiState.value = _uiState.value.copy(selectedCategory = category.name)
        }
    }

    fun saveGoal(dailyMinutes: Int, sessionMinutes: Int, warningMinutes: Int, category: String) {
        viewModelScope.launch {
            dao.deactivateAllGoals()
            dao.insertGoal(
                UserGoal(
                    dailyTargetMinutes = dailyMinutes,
                    sessionTargetMinutes = sessionMinutes,
                    warningAfterMinutes = warningMinutes,
                    category = category
                )
            )
        }
    }

    private fun observeServiceState() {
        val svc = service ?: return
        viewModelScope.launch {
            svc.isPhoneAway.collect { away ->
                _uiState.value = _uiState.value.copy(isPhoneAway = away)
            }
        }
        viewModelScope.launch {
            svc.elapsedSeconds.collect { elapsed ->
                _uiState.value = _uiState.value.copy(elapsedSeconds = elapsed)
            }
        }
        viewModelScope.launch {
            svc.phoneUseSeconds.collect { useSeconds ->
                _uiState.value = _uiState.value.copy(phoneUseSeconds = useSeconds)
            }
        }
    }

    private fun observeDbState() {
        val todayMidnight = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        viewModelScope.launch {
            // Load enough sessions for meaningful filtering in HistoryTab and InsightsTab.
            // 200 sessions covers >6 months of daily usage comfortably.
            dao.getRecentSessions(200).collect { sessions ->
                _uiState.value = _uiState.value.copy(recentSessions = sessions)
            }
        }
        var statsJobs: List<kotlinx.coroutines.Job>? = null
        viewModelScope.launch {
            dao.getActiveGoal().collect { goal ->
                _uiState.value = _uiState.value.copy(activeGoal = goal)
                
                // Cancel previous category stats collectors
                statsJobs?.forEach { it.cancel() }
                
                val category = goal?.category ?: "GENERAL"
                statsJobs = listOf(
                    viewModelScope.launch {
                        dao.getTotalDurationSince(todayMidnight, category).collect { total ->
                            _uiState.value = _uiState.value.copy(todayTotalSeconds = total ?: 0L)
                        }
                    },
                    viewModelScope.launch {
                        dao.getSessionCountSince(todayMidnight, category).collect { count ->
                            _uiState.value = _uiState.value.copy(todaySessionCount = count)
                        }
                    },
                    viewModelScope.launch {
                        dao.getLongestSessionSince(todayMidnight, category).collect { longest ->
                            _uiState.value = _uiState.value.copy(todayLongestSeconds = longest ?: 0L)
                        }
                    }
                )
            }
        }
        viewModelScope.launch {
            userPreferences.selectedCategory.collect { cat ->
                _uiState.value = _uiState.value.copy(selectedCategory = cat)
            }
        }
        viewModelScope.launch {
            userPreferences.isTrackingEnabled.collect { enabled ->
                _uiState.value = _uiState.value.copy(isTrackingActive = enabled)
                if (enabled) {
                    if (!isBound) bindToService()
                } else {
                    unbindFromService()
                }
            }
        }
        viewModelScope.launch {
            userPreferences.todayUptimeSeconds.collect { uptime ->
                _uiState.value = _uiState.value.copy(todayUptimeSeconds = uptime)
            }
        }
        viewModelScope.launch {
            userPreferences.showWelcomeBack.collect { show ->
                _uiState.value = _uiState.value.copy(showWelcomeBack = show)
            }
        }
        viewModelScope.launch {
            userPreferences.lastSessionId.collect { id ->
                _uiState.value = _uiState.value.copy(lastSessionId = id)
                if (id != -1L) {
                    // Find the category of the last session from our recent sessions
                    val session = dao.getRecentSessions(10).firstOrNull()?.find { it.id == id }
                    if (session != null) {
                        _uiState.value = _uiState.value.copy(lastSessionCategory = session.category)
                    }
                }
            }
        }
        viewModelScope.launch {
            userPreferences.lastSessionDuration.collect { duration ->
                _uiState.value = _uiState.value.copy(lastSessionDuration = duration)
            }
        }
        viewModelScope.launch {
            dao.getAllUseSessions().collect { sessions ->
                _uiState.value = _uiState.value.copy(useSessions = sessions)
            }
        }
        viewModelScope.launch {
            dao.getAggregateAppUsage().collect { aggregates ->
                _uiState.value = _uiState.value.copy(appUsageAggregates = aggregates)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        unbindFromService()
    }
}
