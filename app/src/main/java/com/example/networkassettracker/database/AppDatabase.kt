package com.example.networkassettracker.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ContractSupportDetails::class,
        DeviceInfo::class,
        HealthCheckReport::class,
        DeviceModel::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun networkAssetDao(): NetworkAssetDao

}