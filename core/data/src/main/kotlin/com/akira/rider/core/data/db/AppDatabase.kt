package com.akira.rider.core.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.akira.rider.core.data.db.converters.Converters
import com.akira.rider.core.data.db.dao.BikeDao
import com.akira.rider.core.data.db.dao.TripDao
import com.akira.rider.core.data.model.BikeProfileEntity
import com.akira.rider.core.data.model.BikeTelemetryEntity
import com.akira.rider.core.data.model.TripEntity
import com.akira.rider.core.data.model.TripWaypointEntity

@Database(
    entities = [
        BikeProfileEntity::class,
        BikeTelemetryEntity::class,
        TripEntity::class,
        TripWaypointEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bikeDao(): BikeDao
    abstract fun tripDao(): TripDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "akira_rider.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}