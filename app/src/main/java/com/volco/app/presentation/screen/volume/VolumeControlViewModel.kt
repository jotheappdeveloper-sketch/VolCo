package com.volco.app.presentation.screen.volume

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.volco.app.core.constants.AudioStreamType
import com.volco.app.domain.model.VolumeState
import com.volco.app.domain.usecase.volume.GetAllVolumesUseCase
import com.volco.app.domain.usecase.volume.LockVolumeUseCase
import com.volco.app.domain.usecase.volume.SetVolumeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VolumeControlViewModel @Inject constructor(
    private val getAllVolumesUseCase: GetAllVolumesUseCase,
    private val setVolumeUseCase: SetVolumeUseCase,
    private val lockVolumeUseCase: LockVolumeUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val streamInt: Int = checkNotNull(savedStateHandle["streamType"])
    private val streamType = AudioStreamType.fromStreamInt(streamInt) ?: AudioStreamType.MEDIA
    
    private val _volumeState = MutableStateFlow<VolumeState?>(null)
    val volumeState: StateFlow<VolumeState?> = _volumeState.asStateFlow()

    init {
        viewModelScope.launch {
            getAllVolumesUseCase().collect { states ->
                _volumeState.value = states.find { it.streamType == streamType }
            }
        }
    }

    fun setVolume(volume: Int) {
        viewModelScope.launch {
            setVolumeUseCase(streamType, volume)
        }
    }

    fun toggleLock(locked: Boolean) {
        viewModelScope.launch {
            if (locked) {
                _volumeState.value?.let { state ->
                    lockVolumeUseCase(streamType, state.currentVolume)
                }
            } else {
                lockVolumeUseCase.unlock(streamType)
            }
        }
    }
    
    fun toggleMute() {
        viewModelScope.launch {
            _volumeState.value?.let { state ->
                if (state.currentVolume > 0) {
                    setVolumeUseCase(streamType, 0)
                } else {
                    // Restore to halfway if muted
                    setVolumeUseCase(streamType, state.maxVolume / 2)
                }
            }
        }
    }
}
