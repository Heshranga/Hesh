package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DailyPlanSlot
import com.example.data.WaterRepository
import com.example.data.WaterSettings
import com.example.receiver.WaterAlarmScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class WaterViewModel(
    private val repository: WaterRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(getTodayDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Active slots for selected date
    val slots: StateFlow<List<DailyPlanSlot>> = _selectedDate
        .flatMapLatest { date ->
            repository.getSlotsForDateFlow(date)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val settings: StateFlow<WaterSettings> = repository.settingsFlow
        .map { it ?: WaterSettings() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WaterSettings()
        )

    val uniqueDates: StateFlow<List<String>> = repository.uniqueDatesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf(getTodayDateString())
        )

    // Simulating notifications in-app so a user on streaming emulator can test it live!
    private val _simulatedNotifications = MutableStateFlow<List<String>>(emptyList())
    val simulatedNotifications: StateFlow<List<String>> = _simulatedNotifications.asStateFlow()

    init {
        loadOrCreateTodayPlan()
    }

    fun getTodayDateString(): String {
        return WaterRepository.getTodayString()
    }

    fun changeSelectedDate(date: String) {
        _selectedDate.value = date
    }

    fun loadOrCreateTodayPlan() {
        viewModelScope.launch {
            val today = getTodayDateString()
            repository.generatePlanForDateIfNeeded(today)
        }
    }

    /**
     * Re-generate/reset plan for today when settings change
     */
    fun regenerateTodayPlan() {
        viewModelScope.launch {
            val today = getTodayDateString()
            repository.generatePlanForDateIfNeeded(today, forceRegenerate = true)
        }
    }

    fun markDrank(context: Context, slotId: Int, actualVolume: Int) {
        viewModelScope.launch {
            repository.markSlotAsDrank(slotId, actualVolume)
            
            // Re-schedule remaining alarms with updated volumes
            val todaySlots = repository.getSlotsForDateFlow(getTodayDateString()).first()
            if (settings.value.notificationEnabled) {
                WaterAlarmScheduler.scheduleAlarmsForSlots(context, todaySlots)
            }
        }
    }

    fun markSkipped(context: Context, slotId: Int) {
        viewModelScope.launch {
            repository.markSlotAsSkipped(slotId)
            
            // Re-schedule remaining alarms with updated distributed volumes
            val todaySlots = repository.getSlotsForDateFlow(getTodayDateString()).first()
            if (settings.value.notificationEnabled) {
                WaterAlarmScheduler.scheduleAlarmsForSlots(context, todaySlots)
            }
        }
    }

    fun addCustomDrink(volume: Int) {
        viewModelScope.launch {
            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            val timeStr = sdf.format(Date())
            repository.addCustomDrink(volume, timeStr)
        }
    }

    fun updateSettings(context: Context, newSettings: WaterSettings, autoRegeneratePlan: Boolean = false) {
        viewModelScope.launch {
            repository.updateSettings(newSettings)
            if (autoRegeneratePlan) {
                repository.generatePlanForDateIfNeeded(getTodayDateString(), forceRegenerate = true)
            }
            
            // Re-schedule alarms
            val todaySlots = repository.getSlotsForDateFlow(getTodayDateString()).first()
            if (newSettings.notificationEnabled) {
                WaterAlarmScheduler.scheduleAlarmsForSlots(context, todaySlots)
            } else {
                todaySlots.forEach { WaterAlarmScheduler.cancelAlarmForSlot(context, it) }
            }
        }
    }

    fun addSimulatedNotification(volume: Int, timeStr: String) {
        val message = "වතුර බොන්න වේලාව හරි! 💧\nදැන් වතුර $volume ml පානය කරන්න ($timeStr)"
        val currentList = _simulatedNotifications.value.toMutableList()
        currentList.add(0, message) // newer notifications on top
        _simulatedNotifications.value = currentList
    }

    fun clearSimulatedNotifications() {
        _simulatedNotifications.value = emptyList()
    }
}
