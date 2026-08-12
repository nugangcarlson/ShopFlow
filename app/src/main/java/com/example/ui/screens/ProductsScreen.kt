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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ProductEntity
import com.example.ui.components.FrostedCard
import com.example.ui.components.FrostedFilterChip
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(viewModel: ShopViewModel) {
    val store by viewModel.storeState.collectAsState()
    val products by viewModel.allProductsState.collectAsState()

    val currency = store?.currency ?: "NGN ₦"

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedProductForEdit by remember { mutableStateOf<ProductEntity?>(null) }
    var showAddStockDialogForProduct by remember { mutableStateOf<ProductEntity?>(null) }

    val categories = remember(products) {
        listOf("All") + products.map { it.category }.distinct().filter { it.isNotBlank() }
    }

    val filteredProducts = remember(products, searchQuery, selectedCategory) {
        products.filter { p ->
            val matchesQuery = p.name.contains(searchQuery, ignoreCase = true) || p.category.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == "All" || p.category == selectedCategory
            matchesQuery && matchesCategory
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = GlowBlue,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White) },
                text = { Text("Add Product", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("add_product_fab")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header & Search
            Surface(
                color = FrostedGlassCard,
                border = BorderStroke(1.dp, FrostedGlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Products Inventory (${products.filter { it.isActive }.size})",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search product name or category...", color = TextMuted) },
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

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { cat ->
                            FrostedFilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, color = Color.White) }
                            )
                        }
                    }
                }
            }

            // Products List
            if (filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No products found.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMuted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredProducts, key = { it.id }) { p ->
                        ProductItemCard(
                            product = p,
                            currency = currency,
                            onAddStock = { showAddStockDialogForProduct = p },
                            onEdit = { selectedProductForEdit = p }
                        )
                    }
                }
            }
        }
    }

    // ADD PRODUCT DIALOG
    if (showAddDialog) {
        ProductFormDialog(
            title = "Add New Product",
            currency = currency,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, category, buy, sell, stock, low, unit ->
                viewModel.addProduct(name, category, buy, sell, stock, low, unit) {
                    showAddDialog = false
                }
            }
        )
    }

    // EDIT PRODUCT DIALOG
    selectedProductForEdit?.let { product ->
        ProductFormDialog(
            title = "Edit Product",
            initialProduct = product,
            currency = currency,
            onDismiss = { selectedProductForEdit = null },
            onConfirm = { name, category, buy, sell, stock, low, unit ->
                viewModel.updateProduct(product.id, name, category, buy, sell, low, unit) {
                    selectedProductForEdit = null
                }
            },
            onDeactivate = {
                viewModel.deactivateProduct(product.id) {
                    selectedProductForEdit = null
                }
            }
        )
    }

    // ADD STOCK DIALOG
    showAddStockDialogForProduct?.let { p ->
        AddStockDialog(
            product = p,
            onDismiss = { showAddStockDialogForProduct = null },
            onConfirm = { qty ->
                viewModel.addStock(p.id, qty) {
                    showAddStockDialogForProduct = null
                }
            }
        )
    }
}

