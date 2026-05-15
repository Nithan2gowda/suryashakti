package com.example.surya_shaktisolarmonitor.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "energy_table")
data class EnergyData(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val date: String,

    val generated: Float,

    val consumed: Float,

    val weather: String
)