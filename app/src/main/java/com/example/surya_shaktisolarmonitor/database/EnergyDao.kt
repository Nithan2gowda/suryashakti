package com.example.surya_shaktisolarmonitor.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.surya_shaktisolarmonitor.model.EnergyData

@Dao
interface EnergyDao {

    @Insert
    suspend fun insert(data: EnergyData)

    @Query("SELECT * FROM energy_table")
    suspend fun getAllData(): List<EnergyData>
}