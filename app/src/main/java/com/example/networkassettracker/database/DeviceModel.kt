package com.example.networkassettracker.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class DeviceModel(
    @PrimaryKey val model_no: String,
    val device_type: String,
    val manufacturer: String
)