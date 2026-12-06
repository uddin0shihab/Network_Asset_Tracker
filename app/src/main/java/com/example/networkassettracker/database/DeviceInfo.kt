package com.example.networkassettracker.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "DeviceInfo",
    foreignKeys = [
        ForeignKey(
            entity = ContractSupportDetails::class,
            parentColumns = ["sales_order_no"],
            childColumns = ["sales_order_no"]
        ),
        ForeignKey(
            entity = DeviceModel::class,
            parentColumns = ["model_no"],
            childColumns = ["model_no"]
        )
    ],
    indices = [
        Index(value = ["sales_order_no"]),
        Index(value = ["ip_address"], unique = true),
        Index(value = ["model_no"])
    ]
)
data class DeviceInfo(
    @PrimaryKey val serial_no: String,
    val device_name: String,
    val model_no: String,
    val ip_address: String,
    val location: String,
    val sales_order_no: String
)