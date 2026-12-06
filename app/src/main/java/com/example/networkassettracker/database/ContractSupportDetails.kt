
package com.example.networkassettracker.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ContractSupportDetails")
data class ContractSupportDetails(
    @PrimaryKey val sales_order_no: String,
    val support_vendor: String,
    val support_level: String,
    val contract_status: String
)