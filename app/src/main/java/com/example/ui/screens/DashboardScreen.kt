package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FrostedCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShopViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: ShopViewModel,
    onStartNewSale: () -> Unit,
    onGoToProducts: () -> Unit,
    onGoToSales: () -> Unit,
    onGoToDebts: () -> Unit
) {
    val store by viewModel.storeState.collectAsState()
    val allProducts by viewModel.allProductsState.collectAsState()
    val allSales by viewModel.salesState.collectAsState()
    val allDebts by viewModel.debtsState.collectAsState()

    val currency = store?.currency ?: "NGN ₦"

    val todayStr = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    val todaySalesList = remember(allSales, todayStr) {
        allSales.filter { it.sale.businessDate == todayStr }
    }

    val todaySalesTotal = remember(todaySalesList) {
        todaySalesList.sumOf { it.sale.totalAmount }
    }

    val todayTransactionCount = todaySalesList.size

    val lowStockProducts = remember(allProducts) {
        allProducts.filter { it.isActive && it.stockQuantity <= it.lowStockThreshold }
    }

    val outstandingCreditTotal = remember(allDebts) {
        allDebts.filter { it.debt.status == "OUTSTANDING" }.sumOf { it.debt.balance }
    }

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$greeting,",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Text(
                        text = store?.name ?: "ShopFlow",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0x333B82F6),
                    border = BorderStroke(1.dp, Color(0x663B82F6))
                ) {
                    Text(
                        text = store?.businessType ?: "Retail Shop",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = AccentBlue
                    )
                }
            }
        }

        item {
            // HERO NEW SALE BUTTON
            Surface(
                onClick = onStartNewSale,
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, Color(0x6660A5FA)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hero_new_sale_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0x662563EB), Color(0x4D06B6D4))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "+ NEW SALE",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "Tap to quickly add items & complete sale",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = GlowBlue,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.ShoppingCart,
                                    contentDescription = "New Sale",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Today's Overview",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }

        item {
            // Stats Grid Row 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Today's Sales",
                    value = "$currency ${formatAmount(todaySalesTotal)}",
                    icon = Icons.Default.Payments,
                    accentColor = GlowBlue,
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    title = "Transactions",
                    value = "$todayTransactionCount",
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    accentColor = GlowCyan,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            // Stats Grid Row 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Low Stock Items",
                    value = "${lowStockProducts.size}",
                    icon = Icons.Default.Warning,
                    accentColor = WarningOrange,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onGoToProducts() }
                )

                StatCard(
                    title = "Outstanding Debt",
                    value = "$currency ${formatAmount(outstandingCreditTotal)}",
                    icon = Icons.Default.AccountBalanceWallet,
                    accentColor = GlowPurple,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onGoToDebts() }
                )
            }
        }

        item {
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    QuickActionButton(
                        label = "New Sale",
                        icon = Icons.Default.AddShoppingCart,
                        onClick = onStartNewSale
                    )
                }
                item {
                    QuickActionButton(
                        label = "Add Product",
                        icon = Icons.Default.AddBox,
                        onClick = onGoToProducts
                    )
                }
                item {
                    QuickActionButton(
                        label = "Sales History",
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        onClick = onGoToSales
                    )
                }
                item {
                    QuickActionButton(
                        label = "View Debts",
                        icon = Icons.Default.AccountBalanceWallet,
                        onClick = onGoToDebts
                    )
                }
            }
        }

        if (lowStockProducts.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Low Stock Alert (${lowStockProducts.size})",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = WarningOrange
                        )
                    )

                    TextButton(onClick = onGoToProducts) {
                        Text("View All", color = AccentBlue)
                    }
                }
            }

            items(lowStockProducts.take(5)) { p ->
                Surface(
                    onClick = onGoToProducts,
                    shape = RoundedCornerShape(16.dp),
                    color = FrostedGlassCard,
                    border = BorderStroke(1.dp, FrostedGlassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = p.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "${p.category} • $currency ${formatAmount(p.sellPrice)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = WarningOrange.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, WarningOrange.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "Stock: ${p.stockQuantity} ${p.unit}",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = WarningOrange
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = FrostedGlassCard,
        border = BorderStroke(1.dp, FrostedGlassBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.2f),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            icon,
                            contentDescription = title,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
    }
}

@Composable
fun QuickActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = FrostedGlassCard,
        border = BorderStroke(1.dp, FrostedGlassBorder),
        modifier = Modifier.height(64.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = GlowBlue.copy(alpha = 0.25f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = label,
                        tint = AccentBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
    }
}

fun formatAmount(amount: Double): String {
    return String.format(Locale.getDefault(), "%,.0f", amount)
}
