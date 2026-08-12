package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FrostedCard
import com.example.ui.components.FrostedFilterChip
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    viewModel: ShopViewModel,
    onBack: () -> Unit,
    onSaleSuccess: (saleId: Long) -> Unit
) {
    val store by viewModel.storeState.collectAsState()
    val cart by viewModel.cartState.collectAsState()

    val currency = store?.currency ?: "NGN ₦"

    val totalAmount = remember(cart) { cart.sumOf { it.product.sellPrice * it.quantity } }

    var paymentType by remember { mutableStateOf("CASH") } // "CASH" or "CREDIT"
    var amountReceivedText by remember { mutableStateOf("${totalAmount.toLong()}") }

    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var initialDepositText by remember { mutableStateOf("0") }

    val amountReceived = amountReceivedText.toDoubleOrNull() ?: 0.0
    val initialDeposit = initialDepositText.toDoubleOrNull() ?: 0.0

    val changeAmount = (amountReceived - totalAmount).coerceAtLeast(0.0)
    val isPaymentSufficient = if (paymentType == "CASH") amountReceived >= totalAmount else customerName.isNotBlank()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Payment & Checkout", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Total Amount Summary Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0x333B82F6),
                border = BorderStroke(1.dp, Color(0x663B82F6)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Total Payable Amount",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    Text(
                        text = "$currency ${formatAmount(totalAmount)}",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 34.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "${cart.sumOf { it.quantity }} items selected",
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentBlue
                    )
                }
            }

            // Payment Type Selector
            Text(
                text = "Select Payment Type",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FrostedFilterChip(
                    selected = paymentType == "CASH",
                    onClick = {
                        paymentType = "CASH"
                        amountReceivedText = "${totalAmount.toLong()}"
                    },
                    leadingIcon = { Icon(Icons.Default.Payments, contentDescription = "Cash", tint = Color.White) },
                    label = { Text("Cash Payment", fontWeight = FontWeight.Bold, color = Color.White) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("cash_payment_chip")
                )

                FrostedFilterChip(
                    selected = paymentType == "CREDIT",
                    onClick = { paymentType = "CREDIT" },
                    leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = "Credit", tint = Color.White) },
                    label = { Text("Credit / Debt", fontWeight = FontWeight.Bold, color = Color.White) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("credit_payment_chip")
                )
            }

            if (paymentType == "CASH") {
                // Cash Form
                FrostedCard(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Cash Amount Received",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )

                        OutlinedTextField(
                            value = amountReceivedText,
                            onValueChange = { amountReceivedText = it },
                            label = { Text("Amount Received ($currency)", color = TextMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = GlowBlue,
                                unfocusedBorderColor = FrostedGlassBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("amount_received_input")
                        )

                        // Quick Cash Amount Chips
                        Text(
                            text = "Quick Presets:",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "Exact" to totalAmount,
                                "+500" to (totalAmount + 500),
                                "+1,000" to (totalAmount + 1000),
                                "+5,000" to (totalAmount + 5000)
                            ).forEach { (label, amt) ->
                                Surface(
                                    onClick = { amountReceivedText = "${amt.toLong()}" },
                                    shape = RoundedCornerShape(100.dp),
                                    color = Color(0x1AFFFFFF),
                                    border = BorderStroke(1.dp, FrostedGlassBorder)
                                ) {
                                    Text(
                                        text = label,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = FrostedGlassBorder)

                        // Calculated Change Output
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Change To Return:",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )

                            Text(
                                text = "$currency ${formatAmount(changeAmount)}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (amountReceived >= totalAmount) SuccessGreen else ErrorRed
                                )
                            )
                        }

                        if (amountReceived < totalAmount) {
                            Text(
                                text = "Amount received is less than total.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed
                            )
                        }
                    }
                }
            } else {
                // Credit Sale Customer Form
                FrostedCard(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Customer Information for Debt",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )

                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text("Customer Name *", color = TextMuted) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = GlowBlue,
                                unfocusedBorderColor = FrostedGlassBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("credit_customer_name_input")
                        )

                        OutlinedTextField(
                            value = customerPhone,
                            onValueChange = { customerPhone = it },
                            label = { Text("Phone Number (Optional)", color = TextMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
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
                            value = initialDepositText,
                            onValueChange = { initialDepositText = it },
                            label = { Text("Initial Deposit / Paid Now ($currency)", color = TextMuted) },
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

                        val remainingDebt = (totalAmount - initialDeposit).coerceAtLeast(0.0)

                        HorizontalDivider(color = FrostedGlassBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Outstanding Debt Balance:",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )

                            Text(
                                text = "$currency ${formatAmount(remainingDebt)}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ErrorRed
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // COMPLETE SALE ACTION BUTTON
            Button(
                onClick = {
                    if (paymentType == "CASH") {
                        viewModel.completeSale(
                            amountPaid = amountReceived,
                            paymentType = "CASH",
                            customerName = "",
                            customerPhone = "",
                            onSuccess = { saleId -> onSaleSuccess(saleId) }
                        )
                    } else {
                        viewModel.completeSale(
                            amountPaid = initialDeposit,
                            paymentType = "CREDIT",
                            customerName = customerName,
                            customerPhone = customerPhone,
                            onSuccess = { saleId -> onSaleSuccess(saleId) }
                        )
                    }
                },
                enabled = isPaymentSufficient,
                colors = ButtonDefaults.buttonColors(containerColor = GlowBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("complete_sale_button")
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Complete", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Complete Sale",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
