package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FrostedCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewSaleScreen(
    viewModel: ShopViewModel,
    onProceedToPayment: () -> Unit
) {
    val store by viewModel.storeState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val products by viewModel.productsState.collectAsState()
    val cart by viewModel.cartState.collectAsState()

    val currency = store?.currency ?: "NGN ₦"

    val cartTotal = remember(cart) { cart.sumOf { it.product.sellPrice * it.quantity } }
    val cartItemCount = remember(cart) { cart.sumOf { it.quantity } }

    var showCartBottomSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Top Search Bar
        Surface(
            color = FrostedGlassCard,
            border = BorderStroke(1.dp, FrostedGlassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "New Sale",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search product by name or category...", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = AccentBlue) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.White)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = GlowBlue,
                        unfocusedBorderColor = FrostedGlassBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_search_input")
                )
            }
        }

        // Product Grid / List
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            if (products.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.SearchOff,
                            contentDescription = "No products",
                            modifier = Modifier.size(56.dp),
                            tint = TextMuted
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "No products matching '$searchQuery'" else "No active products available.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(products, key = { it.id }) { product ->
                        val itemInCart = cart.find { it.product.id == product.id }
                        val qtyInCart = itemInCart?.quantity ?: 0

                        Surface(
                            onClick = {
                                if (product.stockQuantity > 0) {
                                    viewModel.addToCart(product, 1)
                                }
                            },
                            enabled = product.stockQuantity > 0,
                            shape = RoundedCornerShape(20.dp),
                            color = if (qtyInCart > 0) GlowBlue.copy(alpha = 0.25f) else FrostedGlassCard,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (qtyInCart > 0) GlowBlue.copy(alpha = 0.8f) else FrostedGlassBorder
                            ),
                            modifier = Modifier.testTag("product_card_${product.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = product.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (qtyInCart > 0) {
                                        Badge(
                                            containerColor = GlowBlue,
                                            contentColor = Color.White
                                        ) {
                                            Text("$qtyInCart")
                                        }
                                    }
                                }

                                Text(
                                    text = product.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "$currency ${formatAmount(product.sellPrice)}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = AccentBlue
                                    )
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                val stockColor = when {
                                    product.stockQuantity == 0 -> ErrorRed
                                    product.stockQuantity <= product.lowStockThreshold -> WarningOrange
                                    else -> SuccessGreen
                                }

                                val stockText = when {
                                    product.stockQuantity == 0 -> "Out of Stock"
                                    product.stockQuantity <= product.lowStockThreshold -> "Low: ${product.stockQuantity} ${product.unit}"
                                    else -> "Stock: ${product.stockQuantity} ${product.unit}"
                                }

                                Text(
                                    text = stockText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = stockColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Cart Summary Bar
        if (cart.isNotEmpty()) {
            Surface(
                color = Color(0xEB0F172A),
                border = BorderStroke(1.dp, FrostedGlassBorder),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.clickable { showCartBottomSheet = true }
                        ) {
                            Text(
                                text = "Cart ($cartItemCount items)",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextSecondary
                            )
                            Text(
                                text = "$currency ${formatAmount(cartTotal)}",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AccentBlue
                                )
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { showCartBottomSheet = true },
                                border = BorderStroke(1.dp, FrostedGlassBorder),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "View Cart", tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit Cart", color = Color.White)
                            }

                            Button(
                                onClick = onProceedToPayment,
                                colors = ButtonDefaults.buttonColors(containerColor = GlowBlue),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("proceed_to_payment_button")
                            ) {
                                Text("Pay Now", fontWeight = FontWeight.Bold, color = Color.White)
                                Icon(Icons.Default.ArrowForward, contentDescription = "Proceed", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    // Cart Bottom Sheet Dialog
    if (showCartBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCartBottomSheet = false },
            containerColor = FrostedDarkSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Current Cart ($cartItemCount items)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    TextButton(onClick = { viewModel.clearCart() }) {
                        Text("Clear All", color = ErrorRed)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = FrostedGlassBorder)

                LazyColumn(
                    modifier = Modifier.heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cart, key = { it.product.id }) { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.product.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "$currency ${formatAmount(item.product.sellPrice)} × ${item.quantity} = $currency ${formatAmount(item.product.sellPrice * item.quantity)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        viewModel.updateCartQuantity(item.product.id, item.quantity - 1)
                                    }
                                ) {
                                    Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Decrease", tint = Color.White)
                                }

                                Text(
                                    text = "${item.quantity}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )

                                IconButton(
                                    onClick = {
                                        viewModel.updateCartQuantity(item.product.id, item.quantity + 1)
                                    }
                                ) {
                                    Icon(Icons.Default.AddCircleOutline, contentDescription = "Increase", tint = Color.White)
                                }

                                IconButton(
                                    onClick = { viewModel.removeFromCart(item.product.id) }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = ErrorRed)
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = FrostedGlassBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Amount",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    Text(
                        text = "$currency ${formatAmount(cartTotal)}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = AccentBlue
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        showCartBottomSheet = false
                        onProceedToPayment()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GlowBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Proceed to Payment", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                }
            }
        }
    }
}
