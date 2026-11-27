package com.possaas.android.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.possaas.android.data.repository.CreateOrderRequest
import com.possaas.android.data.repository.PosRepository
import com.possaas.android.data.repository.SaveModifierGroupRequest
import com.possaas.android.data.repository.SaveProductRequest
import com.possaas.android.domain.model.CartItem
import com.possaas.android.domain.model.Category
import com.possaas.android.domain.model.ModifierGroup
import com.possaas.android.domain.model.Order
import com.possaas.android.domain.model.OrderTotals
import com.possaas.android.domain.model.OrderType
import com.possaas.android.domain.model.PaymentMethod
import com.possaas.android.domain.model.PricingCalculator
import com.possaas.android.domain.model.Product
import com.possaas.android.domain.model.ProductVariant
import com.possaas.android.domain.model.SelectedModifier
import com.possaas.android.domain.model.StoreSettings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    CASHIER("Kasir"),
    ORDERS("Pesanan"),
    MENU("Menu"),
    SETTINGS("Pengaturan")
}

private data class CartDraftState(
    val selectedCategoryId: String? = null,
    val searchQuery: String = "",
    val cartItems: List<CartItem> = emptyList(),
    val orderType: OrderType = OrderType.DINE_IN,
    val tableNumber: String = "",
    val customerName: String = "",
    val orderNotes: String = "",
    val discountAmount: Long = 0L,
    val customizingProduct: Product? = null,
    val editingCartItem: CartItem? = null,
    val showCheckoutDialog: Boolean = false,
    val activeReceiptOrder: Order? = null,
    val selectedHistoryOrderId: String? = null,
    val isSubmittingOrder: Boolean = false
)

data class PosUiState(
    val categories: List<Category> = emptyList(),
    val allProducts: List<Product> = emptyList(),
    val filteredProducts: List<Product> = emptyList(),
    val modifierGroups: List<ModifierGroup> = emptyList(),
    val orders: List<Order> = emptyList(),
    val storeSettings: StoreSettings = StoreSettings(),
    val selectedCategoryId: String? = null,
    val searchQuery: String = "",
    val cartItems: List<CartItem> = emptyList(),
    val orderType: OrderType = OrderType.DINE_IN,
    val tableNumber: String = "",
    val customerName: String = "",
    val orderNotes: String = "",
    val discountAmount: Long = 0L,
    val totals: OrderTotals = OrderTotals(0, 0L, 0L, 0, 0L, 0L, 0L),
    val customizingProduct: Product? = null,
    val editingCartItem: CartItem? = null,
    val showCheckoutDialog: Boolean = false,
    val activeReceiptOrder: Order? = null,
    val selectedHistoryOrder: Order? = null,
    val isSubmittingOrder: Boolean = false
)

