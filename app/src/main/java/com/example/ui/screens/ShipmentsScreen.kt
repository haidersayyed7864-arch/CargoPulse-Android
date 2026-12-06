package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ShipmentEntity
import com.example.data.model.ShipmentStatus
import com.example.ui.components.EmptyRecordsCard
import com.example.ui.components.MonoCodeChip
import com.example.ui.components.RouteCorridorRow
import com.example.ui.components.StatusPill
import com.example.ui.components.shipmentStatusColors
import com.example.util.formatInr
import com.example.util.formatWeightKg

@Composable
fun ShipmentsScreen(
    shipments: List<ShipmentEntity>,
    query: String,
    activeFilter: ShipmentStatus?,
    onQueryChange: (String) -> Unit,
    onFilterToggle: (ShipmentStatus?) -> Unit,
    onAdvanceStatus: (ShipmentEntity) -> Unit,
    onDeleteShipment: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = shipments.filter { item ->
        val matchesStatus = activeFilter == null || item.status == activeFilter
        val q = query.trim().lowercase()
        val matchesQuery = q.isEmpty() ||
            item.awbNumber.lowercase().contains(q) ||
            item.customerName.lowercase().contains(q) ||
            item.originCity.lowercase().contains(q) ||
            item.destinationCity.lowercase().contains(q)
        matchesStatus && matchesQuery
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search AWB, client, or city...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shipment_search_input")
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = activeFilter == null,
                        onClick = { onFilterToggle(null) },
                        label = { Text("All (${shipments.size})") }
                    )
                }
                items(ShipmentStatus.entries) { status ->
                    val count = shipments.count { it.status == status }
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
                        title = "No matching consignments",
                        tip = "Try clearing the search query or tap + Book LR to add a new shipment."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { shipment ->
                    ShipmentCard(
                        shipment = shipment,
                        onAdvanceStatus = { onAdvanceStatus(shipment) },
                        onDelete = { onDeleteShipment(shipment.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShipmentCard(
    shipment: ShipmentEntity,
    onAdvanceStatus: () -> Unit,
    onDelete: () -> Unit
) {
    val (bg, fg) = shipmentStatusColors(shipment.status)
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MonoCodeChip(code = shipment.awbNumber)
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = shipment.paymentMode,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                StatusPill(label = shipment.status.label, containerColor = bg, contentColor = fg)
            }

            Spacer(modifier = Modifier.height(10.dp))
            RouteCorridorRow(origin = shipment.originCity, destination = shipment.destinationCity)

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = shipment.customerName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${shipment.cargoDescription} • ${formatWeightKg(shipment.weightKg)} (${shipment.packagesCount} pkgs)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocalShipping,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = shipment.vehicleOrDriver,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "FREIGHT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatInr(shipment.freightAmountInr),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (shipment.status != ShipmentStatus.DELIVERED) {
                        val nextLabel = when (shipment.status) {
                            ShipmentStatus.BOOKED -> "Dispatch"
                            ShipmentStatus.IN_TRANSIT -> "Out for Delivery"
                            ShipmentStatus.OUT_FOR_DELIVERY -> "Mark Delivered"
                            ShipmentStatus.DELIVERED -> ""
                        }
                        FilledTonalButton(
                            onClick = onAdvanceStatus,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(nextLabel, style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete shipment",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
