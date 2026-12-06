package com.example.networkassettracker.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "HealthCheckReport",
    foreignKeys = [
        ForeignKey(
            entity = DeviceInfo::class,
            parentColumns = ["ip_address"],
            childColumns = ["ip_address"]
        )
    ]
)
data class HealthCheckReport(
    @PrimaryKey val ip_address: String,
    val health_status: String,
    val firmware_vulnerabilities: String
)

