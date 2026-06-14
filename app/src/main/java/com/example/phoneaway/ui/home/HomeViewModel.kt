package com.example.phoneaway.ui.home

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneaway.data.db.PhoneAwayDao
import com.example.phoneaway.data.db.PhoneAwaySession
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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class HomeUiState(
    val isTrackingActive: Boolean = false,
    val isPhoneAway: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val lastSessionDuration: Long = 0L,
    val showWelcomeBack: Boolean = false,
    val todayTotalSeconds: Long = 0L,
    val todaySessionCount: Int = 0,
    val todayLongestSeconds: Long = 0L,
    val recentSessions: List<PhoneAwaySession> = emptyList(),
    val activeGoal: UserGoal? = null,
    val selectedCategory: String = "GENERAL",
    val phoneUseSeconds: Long = 0L,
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
        if (isBound) {
            context.unbindService(serviceConnection)
            isBound = false
        }
        _uiState.value = _uiState.value.copy(isTrackingActive = false, isPhoneAway = false)
    }

    fun dismissWelcomeBack() {
        _uiState.value = _uiState.value.copy(showWelcomeBack = false)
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
                val wasAway = _uiState.value.isPhoneAway
                if (wasAway && !away && _uiState.value.elapsedSeconds > 5) {
                    // Phone just came back — show welcome screen
                    _uiState.value = _uiState.value.copy(
                        isPhoneAway = false,
                        showWelcomeBack = true,
                        lastSessionDuration = _uiState.value.elapsedSeconds
                    )
                } else {
                    _uiState.value = _uiState.value.copy(isPhoneAway = away)
                }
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
        viewModelScope.launch {
            svc.lastSessionDuration.collect { dur ->
                if (dur > 0) _uiState.value = _uiState.value.copy(lastSessionDuration = dur)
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
                if (enabled) {
                    _uiState.value = _uiState.value.copy(isTrackingActive = true)
                    if (!isBound) bindToService()
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        unbindFromService()
    }
}
