package com.example

import com.example.data.LogisticsRepository
import com.example.data.local.LogisticsDao
import com.example.data.local.SampleLogisticsSeed
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceStatus
import com.example.data.model.PorterExpenseEntity
import com.example.data.model.QuotationEntity
import com.example.data.model.QuotationStatus
import com.example.data.model.ShipmentEntity
import com.example.data.model.ShipmentStatus
import com.example.util.ShareAndPdfHelper
import com.example.util.formatInr
import com.example.util.formatWeightKg
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun indianRupeeFormatting_usesLakhsAndCroresGrouping() {
        assertEquals("₹850", formatInr(850.0))
        assertEquals("₹14,800", formatInr(14800.0))
        assertEquals("₹1,24,500", formatInr(124500.0))
        assertEquals("₹12,34,567", formatInr(1234567.0))
        assertEquals("-₹1,200", formatInr(-1200.0))
        assertEquals("420 kg", formatWeightKg(420.0))
        assertEquals("1,250 kg", formatWeightKg(1250.0))
    }

    @Test
    fun sampleSeed_providesSixRealisticRecordsPerModule() {
        assertEquals(6, SampleLogisticsSeed.sampleShipments().size)
        assertEquals(6, SampleLogisticsSeed.sampleQuotations().size)
        assertEquals(6, SampleLogisticsSeed.sampleInvoices().size)
        assertEquals(6, SampleLogisticsSeed.samplePorterExpenses().size)
    }

    @Test
    fun repositorySeedingAndOperations_workCompletelyOffline() = runTest {
        val fakeDao = FakeLogisticsDao()
        val repo = LogisticsRepository(fakeDao)

        repo.ensureSeeded()
        assertEquals(6, repo.shipments.first().size)
        assertEquals(6, repo.quotations.first().size)
        assertEquals(6, repo.invoices.first().size)
        assertEquals(6, repo.porterExpenses.first().size)

        // Convert quote to invoice
        val quote = repo.quotations.first().first()
        repo.convertQuotationToInvoice(quote, "27AABCU9603R1ZM")
        assertEquals(7, repo.invoices.first().size)
        assertEquals(QuotationStatus.APPROVED, repo.quotations.first().first { it.id == quote.id }.status)

        // Partial and full invoice payment
        val newInvoice = repo.invoices.first().last()
        repo.recordPartialPayment(newInvoice, 1000.0)
        assertEquals(InvoiceStatus.PARTIAL, repo.invoices.first().first { it.id == newInvoice.id }.paymentStatus)
        repo.markInvoicePaid(repo.invoices.first().first { it.id == newInvoice.id })
        assertEquals(InvoiceStatus.PAID, repo.invoices.first().first { it.id == newInvoice.id }.paymentStatus)

        // Shipment status transition
        val booked = repo.shipments.first().first { it.status == ShipmentStatus.BOOKED }
        repo.updateShipmentStatus(booked, ShipmentStatus.IN_TRANSIT)
        assertEquals(ShipmentStatus.IN_TRANSIT, repo.shipments.first().first { it.id == booked.id }.status)
    }

    @Test
    fun whatsappShareFormatters_includeInrBreakdownAndHeaders() {
        val quote = SampleLogisticsSeed.sampleQuotations().first()
        val invoice = SampleLogisticsSeed.sampleInvoices().first()

        val quoteText = ShareAndPdfHelper.buildQuotationWhatsAppText(quote)
        val invoiceText = ShareAndPdfHelper.buildInvoiceWhatsAppText(invoice)

        assertTrue(quoteText.contains("*CARGOPULSE FREIGHT QUOTATION*"))
        assertTrue(quoteText.contains(quote.quoteNumber))
        assertTrue(quoteText.contains("₹"))

        assertTrue(invoiceText.contains("*CARGOPULSE TAX INVOICE*"))
        assertTrue(invoiceText.contains(invoice.invoiceNumber))
        assertTrue(invoiceText.contains("₹"))
    }
}

