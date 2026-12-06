package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

enum class ShipmentStatus(val label: String) {
    BOOKED("Booked"),
    IN_TRANSIT("In Transit"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered")
}

enum class QuotationStatus(val label: String) {
    DRAFT("Draft"),
    SENT("Sent"),
    APPROVED("Approved")
}

enum class InvoiceStatus(val label: String) {
    PAID("Paid"),
    PENDING("Pending"),
    PARTIAL("Partial"),
    OVERDUE("Overdue")
}

@Entity(tableName = "shipments")
data class ShipmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val awbNumber: String,
    val customerName: String,
    val customerPhone: String,
    val originCity: String,
    val destinationCity: String,
    val cargoDescription: String,
    val weightKg: Double,
    val packagesCount: Int,
    val freightAmountInr: Double,
    val paymentMode: String, // Paid, To-Pay, Credit
    val status: ShipmentStatus,
    val vehicleOrDriver: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "quotations")
data class QuotationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quoteNumber: String,
    val clientName: String,
    val clientPhone: String,
    val originCity: String,
    val destinationCity: String,
    val cargoType: String,
    val weightKg: Double,
    val ratePerKgInr: Double,
    val baseFreightInr: Double,
    val loadingChargesInr: Double,
    val docketChargesInr: Double,
    val gstPercent: Double,
    val totalAmountInr: Double,
    val validUntilLabel: String,
    val notes: String,
    val status: QuotationStatus,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val shipmentAwb: String,
    val clientName: String,
    val clientGstin: String,
    val originToDest: String,
    val subtotalInr: Double,
    val gstPercent: Double,
    val gstAmountInr: Double,
    val totalInr: Double,
    val paidInr: Double,
    val paymentStatus: InvoiceStatus,
    val dueDateLabel: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "porter_expenses")
data class PorterExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val voucherNumber: String,
    val porterName: String,
    val porterPhone: String,
    val shipmentAwb: String,
    val taskType: String,
    val hubLocation: String,
    val weightHandledKg: Double,
    val amountInr: Double,
    val paymentMode: String, // Cash, UPI
    val isSettled: Boolean,
    val createdAtMillis: Long = System.currentTimeMillis()
)

class LogisticsConverters {
    @TypeConverter
    fun fromShipmentStatus(value: ShipmentStatus): String = value.name

    @TypeConverter
    fun toShipmentStatus(value: String): ShipmentStatus =
        ShipmentStatus.entries.firstOrNull { it.name == value } ?: ShipmentStatus.BOOKED

    @TypeConverter
    fun fromQuotationStatus(value: QuotationStatus): String = value.name

    @TypeConverter
    fun toQuotationStatus(value: String): QuotationStatus =
        QuotationStatus.entries.firstOrNull { it.name == value } ?: QuotationStatus.DRAFT

    @TypeConverter
    fun fromInvoiceStatus(value: InvoiceStatus): String = value.name

    @TypeConverter
    fun toInvoiceStatus(value: String): InvoiceStatus =
        InvoiceStatus.entries.firstOrNull { it.name == value } ?: InvoiceStatus.PENDING
}