@Composable
fun ProductItemCard(
    product: ProductEntity,
    currency: String,
    onAddStock: () -> Unit,
    onEdit: () -> Unit
) {
    FrostedCard(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = product.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                val (badgeBg, badgeFg, badgeLabel) = when {
                    !product.isActive -> Triple(Color(0x33FFFFFF), TextMuted, "Inactive")
                    product.stockQuantity == 0 -> Triple(ErrorRed.copy(alpha = 0.2f), ErrorRed, "Out of Stock")
                    product.stockQuantity <= product.lowStockThreshold -> Triple(WarningOrange.copy(alpha = 0.2f), WarningOrange, "Low Stock")
                    else -> Triple(SuccessGreen.copy(alpha = 0.2f), SuccessGreen, "In Stock")
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg,
                    border = BorderStroke(1.dp, badgeFg.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = badgeLabel,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeFg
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
                        text = "Selling Price: $currency ${formatAmount(product.sellPrice)}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = AccentBlue)
                    )
                    Text(
                        text = "Cost: $currency ${formatAmount(product.buyPrice)} • Stock: ${product.stockQuantity} ${product.unit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Row {
                    OutlinedButton(
                        onClick = onAddStock,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, FrostedGlassBorder),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Stock", modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Stock", color = Color.White)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormDialog(
    title: String,
    initialProduct: ProductEntity? = null,
    currency: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, category: String, buy: Double, sell: Double, stock: Int, low: Int, unit: String) -> Unit,
    onDeactivate: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(initialProduct?.name ?: "") }
    var category by remember { mutableStateOf(initialProduct?.category ?: "Groceries") }
    var buyPriceText by remember { mutableStateOf(initialProduct?.buyPrice?.toLong()?.toString() ?: "") }
    var sellPriceText by remember { mutableStateOf(initialProduct?.sellPrice?.toLong()?.toString() ?: "") }
    var stockText by remember { mutableStateOf(initialProduct?.stockQuantity?.toString() ?: "10") }
    var lowThresholdText by remember { mutableStateOf(initialProduct?.lowStockThreshold?.toString() ?: "5") }
    var unit by remember { mutableStateOf(initialProduct?.unit ?: "Piece") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FrostedDarkSurface,
        title = { Text(title, fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product Name *", color = TextMuted) },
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
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category", color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = GlowBlue,
                        unfocusedBorderColor = FrostedGlassBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = buyPriceText,
                        onValueChange = { buyPriceText = it },
                        label = { Text("Cost Price ($currency)", color = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GlowBlue,
                            unfocusedBorderColor = FrostedGlassBorder
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = sellPriceText,
                        onValueChange = { sellPriceText = it },
                        label = { Text("Selling Price ($currency) *", color = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GlowBlue,
                            unfocusedBorderColor = FrostedGlassBorder
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it },
                        label = { Text("Stock Quantity", color = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        enabled = initialProduct == null, // Stock edits use "Add Stock"
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GlowBlue,
                            unfocusedBorderColor = FrostedGlassBorder
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = lowThresholdText,
                        onValueChange = { lowThresholdText = it },
                        label = { Text("Low Stock Alert", color = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GlowBlue,
                            unfocusedBorderColor = FrostedGlassBorder
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Unit (Piece, Tin, Bottle, Pack, Bag)", color = TextMuted) },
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
                    val buy = buyPriceText.toDoubleOrNull() ?: 0.0
                    val sell = sellPriceText.toDoubleOrNull() ?: 0.0
                    val stock = stockText.toIntOrNull() ?: 0
                    val low = lowThresholdText.toIntOrNull() ?: 5
                    if (name.isNotBlank() && sell > 0) {
                        onConfirm(name, category, buy, sell, stock, low, unit)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GlowBlue)
            ) {
                Text("Save Product", color = Color.White)
            }
        },
        dismissButton = {
            Row {
                if (onDeactivate != null) {
                    TextButton(onClick = onDeactivate) {
                        Text("Deactivate", color = ErrorRed)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = Color.White)
                }
            }
        }
    )
}

@Composable
fun AddStockDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onConfirm: (additionalQuantity: Int) -> Unit
) {
    var qtyText by remember { mutableStateOf("10") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FrostedDarkSurface,
        title = { Text("Add Stock to ${product.name}", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Current Stock: ${product.stockQuantity} ${product.unit}", color = TextSecondary)
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    label = { Text("Additional Quantity to Add", color = TextMuted) },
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
                    val addQty = qtyText.toIntOrNull() ?: 0
                    if (addQty > 0) {
                        onConfirm(addQty)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GlowBlue)
            ) {
                Text("Confirm Add Stock", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White)
            }
        }
    )
}
