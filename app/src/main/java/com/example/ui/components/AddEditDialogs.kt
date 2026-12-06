package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.InvoiceEntity
import com.example.data.model.QuotationEntity
import com.example.util.formatDateShort
import com.example.util.formatInr
import com.example.util.formatWeightKg

@Composable
fun AddShipmentDialog(
    onDismiss: () -> Unit,
    onSave: (
        customerName: String,
        customerPhone: String,
        originCity: String,
        destinationCity: String,
        cargoDescription: String,
        weightKg: Double,
        packagesCount: Int,
        freightAmountInr: Double,
        paymentMode: String,
        vehicleOrDriver: String
    ) -> Unit
) {
    var customer by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var origin by remember { mutableStateOf("Mumbai (Bhiwandi)") }
    var destination by remember { mutableStateOf("Pune (Chakan)") }
    var cargo by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("250") }
    var packagesText by remember { mutableStateOf("10") }
    var freightText by remember { mutableStateOf("8500") }
    var vehicle by remember { mutableStateOf("") }
    var paymentMode by remember { mutableStateOf("Paid") }

    val canSave = customer.isNotBlank() && origin.isNotBlank() && destination.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Book New Consignment", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = customer,
                    onValueChange = { customer = it },
                    label = { Text("Consignor / Client Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("shipment_customer_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Client Phone (+91)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = origin,
                        onValueChange = { origin = it },
                        label = { Text("Origin *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = destination,
                        onValueChange = { destination = it },
                        label = { Text("Destination *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = cargo,
                    onValueChange = { cargo = it },
                    label = { Text("Cargo Description (e.g. 12 Cartons)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = packagesText,
                        onValueChange = { packagesText = it },
                        label = { Text("Pkgs") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.75f)
                    )
                }
                OutlinedTextField(
                    value = freightText,
                    onValueChange = { freightText = it },
                    label = { Text("Freight Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Paid", "To-Pay", "Credit").forEach { mode ->
                        FilterChip(
                            selected = paymentMode == mode,
                            onClick = { paymentMode = mode },
                            label = { Text(mode) }
                        )
                    }
                }
                OutlinedTextField(
                    value = vehicle,
                    onValueChange = { vehicle = it },
                    label = { Text("Vehicle No & Driver") },
                    placeholder = { Text("MH-04-DK-9182 • Rajesh") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = canSave,
                onClick = {
                    onSave(
                        customer,
                        phone,
                        origin,
                        destination,
                        cargo.ifBlank { "General Cargo Consignment" },
                        weightText.toDoubleOrNull() ?: 100.0,
                        packagesText.toIntOrNull() ?: 1,
                        freightText.toDoubleOrNull() ?: 0.0,
                        paymentMode,
                        vehicle
                    )
                },
                modifier = Modifier.testTag("save_shipment_button")
            ) {
                Text("Save LR")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddQuotationDialog(
    onDismiss: () -> Unit,
    onSave: (
        clientName: String,
        clientPhone: String,
        originCity: String,
        destinationCity: String,
        cargoType: String,
        weightKg: Double,
        ratePerKgInr: Double,
        loadingChargesInr: Double,
        docketChargesInr: Double,
        gstPercent: Double,
        validUntilLabel: String,
        notes: String
    ) -> Unit
) {
    var clientName by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var originCity by remember { mutableStateOf("Mumbai") }
    var destinationCity by remember { mutableStateOf("Bengaluru") }
    var cargoType by remember { mutableStateOf("Palletized Cargo") }
    var weightText by remember { mutableStateOf("500") }
    var rateText by remember { mutableStateOf("22") }
    var loadingText by remember { mutableStateOf("1200") }
    var docketText by remember { mutableStateOf("450") }
    var gstPercent by remember { mutableStateOf(12.0) }
    var validUntil by remember { mutableStateOf("25 Dec 2026") }
    var notes by remember { mutableStateOf("Door pickup & POD included.") }

    val weight = weightText.toDoubleOrNull() ?: 0.0
    val rate = rateText.toDoubleOrNull() ?: 0.0
    val loading = loadingText.toDoubleOrNull() ?: 0.0
    val docket = docketText.toDoubleOrNull() ?: 0.0
    val subtotal = (weight * rate) + loading + docket
    val grandTotal = subtotal * (1.0 + gstPercent / 100.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Freight Quotation", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text("Client / Company Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("quote_client_input")
                )
                OutlinedTextField(
                    value = clientPhone,
                    onValueChange = { clientPhone = it },
                    label = { Text("WhatsApp / Phone") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = originCity,
                        onValueChange = { originCity = it },
                        label = { Text("Origin *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = destinationCity,
                        onValueChange = { destinationCity = it },
                        label = { Text("Destination *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = cargoType,
                    onValueChange = { cargoType = it },
                    label = { Text("Cargo Type") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = rateText,
                        onValueChange = { rateText = it },
                        label = { Text("Rate ₹/kg") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = loadingText,
                        onValueChange = { loadingText = it },
                        label = { Text("Loading (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = docketText,
                        onValueChange = { docketText = it },
                        label = { Text("Docket (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("GST Slab", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(5.0, 12.0, 18.0).forEach { slab ->
                        FilterChip(
                            selected = gstPercent == slab,
                            onClick = { gstPercent = slab },
                            label = { Text("${slab.toInt()}% GST") }
                        )
                    }
                }
                OutlinedTextField(
                    value = validUntil,
                    onValueChange = { validUntil = it },
                    label = { Text("Valid Until") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Terms") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "Estimated Quote Total",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = formatInr(grandTotal),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = clientName.isNotBlank() && originCity.isNotBlank() && destinationCity.isNotBlank(),
                onClick = {
                    onSave(
                        clientName,
                        clientPhone,
                        originCity,
                        destinationCity,
                        cargoType.ifBlank { "General Cargo" },
                        weight,
                        rate,
                        loading,
                        docket,
                        gstPercent,
                        validUntil,
                        notes
                    )
                },
                modifier = Modifier.testTag("save_quotation_button")
            ) {
                Text("Create Quote")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddInvoiceDialog(
    onDismiss: () -> Unit,
    onSave: (
        shipmentAwb: String,
        clientName: String,
        clientGstin: String,
        originToDest: String,
        subtotalInr: Double,
        gstPercent: Double,
        dueDateLabel: String,
        markPaidImmediately: Boolean
    ) -> Unit
) {
    var awb by remember { mutableStateOf("") }
    var clientName by remember { mutableStateOf("") }
    var gstin by remember { mutableStateOf("") }
    var route by remember { mutableStateOf("Mumbai → Delhi") }
    var subtotalText by remember { mutableStateOf("18500") }
    var gstPercent by remember { mutableStateOf(12.0) }
    var dueDate by remember { mutableStateOf("20 Dec 2026") }
    var markPaid by remember { mutableStateOf(false) }

    val subtotal = subtotalText.toDoubleOrNull() ?: 0.0
    val total = subtotal * (1.0 + gstPercent / 100.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create GST Invoice", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text("Billed To (Client Name) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("invoice_client_input")
                )
                OutlinedTextField(
                    value = gstin,
                    onValueChange = { gstin = it.uppercase() },
                    label = { Text("Client GSTIN") },
                    placeholder = { Text("27AABCR1718E1Z9") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = awb,
                        onValueChange = { awb = it.uppercase() },
                        label = { Text("AWB Ref") },
                        placeholder = { Text("CP-MUM-8492") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text("Due Date") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = route,
                    onValueChange = { route = it },
                    label = { Text("Route *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtotalText,
                    onValueChange = { subtotalText = it },
                    label = { Text("Taxable Freight Subtotal (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(5.0, 12.0, 18.0).forEach { slab ->
                        FilterChip(
                            selected = gstPercent == slab,
                            onClick = { gstPercent = slab },
                            label = { Text("${slab.toInt()}% GST") }
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mark as Paid immediately", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = markPaid, onCheckedChange = { markPaid = it })
                }
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text("Grand Total (incl. GST)", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = formatInr(total),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = clientName.isNotBlank() && route.isNotBlank() && subtotal > 0,
                onClick = {
                    onSave(awb, clientName, gstin, route, subtotal, gstPercent, dueDate, markPaid)
                },
                modifier = Modifier.testTag("save_invoice_button")
            ) {
                Text("Generate Bill")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddPorterExpenseDialog(
    onDismiss: () -> Unit,
    onSave: (
        porterName: String,
        porterPhone: String,
        shipmentAwb: String,
        taskType: String,
        hubLocation: String,
        weightHandledKg: Double,
        amountInr: Double,
        paymentMode: String,
        isSettled: Boolean
    ) -> Unit
) {
    var porterName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var awb by remember { mutableStateOf("") }
    var taskType by remember { mutableStateOf("Loading") }
    var hubLocation by remember { mutableStateOf("Bhiwandi Hub Bay 2") }
    var weightText by remember { mutableStateOf("350") }
    var amountText by remember { mutableStateOf("900") }
    var paymentMode by remember { mutableStateOf("Cash") }
    var isSettled by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Porter Expense", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = porterName,
                    onValueChange = { porterName = it },
                    label = { Text("Porter / Hamal Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("porter_name_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = awb,
                        onValueChange = { awb = it.uppercase() },
                        label = { Text("Linked AWB") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Task Type", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Loading", "Unloading", "Cartage").forEach { task ->
                        FilterChip(
                            selected = taskType == task,
                            onClick = { taskType = task },
                            label = { Text(task) }
                        )
                    }
                }
                OutlinedTextField(
                    value = hubLocation,
                    onValueChange = { hubLocation = it },
                    label = { Text("Hub / Dock Location *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Payout (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Cash", "UPI").forEach { mode ->
                        FilterChip(
                            selected = paymentMode == mode,
                            onClick = { paymentMode = mode },
                            label = { Text(mode) }
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Settled / Paid on spot", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isSettled, onCheckedChange = { isSettled = it })
                }
            }
        },
        confirmButton = {
            val amount = amountText.toDoubleOrNull() ?: 0.0
            Button(
                enabled = porterName.isNotBlank() && hubLocation.isNotBlank() && amount > 0,
                onClick = {
                    onSave(
                        porterName,
                        phone,
                        awb,
                        taskType,
                        hubLocation,
                        weightText.toDoubleOrNull() ?: 0.0,
                        amount,
                        paymentMode,
                        isSettled
                    )
                },
                modifier = Modifier.testTag("save_porter_button")
            ) {
                Text("Save Voucher")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun RecordPaymentDialog(
    invoice: InvoiceEntity,
    onDismiss: () -> Unit,
    onRecordPayment: (Double) -> Unit
) {
    val balance = (invoice.totalInr - invoice.paidInr).coerceAtLeast(0.0)
    var amountText by remember { mutableStateOf(balance.toInt().toString()) }
    val amount = amountText.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Receipt • ${invoice.invoiceNumber}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${invoice.clientName} • Balance Due: ${formatInr(balance)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount Received (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = amount > 0,
                onClick = { onRecordPayment(amount) }
            ) {
                Text("Update Ledger")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun QuotationPreviewDialog(
    quotation: QuotationEntity,
    onDismiss: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onPrintPreview: () -> Unit,
    onExportPdfShare: () -> Unit
) {
    val subtotal = quotation.baseFreightInr + quotation.loadingChargesInr + quotation.docketChargesInr
    val gstAmount = subtotal * (quotation.gstPercent / 100.0)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Quotation Preview", style = MaterialTheme.typography.titleLarge)
                Text(
                    "${quotation.quoteNumber} • ${formatDateShort(quotation.createdAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(quotation.clientName, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${quotation.originCity} → ${quotation.destinationCity}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "${quotation.cargoType} • ${formatWeightKg(quotation.weightKg)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                PreviewLineItem("Base Freight (${formatInr(quotation.ratePerKgInr)}/kg)", formatInr(quotation.baseFreightInr))
                PreviewLineItem("Loading / Unloading", formatInr(quotation.loadingChargesInr))
                PreviewLineItem("Docket / LR Charges", formatInr(quotation.docketChargesInr))
                PreviewLineItem("GST (${quotation.gstPercent.toInt()}%)", formatInr(gstAmount))
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Total Estimate", style = MaterialTheme.typography.titleSmall)
                    Text(
                        formatInr(quotation.totalAmountInr),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (quotation.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Notes: ${quotation.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onPrintPreview,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Print Preview")
                    }
                    OutlinedButton(
                        onClick = onExportPdfShare,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Share PDF")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onShareWhatsApp) {
                Text("Share to WhatsApp")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun InvoicePreviewDialog(
    invoice: InvoiceEntity,
    onDismiss: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onPrintPreview: () -> Unit,
    onExportPdfShare: () -> Unit
) {
    val balance = (invoice.totalInr - invoice.paidInr).coerceAtLeast(0.0)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Tax Invoice Preview", style = MaterialTheme.typography.titleLarge)
                Text(
                    "${invoice.invoiceNumber} • AWB ${invoice.shipmentAwb}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(invoice.clientName, style = MaterialTheme.typography.titleMedium)
                Text(
                    "GSTIN: ${invoice.clientGstin}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    invoice.originToDest,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                PreviewLineItem("Taxable Subtotal", formatInr(invoice.subtotalInr))
                PreviewLineItem("GST (${invoice.gstPercent.toInt()}%)", formatInr(invoice.gstAmountInr))
                PreviewLineItem("Grand Total", formatInr(invoice.totalInr))
                PreviewLineItem("Paid Amount", formatInr(invoice.paidInr))
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Balance Due", style = MaterialTheme.typography.titleSmall)
                    Text(
                        formatInr(balance),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onPrintPreview,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Print Preview")
                    }
                    OutlinedButton(
                        onClick = onExportPdfShare,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Share PDF")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onShareWhatsApp) {
                Text("Share to WhatsApp")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun PreviewLineItem(label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
