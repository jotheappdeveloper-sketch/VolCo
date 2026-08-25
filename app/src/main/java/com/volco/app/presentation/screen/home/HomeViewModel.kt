package com.volco.app.presentation.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.volco.app.core.constants.AudioStreamType
import com.volco.app.core.permissions.PermissionManager
import com.volco.app.domain.model.BatteryState
import com.volco.app.domain.model.VolumeState
import com.volco.app.domain.usecase.battery.ObserveBatteryUseCase
import com.volco.app.domain.usecase.volume.GetAllVolumesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import com.volco.app.domain.usecase.volume.SetVolumeUseCase
import com.volco.app.domain.usecase.volume.LockVolumeUseCase
import kotlinx.coroutines.launch
import com.volco.app.domain.usecase.schedule.ScheduleStreamLockUseCase
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    getAllVolumesUseCase: GetAllVolumesUseCase,
    observeBatteryUseCase: ObserveBatteryUseCase,
    private val permissionManager: PermissionManager,
    private val setVolumeUseCase: SetVolumeUseCase,
    private val lockVolumeUseCase: LockVolumeUseCase,
    private val scheduleStreamLockUseCase: ScheduleStreamLockUseCase
) : ViewModel() {

    private val _permissionsGranted = MutableStateFlow(permissionManager.allPermissionsGranted())
    val permissionsGranted: StateFlow<Boolean> = _permissionsGranted.asStateFlow()
    
    val volumeStates: StateFlow<List<VolumeState>> = getAllVolumesUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
    val batteryState: StateFlow<BatteryState> = observeBatteryUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BatteryState()
        )

    fun checkPermissions() {
        _permissionsGranted.value = permissionManager.allPermissionsGranted()
    }
    
    fun setVolume(streamType: AudioStreamType, volume: Int) {
        setVolumeUseCase(streamType, volume)
    }

    fun toggleLock(volumeState: VolumeState) {
        viewModelScope.launch {
            if (volumeState.isLocked) {
                lockVolumeUseCase.unlock(volumeState.streamType)
            } else {
                lockVolumeUseCase(volumeState.streamType, volumeState.currentVolume)
            }
        }
    }

    fun toggleMute(volumeState: VolumeState) {
        val newVolume = if (volumeState.currentVolume == 0) {
            if (volumeState.maxVolume > 0) volumeState.maxVolume / 3 else 1
        } else {
            0
        }
        setVolumeUseCase(volumeState.streamType, newVolume)
    }

    fun scheduleVolume(
        streamType: AudioStreamType,
        startTime: LocalTime,
        endTime: LocalTime,
        lockVolume: Int,
        endVolume: Int
    ) {
        scheduleStreamLockUseCase(streamType, startTime, endTime, lockVolume, endVolume)
    }

    fun getStreamTypeColor(streamType: AudioStreamType): androidx.compose.ui.graphics.Color {
        // Will map to colors in UI layer via theme
        return androidx.compose.ui.graphics.Color.Unspecified 
    }
}
