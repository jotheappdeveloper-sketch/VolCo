package com.volco.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.volco.app.data.local.dao.ScheduleDao
import com.volco.app.data.local.dao.VolumeProfileDao
import com.volco.app.data.local.entity.ScheduleEntity
import com.volco.app.data.local.entity.VolumeProfileEntity

@Database(
    entities = [
        VolumeProfileEntity::class,
        ScheduleEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class VolCoDatabase : RoomDatabase() {
    abstract fun volumeProfileDao(): VolumeProfileDao
    abstract fun scheduleDao(): ScheduleDao

    companion object {
        const val DATABASE_NAME = "volco_database"
    }
}
