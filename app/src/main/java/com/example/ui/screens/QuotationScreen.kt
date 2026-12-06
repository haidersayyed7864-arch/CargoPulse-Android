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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.QuotationEntity
import com.example.data.model.QuotationStatus
import com.example.ui.components.EmptyRecordsCard
import com.example.ui.components.MonoCodeChip
import com.example.ui.components.RouteCorridorRow
import com.example.ui.components.StatusPill
import com.example.ui.components.quotationStatusColors
import com.example.util.formatInr
import com.example.util.formatWeightKg

@Composable
fun QuotationScreen(
    quotations: List<QuotationEntity>,
    onPreview: (QuotationEntity) -> Unit,
    onShareWhatsApp: (QuotationEntity) -> Unit,
    onPrintPreview: (QuotationEntity) -> Unit,
    onExportPdfShare: (QuotationEntity) -> Unit,
    onApproveQuote: (QuotationEntity) -> Unit,
    onConvertToBill: (QuotationEntity) -> Unit,
    onDeleteQuote: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val pipelineValue = quotations.sumOf { it.totalAmountInr }
    val approvedCount = quotations.count { it.status == QuotationStatus.APPROVED }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = "ACTIVE QUOTES PIPELINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatInr(pipelineValue),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${quotations.size} Quotes",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "$approvedCount Approved",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        if (quotations.isEmpty()) {
            item {
                EmptyRecordsCard(
                    title = "No quotations created yet",
                    tip = "Tap + New Quote to calculate freight, loading, and GST in ₹."
                )
            }
        } else {
            items(quotations, key = { it.id }) { quote ->
                QuotationCard(
                    quotation = quote,
                    onClick = { onPreview(quote) },
                    onShareWhatsApp = { onShareWhatsApp(quote) },
                    onPrintPreview = { onPrintPreview(quote) },
                    onExportPdfShare = { onExportPdfShare(quote) },
                    onApprove = { onApproveQuote(quote) },
                    onConvertToBill = { onConvertToBill(quote) },
                    onDelete = { onDeleteQuote(quote.id) }
                )
            }
        }
    }
}

@Composable
private fun QuotationCard(
    quotation: QuotationEntity,
    onClick: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onPrintPreview: () -> Unit,
    onExportPdfShare: () -> Unit,
    onApprove: () -> Unit,
    onConvertToBill: () -> Unit,
    onDelete: () -> Unit
) {
    val (bg, fg) = quotationStatusColors(quotation.status)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MonoCodeChip(code = quotation.quoteNumber)
                    Text(
                        text = "Valid: ${quotation.validUntilLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(label = quotation.status.label, containerColor = bg, contentColor = fg)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = quotation.clientName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            RouteCorridorRow(origin = quotation.originCity, destination = quotation.destinationCity)

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${quotation.cargoType} • ${formatWeightKg(quotation.weightKg)} @ ${formatInr(quotation.ratePerKgInr)}/kg • GST ${quotation.gstPercent.toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Column {
                        Text(
                            text = "Base ${formatInr(quotation.baseFreightInr)} + Handling ${formatInr(quotation.loadingChargesInr + quotation.docketChargesInr)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatInr(quotation.totalAmountInr),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            // Primary Share & PDF Row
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
                        .testTag("quote_share_whatsapp_${quotation.id}")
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
                        .testTag("quote_print_pdf_${quotation.id}")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Print PDF", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }

                IconButton(
                    onClick = onExportPdfShare,
                    modifier = Modifier.testTag("quote_export_pdf_${quotation.id}")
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
                        contentDescription = "Delete quotation",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (quotation.status != QuotationStatus.APPROVED) {
                    OutlinedButton(
                        onClick = onApprove,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Approve", style = MaterialTheme.typography.labelMedium)
                    }
                }
                OutlinedButton(
                    onClick = onConvertToBill,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Convert to Bill", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
