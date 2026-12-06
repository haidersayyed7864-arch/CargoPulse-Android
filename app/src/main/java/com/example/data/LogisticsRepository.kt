package com.example.data

import com.example.data.local.LogisticsDao
import com.example.data.local.SampleLogisticsSeed
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceStatus
import com.example.data.model.PorterExpenseEntity
import com.example.data.model.QuotationEntity
import com.example.data.model.QuotationStatus
import com.example.data.model.ShipmentEntity
import com.example.data.model.ShipmentStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class LogisticsRepository(private val dao: LogisticsDao) {

    private val seedMutex = Mutex()

    val shipments: Flow<List<ShipmentEntity>> = dao.observeShipments()
    val quotations: Flow<List<QuotationEntity>> = dao.observeQuotations()
    val invoices: Flow<List<InvoiceEntity>> = dao.observeInvoices()
    val porterExpenses: Flow<List<PorterExpenseEntity>> = dao.observePorterExpenses()

    suspend fun ensureSeeded() {
        seedMutex.withLock {
            val now = System.currentTimeMillis()
            if (dao.countShipments() == 0) {
                dao.insertShipments(SampleLogisticsSeed.sampleShipments(now))
            }
            if (dao.countQuotations() == 0) {
                dao.insertQuotations(SampleLogisticsSeed.sampleQuotations(now))
            }
            if (dao.countInvoices() == 0) {
                dao.insertInvoices(SampleLogisticsSeed.sampleInvoices(now))
            }
            if (dao.countPorterExpenses() == 0) {
                dao.insertPorterExpenses(SampleLogisticsSeed.samplePorterExpenses(now))
            }
        }
    }

    suspend fun addShipment(shipment: ShipmentEntity): Long = dao.insertShipment(shipment)

    suspend fun updateShipmentStatus(shipment: ShipmentEntity, newStatus: ShipmentStatus) {
        dao.updateShipment(shipment.copy(status = newStatus))
    }

    suspend fun deleteShipment(id: Long) = dao.deleteShipment(id)

    suspend fun addQuotation(quotation: QuotationEntity): Long = dao.insertQuotation(quotation)

    suspend fun updateQuotationStatus(quotation: QuotationEntity, newStatus: QuotationStatus) {
        dao.updateQuotation(quotation.copy(status = newStatus))
    }

    suspend fun deleteQuotation(id: Long) = dao.deleteQuotation(id)

    suspend fun convertQuotationToInvoice(quotation: QuotationEntity, gstin: String): Long {
        val subtotal = quotation.baseFreightInr + quotation.loadingChargesInr + quotation.docketChargesInr
        val gstAmount = subtotal * (quotation.gstPercent / 100.0)
        val total = subtotal + gstAmount
        val suffix = (100..999).random()
        val invoice = InvoiceEntity(
            invoiceNumber = "INV-2627-$suffix",
            shipmentAwb = "QT-${quotation.quoteNumber.takeLast(3)}",
            clientName = quotation.clientName,
            clientGstin = gstin.ifBlank { "URP / Unregistered" },
            originToDest = "${quotation.originCity} → ${quotation.destinationCity}",
            subtotalInr = subtotal,
            gstPercent = quotation.gstPercent,
            gstAmountInr = gstAmount,
            totalInr = total,
            paidInr = 0.0,
            paymentStatus = InvoiceStatus.PENDING,
            dueDateLabel = quotation.validUntilLabel
        )
        dao.updateQuotation(quotation.copy(status = QuotationStatus.APPROVED))
        return dao.insertInvoice(invoice)
    }

    suspend fun addInvoice(invoice: InvoiceEntity): Long = dao.insertInvoice(invoice)

    suspend fun markInvoicePaid(invoice: InvoiceEntity) {
        dao.updateInvoice(
            invoice.copy(
                paidInr = invoice.totalInr,
                paymentStatus = InvoiceStatus.PAID
            )
        )
    }

    suspend fun recordPartialPayment(invoice: InvoiceEntity, additionalPaidInr: Double) {
        val newPaid = (invoice.paidInr + additionalPaidInr).coerceIn(0.0, invoice.totalInr)
        val newStatus = when {
            newPaid >= invoice.totalInr - 0.5 -> InvoiceStatus.PAID
            newPaid > 0.0 -> InvoiceStatus.PARTIAL
            else -> InvoiceStatus.PENDING
        }
        dao.updateInvoice(invoice.copy(paidInr = newPaid, paymentStatus = newStatus))
    }

    suspend fun deleteInvoice(id: Long) = dao.deleteInvoice(id)

    suspend fun addPorterExpense(expense: PorterExpenseEntity): Long = dao.insertPorterExpense(expense)

    suspend fun togglePorterSettled(expense: PorterExpenseEntity) {
        dao.updatePorterExpense(expense.copy(isSettled = !expense.isSettled))
    }

    suspend fun deletePorterExpense(id: Long) = dao.deletePorterExpense(id)
}
