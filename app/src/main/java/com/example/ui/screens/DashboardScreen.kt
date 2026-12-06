package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.InvoiceStatus
import com.example.data.model.ShipmentStatus
import com.example.ui.LogisticsUiState
import com.example.ui.MainTab
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.MonoCodeChip
import com.example.ui.components.RouteCorridorRow
import com.example.ui.components.StatusPill
import com.example.ui.components.shipmentStatusColors
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CobaltInfo
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SaffronAccent
import com.example.ui.theme.SaffronSoft
import com.example.util.formatInr

@Composable
fun DashboardScreen(
    uiState: LogisticsUiState,
    onNavigateTab: (MainTab) -> Unit,
    onQuickBookShipment: () -> Unit,
    onQuickNewQuote: () -> Unit,
    onQuickNewInvoice: () -> Unit,
    onQuickNewPorter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = uiState.summary
    val bookedCount = uiState.shipments.count { it.status == ShipmentStatus.BOOKED }
    val transitCount = uiState.shipments.count { it.status == ShipmentStatus.IN_TRANSIT }
    val ofdCount = uiState.shipments.count { it.status == ShipmentStatus.OUT_FOR_DELIVERY }
    val deliveredCount = uiState.shipments.count { it.status == ShipmentStatus.DELIVERED }
    val overdueInvoices = uiState.invoices.filter {
        it.paymentStatus == InvoiceStatus.OVERDUE || it.paymentStatus == InvoiceStatus.PENDING
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Hero Operations Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(NavyDeep, NavyPrimary, Color(0xFF184268))
                            )
                        )
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val step = 36.dp.toPx()
                        var x = 0f
                        while (x < size.width) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.04f),
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 1f
                            )
                            x += step
                        }
                        drawCircle(
                            color = SaffronAccent.copy(alpha = 0.16f),
                            radius = 90.dp.toPx(),
                            center = Offset(size.width * 0.92f, size.height * 0.15f)
                        )
                    }

                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "TODAY'S FREIGHT BOOK",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFB7CBE0)
                            )
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF4CD4A5))
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Offline Local DB",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = formatInr(summary.totalFreightValueInr),
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${summary.totalShipments} active consignments • ${summary.activeTransitCount} on road • ${summary.deliveredCount} delivered",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFD5E2F0)
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                QuickActionPill(
                                    label = "Book LR",
                                    icon = Icons.Rounded.LocalShipping,
                                    onClick = onQuickBookShipment,
                                    testTag = "quick_book_lr"
                                )
                            }
                            item {
                                QuickActionPill(
                                    label = "New Quote",
                                    icon = Icons.Rounded.RequestQuote,
                                    onClick = onQuickNewQuote,
                                    testTag = "quick_new_quote"
                                )
                            }
                            item {
                                QuickActionPill(
                                    label = "New Bill",
                                    icon = Icons.Rounded.ReceiptLong,
                                    onClick = onQuickNewInvoice,
                                    testTag = "quick_new_bill"
                                )
                            }
                            item {
                                QuickActionPill(
                                    label = "Porter Pay",
                                    icon = Icons.Rounded.Engineering,
                                    onClick = onQuickNewPorter,
                                    testTag = "quick_porter_pay"
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2x2 Financial & Operational KPIs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    KpiMetricCard(
                        title = "COLLECTED BILLS",
                        value = formatInr(summary.collectedBillingInr),
                        subtitle = "GST Invoices Paid",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        accentColor = EmeraldSuccess,
                        accentContainer = EmeraldSoft,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateTab(MainTab.BILLING) }
                    )
                    KpiMetricCard(
                        title = "RECEIVABLES DUE",
                        value = formatInr(summary.pendingBillingInr),
                        subtitle = "${overdueInvoices.size} bills awaiting pay",
                        icon = Icons.Rounded.Schedule,
                        accentColor = CrimsonAlert,
                        accentContainer = CrimsonSoft,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateTab(MainTab.BILLING) }
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    KpiMetricCard(
                        title = "QUOTE PIPELINE",
                        value = formatInr(summary.pipelineQuotationValueInr),
                        subtitle = "${summary.approvedQuotationsCount} approved quotes",
                        icon = Icons.Rounded.Description,
                        accentColor = CobaltInfo,
                        accentContainer = CobaltSoft,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateTab(MainTab.QUOTATION) }
                    )
                    KpiMetricCard(
                        title = "PORTER EXPENSE",
                        value = formatInr(summary.totalPorterExpenseInr),
                        subtitle = "${formatInr(summary.unsettledPorterInr)} unsettled",
                        icon = Icons.Rounded.CurrencyRupee,
                        accentColor = SaffronAccent,
                        accentContainer = SaffronSoft,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateTab(MainTab.PORTER) }
                    )
                }
            }
        }

        // Dispatch Pipeline Card
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Dispatch Pipeline",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "View All",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onNavigateTab(MainTab.SHIPMENTS) }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val total = (bookedCount + transitCount + ofdCount + deliveredCount).coerceAtLeast(1)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                    ) {
                        if (bookedCount > 0) Box(
                            modifier = Modifier
                                .weight(bookedCount.toFloat() / total)
                                .fillMaxSize()
                                .background(AmberWarning)
                        )
                        if (transitCount > 0) Box(
                            modifier = Modifier
                                .weight(transitCount.toFloat() / total)
                                .fillMaxSize()
                                .background(CobaltInfo)
                        )
                        if (ofdCount > 0) Box(
                            modifier = Modifier
                                .weight(ofdCount.toFloat() / total)
                                .fillMaxSize()
                                .background(SaffronAccent)
                        )
                        if (deliveredCount > 0) Box(
                            modifier = Modifier
                                .weight(deliveredCount.toFloat() / total)
                                .fillMaxSize()
                                .background(EmeraldSuccess)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PipelineLegend("Booked", bookedCount, AmberWarning)
                        PipelineLegend("Transit", transitCount, CobaltInfo)
                        PipelineLegend("OFD", ofdCount, SaffronAccent)
                        PipelineLegend("Delivered", deliveredCount, EmeraldSuccess)
                    }
                }
            }
        }

        // Priority Receivables & Live Shipments
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Live Consignments",
                    style = MaterialTheme.typography.titleMedium
                )
                FilledTonalButton(
                    onClick = { onNavigateTab(MainTab.SHIPMENTS) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Manage LRs")
                }
            }
        }

        val recentShipments = uiState.shipments.take(3)
        items(recentShipments.size) { index ->
            val shipment = recentShipments[index]
            val (bg, fg) = shipmentStatusColors(shipment.status)
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateTab(MainTab.SHIPMENTS) }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MonoCodeChip(code = shipment.awbNumber)
                        StatusPill(label = shipment.status.label, containerColor = bg, contentColor = fg)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    RouteCorridorRow(origin = shipment.originCity, destination = shipment.destinationCity)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = shipment.customerName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatInr(shipment.freightAmountInr),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = SaffronAccent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }
    }
}

@Composable
private fun PipelineLegend(label: String, count: Int, dotColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "$label ($count)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
