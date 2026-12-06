package com.example.networkassettracker.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface NetworkAssetDao {

    @Insert
    suspend fun insertContract(contract: ContractSupportDetails)
    @Query("""
    UPDATE ContractSupportDetails
    SET support_vendor = :supportVendor,
        support_level = :supportLevel,
        contract_status = :contractStatus
    WHERE sales_order_no = :salesOrderNo
""")
    suspend fun updateContract(
        salesOrderNo: String,
        supportVendor: String,
        supportLevel: String,
        contractStatus: String
    ): Int
    @Query("""
    DELETE FROM ContractSupportDetails
    WHERE sales_order_no = :salesOrderNo
    AND NOT EXISTS (
        SELECT 1 FROM DeviceInfo
        WHERE DeviceInfo.sales_order_no =
              ContractSupportDetails.sales_order_no
    )
""")
    suspend fun deleteContract(
        salesOrderNo: String
    ): Int

    @Insert
    suspend fun insertDevice(device: DeviceInfo)
    @Query("""
    UPDATE DeviceInfo
    SET device_name = :deviceName,
        model_no = :modelNo,
        location = :location,
        sales_order_no = :salesOrderNo
    WHERE serial_no = :serialNo
""")
    suspend fun updateDevice(
        serialNo: String,
        deviceName: String,
        modelNo: String,
        location: String,
        salesOrderNo: String
    ): Int
    @Query("""
    DELETE FROM DeviceInfo
    WHERE serial_no = :serialNo
    AND NOT EXISTS (
        SELECT 1 FROM HealthCheckReport
        WHERE HealthCheckReport.ip_address = DeviceInfo.ip_address
    )
""")
    suspend fun deleteDevice(
        serialNo: String
    ): Int

    @Insert
    suspend fun insertHealthReport(report: HealthCheckReport)
    @Query("""
    UPDATE HealthCheckReport
    SET health_status = :healthStatus,
        firmware_vulnerabilities = :firmwareVulnerabilities
    WHERE ip_address = :ipAddress
""")
    suspend fun updateHealthReport(
        ipAddress: String,
        healthStatus: String,
        firmwareVulnerabilities: String
    ): Int
    @Query("""
    DELETE FROM HealthCheckReport
    WHERE ip_address = :ipAddress
""")
    suspend fun deleteHealthReport(
        ipAddress: String
    ): Int

    @Insert
    suspend fun insertDeviceModel(model: DeviceModel)
    @Query("""
    UPDATE DeviceModel
    SET device_type = :deviceType,
        manufacturer = :manufacturer
    WHERE model_no = :modelNo
""")
    suspend fun updateDeviceModel(
        modelNo: String,
        deviceType: String,
        manufacturer: String
    ): Int

    @Query("""
    DELETE FROM DeviceModel
    WHERE model_no = :modelNo
    AND NOT EXISTS (
        SELECT 1 FROM DeviceInfo
        WHERE DeviceInfo.model_no = DeviceModel.model_no
    )
""")
    suspend fun deleteDeviceModel(
        modelNo: String
    ): Int

    @Query("SELECT * FROM DeviceInfo")
    suspend fun getAllDevices(): List<DeviceInfo>

    @Query("SELECT * FROM ContractSupportDetails")
    suspend fun getAllContracts(): List<ContractSupportDetails>

    @Query("SELECT * FROM HealthCheckReport")
    suspend fun getAllHealthReports(): List<HealthCheckReport>

    @Query("SELECT * FROM DeviceModel")
    suspend fun getAllDeviceModels(): List<DeviceModel>

    @Query("SELECT ip_address FROM DeviceInfo WHERE serial_no = :serialNo")
    suspend fun getIpBySerial(serialNo: String): String?

    @Query("""
    SELECT ContractSupportDetails.contract_status
    FROM DeviceInfo
    INNER JOIN ContractSupportDetails
    ON DeviceInfo.sales_order_no = ContractSupportDetails.sales_order_no
    WHERE DeviceInfo.ip_address = :ipAddress
""")
    suspend fun getContractStatusByIp(ipAddress: String): String?

    @Query("""
    SELECT ContractSupportDetails.support_vendor
    FROM DeviceInfo
    INNER JOIN ContractSupportDetails
    ON DeviceInfo.sales_order_no = ContractSupportDetails.sales_order_no
    WHERE DeviceInfo.ip_address = :ipAddress
""")
    suspend fun getSupportVendorByIp(ipAddress: String): String?

    @Query("""
    SELECT ContractSupportDetails.support_level
    FROM DeviceInfo
    INNER JOIN ContractSupportDetails
    ON DeviceInfo.sales_order_no = ContractSupportDetails.sales_order_no
    WHERE DeviceInfo.serial_no = :serialNo
""")
    suspend fun getSupportLevelBySerial(serialNo: String): String?

    @Query("SELECT location FROM DeviceInfo WHERE serial_no = :serialNo")
    suspend fun getLocationBySerial(serialNo: String): String?
}