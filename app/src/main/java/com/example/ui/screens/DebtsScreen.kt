package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.db.DebtWithCustomer
import com.example.ui.components.FrostedCard
import com.example.ui.components.FrostedFilterChip
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtsScreen(viewModel: ShopViewModel) {
    val store by viewModel.storeState.collectAsState()
    val allDebts by viewModel.debtsState.collectAsState()

    val currency = store?.currency ?: "NGN ₦"

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Outstanding") } // "Outstanding", "Paid", "All"

    var debtToPay by remember { mutableStateOf<DebtWithCustomer?>(null) }

    val filteredDebts = remember(allDebts, searchQuery, selectedFilter) {
        allDebts.filter { debtWithCust ->
            val matchesName = debtWithCust.customer.name.contains(searchQuery, ignoreCase = true) ||
                    debtWithCust.customer.phone.contains(searchQuery)
            val matchesFilter = when (selectedFilter) {
                "Outstanding" -> debtWithCust.debt.status == "OUTSTANDING"
                "Paid" -> debtWithCust.debt.status == "PAID"
                else -> true
            }
            matchesName && matchesFilter
        }
    }

    val totalOutstanding = remember(allDebts) {
        allDebts.filter { it.debt.status == "OUTSTANDING" }.sumOf { it.debt.balance }
    }

    Scaffold(
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header
            Surface(
                color = FrostedGlassCard,
                border = BorderStroke(1.dp, FrostedGlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Customer Debts & Credit",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    FrostedCard(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Total Outstanding Credit",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "$currency ${formatAmount(totalOutstanding)}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = ErrorRed
                                    )
                                )
                            }
                            Icon(
                                Icons.Default.AccountBalanceWallet,
                                contentDescription = "Debt",
                                tint = GlowPurple,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search customer name or phone...", color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = AccentBlue) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GlowBlue,
                            unfocusedBorderColor = FrostedGlassBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Outstanding", "Paid", "All").forEach { filter ->
                            FrostedFilterChip(
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter },
                                label = { Text(filter, color = Color.White) }
                            )
                        }
                    }
                }
            }

            // Debt Cards List
            if (filteredDebts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No debt records found.",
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
                    items(filteredDebts, key = { it.debt.id }) { debtWithCust ->
                        DebtItemCard(
                            debtWithCust = debtWithCust,
                            currency = currency,
                            onRecordPayment = { debtToPay = debtWithCust }
                        )
                    }
                }
            }
        }
    }

    // RECORD PAYMENT DIALOG
    debtToPay?.let { debtWithCust ->
        RecordPaymentDialog(
            debtWithCust = debtWithCust,
            currency = currency,
            onDismiss = { debtToPay = null },
            onConfirmPayment = { amt ->
                viewModel.recordDebtPayment(debtWithCust.debt.id, amt) {
                    debtToPay = null
                }
            }
        )
    }
}

@Composable
fun DebtItemCard(
    debtWithCust: DebtWithCustomer,
    currency: String,
    onRecordPayment: () -> Unit
) {
    val debt = debtWithCust.debt
    val customer = debtWithCust.customer

    val isPaid = debt.status == "PAID"

    FrostedCard(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("debt_card_${debt.id}")
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = customer.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    if (customer.phone.isNotBlank()) {
                        Text(
                            text = customer.phone,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPaid) SuccessGreen.copy(alpha = 0.2f) else ErrorRed.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, if (isPaid) SuccessGreen.copy(alpha = 0.4f) else ErrorRed.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = if (isPaid) "Paid" else "Outstanding",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isPaid) SuccessGreen else ErrorRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Original: $currency ${formatAmount(debt.originalAmount)} • Paid: $currency ${formatAmount(debt.amountPaid)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "Remaining: $currency ${formatAmount(debt.balance)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isPaid) SuccessGreen else ErrorRed
                        )
                    )
                }

                if (!isPaid) {
                    Button(
                        onClick = onRecordPayment,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GlowBlue),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Payment, contentDescription = "Pay", modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Record Payment", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun RecordPaymentDialog(
    debtWithCust: DebtWithCustomer,
    currency: String,
    onDismiss: () -> Unit,
    onConfirmPayment: (amount: Double) -> Unit
) {
    var paymentAmountText by remember { mutableStateOf("${debtWithCust.debt.balance.toLong()}") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FrostedDarkSurface,
        title = { Text("Record Debt Payment", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Customer: ${debtWithCust.customer.name}", color = TextSecondary)
                Text("Remaining Balance: $currency ${formatAmount(debtWithCust.debt.balance)}", fontWeight = FontWeight.Bold, color = ErrorRed)

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = paymentAmountText,
                    onValueChange = { paymentAmountText = it },
                    label = { Text("Payment Amount ($currency)", color = TextMuted) },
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
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = paymentAmountText.toDoubleOrNull() ?: 0.0
                    if (amt > 0) {
                        onConfirmPayment(amt)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GlowBlue)
            ) {
                Text("Save Payment", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White)
            }
        }
    )
}
