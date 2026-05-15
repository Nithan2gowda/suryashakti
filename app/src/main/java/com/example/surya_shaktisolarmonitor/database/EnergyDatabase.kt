package com.example.surya_shaktisolarmonitor.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.surya_shaktisolarmonitor.model.EnergyData

@Database(entities = [EnergyData::class], version = 1)
abstract class EnergyDatabase : RoomDatabase() {

    abstract fun energyDao(): EnergyDao
}