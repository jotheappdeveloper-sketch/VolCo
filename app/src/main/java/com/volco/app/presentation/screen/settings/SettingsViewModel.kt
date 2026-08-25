package com.volco.app.presentation.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.volco.app.core.permissions.PermissionManager
import com.volco.app.data.local.datastore.SettingsDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val permissionManager: PermissionManager,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {
    private val _hasDnd = MutableStateFlow(permissionManager.hasNotificationPolicyAccess())
    val hasDnd = _hasDnd.asStateFlow()

    val batteryMonitorEnabled = settingsDataStore.batteryMonitorEnabled.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), false
    )
    val batteryFullAlarmEnabled = settingsDataStore.batteryFullAlarmEnabled.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), true
    )
    val batteryLowTtsEnabled = settingsDataStore.batteryLowTtsEnabled.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), true
    )
    val batteryLowThreshold = settingsDataStore.batteryLowThreshold.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), 25
    )

    fun updatePermissionStatus() {
        _hasDnd.value = permissionManager.hasNotificationPolicyAccess()
    }

    fun setBatteryMonitorEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setBatteryMonitorEnabled(enabled) }
    }

    fun setBatteryFullAlarmEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setBatteryFullAlarmEnabled(enabled) }
    }

    fun setBatteryLowTtsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setBatteryLowTtsEnabled(enabled) }
    }

    fun setBatteryLowThreshold(threshold: Int) {
        viewModelScope.launch { settingsDataStore.setBatteryLowThreshold(threshold) }
    }
}