class PosViewModel(
    private val repository: PosRepository
) : ViewModel() {

    private val draft = MutableStateFlow(CartDraftState())
    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    private val catalogFlow = combine(
        repository.observeCategories(),
        repository.observeProducts(),
        repository.observeModifierGroups()
    ) { categories, products, modifierGroups ->
        Triple(categories, products, modifierGroups)
    }

    val uiState: StateFlow<PosUiState> = combine(
        catalogFlow,
        repository.observeOrders(),
        repository.observeStoreSettings(),
        draft
    ) { (categories, products, modifierGroups), orders, settings, state ->
        val query = state.searchQuery.trim().lowercase()
        val activeProducts = products.filter { it.isActive }
        val filtered = activeProducts.filter { product ->
            val matchesCategory = state.selectedCategoryId == null || product.categoryId == state.selectedCategoryId
            val matchesSearch = query.isBlank() ||
                product.name.lowercase().contains(query) ||
                product.sku.lowercase().contains(query) ||
                product.categoryName.lowercase().contains(query)
            matchesCategory && matchesSearch
        }

        val totals = PricingCalculator.calculateTotals(
            items = state.cartItems,
            discountAmount = state.discountAmount,
            taxRatePercent = settings.taxRatePercent
        )

        val selectedHistoryOrder = state.selectedHistoryOrderId?.let { id ->
            orders.firstOrNull { it.id == id }
        } ?: orders.firstOrNull()

        PosUiState(
            categories = categories.filter { it.isActive },
            allProducts = products,
            filteredProducts = filtered,
            modifierGroups = modifierGroups,
            orders = orders,
            storeSettings = settings,
            selectedCategoryId = state.selectedCategoryId,
            searchQuery = state.searchQuery,
            cartItems = state.cartItems,
            orderType = state.orderType,
            tableNumber = state.tableNumber,
            customerName = state.customerName,
            orderNotes = state.orderNotes,
            discountAmount = state.discountAmount,
            totals = totals,
            customizingProduct = state.customizingProduct,
            editingCartItem = state.editingCartItem,
            showCheckoutDialog = state.showCheckoutDialog,
            activeReceiptOrder = state.activeReceiptOrder,
            selectedHistoryOrder = selectedHistoryOrder,
            isSubmittingOrder = state.isSubmittingOrder
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PosUiState()
    )

    fun selectCategory(categoryId: String?) {
        draft.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun updateSearchQuery(query: String) {
        draft.update { it.copy(searchQuery = query) }
    }

    fun onProductTapped(product: Product) {
        if (product.trackStock && product.totalStock <= 0) {
            emitMessage("Stok ${product.name} sedang habis")
            return
        }
        if (product.requiresCustomizationDialog) {
            draft.update { it.copy(customizingProduct = product, editingCartItem = null) }
        } else {
            val variant = product.defaultVariant
            addOrIncrementCartItem(
                product = product,
                variant = variant,
                modifiers = emptyList(),
                quantity = 1,
                note = ""
            )
        }
    }

    fun openCustomizationForCartItem(cartItem: CartItem) {
        val product = uiState.value.allProducts.firstOrNull { it.id == cartItem.productId } ?: return
        draft.update { it.copy(customizingProduct = product, editingCartItem = cartItem) }
    }

    fun dismissCustomizationDialog() {
        draft.update { it.copy(customizingProduct = null, editingCartItem = null) }
    }

    fun confirmCustomization(
        product: Product,
        variant: ProductVariant,
        modifiers: List<SelectedModifier>,
        quantity: Int,
        note: String
    ) {
        val editingItem = draft.value.editingCartItem
        if (editingItem != null) {
            updateExistingCartItem(
                oldCartKey = editingItem.cartKey,
                product = product,
                variant = variant,
                modifiers = modifiers,
                quantity = quantity,
                note = note
            )
        } else {
            addOrIncrementCartItem(
                product = product,
                variant = variant,
                modifiers = modifiers,
                quantity = quantity,
                note = note
            )
        }
        draft.update { it.copy(customizingProduct = null, editingCartItem = null) }
    }

    private fun addOrIncrementCartItem(
        product: Product,
        variant: ProductVariant,
        modifiers: List<SelectedModifier>,
        quantity: Int,
        note: String
    ) {
        if (product.trackStock && variant.stock <= 0) {
            emitMessage("Stok ${product.name} (${variant.name}) habis")
            return
        }
        val key = PricingCalculator.buildCartKey(product.id, variant.id, modifiers, note)
        draft.update { current ->
            val existingQtyForVariant = current.cartItems
                .filter { it.variantId == variant.id }
                .sumOf { it.quantity }
            if (product.trackStock && existingQtyForVariant + quantity > variant.stock) {
                emitMessage("Maksimal stok ${product.name} (${variant.name}) tersisa ${variant.stock}")
                return@update current
            }

            val existingIndex = current.cartItems.indexOfFirst { it.cartKey == key }
            val updatedItems = if (existingIndex >= 0) {
                current.cartItems.toMutableList().apply {
                    val item = this[existingIndex]
                    this[existingIndex] = item.copy(quantity = item.quantity + quantity)
                }
            } else {
                current.cartItems + CartItem(
                    cartKey = key,
                    productId = product.id,
                    productName = product.name,
                    variantId = variant.id,
                    variantName = variant.name,
                    unitPrice = variant.price,
                    unitCogs = variant.cogs,
                    selectedModifiers = modifiers,
                    quantity = quantity,
                    note = note.trim(),
                    trackStock = product.trackStock,
                    availableStock = variant.stock
                )
            }
            current.copy(cartItems = updatedItems)
        }
    }

    private fun updateExistingCartItem(
        oldCartKey: String,
        product: Product,
        variant: ProductVariant,
        modifiers: List<SelectedModifier>,
        quantity: Int,
        note: String
    ) {
        val newKey = PricingCalculator.buildCartKey(product.id, variant.id, modifiers, note)
        draft.update { current ->
            val remainingWithoutOld = current.cartItems.filterNot { it.cartKey == oldCartKey }
            val otherQtyForVariant = remainingWithoutOld
                .filter { it.variantId == variant.id }
                .sumOf { it.quantity }
            if (product.trackStock && otherQtyForVariant + quantity > variant.stock) {
                emitMessage("Stok ${product.name} (${variant.name}) hanya ${variant.stock}")
                return@update current
            }

            val existingMergeIndex = remainingWithoutOld.indexOfFirst { it.cartKey == newKey }
            val updated = if (existingMergeIndex >= 0) {
                remainingWithoutOld.toMutableList().apply {
                    val target = this[existingMergeIndex]
                    this[existingMergeIndex] = target.copy(quantity = target.quantity + quantity)
                }
            } else {
                remainingWithoutOld + CartItem(
                    cartKey = newKey,
                    productId = product.id,
                    productName = product.name,
                    variantId = variant.id,
                    variantName = variant.name,
                    unitPrice = variant.price,
                    unitCogs = variant.cogs,
                    selectedModifiers = modifiers,
                    quantity = quantity,
                    note = note.trim(),
                    trackStock = product.trackStock,
                    availableStock = variant.stock
                )
            }
            current.copy(cartItems = updated)
        }
    }

    fun incrementCartItem(cartKey: String) {
        draft.update { current ->
            val target = current.cartItems.firstOrNull { it.cartKey == cartKey } ?: return@update current
            val totalForVariant = current.cartItems
                .filter { it.variantId == target.variantId }
                .sumOf { it.quantity }
            if (target.trackStock && totalForVariant >= target.availableStock) {
                emitMessage("Stok ${target.productName} maksimal ${target.availableStock}")
                return@update current
            }
            current.copy(
                cartItems = current.cartItems.map { item ->
                    if (item.cartKey == cartKey) item.copy(quantity = item.quantity + 1) else item
                }
            )
        }
    }

    fun decrementCartItem(cartKey: String) {
        draft.update { current ->
            val updated = current.cartItems.mapNotNull { item ->
                if (item.cartKey == cartKey) {
                    if (item.quantity > 1) item.copy(quantity = item.quantity - 1) else null
                } else {
                    item
                }
            }
            current.copy(cartItems = updated)
        }
    }

    fun removeCartItem(cartKey: String) {
        draft.update { current ->
            current.copy(cartItems = current.cartItems.filterNot { it.cartKey == cartKey })
        }
    }

    fun clearCart() {
        draft.update {
            it.copy(
                cartItems = emptyList(),
                tableNumber = "",
                customerName = "",
                orderNotes = "",
                discountAmount = 0L
            )
        }
    }

    fun updateOrderType(orderType: OrderType) {
        draft.update { it.copy(orderType = orderType) }
    }

    fun updateTableNumber(tableNumber: String) {
        draft.update { it.copy(tableNumber = tableNumber) }
    }

    fun updateCustomerName(customerName: String) {
        draft.update { it.copy(customerName = customerName) }
    }

    fun updateOrderNotes(notes: String) {
        draft.update { it.copy(orderNotes = notes) }
    }

    fun updateDiscountAmount(discountAmount: Long) {
        draft.update { it.copy(discountAmount = discountAmount.coerceAtLeast(0L)) }
    }

    fun openCheckoutDialog() {
        if (draft.value.cartItems.isEmpty()) {
            emitMessage("Pilih menu terlebih dahulu sebelum membayar")
            return
        }
        draft.update { it.copy(showCheckoutDialog = true) }
    }

    fun dismissCheckoutDialog() {
        draft.update { it.copy(showCheckoutDialog = false) }
    }

    fun submitOrder(
        paymentMethod: PaymentMethod,
        paidAmount: Long,
        paymentReference: String
    ) {
        val currentDraft = draft.value
        val settings = uiState.value.storeSettings
        if (currentDraft.cartItems.isEmpty() || currentDraft.isSubmittingOrder) return

        viewModelScope.launch {
            draft.update { it.copy(isSubmittingOrder = true) }
            val result = repository.createOrder(
                CreateOrderRequest(
                    items = currentDraft.cartItems,
                    orderType = currentDraft.orderType,
                    tableNumber = currentDraft.tableNumber,
                    customerName = currentDraft.customerName,
                    cashierName = settings.cashierName,
                    discountAmount = currentDraft.discountAmount,
                    taxRatePercent = settings.taxRatePercent,
                    paymentMethod = paymentMethod,
                    paidAmount = paidAmount,
                    paymentReference = paymentReference,
                    notes = currentDraft.orderNotes
                )
            )

            result.onSuccess { createdOrder ->
                draft.update {
                    it.copy(
                        cartItems = emptyList(),
                        tableNumber = "",
                        customerName = "",
                        orderNotes = "",
                        discountAmount = 0L,
                        showCheckoutDialog = false,
                        activeReceiptOrder = createdOrder,
                        selectedHistoryOrderId = createdOrder.id,
                        isSubmittingOrder = false
                    )
                }
            }.onFailure { err ->
                draft.update { it.copy(isSubmittingOrder = false) }
                emitMessage(err.message ?: "Gagal menyimpan pesanan")
            }
        }
    }

    fun dismissReceiptDialog() {
        draft.update { it.copy(activeReceiptOrder = null) }
    }

    fun selectHistoryOrder(orderId: String) {
        draft.update { it.copy(selectedHistoryOrderId = orderId) }
    }

    fun saveCategory(name: String) {
        viewModelScope.launch {
            repository.saveCategory(name)
                .onSuccess { emitMessage("Kategori \"${it.name}\" ditambahkan") }
                .onFailure { emitMessage(it.message ?: "Gagal menyimpan kategori") }
        }
    }

    fun renameCategory(categoryId: String, name: String) {
        viewModelScope.launch {
            repository.renameCategory(categoryId, name)
                .onSuccess { emitMessage("Nama kategori diubah menjadi \"${name.trim()}\"") }
                .onFailure { emitMessage(it.message ?: "Gagal mengubah kategori") }
        }
    }

    fun deleteCategory(categoryId: String, fallbackCategoryId: String?) {
        viewModelScope.launch {
            repository.deleteCategory(categoryId, fallbackCategoryId)
                .onSuccess {
                    if (draft.value.selectedCategoryId == categoryId) {
                        draft.update { it.copy(selectedCategoryId = null) }
                    }
                    emitMessage("Kategori dihapus")
                }
                .onFailure { emitMessage(it.message ?: "Gagal menghapus kategori") }
        }
    }

    fun saveModifierGroup(request: SaveModifierGroupRequest) {
        viewModelScope.launch {
            repository.saveModifierGroup(request)
                .onSuccess { emitMessage("Grup opsi \"${it.name}\" disimpan") }
                .onFailure { emitMessage(it.message ?: "Gagal menyimpan opsi/topping") }
        }
    }

    fun deleteModifierGroup(groupId: String) {
        viewModelScope.launch {
            repository.deleteModifierGroup(groupId)
                .onSuccess { emitMessage("Grup opsi/topping dihapus") }
                .onFailure { emitMessage(it.message ?: "Gagal menghapus opsi/topping") }
        }
    }

    fun saveProduct(request: SaveProductRequest) {
        viewModelScope.launch {
            repository.saveProduct(request)
                .onSuccess { emitMessage("Menu \"${request.name}\" berhasil disimpan") }
                .onFailure { emitMessage(it.message ?: "Gagal menyimpan menu") }
        }
    }

    fun toggleProductActive(productId: String, isActive: Boolean) {
        viewModelScope.launch {
            repository.toggleProductActive(productId, isActive)
        }
    }

    fun updateVariantStock(variantId: String, stock: Int) {
        viewModelScope.launch {
            repository.updateVariantStock(variantId, stock)
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
            emitMessage("Menu dihapus")
        }
    }

    fun updateStoreSettings(settings: StoreSettings) {
        viewModelScope.launch {
            repository.updateStoreSettings(settings)
            emitMessage("Pengaturan toko disimpan")
        }
    }

    fun selectBluetoothPrinter(name: String, address: String) {
        viewModelScope.launch {
            val updated = uiState.value.storeSettings.copy(
                printerName = name,
                printerAddress = address
            )
            repository.updateStoreSettings(updated)
            emitMessage("Printer \"$name\" dipilih")
        }
    }

    fun clearBluetoothPrinter() {
        viewModelScope.launch {
            val updated = uiState.value.storeSettings.copy(
                printerName = "",
                printerAddress = ""
            )
            repository.updateStoreSettings(updated)
            emitMessage("Printer Bluetooth dihapus")
        }
    }

    fun updatePrinterPaperWidth(paperWidthMm: Int) {
        viewModelScope.launch {
            val updated = uiState.value.storeSettings.copy(
                printerPaperWidthMm = if (paperWidthMm == 80) 80 else 58
            )
            repository.updateStoreSettings(updated)
        }
    }

    fun showMessage(message: String) {
        emitMessage(message)
    }

    fun resetSampleCatalog() {
        viewModelScope.launch {
            repository.resetSampleCatalog()
            draft.update { it.copy(selectedCategoryId = null) }
            emitMessage("Menu contoh berhasil dimuat ulang")
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch {
            _events.emit(message)
        }
    }

    class Factory(private val repository: PosRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PosViewModel(repository) as T
        }
    }
}
