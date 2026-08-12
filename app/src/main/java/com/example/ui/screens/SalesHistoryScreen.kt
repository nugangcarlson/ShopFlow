package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentReturn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.db.SaleWithItems
import com.example.data.model.SaleItemEntity
import com.example.ui.components.FrostedCard
import com.example.ui.components.FrostedFilterChip
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShopViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesHistoryScreen(viewModel: ShopViewModel) {
    val store by viewModel.storeState.collectAsState()
    val allSales by viewModel.salesState.collectAsState()

    val currency = store?.currency ?: "NGN ₦"

    var selectedFilter by remember { mutableStateOf("Today") }
    var selectedSaleDetails by remember { mutableStateOf<SaleWithItems?>(null) }

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    val filteredSales = remember(allSales, selectedFilter, todayStr) {
        val cal = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        when (selectedFilter) {
            "Today" -> allSales.filter { it.sale.businessDate == todayStr }
            "Yesterday" -> {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                val yestStr = sdf.format(cal.time)
                allSales.filter { it.sale.businessDate == yestStr }
            }
            "This Week" -> {
                cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
                val weekStart = cal.time
                allSales.filter {
                    val date = try { sdf.parse(it.sale.businessDate) } catch (e: Exception) { null }
                    date != null && !date.before(weekStart)
                }
            }
            else -> allSales
        }
    }

    Scaffold(
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header & Filter
            Surface(
                color = FrostedGlassCard,
                border = BorderStroke(1.dp, FrostedGlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Sales History",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("Today", "Yesterday", "This Week", "All Time")) { filter ->
                            FrostedFilterChip(
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter },
                                label = { Text(filter, color = Color.White) }
                            )
                        }
                    }
                }
            }

            // Sales List
            if (filteredSales.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No sales recorded for $selectedFilter.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMuted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredSales, key = { it.sale.id }) { saleWithItems ->
                        SaleHistoryCard(
                            saleWithItems = saleWithItems,
                            currency = currency,
                            onClick = { selectedSaleDetails = saleWithItems }
                        )
                    }
                }
            }
        }
    }

    // SALE DETAIL MODAL
    selectedSaleDetails?.let { saleWithItems ->
        SaleDetailDialog(
            saleWithItems = saleWithItems,
            currency = currency,
            onDismiss = { selectedSaleDetails = null },
            onReturnRecorded = {
                selectedSaleDetails = null
            },
            viewModel = viewModel
        )
    }
}

@Composable
fun SaleHistoryCard(
    saleWithItems: SaleWithItems,
    currency: String,
    onClick: () -> Unit
) {
    val sale = saleWithItems.sale
    val timeFormatted = remember(sale.createdAt) {
        SimpleDateFormat("hh:mm a • dd MMM", Locale.getDefault()).format(Date(sale.createdAt))
    }

    val (statusColor, statusBg, statusLabel) = when (sale.status) {
        "FULLY_RETURNED" -> Triple(ErrorRed, ErrorRed.copy(alpha = 0.2f), "Fully Returned")
        "PARTIALLY_RETURNED" -> Triple(WarningOrange, WarningOrange.copy(alpha = 0.2f), "Partially Returned")
        else -> Triple(SuccessGreen, SuccessGreen.copy(alpha = 0.2f), "Completed")
    }

    FrostedCard(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("sale_history_card_${sale.id}")
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Receipt, contentDescription = "Receipt", tint = AccentBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sale #${sale.id}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusBg,
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = statusLabel,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${saleWithItems.items.sumOf { it.quantity }} items • ${sale.paymentType} • $timeFormatted",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Amount",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Text(
                    text = "$currency ${formatAmount(sale.totalAmount)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AccentBlue
                    )
                )
            }
        }
    }
}

@Composable
fun SaleDetailDialog(
    saleWithItems: SaleWithItems,
    currency: String,
    onDismiss: () -> Unit,
    onReturnRecorded: () -> Unit,
    viewModel: ShopViewModel
) {
    var itemToReturn by remember { mutableStateOf<SaleItemEntity?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FrostedDarkSurface,
        title = { Text("Sale Details #${saleWithItems.sale.id}", fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Date: ${saleWithItems.sale.businessDate} • Payment: ${saleWithItems.sale.paymentType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                HorizontalDivider(color = FrostedGlassBorder)

                LazyColumn(
                    modifier = Modifier.heightIn(max = 200.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(saleWithItems.items) { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.productNameSnapshot,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "${item.quantity} × $currency ${formatAmount(item.unitPrice)} = $currency ${formatAmount(item.subtotal)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }

                            if (saleWithItems.sale.status != "FULLY_RETURNED") {
                                OutlinedButton(
                                    onClick = { itemToReturn = item },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, FrostedGlassBorder),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Default.AssignmentReturn, contentDescription = "Return", modifier = Modifier.size(16.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Return", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = FrostedGlassBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Payable:", fontWeight = FontWeight.Bold, color = Color.White)
                    Text("$currency ${formatAmount(saleWithItems.sale.totalAmount)}", fontWeight = FontWeight.Bold, color = AccentBlue)
                }

                if (saleWithItems.sale.paymentType == "CASH") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Amount Received:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("$currency ${formatAmount(saleWithItems.sale.amountPaid)}", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Change Given:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("$currency ${formatAmount(saleWithItems.sale.changeAmount)}", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color.White)
            }
        }
    )

    itemToReturn?.let { item ->
        ReturnItemDialog(
            saleId = saleWithItems.sale.id,
            item = item,
            currency = currency,
            onDismiss = { itemToReturn = null },
            onConfirmReturn = { qty, reason ->
                viewModel.processReturn(
                    saleId = saleWithItems.sale.id,
                    productId = item.productId,
                    quantityToReturn = qty,
                    reason = reason,
                    onSuccess = {
                        itemToReturn = null
                        onReturnRecorded()
                    }
                )
            }
        )
    }
}

@Composable
fun ReturnItemDialog(
    saleId: Long,
    item: SaleItemEntity,
    currency: String,
    onDismiss: () -> Unit,
    onConfirmReturn: (qty: Int, reason: String) -> Unit
) {
    var returnQtyText by remember { mutableStateOf("1") }
    var reason by remember { mutableStateOf("Customer returned item") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FrostedDarkSurface,
        title = { Text("Return Item: ${item.productNameSnapshot}", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Sold Quantity: ${item.quantity}", color = TextSecondary)
                OutlinedTextField(
                    value = returnQtyText,
                    onValueChange = { returnQtyText = it },
                    label = { Text("Quantity to Return", color = TextMuted) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = GlowBlue,
                        unfocusedBorderColor = FrostedGlassBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason for Return", color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = GlowBlue,
                        unfocusedBorderColor = FrostedGlassBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val q = returnQtyText.toIntOrNull() ?: 0
                    if (q in 1..item.quantity) {
                        onConfirmReturn(q, reason)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GlowBlue)
            ) {
                Text("Confirm Return & Restore Stock", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White)
            }
        }
    )
}
