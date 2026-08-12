package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FrostedCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShopViewModel

@Composable
fun SaleSuccessScreen(
    viewModel: ShopViewModel,
    onNewSale: () -> Unit,
    onGoHome: () -> Unit
) {
    val store by viewModel.storeState.collectAsState()
    val allSales by viewModel.salesState.collectAsState()

    val currency = store?.currency ?: "NGN ₦"

    val lastSale = remember(allSales) { allSales.firstOrNull() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = SuccessGreen.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f)),
                modifier = Modifier.size(100.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = SuccessGreen,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Sale Completed Successfully!",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (lastSale != null) {
                FrostedCard(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Transaction ID:", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text("#${lastSale.sale.id}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Amount:", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text("$currency ${formatAmount(lastSale.sale.totalAmount)}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AccentBlue)
                        }

                        if (lastSale.sale.paymentType == "CASH") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Paid:", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Text("$currency ${formatAmount(lastSale.sale.amountPaid)}", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Change Given:", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Text("$currency ${formatAmount(lastSale.sale.changeAmount)}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = SuccessGreen))
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Payment Type:", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Text("CREDIT / DEBT", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = GlowPurple))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // NEXT CUSTOMER CTA
            Button(
                onClick = onNewSale,
                colors = ButtonDefaults.buttonColors(containerColor = GlowBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("next_customer_new_sale_button")
            ) {
                Icon(Icons.Default.AddShoppingCart, contentDescription = "Next Sale", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Serve Next Customer (+ New Sale)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onGoHome,
                border = BorderStroke(1.dp, FrostedGlassBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Default.Home, contentDescription = "Home", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Return to Dashboard", color = Color.White)
            }
        }
    }
}
