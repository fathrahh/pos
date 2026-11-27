package com.possaas.android.ui.state

import com.possaas.android.data.repository.CreateOrderRequest
import com.possaas.android.data.repository.PosRepository
import com.possaas.android.data.repository.SaveModifierGroupRequest
import com.possaas.android.data.repository.SaveProductRequest
import com.possaas.android.domain.model.Category
import com.possaas.android.domain.model.ModifierGroup
import com.possaas.android.domain.model.ModifierOption
import com.possaas.android.domain.model.Order
import com.possaas.android.domain.model.OrderItem
import com.possaas.android.domain.model.OrderItemModifier
import com.possaas.android.domain.model.OrderType
import com.possaas.android.domain.model.PaymentMethod
import com.possaas.android.domain.model.PricingCalculator
import com.possaas.android.domain.model.Product
import com.possaas.android.domain.model.ProductVariant
import com.possaas.android.domain.model.StoreSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PosViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun tapSimpleProduct_addsToCartAndCreatesOrderWithReceipt() = runTest(testDispatcher) {
        val repo = FakePosRepository()
        val viewModel = PosViewModel(repo)
        val collectJob = launch { viewModel.uiState.collect() }
        advanceUntilIdle()

        val simpleProduct = repo.productsFlow.value.first { it.id == "prd-sate" }
        viewModel.onProductTapped(simpleProduct)
        viewModel.onProductTapped(simpleProduct)
        viewModel.updateOrderType(OrderType.DINE_IN)
        viewModel.updateTableNumber("Meja 05")
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.cartItems.size)
        assertEquals(2, viewModel.uiState.value.totals.itemCount)
        assertEquals(70_000L, viewModel.uiState.value.totals.grandTotal)

        viewModel.submitOrder(
            paymentMethod = PaymentMethod.CASH,
            paidAmount = 100_000L,
            paymentReference = ""
        )
        advanceUntilIdle()

        val receipt = viewModel.uiState.value.activeReceiptOrder
        assertNotNull(receipt)
        assertEquals(70_000L, receipt?.totalAmount)
        assertEquals(30_000L, receipt?.changeAmount)
        assertEquals("Meja 05", receipt?.tableNumber)
        assertTrue(viewModel.uiState.value.cartItems.isEmpty())
        assertEquals(1, viewModel.uiState.value.orders.size)

        collectJob.cancel()
    }

    @Test
    fun tapCustomizableProduct_opensDialogAndAppliesModifiers() = runTest(testDispatcher) {
        val repo = FakePosRepository()
        val viewModel = PosViewModel(repo)
        val collectJob = launch { viewModel.uiState.collect() }
        advanceUntilIdle()

        val coffee = repo.productsFlow.value.first { it.id == "prd-aren" }
        viewModel.onProductTapped(coffee)
        advanceUntilIdle()

        assertEquals("prd-aren", viewModel.uiState.value.customizingProduct?.id)

        val largeVariant = coffee.variants.first { it.id == "var-aren-l" }
        val bobaMod = com.possaas.android.domain.model.SelectedModifier(
            groupId = "mod-topping",
            groupName = "Topping Minuman",
            optionId = "opt-boba",
            optionName = "Boba Brown Sugar",
            priceDelta = 5_000L,
            cogs = 1_500L
        )
        viewModel.confirmCustomization(
            product = coffee,
            variant = largeVariant,
            modifiers = listOf(bobaMod),
            quantity = 2,
            note = "Sedikit es"
        )
        advanceUntilIdle()

        assertEquals(null, viewModel.uiState.value.customizingProduct)
        assertEquals(2, viewModel.uiState.value.totals.itemCount)
        assertEquals(70_000L, viewModel.uiState.value.totals.subtotal)

        collectJob.cancel()
    }
}

