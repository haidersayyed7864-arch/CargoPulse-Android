package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LogisticsRepository
import com.example.data.local.CargoPulseDatabase
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceStatus
import com.example.data.model.PorterExpenseEntity
import com.example.data.model.QuotationEntity
import com.example.data.model.QuotationStatus
import com.example.data.model.ShipmentEntity
import com.example.data.model.ShipmentStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val title: String) {
    DASHBOARD("Dashboard"),
    SHIPMENTS("Shipments"),
    QUOTATION("Quotation"),
    BILLING("Billing"),
    PORTER("Porter Expense")
}

data class DashboardSummary(
    val totalShipments: Int = 0,
    val activeTransitCount: Int = 0,
    val deliveredCount: Int = 0,
    val totalFreightValueInr: Double = 0.0,
    val collectedBillingInr: Double = 0.0,
    val pendingBillingInr: Double = 0.0,
    val totalPorterExpenseInr: Double = 0.0,
    val unsettledPorterInr: Double = 0.0,
    val approvedQuotationsCount: Int = 0,
    val pipelineQuotationValueInr: Double = 0.0
)

data class LogisticsUiState(
    val isLoading: Boolean = true,
    val selectedTab: MainTab = MainTab.DASHBOARD,
    val shipments: List<ShipmentEntity> = emptyList(),
    val quotations: List<QuotationEntity> = emptyList(),
    val invoices: List<InvoiceEntity> = emptyList(),
    val porterExpenses: List<PorterExpenseEntity> = emptyList(),
    val shipmentQuery: String = "",
    val shipmentStatusFilter: ShipmentStatus? = null,
    val invoiceStatusFilter: InvoiceStatus? = null,
    val porterFilterUnsettledOnly: Boolean = false,
    val summary: DashboardSummary = DashboardSummary()
)

class LogisticsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LogisticsRepository by lazy {
        val db = CargoPulseDatabase.getInstance(application)
        LogisticsRepository(db.logisticsDao())
    }

    private val selectedTab = MutableStateFlow(MainTab.DASHBOARD)
    private val shipmentQuery = MutableStateFlow("")
    private val shipmentFilter = MutableStateFlow<ShipmentStatus?>(null)
    private val invoiceFilter = MutableStateFlow<InvoiceStatus?>(null)
    private val porterUnsettledOnly = MutableStateFlow(false)
    private val isSeeded = MutableStateFlow(false)

    val uiState: StateFlow<LogisticsUiState> = combine(
        isSeeded,
        selectedTab,
        repository.shipments,
        repository.quotations,
        repository.invoices,
        repository.porterExpenses,
        shipmentQuery,
        shipmentFilter,
        invoiceFilter,
        porterUnsettledOnly
    ) { values ->
        val seeded = values[0] as Boolean
        val tab = values[1] as MainTab
        @Suppress("UNCHECKED_CAST")
        val shipments = values[2] as List<ShipmentEntity>
        @Suppress("UNCHECKED_CAST")
        val quotations = values[3] as List<QuotationEntity>
        @Suppress("UNCHECKED_CAST")
        val invoices = values[4] as List<InvoiceEntity>
        @Suppress("UNCHECKED_CAST")
        val porters = values[5] as List<PorterExpenseEntity>
        val query = values[6] as String
        val sFilter = values[7] as ShipmentStatus?
        val iFilter = values[8] as InvoiceStatus?
        val pOnly = values[9] as Boolean

        val summary = DashboardSummary(
            totalShipments = shipments.size,
            activeTransitCount = shipments.count {
                it.status == ShipmentStatus.IN_TRANSIT || it.status == ShipmentStatus.OUT_FOR_DELIVERY
            },
            deliveredCount = shipments.count { it.status == ShipmentStatus.DELIVERED },
            totalFreightValueInr = shipments.sumOf { it.freightAmountInr },
            collectedBillingInr = invoices.sumOf { it.paidInr },
            pendingBillingInr = invoices.sumOf { (it.totalInr - it.paidInr).coerceAtLeast(0.0) },
            totalPorterExpenseInr = porters.sumOf { it.amountInr },
            unsettledPorterInr = porters.filter { !it.isSettled }.sumOf { it.amountInr },
            approvedQuotationsCount = quotations.count { it.status == QuotationStatus.APPROVED },
            pipelineQuotationValueInr = quotations.sumOf { it.totalAmountInr }
        )

        LogisticsUiState(
            isLoading = !seeded,
            selectedTab = tab,
            shipments = shipments,
            quotations = quotations,
            invoices = invoices,
            porterExpenses = porters,
            shipmentQuery = query,
            shipmentStatusFilter = sFilter,
            invoiceStatusFilter = iFilter,
            porterFilterUnsettledOnly = pOnly,
            summary = summary
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LogisticsUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isSeeded.value = true
        }
    }

    fun selectTab(tab: MainTab) {
        selectedTab.value = tab
    }

    fun setShipmentQuery(query: String) {
        shipmentQuery.value = query
    }

    fun setShipmentFilter(status: ShipmentStatus?) {
        shipmentFilter.update { current -> if (current == status) null else status }
    }

    fun setInvoiceFilter(status: InvoiceStatus?) {
        invoiceFilter.update { current -> if (current == status) null else status }
    }

    fun togglePorterUnsettledOnly() {
        porterUnsettledOnly.update { !it }
    }

    fun addShipment(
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
    ) {
        viewModelScope.launch {
            val code = originCity.take(3).uppercase().ifBlank { "IND" }
            val awb = "CP-$code-${(1000..9999).random()}"
            repository.addShipment(
                ShipmentEntity(
                    awbNumber = awb,
                    customerName = customerName.trim(),
                    customerPhone = customerPhone.trim(),
                    originCity = originCity.trim(),
                    destinationCity = destinationCity.trim(),
                    cargoDescription = cargoDescription.trim(),
                    weightKg = weightKg,
                    packagesCount = packagesCount,
                    freightAmountInr = freightAmountInr,
                    paymentMode = paymentMode,
                    status = ShipmentStatus.BOOKED,
                    vehicleOrDriver = vehicleOrDriver.ifBlank { "Local Hub Dispatch" }
                )
            )
        }
    }

    fun advanceShipmentStatus(shipment: ShipmentEntity) {
        val next = when (shipment.status) {
            ShipmentStatus.BOOKED -> ShipmentStatus.IN_TRANSIT
            ShipmentStatus.IN_TRANSIT -> ShipmentStatus.OUT_FOR_DELIVERY
            ShipmentStatus.OUT_FOR_DELIVERY -> ShipmentStatus.DELIVERED
            ShipmentStatus.DELIVERED -> ShipmentStatus.DELIVERED
        }
        viewModelScope.launch {
            repository.updateShipmentStatus(shipment, next)
        }
    }

    fun updateShipmentStatus(shipment: ShipmentEntity, status: ShipmentStatus) {
        viewModelScope.launch {
            repository.updateShipmentStatus(shipment, status)
        }
    }

    fun deleteShipment(id: Long) {
        viewModelScope.launch { repository.deleteShipment(id) }
    }

    fun addQuotation(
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
    ) {
        viewModelScope.launch {
            val baseFreight = weightKg * ratePerKgInr
            val subtotal = baseFreight + loadingChargesInr + docketChargesInr
            val total = subtotal * (1.0 + gstPercent / 100.0)
            val quoteNo = "QT-2026-${(107..999).random()}"
            repository.addQuotation(
                QuotationEntity(
                    quoteNumber = quoteNo,
                    clientName = clientName.trim(),
                    clientPhone = clientPhone.trim(),
                    originCity = originCity.trim(),
                    destinationCity = destinationCity.trim(),
                    cargoType = cargoType.trim(),
                    weightKg = weightKg,
                    ratePerKgInr = ratePerKgInr,
                    baseFreightInr = baseFreight,
                    loadingChargesInr = loadingChargesInr,
                    docketChargesInr = docketChargesInr,
                    gstPercent = gstPercent,
                    totalAmountInr = total,
                    validUntilLabel = validUntilLabel.ifBlank { "30 Dec 2026" },
                    notes = notes.trim(),
                    status = QuotationStatus.SENT
                )
            )
        }
    }

    fun updateQuotationStatus(quotation: QuotationEntity, status: QuotationStatus) {
        viewModelScope.launch {
            repository.updateQuotationStatus(quotation, status)
        }
    }

    fun convertQuotationToInvoice(quotation: QuotationEntity, gstin: String) {
        viewModelScope.launch {
            repository.convertQuotationToInvoice(quotation, gstin)
        }
    }

    fun deleteQuotation(id: Long) {
        viewModelScope.launch { repository.deleteQuotation(id) }
    }

    fun addInvoice(
        shipmentAwb: String,
        clientName: String,
        clientGstin: String,
        originToDest: String,
        subtotalInr: Double,
        gstPercent: Double,
        dueDateLabel: String,
        markPaidImmediately: Boolean
    ) {
        viewModelScope.launch {
            val gstAmount = subtotalInr * (gstPercent / 100.0)
            val total = subtotalInr + gstAmount
            val invNo = "INV-2627-${(100..999).random()}"
            repository.addInvoice(
                InvoiceEntity(
                    invoiceNumber = invNo,
                    shipmentAwb = shipmentAwb.ifBlank { "DIRECT" },
                    clientName = clientName.trim(),
                    clientGstin = clientGstin.ifBlank { "URP / Unregistered" },
                    originToDest = originToDest.trim(),
                    subtotalInr = subtotalInr,
                    gstPercent = gstPercent,
                    gstAmountInr = gstAmount,
                    totalInr = total,
                    paidInr = if (markPaidImmediately) total else 0.0,
                    paymentStatus = if (markPaidImmediately) InvoiceStatus.PAID else InvoiceStatus.PENDING,
                    dueDateLabel = dueDateLabel.ifBlank { "15 Dec 2026" }
                )
            )
        }
    }

    fun markInvoicePaid(invoice: InvoiceEntity) {
        viewModelScope.launch { repository.markInvoicePaid(invoice) }
    }

    fun recordPartialPayment(invoice: InvoiceEntity, amountInr: Double) {
        viewModelScope.launch { repository.recordPartialPayment(invoice, amountInr) }
    }

    fun deleteInvoice(id: Long) {
        viewModelScope.launch { repository.deleteInvoice(id) }
    }

    fun addPorterExpense(
        porterName: String,
        porterPhone: String,
        shipmentAwb: String,
        taskType: String,
        hubLocation: String,
        weightHandledKg: Double,
        amountInr: Double,
        paymentMode: String,
        isSettled: Boolean
    ) {
        viewModelScope.launch {
            val voucher = "PE-${(407..999).random()}"
            repository.addPorterExpense(
                PorterExpenseEntity(
                    voucherNumber = voucher,
                    porterName = porterName.trim(),
                    porterPhone = porterPhone.trim(),
                    shipmentAwb = shipmentAwb.ifBlank { "Hub Operations" },
                    taskType = taskType,
                    hubLocation = hubLocation.trim(),
                    weightHandledKg = weightHandledKg,
                    amountInr = amountInr,
                    paymentMode = paymentMode,
                    isSettled = isSettled
                )
            )
        }
    }

    fun togglePorterSettled(expense: PorterExpenseEntity) {
        viewModelScope.launch { repository.togglePorterSettled(expense) }
    }

    fun deletePorterExpense(id: Long) {
        viewModelScope.launch { repository.deletePorterExpense(id) }
    }
}
