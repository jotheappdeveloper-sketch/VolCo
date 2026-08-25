package com.volco.app.di

import com.volco.app.data.repository.AudioRepositoryImpl
import com.volco.app.data.repository.BatteryRepositoryImpl
import com.volco.app.data.repository.ScheduleRepositoryImpl
import com.volco.app.data.repository.VolumeProfileRepositoryImpl
import com.volco.app.domain.repository.AudioRepository
import com.volco.app.domain.repository.BatteryRepository
import com.volco.app.domain.repository.ScheduleRepository
import com.volco.app.domain.repository.VolumeProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAudioRepository(impl: AudioRepositoryImpl): AudioRepository

    @Binds
    @Singleton
    abstract fun bindBatteryRepository(impl: BatteryRepositoryImpl): BatteryRepository

    @Binds
    @Singleton
    abstract fun bindVolumeProfileRepository(impl: VolumeProfileRepositoryImpl): VolumeProfileRepository

    @Binds
    @Singleton
    abstract fun bindScheduleRepository(impl: ScheduleRepositoryImpl): ScheduleRepository
}
