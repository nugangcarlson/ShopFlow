package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FrostedCard
import com.example.ui.components.FrostedFilterChip
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShopViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ReportsScreen(viewModel: ShopViewModel) {
    val store by viewModel.storeState.collectAsState()
    val allSales by viewModel.salesState.collectAsState()
    val allProducts by viewModel.allProductsState.collectAsState()

    val currency = store?.currency ?: "NGN ₦"

    var selectedPeriod by remember { mutableStateOf("Today") } // "Today", "This Week", "This Month", "All Time"

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    val periodSales = remember(allSales, selectedPeriod, todayStr) {
        val cal = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        when (selectedPeriod) {
            "Today" -> allSales.filter { it.sale.businessDate == todayStr }
            "This Week" -> {
                cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
                val weekStart = cal.time
                allSales.filter {
                    val date = try { sdf.parse(it.sale.businessDate) } catch (e: Exception) { null }
                    date != null && !date.before(weekStart)
                }
            }
            "This Month" -> {
                val currentMonthStr = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
                allSales.filter { it.sale.businessDate.startsWith(currentMonthStr) }
            }
            else -> allSales
        }
    }

    val totalSalesRevenue = remember(periodSales) {
        periodSales.sumOf { it.sale.totalAmount }
    }

    val totalTransactionCount = periodSales.size

    val cashSalesTotal = remember(periodSales) {
        periodSales.filter { it.sale.paymentType == "CASH" }.sumOf { it.sale.totalAmount }
    }

    val creditSalesTotal = remember(periodSales) {
        periodSales.filter { it.sale.paymentType == "CREDIT" }.sumOf { it.sale.totalAmount }
    }

    val totalProductsSold = remember(periodSales) {
        periodSales.flatMap { it.items }.sumOf { it.quantity }
    }

    val estimatedGrossProfit = remember(periodSales) {
        periodSales.flatMap { it.items }.sumOf { item ->
            (item.unitPrice - item.costPrice) * item.quantity
        }
    }

    val lowStockCount = remember(allProducts) {
        allProducts.count { it.isActive && it.stockQuantity <= it.lowStockThreshold }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header & Period Filter
        Surface(
            color = FrostedGlassCard,
            border = BorderStroke(1.dp, FrostedGlassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Business Reports & Analytics",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Today", "This Week", "This Month", "All Time").forEach { period ->
                        FrostedFilterChip(
                            selected = selectedPeriod == period,
                            onClick = { selectedPeriod = period },
                            label = { Text(period, color = Color.White) }
                        )
                    }
                }
            }
        }

        // Main Report Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Revenue Hero Card
            FrostedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Total Sales Revenue ($selectedPeriod)",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "$currency ${formatAmount(totalSalesRevenue)}",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 32.sp
                        ),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$totalTransactionCount Transactions Completed",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AccentCyan
                        )
                        Text(
                            text = "$totalProductsSold Units Sold",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AccentBlue
                        )
                    }
                }
            }

            // Estimated Gross Profit Card
            FrostedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Estimated Gross Profit *",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "$currency ${formatAmount(estimatedGrossProfit)}",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                        )
                        Text(
                            text = "* Estimated (Selling Price - Buying Price)",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }

                    Icon(
                        Icons.Default.TrendingUp,
                        contentDescription = "Profit",
                        tint = SuccessGreen,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            // Breakdown Cards Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ReportMetricCard(
                    title = "Cash Sales",
                    value = "$currency ${formatAmount(cashSalesTotal)}",
                    icon = Icons.Default.Payments,
                    iconTint = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )

                ReportMetricCard(
                    title = "Credit Sales",
                    value = "$currency ${formatAmount(creditSalesTotal)}",
                    icon = Icons.Default.CreditCard,
                    iconTint = WarningOrange,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ReportMetricCard(
                    title = "Total Items Sold",
                    value = "$totalProductsSold units",
                    icon = Icons.Default.ShoppingBag,
                    iconTint = AccentBlue,
                    modifier = Modifier.weight(1f)
                )

                ReportMetricCard(
                    title = "Low Stock Items",
                    value = "$lowStockCount items",
                    icon = Icons.Default.Warning,
                    iconTint = if (lowStockCount > 0) WarningOrange else TextMuted,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ReportMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconTint: Color = AccentBlue,
    modifier: Modifier = Modifier
) {
    FrostedCard(
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
    ) {
        Column {
            Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
        }
    }
}
