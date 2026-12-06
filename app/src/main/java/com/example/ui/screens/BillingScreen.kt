package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceStatus
import com.example.ui.components.EmptyRecordsCard
import com.example.ui.components.MonoCodeChip
import com.example.ui.components.StatusPill
import com.example.ui.components.invoiceStatusColors
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldSuccess
import com.example.util.formatInr

@Composable
fun BillingScreen(
    invoices: List<InvoiceEntity>,
    activeFilter: InvoiceStatus?,
    onFilterToggle: (InvoiceStatus?) -> Unit,
    onPreview: (InvoiceEntity) -> Unit,
    onShareWhatsApp: (InvoiceEntity) -> Unit,
    onPrintPreview: (InvoiceEntity) -> Unit,
    onExportPdfShare: (InvoiceEntity) -> Unit,
    onMarkPaid: (InvoiceEntity) -> Unit,
    onRecordPayment: (InvoiceEntity) -> Unit,
    onDeleteInvoice: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalBilled = invoices.sumOf { it.totalInr }
    val totalCollected = invoices.sumOf { it.paidInr }
    val totalPending = (totalBilled - totalCollected).coerceAtLeast(0.0)

    val filtered = invoices.filter { activeFilter == null || it.paymentStatus == activeFilter }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "COLLECTED",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatInr(totalCollected),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldSuccess
                        )
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(
                            text = "OUTSTANDING",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatInr(totalPending),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CrimsonAlert
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = activeFilter == null,
                        onClick = { onFilterToggle(null) },
                        label = { Text("All (${invoices.size})") }
                    )
                }
                items(InvoiceStatus.entries) { status ->
                    val count = invoices.count { it.paymentStatus == status }
                    FilterChip(
                        selected = activeFilter == status,
                        onClick = { onFilterToggle(status) },
                        label = { Text("${status.label} ($count)") }
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyRecordsCard(
                        title = "No invoices under this filter",
                        tip = "Tap + New Bill to generate a GST freight invoice."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { invoice ->
                    InvoiceCard(
                        invoice = invoice,
                        onClick = { onPreview(invoice) },
                        onShareWhatsApp = { onShareWhatsApp(invoice) },
                        onPrintPreview = { onPrintPreview(invoice) },
                        onExportPdfShare = { onExportPdfShare(invoice) },
                        onMarkPaid = { onMarkPaid(invoice) },
                        onRecordPayment = { onRecordPayment(invoice) },
                        onDelete = { onDeleteInvoice(invoice.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun InvoiceCard(
    invoice: InvoiceEntity,
    onClick: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onPrintPreview: () -> Unit,
    onExportPdfShare: () -> Unit,
    onMarkPaid: () -> Unit,
    onRecordPayment: () -> Unit,
    onDelete: () -> Unit
) {
    val (bg, fg) = invoiceStatusColors(invoice.paymentStatus)
    val balance = (invoice.totalInr - invoice.paidInr).coerceAtLeast(0.0)
    val progress = if (invoice.totalInr > 0) (invoice.paidInr / invoice.totalInr).toFloat().coerceIn(0f, 1f) else 0f

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MonoCodeChip(code = invoice.invoiceNumber)
                    Text(
                        text = invoice.shipmentAwb,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(label = invoice.paymentStatus.label, containerColor = bg, contentColor = fg)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = invoice.clientName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "GSTIN: ${invoice.clientGstin} • ${invoice.originToDest}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "Total (${invoice.gstPercent.toInt()}% GST incl.)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatInr(invoice.totalInr),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (balance > 0) "Balance Due" else "Settled",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (balance > 0) formatInr(balance) else "Due ${invoice.dueDateLabel}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (balance > 0) CrimsonAlert else EmeraldSuccess
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = if (balance <= 0.5) EmeraldSuccess else MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                FilledTonalButton(
                    onClick = onShareWhatsApp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("invoice_share_whatsapp_${invoice.id}")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("WhatsApp", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }

                OutlinedButton(
                    onClick = onPrintPreview,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("invoice_print_pdf_${invoice.id}")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Print PDF", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }

                IconButton(
                    onClick = onExportPdfShare,
                    modifier = Modifier.testTag("invoice_export_pdf_${invoice.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PictureAsPdf,
                        contentDescription = "Share PDF File",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete invoice",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (invoice.paymentStatus != InvoiceStatus.PAID) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onRecordPayment,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Part Pay", style = MaterialTheme.typography.labelMedium)
                    }
                    FilledTonalButton(
                        onClick = onMarkPaid,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mark Paid", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
