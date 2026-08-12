package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.db.AppDatabase
import com.example.data.db.DebtWithCustomer
import com.example.data.db.SaleWithItems
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class ShopRepository(private val db: AppDatabase) {

    private val storeDao = db.storeDao()
    private val productDao = db.productDao()
    private val salesDao = db.salesDao()
    private val customerDao = db.customerDao()
    private val debtDao = db.debtDao()
    private val returnDao = db.returnDao()
    private val stockMovementDao = db.stockMovementDao()
    private val feedbackDao = db.feedbackDao()

    val storeFlow: Flow<StoreEntity?> = storeDao.getStoreFlow()
    val activeProductsFlow: Flow<List<ProductEntity>> = productDao.getActiveProductsFlow()
    val allProductsFlow: Flow<List<ProductEntity>> = productDao.getAllProductsFlow()
    val allSalesFlow: Flow<List<SaleWithItems>> = salesDao.getAllSalesWithItemsFlow()
    val allCustomersFlow: Flow<List<CustomerEntity>> = customerDao.getAllCustomersFlow()
    val allDebtsFlow: Flow<List<DebtWithCustomer>> = debtDao.getAllDebtsWithCustomerFlow()
    val allFeedbackFlow: Flow<List<FeedbackEntity>> = feedbackDao.getAllFeedbackFlow()

    fun searchProducts(query: String): Flow<List<ProductEntity>> {
        return if (query.isBlank()) {
            productDao.getActiveProductsFlow()
        } else {
            productDao.searchActiveProductsFlow(query.trim())
        }
    }

    fun getSalesForBusinessDate(businessDate: String): Flow<List<SaleWithItems>> {
        return salesDao.getSalesWithItemsByDateFlow(businessDate)
    }

    suspend fun getStore(): StoreEntity? = storeDao.getStore()

    suspend fun saveStore(name: String, businessType: String, currency: String): Long {
        val existing = storeDao.getStore()
        return if (existing != null) {
            val updated = existing.copy(
                name = name,
                businessType = businessType,
                currency = currency,
                updatedAt = System.currentTimeMillis()
            )
            storeDao.updateStore(updated)
            existing.id
        } else {
            val newStore = StoreEntity(
                name = name,
                businessType = businessType,
                currency = currency
            )
            storeDao.insertStore(newStore)
        }
    }

    suspend fun addProduct(
        name: String,
        category: String,
        buyPrice: Double,
        sellPrice: Double,
        stockQuantity: Int,
        lowStockThreshold: Int,
        unit: String
    ): Long {
        val existing = productDao.getProductByName(name.trim())
        if (existing != null) {
            throw IllegalArgumentException("Product '$name' already exists.")
        }
        val product = ProductEntity(
            name = name.trim(),
            category = category.trim().ifBlank { "General" },
            buyPrice = buyPrice,
            sellPrice = sellPrice,
            stockQuantity = stockQuantity,
            lowStockThreshold = lowStockThreshold,
            unit = unit.trim().ifBlank { "Piece" }
        )
        return db.withTransaction {
            val productId = productDao.insertProduct(product)
            if (stockQuantity > 0) {
                stockMovementDao.insertMovement(
                    StockMovementEntity(
                        productId = productId,
                        movementType = "INITIAL_STOCK",
                        quantity = stockQuantity,
                        previousQuantity = 0,
                        newQuantity = stockQuantity,
                        referenceId = "SETUP"
                    )
                )
            }
            productId
        }
    }

    suspend fun updateProduct(
        id: Long,
        name: String,
        category: String,
        buyPrice: Double,
        sellPrice: Double,
        lowStockThreshold: Int,
        unit: String
    ) {
        val existing = productDao.getProductById(id) ?: return
        val updated = existing.copy(
            name = name.trim(),
            category = category.trim().ifBlank { "General" },
            buyPrice = buyPrice,
            sellPrice = sellPrice,
            lowStockThreshold = lowStockThreshold,
            unit = unit.trim().ifBlank { "Piece" },
            updatedAt = System.currentTimeMillis()
        )
        productDao.updateProduct(updated)
    }

    suspend fun addStock(productId: Long, additionalQuantity: Int) {
        if (additionalQuantity <= 0) return
        db.withTransaction {
            val product = productDao.getProductById(productId)
                ?: throw IllegalArgumentException("Product not found")
            val newStock = product.stockQuantity + additionalQuantity
            productDao.updateStock(productId, newStock)
            stockMovementDao.insertMovement(
                StockMovementEntity(
                    productId = productId,
                    movementType = "STOCK_IN",
                    quantity = additionalQuantity,
                    previousQuantity = product.stockQuantity,
                    newQuantity = newStock,
                    referenceId = "MANUAL_ADD"
                )
            )
        }
    }

    suspend fun deactivateProduct(productId: Long) {
        productDao.deactivateProduct(productId)
    }

    data class CartItem(
        val product: ProductEntity,
        val quantity: Int
    )

    suspend fun processSale(
        cartItems: List<CartItem>,
        amountPaid: Double,
        paymentType: String, // "CASH" or "CREDIT"
        customerName: String = "",
        customerPhone: String = ""
    ): Long {
        if (cartItems.isEmpty()) {
            throw IllegalArgumentException("Cart is empty.")
        }

        val totalAmount = cartItems.sumOf { it.product.sellPrice * it.quantity }
        if (paymentType == "CASH" && amountPaid < totalAmount) {
            throw IllegalArgumentException("Amount paid is less than the total.")
        }

        val businessDate = getTodayBusinessDate()

        return db.withTransaction {
            // 1. Verify stock for each item
            for (item in cartItems) {
                val p = productDao.getProductById(item.product.id)
                    ?: throw IllegalArgumentException("Product ${item.product.name} no longer exists.")
                if (p.stockQuantity < item.quantity) {
                    throw IllegalArgumentException("Only ${p.stockQuantity} available in stock for ${p.name}.")
                }
            }

            // 2. Create Sale entity
            val changeAmount = if (paymentType == "CASH") (amountPaid - totalAmount).coerceAtLeast(0.0) else 0.0
            val sale = SaleEntity(
                totalAmount = totalAmount,
                amountPaid = if (paymentType == "CREDIT") amountPaid else amountPaid,
                changeAmount = changeAmount,
                paymentType = paymentType,
                status = "COMPLETED",
                businessDate = businessDate
            )
            val saleId = salesDao.insertSale(sale)

            // 3. Save sale items & deduct stock
            val saleItemEntities = ArrayList<SaleItemEntity>()
            for (item in cartItems) {
                val subtotal = item.product.sellPrice * item.quantity
                saleItemEntities.add(
                    SaleItemEntity(
                        saleId = saleId,
                        productId = item.product.id,
                        productNameSnapshot = item.product.name,
                        quantity = item.quantity,
                        unitPrice = item.product.sellPrice,
                        costPrice = item.product.buyPrice,
                        subtotal = subtotal
                    )
                )

                // Deduct stock
                val currentP = productDao.getProductById(item.product.id)!!
                val newStock = currentP.stockQuantity - item.quantity
                productDao.updateStock(currentP.id, newStock)

                // Log movement
                stockMovementDao.insertMovement(
                    StockMovementEntity(
                        productId = currentP.id,
                        movementType = "SALE",
                        quantity = -item.quantity,
                        previousQuantity = currentP.stockQuantity,
                        newQuantity = newStock,
                        referenceId = "SALE_$saleId"
                    )
                )
            }
            salesDao.insertSaleItems(saleItemEntities)

            // 4. Handle Credit Debt creation
            if (paymentType == "CREDIT") {
                val custName = customerName.trim().ifBlank { "Unassigned Customer" }
                val customerId = customerDao.insertCustomer(
                    CustomerEntity(name = custName, phone = customerPhone.trim())
                )
                val owed = totalAmount - amountPaid
                debtDao.insertDebt(
                    DebtEntity(
                        customerId = customerId,
                        saleId = saleId,
                        originalAmount = totalAmount,
                        amountPaid = amountPaid,
                        balance = owed,
                        status = if (owed <= 0) "PAID" else "OUTSTANDING"
                    )
                )
            }

            saleId
        }
    }

    suspend fun processReturn(
        saleId: Long,
        productId: Long,
        quantityToReturn: Int,
        reason: String
    ) {
        if (quantityToReturn <= 0) return

        db.withTransaction {
            val saleWithItems = salesDao.getSaleWithItemsById(saleId)
                ?: throw IllegalArgumentException("Sale not found.")
            val saleItem = saleWithItems.items.find { it.productId == productId }
                ?: throw IllegalArgumentException("Product was not part of this sale.")

            val returnedSoFar = returnDao.getTotalReturnedQuantity(saleId, productId) ?: 0
            val maxReturnable = saleItem.quantity - returnedSoFar
            if (quantityToReturn > maxReturnable) {
                throw IllegalArgumentException("Cannot return more than remaining sold quantity ($maxReturnable).")
            }

            val returnAmount = saleItem.unitPrice * quantityToReturn
            returnDao.insertReturn(
                ReturnEntity(
                    saleId = saleId,
                    productId = productId,
                    quantity = quantityToReturn,
                    amount = returnAmount,
                    reason = reason.trim().ifBlank { "Customer request" }
                )
            )

            // Restore product stock
            val product = productDao.getProductById(productId)
            if (product != null) {
                val newStock = product.stockQuantity + quantityToReturn
                productDao.updateStock(productId, newStock)
                stockMovementDao.insertMovement(
                    StockMovementEntity(
                        productId = productId,
                        movementType = "RETURN",
                        quantity = quantityToReturn,
                        previousQuantity = product.stockQuantity,
                        newQuantity = newStock,
                        referenceId = "RETURN_$saleId"
                    )
                )
            }

            // Check new overall return status for this sale
            val allItems = saleWithItems.items
            var totalOriginalQty = 0
            var totalReturnedQty = 0
            for (item in allItems) {
                totalOriginalQty += item.quantity
                val retQty = returnDao.getTotalReturnedQuantity(saleId, item.productId) ?: 0
                totalReturnedQty += retQty
            }

            val newStatus = when {
                totalReturnedQty >= totalOriginalQty -> "FULLY_RETURNED"
                totalReturnedQty > 0 -> "PARTIALLY_RETURNED"
                else -> saleWithItems.sale.status
            }
            salesDao.updateSaleStatus(saleId, newStatus)
        }
    }

    suspend fun recordDebtPayment(debtId: Long, paymentAmount: Double) {
        if (paymentAmount <= 0) return
        db.withTransaction {
            val debtWithCust = debtDao.getDebtWithCustomerById(debtId)
                ?: throw IllegalArgumentException("Debt not found.")
            val debt = debtWithCust.debt

            val newAmountPaid = debt.amountPaid + paymentAmount
            val newBalance = (debt.originalAmount - newAmountPaid).coerceAtLeast(0.0)
            val newStatus = if (newBalance <= 0) "PAID" else "OUTSTANDING"

            debtDao.insertPayment(
                PaymentEntity(
                    debtId = debtId,
                    amount = paymentAmount
                )
            )

            debtDao.updateDebt(
                debt.copy(
                    amountPaid = newAmountPaid,
                    balance = newBalance,
                    status = newStatus,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun submitFeedback(type: String, message: String) {
        if (message.isBlank()) return
        feedbackDao.insertFeedback(
            FeedbackEntity(
                type = type,
                message = message.trim()
            )
        )
    }

    suspend fun seedDemoDataIfEmpty() {
        if (storeDao.getStore() == null) {
            saveStore("Charles Mini Mart", "Provision Store", "NGN ₦")
        }
        val existingProducts = productDao.getProductById(1)
        if (existingProducts == null) {
            val sampleProducts = listOf(
                ProductEntity(name = "Milo 500g", category = "Beverages", buyPrice = 1000.0, sellPrice = 1300.0, stockQuantity = 20, lowStockThreshold = 5, unit = "Tin"),
                ProductEntity(name = "Coca-Cola 50cl", category = "Beverages", buyPrice = 200.0, sellPrice = 300.0, stockQuantity = 48, lowStockThreshold = 10, unit = "Bottle"),
                ProductEntity(name = "Sliced Bread 1kg", category = "Bakery", buyPrice = 800.0, sellPrice = 1000.0, stockQuantity = 12, lowStockThreshold = 4, unit = "Loaf"),
                ProductEntity(name = "Peak Milk 400g", category = "Dairy", buyPrice = 1200.0, sellPrice = 1500.0, stockQuantity = 15, lowStockThreshold = 5, unit = "Tin"),
                ProductEntity(name = "Indomie Noodles 70g", category = "Groceries", buyPrice = 100.0, sellPrice = 150.0, stockQuantity = 120, lowStockThreshold = 20, unit = "Pack"),
                ProductEntity(name = "Parboiled Rice 5kg", category = "Grains", buyPrice = 4500.0, sellPrice = 5500.0, stockQuantity = 8, lowStockThreshold = 3, unit = "Bag"),
                ProductEntity(name = "Granulated Sugar 1kg", category = "Groceries", buyPrice = 1100.0, sellPrice = 1400.0, stockQuantity = 3, lowStockThreshold = 5, unit = "Pack"),
                ProductEntity(name = "Table Water 75cl", category = "Beverages", buyPrice = 100.0, sellPrice = 150.0, stockQuantity = 60, lowStockThreshold = 15, unit = "Bottle")
            )
            for (p in sampleProducts) {
                val pid = productDao.insertProduct(p)
                stockMovementDao.insertMovement(
                    StockMovementEntity(
                        productId = pid,
                        movementType = "INITIAL_STOCK",
                        quantity = p.stockQuantity,
                        previousQuantity = 0,
                        newQuantity = p.stockQuantity,
                        referenceId = "DEMO_SEED"
                    )
                )
            }
        }
    }

    private fun getTodayBusinessDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
}
