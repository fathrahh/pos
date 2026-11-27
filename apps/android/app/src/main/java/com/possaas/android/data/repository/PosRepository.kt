package com.possaas.android.data.repository

import com.possaas.android.domain.model.CartItem
import com.possaas.android.domain.model.Category
import com.possaas.android.domain.model.ModifierGroup
import com.possaas.android.domain.model.Order
import com.possaas.android.domain.model.OrderType
import com.possaas.android.domain.model.PaymentMethod
import com.possaas.android.domain.model.Product
import com.possaas.android.domain.model.StoreSettings
import kotlinx.coroutines.flow.Flow

data class CreateOrderRequest(
    val items: List<CartItem>,
    val orderType: OrderType,
    val tableNumber: String,
    val customerName: String,
    val cashierName: String,
    val discountAmount: Long,
    val taxRatePercent: Int,
    val paymentMethod: PaymentMethod,
    val paidAmount: Long,
    val paymentReference: String = "",
    val notes: String = ""
)

data class SaveProductRequest(
    val id: String? = null,
    val categoryId: String,
    val sku: String,
    val name: String,
    val description: String,
    val unit: String,
    val price: Long,
    val cogs: Long,
    val stock: Int,
    val trackStock: Boolean,
    val isActive: Boolean,
    val modifierGroupIds: List<String> = emptyList()
)

data class SaveModifierOptionInput(
    val id: String? = null,
    val name: String,
    val priceDelta: Long,
    val cogs: Long = 0L
)

data class SaveModifierGroupRequest(
    val id: String? = null,
    val name: String,
    val isRequired: Boolean,
    val options: List<SaveModifierOptionInput>
)

interface PosRepository {
    fun observeCategories(): Flow<List<Category>>
    fun observeProducts(): Flow<List<Product>>
    fun observeModifierGroups(): Flow<List<ModifierGroup>>
    fun observeOrders(): Flow<List<Order>>
    fun observeStoreSettings(): Flow<StoreSettings>

    suspend fun createOrder(request: CreateOrderRequest): Result<Order>
    suspend fun saveCategory(name: String): Result<Category>
    suspend fun renameCategory(categoryId: String, name: String): Result<Unit>
    suspend fun deleteCategory(categoryId: String, fallbackCategoryId: String? = null): Result<Unit>
    suspend fun saveModifierGroup(request: SaveModifierGroupRequest): Result<ModifierGroup>
    suspend fun deleteModifierGroup(groupId: String): Result<Unit>
    suspend fun saveProduct(request: SaveProductRequest): Result<Unit>
    suspend fun toggleProductActive(productId: String, isActive: Boolean)
    suspend fun updateVariantStock(variantId: String, stock: Int)
    suspend fun deleteProduct(productId: String)
    suspend fun updateStoreSettings(settings: StoreSettings)
    suspend fun resetSampleCatalog()
}