private class FakeLogisticsDao : LogisticsDao {
    private var nextId = 1L
    private val shipmentsFlow = MutableStateFlow<List<ShipmentEntity>>(emptyList())
    private val quotationsFlow = MutableStateFlow<List<QuotationEntity>>(emptyList())
    private val invoicesFlow = MutableStateFlow<List<InvoiceEntity>>(emptyList())
    private val portersFlow = MutableStateFlow<List<PorterExpenseEntity>>(emptyList())

    override fun observeShipments(): Flow<List<ShipmentEntity>> = shipmentsFlow
    override suspend fun countShipments(): Int = shipmentsFlow.value.size
    override suspend fun insertShipment(shipment: ShipmentEntity): Long {
        val id = nextId++
        shipmentsFlow.value = shipmentsFlow.value + shipment.copy(id = id)
        return id
    }
    override suspend fun insertShipments(shipments: List<ShipmentEntity>) {
        shipmentsFlow.value = shipmentsFlow.value + shipments.map { it.copy(id = nextId++) }
    }
    override suspend fun updateShipment(shipment: ShipmentEntity) {
        shipmentsFlow.value = shipmentsFlow.value.map { if (it.id == shipment.id) shipment else it }
    }
    override suspend fun deleteShipment(id: Long) {
        shipmentsFlow.value = shipmentsFlow.value.filterNot { it.id == id }
    }

    override fun observeQuotations(): Flow<List<QuotationEntity>> = quotationsFlow
    override suspend fun countQuotations(): Int = quotationsFlow.value.size
    override suspend fun insertQuotation(quotation: QuotationEntity): Long {
        val id = nextId++
        quotationsFlow.value = quotationsFlow.value + quotation.copy(id = id)
        return id
    }
    override suspend fun insertQuotations(quotations: List<QuotationEntity>) {
        quotationsFlow.value = quotationsFlow.value + quotations.map { it.copy(id = nextId++) }
    }
    override suspend fun updateQuotation(quotation: QuotationEntity) {
        quotationsFlow.value = quotationsFlow.value.map { if (it.id == quotation.id) quotation else it }
    }
    override suspend fun deleteQuotation(id: Long) {
        quotationsFlow.value = quotationsFlow.value.filterNot { it.id == id }
    }

    override fun observeInvoices(): Flow<List<InvoiceEntity>> = invoicesFlow
    override suspend fun countInvoices(): Int = invoicesFlow.value.size
    override suspend fun insertInvoice(invoice: InvoiceEntity): Long {
        val id = nextId++
        invoicesFlow.value = invoicesFlow.value + invoice.copy(id = id)
        return id
    }
    override suspend fun insertInvoices(invoices: List<InvoiceEntity>) {
        invoicesFlow.value = invoicesFlow.value + invoices.map { it.copy(id = nextId++) }
    }
    override suspend fun updateInvoice(invoice: InvoiceEntity) {
        invoicesFlow.value = invoicesFlow.value.map { if (it.id == invoice.id) invoice else it }
    }
    override suspend fun deleteInvoice(id: Long) {
        invoicesFlow.value = invoicesFlow.value.filterNot { it.id == id }
    }

    override fun observePorterExpenses(): Flow<List<PorterExpenseEntity>> = portersFlow
    override suspend fun countPorterExpenses(): Int = portersFlow.value.size
    override suspend fun insertPorterExpense(expense: PorterExpenseEntity): Long {
        val id = nextId++
        portersFlow.value = portersFlow.value + expense.copy(id = id)
        return id
    }
    override suspend fun insertPorterExpenses(expenses: List<PorterExpenseEntity>) {
        portersFlow.value = portersFlow.value + expenses.map { it.copy(id = nextId++) }
    }
    override suspend fun updatePorterExpense(expense: PorterExpenseEntity) {
        portersFlow.value = portersFlow.value.map { if (it.id == expense.id) expense else it }
    }
    override suspend fun deletePorterExpense(id: Long) {
        portersFlow.value = portersFlow.value.filterNot { it.id == id }
    }
}
