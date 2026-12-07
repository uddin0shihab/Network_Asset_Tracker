package com.example.networkassettracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.networkassettracker.ui.theme.NetworkAssetTrackerTheme
import androidx.room.Room
import com.example.networkassettracker.database.AppDatabase
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.networkassettracker.database.ContractSupportDetails
import com.example.networkassettracker.database.DeviceInfo
import com.example.networkassettracker.database.HealthCheckReport
import com.example.networkassettracker.database.DeviceModel
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import com.example.networkassettracker.database.NetworkAssetDao
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "network_asset_database"
        ).fallbackToDestructiveMigration(false).build()

        val dao = db.networkAssetDao()

        lifecycleScope.launch {

            if (dao.getAllContracts().isEmpty()) {
                dao.insertContract(
                    ContractSupportDetails(
                        sales_order_no = "SO100",
                        support_vendor = "Cisco",
                        support_level = "24x7",
                        contract_status = "Active"
                    )
                )
            }

            if (dao.getAllDeviceModels().isEmpty()) {
                dao.insertDeviceModel(
                    DeviceModel(
                        model_no = "C9300",
                        device_type = "Switch",
                        manufacturer = "Cisco"
                    )
                )
            }

            if (dao.getAllDevices().isEmpty()) {
                dao.insertDevice(
                    DeviceInfo(
                        serial_no = "SN1001",
                        device_name = "Core-SW",
                        model_no = "C9300",
                        ip_address = "10.10.10.1",
                        location = "Data Center",
                        sales_order_no = "SO100"
                    )
                )
            }

            if (dao.getAllHealthReports().isEmpty()) {
                dao.insertHealthReport(
                    HealthCheckReport(
                        ip_address = "10.10.10.1",
                        health_status = "Healthy",
                        firmware_vulnerabilities = "None"
                    )
                )
            }

            val ipAddress = dao.getIpBySerial("SN1001")
            println("Device IP Address: $ipAddress")

            val contractStatus = dao.getContractStatusByIp("10.10.10.1")
            println("Contract Status: $contractStatus")

            val supportVendor = dao.getSupportVendorByIp("10.10.10.1")
            println("Support Vendor: $supportVendor")

            val supportLevel = dao.getSupportLevelBySerial("SN1001")
            println("Support Level: $supportLevel")

            val deviceLocation = dao.getLocationBySerial("SN1001")
            println("Device Location: $deviceLocation")
        }

        setContent {
            NetworkAssetTrackerTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Greeting(
                        name = "Network Asset Tracker",
                        modifier = Modifier.padding(innerPadding),
                        dao = dao
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(
    name: String,
    modifier: Modifier = Modifier,
    dao: NetworkAssetDao? = null
) {

    var serialNumber by remember { mutableStateOf("") }
    var searchResult by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    var showAddDeviceForm by remember { mutableStateOf(false) }

    var newSerialNumber by remember { mutableStateOf("") }
    var newDeviceName by remember { mutableStateOf("") }
    var newModelNumber by remember { mutableStateOf("") }
    var newIpAddress by remember { mutableStateOf("") }
    var newLocation by remember { mutableStateOf("") }
    var newSalesOrderNumber by remember { mutableStateOf("") }
    var showAddModelForm by remember { mutableStateOf(false) }

    var newModelNo by remember { mutableStateOf("") }
    var newDeviceType by remember { mutableStateOf("") }
    var newManufacturer by remember { mutableStateOf("") }
    var showAddContractForm by remember { mutableStateOf(false) }

    var newContractOrderNo by remember { mutableStateOf("") }
    var newSupportVendor by remember { mutableStateOf("") }
    var newSupportLevel by remember { mutableStateOf("") }
    var newContractStatus by remember { mutableStateOf("") }
    var showAddHealthForm by remember { mutableStateOf(false) }

    var newHealthIpAddress by remember { mutableStateOf("") }
    var newHealthStatus by remember { mutableStateOf("") }
    var newFirmwareVulnerabilities by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Text(text = name)

        Spacer(modifier = Modifier.height(20.dp))

        // Search Device Section

        OutlinedTextField(
            value = serialNumber,
            onValueChange = { serialNumber = it },
            label = { Text("Enter Serial Number") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {

                coroutineScope.launch {

                    val serial = serialNumber.trim()
                    val ip = dao?.getIpBySerial(serial)

                    if (ip != null) {

                        val contractStatus =
                            dao.getContractStatusByIp(ip)

                        val supportVendor =
                            dao.getSupportVendorByIp(ip)

                        val supportLevel =
                            dao.getSupportLevelBySerial(serial)

                        val location =
                            dao.getLocationBySerial(serial)

                        searchResult = """
                            IP Address: $ip
                            Contract Status: $contractStatus
                            Support Vendor: $supportVendor
                            Support Level: $supportLevel
                            Location: $location
                        """.trimIndent()

                    } else {

                        searchResult = "Device not found"

                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Search Device")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = searchResult)

        Spacer(modifier = Modifier.height(24.dp))

        // Add New Device Section

        Button(
            onClick = {
                showAddDeviceForm = true
                showAddModelForm = false
                showAddContractForm = false
                showAddHealthForm = false
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add/Del Device")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                showAddModelForm = true
                showAddDeviceForm = false
                showAddContractForm = false
                showAddHealthForm = false
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add/Del Device Model")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                showAddContractForm = true
                showAddDeviceForm = false
                showAddModelForm = false
                showAddHealthForm = false
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add/Del Support Contract")
        }
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                showAddHealthForm = true
                showAddDeviceForm = false
                showAddModelForm = false
                showAddContractForm = false
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add/Del Health Check Report")
        }

        if (showAddHealthForm) {

            Spacer(modifier = Modifier.height(20.dp))

            Text("New Health Check Report Details")

            OutlinedTextField(
                value = newHealthIpAddress,
                onValueChange = { newHealthIpAddress = it },
                label = { Text("IP Address") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newHealthStatus,
                onValueChange = { newHealthStatus = it },
                label = { Text("Health Status") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newFirmwareVulnerabilities,
                onValueChange = { newFirmwareVulnerabilities = it },
                label = { Text("Firmware Vulnerabilities") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        try {
                            if (dao != null) {
                                dao.insertHealthReport(
                                    HealthCheckReport(
                                        ip_address = newHealthIpAddress.trim(),
                                        health_status = newHealthStatus.trim(),
                                        firmware_vulnerabilities = newFirmwareVulnerabilities.trim()
                                    )
                                )

                                searchResult = "Health check report saved successfully!"
                                showAddHealthForm = false
                            }
                        } catch (e: Exception) {
                            searchResult = "Unable to save report: ${e.message}"
                        }
                    }
                },
                enabled = newHealthIpAddress.isNotBlank() &&
                        newHealthStatus.isNotBlank() &&
                        newFirmwareVulnerabilities.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Report")
            }
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        try {
                            if (dao != null) {
                                val updatedRows = dao.updateHealthReport(
                                    newHealthIpAddress.trim(),
                                    newHealthStatus.trim(),
                                    newFirmwareVulnerabilities.trim()
                                )

                                if (updatedRows > 0) {
                                    searchResult = "Health report updated successfully!"
                                    showAddHealthForm = false
                                } else {
                                    searchResult = "No existing health report found."
                                }
                            }
                        } catch (e: Exception) {
                            searchResult = "Unable to update report: ${e.message}"
                        }
                    }
                },
                enabled = newHealthIpAddress.isNotBlank() &&
                        newHealthStatus.isNotBlank() &&
                        newFirmwareVulnerabilities.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Update Report")
            }
            Spacer(modifier = Modifier.height(8.dp))

            var showDeleteConfirmation by remember {
                mutableStateOf(false)
            }

            Button(
                onClick = {
                    showDeleteConfirmation = true
                },
                enabled = newHealthIpAddress.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete Report")
            }

            if (showDeleteConfirmation) {
                AlertDialog(
                    onDismissRequest = {
                        showDeleteConfirmation = false
                    },
                    title = {
                        Text("Confirm Delete")
                    },
                    text = {
                        Text("Delete health report for ${newHealthIpAddress.trim()}?")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDeleteConfirmation = false

                                coroutineScope.launch {
                                    try {
                                        if (dao != null) {
                                            val deletedRows = dao.deleteHealthReport(
                                                newHealthIpAddress.trim()
                                            )

                                            if (deletedRows > 0) {
                                                searchResult = "Health report deleted successfully!"
                                                showAddHealthForm = false
                                            } else {
                                                searchResult = "No existing health report found."
                                            }
                                        }
                                    } catch (e: Exception) {
                                        searchResult = "Unable to delete report: ${e.message}"
                                    }
                                }
                            }
                        ) {
                            Text("Delete")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showDeleteConfirmation = false
                            }
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }

        if (showAddContractForm) {

            Spacer(modifier = Modifier.height(20.dp))

            Text("New Support Contract Details")

            OutlinedTextField(
                value = newContractOrderNo,
                onValueChange = { newContractOrderNo = it },
                label = { Text("Sales Order Number") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newSupportVendor,
                onValueChange = { newSupportVendor = it },
                label = { Text("Support Vendor") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newSupportLevel,
                onValueChange = { newSupportLevel = it },
                label = { Text("Support Level") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newContractStatus,
                onValueChange = { newContractStatus = it },
                label = { Text("Contract Status") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        try {
                            if (dao != null) {
                                dao.insertContract(
                                    ContractSupportDetails(
                                        sales_order_no = newContractOrderNo.trim(),
                                        support_vendor = newSupportVendor.trim(),
                                        support_level = newSupportLevel.trim(),
                                        contract_status = newContractStatus.trim()
                                    )
                                )

                                searchResult = "Support contract saved successfully!"
                                showAddContractForm = false
                            }
                        } catch (e: Exception) {
                            searchResult = "Unable to save contract: ${e.message}"
                        }
                    }
                },
                enabled = newContractOrderNo.isNotBlank() &&
                        newSupportVendor.isNotBlank() &&
                        newSupportLevel.isNotBlank() &&
                        newContractStatus.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Contract")
            }
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        try {
                            if (dao != null) {
                                val updatedRows = dao.updateContract(
                                    newContractOrderNo.trim(),
                                    newSupportVendor.trim(),
                                    newSupportLevel.trim(),
                                    newContractStatus.trim()
                                )

                                if (updatedRows > 0) {
                                    searchResult = "Support contract updated successfully!"
                                    showAddContractForm = false
                                } else {
                                    searchResult = "No existing contract found."
                                }
                            }
                        } catch (e: Exception) {
                            searchResult = "Unable to update contract: ${e.message}"
                        }
                    }
                },
                enabled = newContractOrderNo.isNotBlank() &&
                        newSupportVendor.isNotBlank() &&
                        newSupportLevel.isNotBlank() &&
                        newContractStatus.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Update Contract")
            }
            Spacer(modifier = Modifier.height(8.dp))

            var showDeleteContractConfirmation by remember {
                mutableStateOf(false)
            }

            Button(
                onClick = {
                    showDeleteContractConfirmation = true
                },
                enabled = newContractOrderNo.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete Contract")
            }

            if (showDeleteContractConfirmation) {
                AlertDialog(
                    onDismissRequest = {
                        showDeleteContractConfirmation = false
                    },
                    title = {
                        Text("Delete Contract")
                    },
                    text = {
                        Text("Are you sure you want to delete this contract?")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDeleteContractConfirmation = false

                                coroutineScope.launch {
                                    try {
                                        if (dao != null) {
                                            val deletedRows = dao.deleteContract(
                                                newContractOrderNo.trim()
                                            )

                                            if (deletedRows > 0) {
                                                searchResult = "Contract deleted successfully!"
                                                showAddContractForm = false
                                            } else {
                                                searchResult = "Contract not found or still in use."
                                            }
                                        }
                                    } catch (e: Exception) {
                                        searchResult = "Unable to delete contract: ${e.message}"
                                    }
                                }
                            }
                        ) {
                            Text("Delete")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showDeleteContractConfirmation = false
                            }
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }

        if (showAddModelForm) {

            Spacer(modifier = Modifier.height(20.dp))

            Text("New Device Model Details")

            OutlinedTextField(
                value = newModelNo,
                onValueChange = { newModelNo = it },
                label = { Text("Model Number") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newDeviceType,
                onValueChange = { newDeviceType = it },
                label = { Text("Device Type") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newManufacturer,
                onValueChange = { newManufacturer = it },
                label = { Text("Manufacturer") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        try {
                            if (dao != null) {
                                dao.insertDeviceModel(
                                    DeviceModel(
                                        model_no = newModelNo.trim(),
                                        device_type = newDeviceType.trim(),
                                        manufacturer = newManufacturer.trim()
                                    )
                                )

                                searchResult = "Device model saved successfully!"
                                showAddModelForm = false
                            }
                        } catch (e: Exception) {
                            searchResult = "Unable to save model: ${e.message}"
                        }
                    }
                },
                enabled = newModelNo.isNotBlank() &&
                        newDeviceType.isNotBlank() &&
                        newManufacturer.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Model")
            }
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        try {
                            if (dao != null) {
                                val updatedRows = dao.updateDeviceModel(
                                    newModelNo.trim(),
                                    newDeviceType.trim(),
                                    newManufacturer.trim()
                                )

                                if (updatedRows > 0) {
                                    searchResult = "Device model updated successfully!"
                                    showAddModelForm = false
                                } else {
                                    searchResult = "No existing device model found."
                                }
                            }
                        } catch (e: Exception) {
                            searchResult = "Unable to update model: ${e.message}"
                        }
                    }
                },
                enabled = newModelNo.isNotBlank() &&
                        newDeviceType.isNotBlank() &&
                        newManufacturer.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Update Model")
            }
            Spacer(modifier = Modifier.height(8.dp))

            var showDeleteModelConfirmation by remember {
                mutableStateOf(false)
            }

            Button(
                onClick = {
                    showDeleteModelConfirmation = true
                },
                enabled = newModelNo.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete Model")
            }

            if (showDeleteModelConfirmation) {
                AlertDialog(
                    onDismissRequest = {
                        showDeleteModelConfirmation = false
                    },
                    title = {
                        Text("Delete Device Model")
                    },
                    text = {
                        Text("Are you sure you want to delete model $newModelNo?")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDeleteModelConfirmation = false

                                coroutineScope.launch {
                                    try {
                                        if (dao != null) {
                                            val deletedRows =
                                                dao.deleteDeviceModel(
                                                    newModelNo.trim()
                                                )

                                            if (deletedRows > 0) {
                                                searchResult =
                                                    "Device model deleted successfully!"
                                                showAddModelForm = false
                                            } else {
                                                searchResult =
                                                    "Model not found or still in use."
                                            }
                                        }
                                    } catch (e: Exception) {
                                        searchResult =
                                            "Unable to delete model: ${e.message}"
                                    }
                                }
                            }
                        ) {
                            Text("Delete")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showDeleteModelConfirmation = false
                            }
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
        if (showAddDeviceForm) {

            Spacer(modifier = Modifier.height(20.dp))

            Text("New Device Details")

            OutlinedTextField(
                value = newSerialNumber,
                onValueChange = { newSerialNumber = it },
                label = { Text("Serial Number") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newDeviceName,
                onValueChange = { newDeviceName = it },
                label = { Text("Device Name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newModelNumber,
                onValueChange = { newModelNumber = it },
                label = { Text("Model Number") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newIpAddress,
                onValueChange = { newIpAddress = it },
                label = { Text("IP Address") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newLocation,
                onValueChange = { newLocation = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newSalesOrderNumber,
                onValueChange = { newSalesOrderNumber = it },
                label = { Text("Sales Order Number") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(

                    onClick = {
                        coroutineScope.launch {

                            val ipParts = newIpAddress.trim().split(".")

                            val isValidIp = ipParts.size == 4 &&
                                    ipParts.all { part ->
                                        part.isNotEmpty() &&
                                                part.all { it in '0'..'9' } &&
                                                part.toIntOrNull() in 0..255
                                    }

                            if (!isValidIp) {
                                searchResult = "Invalid IPv4 address."
                                return@launch
                            }

                            try {
                                if (dao != null) {
                                    dao.insertDevice(
                                        DeviceInfo(
                                            serial_no = newSerialNumber.trim(),
                                            device_name = newDeviceName.trim(),
                                            model_no = newModelNumber.trim(),
                                            ip_address = newIpAddress.trim(),
                                            location = newLocation.trim(),
                                            sales_order_no = newSalesOrderNumber.trim()
                                        )
                                    )

                                    searchResult = "Device saved successfully!"
                                    showAddDeviceForm = false
                                }
                            } catch (e: Exception) {
                                searchResult = "Unable to save device: ${e.message}"
                            }
                        }
                    },
                    enabled = newSerialNumber.isNotBlank() &&
                            newDeviceName.isNotBlank() &&
                            newModelNumber.isNotBlank() &&
                            newIpAddress.isNotBlank() &&
                            newLocation.isNotBlank() &&
                            newSalesOrderNumber.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Device")
                }

            Button(
                onClick = {
                    coroutineScope.launch {
                        try {
                            if (dao != null) {
                                val updatedRows = dao.updateDevice(
                                    newSerialNumber.trim(),
                                    newDeviceName.trim(),
                                    newModelNumber.trim(),
                                    newLocation.trim(),
                                    newSalesOrderNumber.trim()
                                )

                                if (updatedRows > 0) {
                                    searchResult = "Device updated successfully!"
                                    showAddDeviceForm = false
                                } else {
                                    searchResult = "No existing device found."
                                }
                            }
                        } catch (e: Exception) {
                            searchResult = "Unable to update device: ${e.message}"
                        }
                    }
                },
                enabled = newSerialNumber.isNotBlank() &&
                        newDeviceName.isNotBlank() &&
                        newModelNumber.isNotBlank() &&
                        newLocation.isNotBlank() &&
                        newSalesOrderNumber.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Update Device")
            }
            Spacer(modifier = Modifier.height(8.dp))

            var showDeleteDeviceConfirmation by remember {
                mutableStateOf(false)
            }

            Button(
                onClick = {
                    showDeleteDeviceConfirmation = true
                },
                enabled = newSerialNumber.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete Device")
            }

            if (showDeleteDeviceConfirmation) {
                AlertDialog(
                    onDismissRequest = {
                        showDeleteDeviceConfirmation = false
                    },
                    title = {
                        Text("Confirm Delete")
                    },
                    text = {
                        Text("Delete device ${newSerialNumber.trim()}?")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDeleteDeviceConfirmation = false

                                coroutineScope.launch {
                                    try {
                                        if (dao != null) {
                                            val deletedRows = dao.deleteDevice(
                                                newSerialNumber.trim()
                                            )

                                            if (deletedRows > 0) {
                                                searchResult = "Device deleted successfully!"
                                                showAddDeviceForm = false
                                            } else {
                                                searchResult = "Device not found or associated health report exists."
                                            }
                                        }
                                    } catch (e: Exception) {
                                        searchResult = "Unable to delete device: ${e.message}"
                                    }
                                }
                            }
                        ) {
                            Text("Delete")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showDeleteDeviceConfirmation = false
                            }
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    NetworkAssetTrackerTheme {
        Greeting("Android")
    }
}