private class FakePosRepository : PosRepository {
    val categoriesFlow = MutableStateFlow(
        listOf(
            Category("cat-food", "Makanan Utama", 1),
            Category("cat-kopi", "Kopi Susu", 2)
        )
    )
    val modifierGroupsFlow = MutableStateFlow(
        listOf(
            ModifierGroup(
                id = "mod-topping",
                name = "Topping Minuman",
                isRequired = false,
                minSelect = 0,
                maxSelect = 3,
                options = listOf(
                    ModifierOption("opt-boba", "mod-topping", "Boba Brown Sugar", 5_000L, 1_500L)
                )
            )
        )
    )
    val productsFlow = MutableStateFlow(
        listOf(
            Product(
                id = "prd-sate",
                categoryId = "cat-food",
                categoryName = "Makanan Utama",
                sku = "MKN-SAT",
                name = "Sate Ayam",
                unit = "porsi",
                trackStock = true,
                isActive = true,
                variants = listOf(
                    ProductVariant("var-sate", "prd-sate", "Standard", "MKN-SAT-S", 35_000L, 15_000L, 20, true)
                ),
                modifierGroups = emptyList()
            ),
            Product(
                id = "prd-aren",
                categoryId = "cat-kopi",
                categoryName = "Kopi Susu",
                sku = "KPS-ARN",
                name = "Signature Aren Latte",
                unit = "cup",
                trackStock = true,
                isActive = true,
                variants = listOf(
                    ProductVariant("var-aren-r", "prd-aren", "Regular", "KPS-ARN-R", 24_000L, 8_500L, 20, true),
                    ProductVariant("var-aren-l", "prd-aren", "Large", "KPS-ARN-L", 30_000L, 11_200L, 20, false)
                ),
                modifierGroups = modifierGroupsFlow.value
            )
        )
    )
    private val ordersFlow = MutableStateFlow<List<Order>>(emptyList())
    private val settingsFlow = MutableStateFlow(StoreSettings())

    override fun observeCategories(): Flow<List<Category>> = categoriesFlow
    override fun observeProducts(): Flow<List<Product>> = productsFlow
    override fun observeModifierGroups(): Flow<List<ModifierGroup>> = modifierGroupsFlow
    override fun observeOrders(): Flow<List<Order>> = ordersFlow
    override fun observeStoreSettings(): Flow<StoreSettings> = settingsFlow

    override suspend fun createOrder(request: CreateOrderRequest): Result<Order> {
        val totals = PricingCalculator.calculateTotals(
            items = request.items,
            discountAmount = request.discountAmount,
            taxRatePercent = request.taxRatePercent
        )
        val order = Order(
            id = "ord-${ordersFlow.value.size + 1}",
            invoiceNumber = "INV-20261127-000${ordersFlow.value.size + 1}",
            createdAtMillis = 1795780800000L,
            orderType = request.orderType,
            tableNumber = request.tableNumber,
            customerName = request.customerName,
            cashierName = request.cashierName,
            subtotal = totals.subtotal,
            discountAmount = totals.discountAmount,
            taxRatePercent = totals.taxRatePercent,
            taxAmount = totals.taxAmount,
            totalAmount = totals.grandTotal,
            totalCogs = totals.totalCogs,
            paymentMethod = request.paymentMethod,
            paidAmount = request.paidAmount,
            changeAmount = request.paidAmount - totals.grandTotal,
            paymentReference = request.paymentReference,
            notes = request.notes,
            items = request.items.mapIndexed { index, cartItem ->
                OrderItem(
                    id = "oi-$index",
                    orderId = "ord-${ordersFlow.value.size + 1}",
                    productId = cartItem.productId,
                    productName = cartItem.productName,
                    variantId = cartItem.variantId,
                    variantName = cartItem.variantName,
                    unitPrice = cartItem.unitPrice,
                    unitCogs = cartItem.unitCogs,
                    quantity = cartItem.quantity,
                    note = cartItem.note,
                    lineSubtotal = cartItem.lineTotal,
                    lineCogs = cartItem.lineCogs,
                    modifiers = cartItem.selectedModifiers.mapIndexed { modIdx, m ->
                        OrderItemModifier(
                            id = "oim-$index-$modIdx",
                            orderItemId = "oi-$index",
                            modifierGroupName = m.groupName,
                            modifierOptionName = m.optionName,
                            priceDelta = m.priceDelta,
                            cogs = m.cogs
                        )
                    }
                )
            }
        )
        ordersFlow.value = listOf(order) + ordersFlow.value
        return Result.success(order)
    }

    override suspend fun saveCategory(name: String): Result<Category> =
        Result.success(Category("cat-new", name, 99))

    override suspend fun renameCategory(categoryId: String, name: String): Result<Unit> =
        Result.success(Unit)

    override suspend fun deleteCategory(categoryId: String, fallbackCategoryId: String?): Result<Unit> =
        Result.success(Unit)

    override suspend fun saveModifierGroup(request: SaveModifierGroupRequest): Result<ModifierGroup> =
        Result.success(ModifierGroup("mod-new", request.name, request.isRequired, 0, 0, emptyList()))

    override suspend fun deleteModifierGroup(groupId: String): Result<Unit> =
        Result.success(Unit)

    override suspend fun saveProduct(request: SaveProductRequest): Result<Unit> = Result.success(Unit)
    override suspend fun toggleProductActive(productId: String, isActive: Boolean) {}
    override suspend fun updateVariantStock(variantId: String, stock: Int) {}
    override suspend fun deleteProduct(productId: String) {}
    override suspend fun updateStoreSettings(settings: StoreSettings) {
        settingsFlow.value = settings
    }
    override suspend fun resetSampleCatalog() {}
}
