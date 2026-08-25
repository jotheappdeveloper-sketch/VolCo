package com.volco.app.di

import android.content.Context
import androidx.room.Room
import com.volco.app.data.local.dao.ScheduleDao
import com.volco.app.data.local.dao.VolumeProfileDao
import com.volco.app.data.local.database.VolCoDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VolCoDatabase =
        Room.databaseBuilder(
            context,
            VolCoDatabase::class.java,
            VolCoDatabase.DATABASE_NAME
        ).build()

    @Provides
    fun provideVolumeProfileDao(database: VolCoDatabase): VolumeProfileDao =
        database.volumeProfileDao()

    @Provides
    fun provideScheduleDao(database: VolCoDatabase): ScheduleDao =
        database.scheduleDao()
}
