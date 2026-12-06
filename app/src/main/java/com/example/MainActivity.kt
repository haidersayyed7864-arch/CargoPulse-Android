package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.RequestQuote
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.InvoiceEntity
import com.example.data.model.QuotationEntity
import com.example.data.model.QuotationStatus
import com.example.ui.LogisticsViewModel
import com.example.ui.MainTab
import com.example.ui.components.AddInvoiceDialog
import com.example.ui.components.AddPorterExpenseDialog
import com.example.ui.components.AddQuotationDialog
import com.example.ui.components.AddShipmentDialog
import com.example.ui.components.InvoicePreviewDialog
import com.example.ui.components.QuotationPreviewDialog
import com.example.ui.components.RecordPaymentDialog
import com.example.ui.screens.BillingScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PorterExpenseScreen
import com.example.ui.screens.QuotationScreen
import com.example.ui.screens.ShipmentsScreen
import com.example.ui.theme.CargoPulseTheme
import com.example.util.ShareAndPdfHelper
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CargoPulseTheme {
                CargoPulseApp()
            }
        }
    }
}

private data class TabNavItem(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    TabNavItem(MainTab.DASHBOARD, "Dashboard", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    TabNavItem(MainTab.SHIPMENTS, "Shipments", Icons.Rounded.LocalShipping, Icons.Outlined.LocalShipping),
    TabNavItem(MainTab.QUOTATION, "Quotation", Icons.Rounded.RequestQuote, Icons.Outlined.RequestQuote),
    TabNavItem(MainTab.BILLING, "Billing", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
    TabNavItem(MainTab.PORTER, "Porter Expense", Icons.Rounded.Engineering, Icons.Outlined.Engineering)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CargoPulseApp(
    viewModel: LogisticsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddShipment by remember { mutableStateOf(false) }
    var showAddQuotation by remember { mutableStateOf(false) }
    var showAddInvoice by remember { mutableStateOf(false) }
    var showAddPorter by remember { mutableStateOf(false) }

    var previewQuotation by remember { mutableStateOf<QuotationEntity?>(null) }
    var previewInvoice by remember { mutableStateOf<InvoiceEntity?>(null) }
    var paymentInvoice by remember { mutableStateOf<InvoiceEntity?>(null) }

    BackHandler(enabled = uiState.selectedTab != MainTab.DASHBOARD) {
        viewModel.selectTab(MainTab.DASHBOARD)
    }

    fun showToast(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 640.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(modifier = Modifier.size(16.dp))
                    navItems.forEach { item ->
                        val selected = uiState.selectedTab == item.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(item.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    maxLines = 2,
                                    textAlign = TextAlign.Center
                                )
                            },
                            modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                        )
                    }
                }
            }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        title = {
                            Column {
                                Text(
                                    text = if (uiState.selectedTab == MainTab.DASHBOARD) "CargoPulse" else uiState.selectedTab.title,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = when (uiState.selectedTab) {
                                        MainTab.DASHBOARD -> "Daily Courier & Cargo Operations"
                                        MainTab.SHIPMENTS -> "${uiState.shipments.size} consignments stored locally"
                                        MainTab.QUOTATION -> "Freight estimates, WhatsApp & PDF"
                                        MainTab.BILLING -> "GST invoices, receipts & PDF export"
                                        MainTab.PORTER -> "Loading, unloading & hub cartage"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        actions = {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.padding(end = 12.dp)
                            ) {
                                Text(
                                    text = "INR ₹",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = uiState.selectedTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            fontSize = 10.sp,
                                            lineHeight = 12.sp,
                                            maxLines = 2,
                                            textAlign = TextAlign.Center,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    when (uiState.selectedTab) {
                        MainTab.DASHBOARD -> Unit
                        MainTab.SHIPMENTS -> ExtendedFloatingActionButton(
                            onClick = { showAddShipment = true },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("Book LR") },
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.testTag("fab_add_shipment")
                        )
                        MainTab.QUOTATION -> ExtendedFloatingActionButton(
                            onClick = { showAddQuotation = true },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("New Quote") },
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.testTag("fab_add_quotation")
                        )
                        MainTab.BILLING -> ExtendedFloatingActionButton(
                            onClick = { showAddInvoice = true },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("New Bill") },
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.testTag("fab_add_invoice")
                        )
                        MainTab.PORTER -> ExtendedFloatingActionButton(
                            onClick = { showAddPorter = true },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("Add Expense") },
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.testTag("fab_add_porter")
                        )
                    }
                },
                modifier = Modifier.weight(1f)
            ) { innerPadding ->
                Box(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        Crossfade(targetState = uiState.selectedTab, label = "tab_crossfade") { tab ->
                            when (tab) {
                                MainTab.DASHBOARD -> DashboardScreen(
                                    uiState = uiState,
                                    onNavigateTab = { viewModel.selectTab(it) },
                                    onQuickBookShipment = { showAddShipment = true },
                                    onQuickNewQuote = { showAddQuotation = true },
                                    onQuickNewInvoice = { showAddInvoice = true },
                                    onQuickNewPorter = { showAddPorter = true }
                                )

                                MainTab.SHIPMENTS -> ShipmentsScreen(
                                    shipments = uiState.shipments,
                                    query = uiState.shipmentQuery,
                                    activeFilter = uiState.shipmentStatusFilter,
                                    onQueryChange = { viewModel.setShipmentQuery(it) },
                                    onFilterToggle = { viewModel.setShipmentFilter(it) },
                                    onAdvanceStatus = {
                                        viewModel.advanceShipmentStatus(it)
                                        showToast("Updated ${it.awbNumber} status")
                                    },
                                    onDeleteShipment = {
                                        viewModel.deleteShipment(it)
                                        showToast("Shipment removed")
                                    }
                                )

                                MainTab.QUOTATION -> QuotationScreen(
                                    quotations = uiState.quotations,
                                    onPreview = { previewQuotation = it },
                                    onShareWhatsApp = { quote ->
                                        val msg = ShareAndPdfHelper.buildQuotationWhatsAppText(quote)
                                        ShareAndPdfHelper.shareTextViaNativeSheet(
                                            context,
                                            "Share Quotation (${quote.quoteNumber})",
                                            msg
                                        )
                                    },
                                    onPrintPreview = { quote ->
                                        if (!ShareAndPdfHelper.printQuotationPreview(context, quote)) {
                                            showToast("Print service unavailable on this device")
                                        }
                                    },
                                    onExportPdfShare = { quote ->
                                        ShareAndPdfHelper.exportQuotationPdfAndShare(context, quote)
                                            .onSuccess { showToast("PDF generated: ${it.name}") }
                                            .onFailure { showToast("Could not export PDF: ${it.message}") }
                                    },
                                    onApproveQuote = { quote ->
                                        viewModel.updateQuotationStatus(quote, QuotationStatus.APPROVED)
                                        showToast("${quote.quoteNumber} approved")
                                    },
                                    onConvertToBill = { quote ->
                                        viewModel.convertQuotationToInvoice(quote, "")
                                        viewModel.selectTab(MainTab.BILLING)
                                        showToast("Converted ${quote.quoteNumber} to GST Invoice")
                                    },
                                    onDeleteQuote = {
                                        viewModel.deleteQuotation(it)
                                        showToast("Quotation deleted")
                                    }
                                )

                                MainTab.BILLING -> BillingScreen(
                                    invoices = uiState.invoices,
                                    activeFilter = uiState.invoiceStatusFilter,
                                    onFilterToggle = { viewModel.setInvoiceFilter(it) },
                                    onPreview = { previewInvoice = it },
                                    onShareWhatsApp = { inv ->
                                        val msg = ShareAndPdfHelper.buildInvoiceWhatsAppText(inv)
                                        ShareAndPdfHelper.shareTextViaNativeSheet(
                                            context,
                                            "Share Invoice (${inv.invoiceNumber})",
                                            msg
                                        )
                                    },
                                    onPrintPreview = { inv ->
                                        if (!ShareAndPdfHelper.printInvoicePreview(context, inv)) {
                                            showToast("Print service unavailable on this device")
                                        }
                                    },
                                    onExportPdfShare = { inv ->
                                        ShareAndPdfHelper.exportInvoicePdfAndShare(context, inv)
                                            .onSuccess { showToast("PDF generated: ${it.name}") }
                                            .onFailure { showToast("Could not export PDF: ${it.message}") }
                                    },
                                    onMarkPaid = { inv ->
                                        viewModel.markInvoicePaid(inv)
                                        showToast("${inv.invoiceNumber} marked Paid")
                                    },
                                    onRecordPayment = { paymentInvoice = it },
                                    onDeleteInvoice = {
                                        viewModel.deleteInvoice(it)
                                        showToast("Invoice deleted")
                                    }
                                )

                                MainTab.PORTER -> PorterExpenseScreen(
                                    expenses = uiState.porterExpenses,
                                    unsettledOnly = uiState.porterFilterUnsettledOnly,
                                    onToggleUnsettledOnly = { viewModel.togglePorterUnsettledOnly() },
                                    onToggleSettled = { exp ->
                                        viewModel.togglePorterSettled(exp)
                                        showToast("${exp.voucherNumber} settlement updated")
                                    },
                                    onDeleteExpense = {
                                        viewModel.deletePorterExpense(it)
                                        showToast("Porter voucher deleted")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddShipment) {
        AddShipmentDialog(
            onDismiss = { showAddShipment = false },
            onSave = { customer, phone, origin, dest, cargo, weight, pkgs, freight, mode, vehicle ->
                viewModel.addShipment(customer, phone, origin, dest, cargo, weight, pkgs, freight, mode, vehicle)
                showAddShipment = false
                viewModel.selectTab(MainTab.SHIPMENTS)
                showToast("New LR shipment booked")
            }
        )
    }

    if (showAddQuotation) {
        AddQuotationDialog(
            onDismiss = { showAddQuotation = false },
            onSave = { client, phone, origin, dest, cargo, weight, rate, loading, docket, gst, valid, notes ->
                viewModel.addQuotation(client, phone, origin, dest, cargo, weight, rate, loading, docket, gst, valid, notes)
                showAddQuotation = false
                viewModel.selectTab(MainTab.QUOTATION)
                showToast("Quotation created")
            }
        )
    }

    if (showAddInvoice) {
        AddInvoiceDialog(
            onDismiss = { showAddInvoice = false },
            onSave = { awb, client, gstin, route, subtotal, gst, due, paid ->
                viewModel.addInvoice(awb, client, gstin, route, subtotal, gst, due, paid)
                showAddInvoice = false
                viewModel.selectTab(MainTab.BILLING)
                showToast("GST invoice generated")
            }
        )
    }

    if (showAddPorter) {
        AddPorterExpenseDialog(
            onDismiss = { showAddPorter = false },
            onSave = { name, phone, awb, task, hub, weight, amount, mode, settled ->
                viewModel.addPorterExpense(name, phone, awb, task, hub, weight, amount, mode, settled)
                showAddPorter = false
                viewModel.selectTab(MainTab.PORTER)
                showToast("Porter voucher logged")
            }
        )
    }

    paymentInvoice?.let { inv ->
        RecordPaymentDialog(
            invoice = inv,
            onDismiss = { paymentInvoice = null },
            onRecordPayment = { amount ->
                viewModel.recordPartialPayment(inv, amount)
                paymentInvoice = null
                showToast("Payment updated on ${inv.invoiceNumber}")
            }
        )
    }

    previewQuotation?.let { quote ->
        QuotationPreviewDialog(
            quotation = quote,
            onDismiss = { previewQuotation = null },
            onShareWhatsApp = {
                val msg = ShareAndPdfHelper.buildQuotationWhatsAppText(quote)
                ShareAndPdfHelper.shareTextViaNativeSheet(context, "Share Quotation (${quote.quoteNumber})", msg)
            },
            onPrintPreview = {
                if (!ShareAndPdfHelper.printQuotationPreview(context, quote)) {
                    showToast("Print service unavailable")
                }
            },
            onExportPdfShare = {
                ShareAndPdfHelper.exportQuotationPdfAndShare(context, quote)
                    .onSuccess { showToast("PDF saved: ${it.name}") }
                    .onFailure { showToast("PDF export failed: ${it.message}") }
            }
        )
    }

    previewInvoice?.let { inv ->
        InvoicePreviewDialog(
            invoice = inv,
            onDismiss = { previewInvoice = null },
            onShareWhatsApp = {
                val msg = ShareAndPdfHelper.buildInvoiceWhatsAppText(inv)
                ShareAndPdfHelper.shareTextViaNativeSheet(context, "Share Invoice (${inv.invoiceNumber})", msg)
            },
            onPrintPreview = {
                if (!ShareAndPdfHelper.printInvoicePreview(context, inv)) {
                    showToast("Print service unavailable")
                }
            },
            onExportPdfShare = {
                ShareAndPdfHelper.exportInvoicePdfAndShare(context, inv)
                    .onSuccess { showToast("PDF saved: ${it.name}") }
                    .onFailure { showToast("PDF export failed: ${it.message}") }
            }
        )
    }
}
