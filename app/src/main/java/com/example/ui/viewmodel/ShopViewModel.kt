package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.DebtWithCustomer
import com.example.data.db.SaleWithItems
import com.example.data.model.FeedbackEntity
import com.example.data.model.ProductEntity
import com.example.data.model.StoreEntity
import com.example.data.repository.ShopRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ShopViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ShopRepository(AppDatabase.getInstance(application))

    val storeState: StateFlow<StoreEntity?> = repository.storeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val searchQuery = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val productsState: StateFlow<List<ProductEntity>> = searchQuery
        .flatMapLatest { query -> repository.searchProducts(query) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProductsState: StateFlow<List<ProductEntity>> = repository.allProductsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartState = MutableStateFlow<List<ShopRepository.CartItem>>(emptyList())

    val salesState: StateFlow<List<SaleWithItems>> = repository.allSalesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val debtsState: StateFlow<List<DebtWithCustomer>> = repository.allDebtsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val feedbackState: StateFlow<List<FeedbackEntity>> = repository.allFeedbackFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiMessage = MutableStateFlow<String?>(null)
    val lastCompletedSale = MutableStateFlow<SaleWithItems?>(null)

    init {
        viewModelScope.launch {
            repository.seedDemoDataIfEmpty()
        }
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun addToCart(product: ProductEntity, quantity: Int = 1) {
        val currentCart = cartState.value.toMutableList()
        val index = currentCart.indexOfFirst { it.product.id == product.id }
        val currentQtyInCart = if (index >= 0) currentCart[index].quantity else 0
        val requestedQty = currentQtyInCart + quantity

        if (requestedQty > product.stockQuantity) {
            uiMessage.value = "Only ${product.stockQuantity} available in stock for ${product.name}."
            return
        }

        if (index >= 0) {
            currentCart[index] = currentCart[index].copy(quantity = requestedQty)
        } else {
            currentCart.add(ShopRepository.CartItem(product = product, quantity = quantity))
        }
        cartState.value = currentCart
    }

    fun updateCartQuantity(productId: Long, newQuantity: Int) {
        val currentCart = cartState.value.toMutableList()
        val index = currentCart.indexOfFirst { it.product.id == productId }
        if (index >= 0) {
            if (newQuantity <= 0) {
                currentCart.removeAt(index)
            } else {
                val item = currentCart[index]
                if (newQuantity > item.product.stockQuantity) {
                    uiMessage.value = "Only ${item.product.stockQuantity} available in stock."
                    return
                }
                currentCart[index] = item.copy(quantity = newQuantity)
            }
            cartState.value = currentCart
        }
    }

    fun removeFromCart(productId: Long) {
        val currentCart = cartState.value.filter { it.product.id != productId }
        cartState.value = currentCart
    }

    fun clearCart() {
        cartState.value = emptyList()
    }

    fun completeSale(
        amountPaid: Double,
        paymentType: String,
        customerName: String,
        customerPhone: String,
        onSuccess: (Long) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val saleId = repository.processSale(
                    cartItems = cartState.value,
                    amountPaid = amountPaid,
                    paymentType = paymentType,
                    customerName = customerName,
                    customerPhone = customerPhone
                )
                uiMessage.value = "Sale Completed Successfully!"
                clearCart()
                onSuccess(saleId)
            } catch (e: Exception) {
                uiMessage.value = e.message ?: "Failed to complete sale."
            }
        }
    }

    fun addProduct(
        name: String,
        category: String,
        buyPrice: Double,
        sellPrice: Double,
        stockQuantity: Int,
        lowStockThreshold: Int,
        unit: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.addProduct(
                    name = name,
                    category = category,
                    buyPrice = buyPrice,
                    sellPrice = sellPrice,
                    stockQuantity = stockQuantity,
                    lowStockThreshold = lowStockThreshold,
                    unit = unit
                )
                uiMessage.value = "Product '$name' added successfully!"
                onSuccess()
            } catch (e: Exception) {
                uiMessage.value = e.message ?: "Failed to add product."
            }
        }
    }

    fun updateProduct(
        id: Long,
        name: String,
        category: String,
        buyPrice: Double,
        sellPrice: Double,
        lowStockThreshold: Int,
        unit: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.updateProduct(
                    id = id,
                    name = name,
                    category = category,
                    buyPrice = buyPrice,
                    sellPrice = sellPrice,
                    lowStockThreshold = lowStockThreshold,
                    unit = unit
                )
                uiMessage.value = "Product updated."
                onSuccess()
            } catch (e: Exception) {
                uiMessage.value = e.message ?: "Failed to update product."
            }
        }
    }

    fun addStock(productId: Long, additionalQuantity: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.addStock(productId, additionalQuantity)
                uiMessage.value = "Stock updated successfully!"
                onSuccess()
            } catch (e: Exception) {
                uiMessage.value = e.message ?: "Failed to update stock."
            }
        }
    }

    fun deactivateProduct(productId: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deactivateProduct(productId)
                uiMessage.value = "Product deactivated."
                onSuccess()
            } catch (e: Exception) {
                uiMessage.value = e.message ?: "Failed to deactivate product."
            }
        }
    }

    fun processReturn(
        saleId: Long,
        productId: Long,
        quantityToReturn: Int,
        reason: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.processReturn(saleId, productId, quantityToReturn, reason)
                uiMessage.value = "Return Recorded Successfully."
                onSuccess()
            } catch (e: Exception) {
                uiMessage.value = e.message ?: "Failed to record return."
            }
        }
    }

    fun recordDebtPayment(debtId: Long, paymentAmount: Double, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.recordDebtPayment(debtId, paymentAmount)
                uiMessage.value = "Payment Recorded Successfully."
                onSuccess()
            } catch (e: Exception) {
                uiMessage.value = e.message ?: "Failed to record payment."
            }
        }
    }

    fun saveStore(name: String, businessType: String, currency: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.saveStore(name, businessType, currency)
                uiMessage.value = "Store Settings Saved."
                onSuccess()
            } catch (e: Exception) {
                uiMessage.value = e.message ?: "Failed to save store settings."
            }
        }
    }

    fun submitFeedback(type: String, message: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.submitFeedback(type, message)
                uiMessage.value = "Feedback Saved. Thank you!"
                onSuccess()
            } catch (e: Exception) {
                uiMessage.value = e.message ?: "Failed to submit feedback."
            }
        }
    }

    fun clearUiMessage() {
        uiMessage.value = null
    }
}
