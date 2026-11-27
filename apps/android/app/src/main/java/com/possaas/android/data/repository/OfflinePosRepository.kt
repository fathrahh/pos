package com.possaas.android.data.repository

import androidx.room.withTransaction
import com.possaas.android.data.local.PosDatabase
import com.possaas.android.data.local.SeedDataInitializer
import com.possaas.android.data.local.entities.CategoryEntity
import com.possaas.android.data.local.entities.ModifierGroupEntity
import com.possaas.android.data.local.entities.ModifierOptionEntity
import com.possaas.android.data.local.entities.OrderEntity
import com.possaas.android.data.local.entities.OrderItemEntity
import com.possaas.android.data.local.entities.OrderItemModifierEntity
import com.possaas.android.data.local.entities.ProductEntity
import com.possaas.android.data.local.entities.ProductModifierGroupCrossRef
import com.possaas.android.data.local.entities.ProductVariantEntity
import com.possaas.android.data.local.entities.StoreSettingsEntity
import com.possaas.android.data.local.relations.ModifierGroupWithOptions
import com.possaas.android.data.local.relations.OrderWithItems
import com.possaas.android.data.local.relations.ProductWithDetails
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
import com.possaas.android.domain.receipt.ReceiptFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

class OfflinePosRepository(
    private val database: PosDatabase
) : PosRepository {

    private val catalogDao = database.catalogDao()
    private val orderDao = database.orderDao()
    private val settingsDao = database.storeSettingsDao()

    override fun observeCategories(): Flow<List<Category>> {
        return catalogDao.observeCategories().map { list ->
            list.map { Category(id = it.id, name = it.name, sortOrder = it.sortOrder, isActive = it.isActive) }
        }
    }

    override fun observeProducts(): Flow<List<Product>> {
        return catalogDao.observeProductsWithDetails().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeModifierGroups(): Flow<List<ModifierGroup>> {
        return catalogDao.observeModifierGroups().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeOrders(): Flow<List<Order>> {
        return orderDao.observeOrdersWithItems().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeStoreSettings(): Flow<StoreSettings> {
        return settingsDao.observeSettings().map { entity ->
            entity?.toDomain() ?: StoreSettings()
        }
    }

    override suspend fun createOrder(request: CreateOrderRequest): Result<Order> {
        if (request.items.isEmpty()) {
            return Result.failure(IllegalArgumentException("Keranjang masih kosong"))
        }

        val totals = PricingCalculator.calculateTotals(
            items = request.items,
            discountAmount = request.discountAmount,
            taxRatePercent = request.taxRatePercent
        )

        if (request.paymentMethod == PaymentMethod.CASH && request.paidAmount < totals.grandTotal) {
            return Result.failure(IllegalArgumentException("Nominal pembayaran tunai kurang dari total tagihan"))
        }

        val paidAmount = if (request.paymentMethod == PaymentMethod.CASH) {
            request.paidAmount
        } else {
            totals.grandTotal
        }
        val changeAmount = if (request.paymentMethod == PaymentMethod.CASH) {
            PricingCalculator.calculateCashChange(totals.grandTotal, paidAmount)
        } else {
            0L
        }

        return runCatching {
            database.withTransaction {
                // Validate and atomically decrement stock for stock-tracked items
                val groupedByVariant = request.items.groupBy { it.variantId }
                for ((variantId, lines) in groupedByVariant) {
                    val product = catalogDao.getProductById(lines.first().productId)
                    if (product != null && product.trackStock) {
                        val requestedQty = lines.sumOf { it.quantity }
                        val updatedRows = catalogDao.decrementVariantStock(variantId, requestedQty)
                        if (updatedRows == 0) {
                            val currentVariant = catalogDao.getVariantById(variantId)
                            val remaining = currentVariant?.stock ?: 0
                            throw IllegalStateException(
                                "Stok ${lines.first().productName} (${lines.first().variantName}) tidak cukup (sisa: $remaining)"
                            )
                        }
                    }
                }

                val nowMillis = System.currentTimeMillis()
                val zoneId = ZoneId.systemDefault()
                val startOfDayMillis = Instant.ofEpochMilli(nowMillis)
                    .atZone(zoneId)
                    .toLocalDate()
                    .atStartOfDay(zoneId)
                    .toInstant()
                    .toEpochMilli()

                val sequenceToday = orderDao.countOrdersSince(startOfDayMillis) + 1
                val invoiceNumber = ReceiptFormatter.formatInvoiceNumber(nowMillis, sequenceToday, zoneId)
                val orderId = UUID.randomUUID().toString()

                val orderEntity = OrderEntity(
                    id = orderId,
                    invoiceNumber = invoiceNumber,
                    createdAtMillis = nowMillis,
                    orderType = request.orderType.name,
                    tableNumber = request.tableNumber.trim(),
                    customerName = request.customerName.trim(),
                    cashierName = request.cashierName.trim().ifBlank { "Kasir Utama" },
                    subtotal = totals.subtotal,
                    discountAmount = totals.discountAmount,
                    taxRatePercent = totals.taxRatePercent,
                    taxAmount = totals.taxAmount,
                    totalAmount = totals.grandTotal,
                    totalCogs = totals.totalCogs,
                    paymentMethod = request.paymentMethod.name,
                    paidAmount = paidAmount,
                    changeAmount = changeAmount,
                    paymentReference = request.paymentReference.trim(),
                    notes = request.notes.trim()
                )

                val itemEntities = mutableListOf<OrderItemEntity>()
                val modifierEntities = mutableListOf<OrderItemModifierEntity>()

                for (cartItem in request.items) {
                    val orderItemId = UUID.randomUUID().toString()
                    itemEntities.add(
                        OrderItemEntity(
                            id = orderItemId,
                            orderId = orderId,
                            productId = cartItem.productId,
                            productName = cartItem.productName,
                            variantId = cartItem.variantId,
                            variantName = cartItem.variantName,
                            unitPrice = cartItem.unitPrice,
                            unitCogs = cartItem.unitCogs,
                            quantity = cartItem.quantity,
                            note = cartItem.note.trim(),
                            lineSubtotal = cartItem.lineTotal,
                            lineCogs = cartItem.lineCogs
                        )
                    )
                    for (mod in cartItem.selectedModifiers.filter { it.quantity > 0 }) {
                        modifierEntities.add(
                            OrderItemModifierEntity(
                                id = UUID.randomUUID().toString(),
                                orderItemId = orderItemId,
                                modifierGroupName = mod.groupName,
                                modifierOptionName = mod.optionName,
                                priceDelta = mod.priceDelta,
                                cogs = mod.cogs,
                                quantity = mod.quantity
                            )
                        )
                    }
                }

                orderDao.insertOrder(orderEntity)
                orderDao.insertOrderItems(itemEntities)
                if (modifierEntities.isNotEmpty()) {
                    orderDao.insertOrderItemModifiers(modifierEntities)
                }

                orderDao.getOrderWithItemsById(orderId)?.toDomain()
                    ?: throw IllegalStateException("Gagal membaca ulang pesanan tersimpan")
            }
        }
    }

    override suspend fun saveCategory(name: String): Result<Category> {
        val cleanName = name.trim()
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Nama kategori wajib diisi"))
        }
        return runCatching {
            val nextOrder = catalogDao.countCategories() + 1
            val entity = CategoryEntity(
                id = "cat-${UUID.randomUUID().toString().take(8)}",
                name = cleanName,
                sortOrder = nextOrder,
                isActive = true
            )
            catalogDao.upsertCategory(entity)
            Category(id = entity.id, name = entity.name, sortOrder = entity.sortOrder, isActive = entity.isActive)
        }
    }

    override suspend fun renameCategory(categoryId: String, name: String): Result<Unit> {
        val cleanName = name.trim()
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Nama kategori wajib diisi"))
        }
        return runCatching {
            catalogDao.updateCategoryName(categoryId, cleanName)
        }
    }

    override suspend fun deleteCategory(categoryId: String, fallbackCategoryId: String?): Result<Unit> {
        return runCatching {
            database.withTransaction {
                if (catalogDao.countCategories() <= 1) {
                    throw IllegalStateException("Minimal harus tersisa 1 kategori menu")
                }
                val productCount = catalogDao.countProductsInCategory(categoryId)
                if (productCount > 0) {
                    val targetId = fallbackCategoryId?.takeIf { it.isNotBlank() && it != categoryId }
                        ?: catalogDao.getOtherCategory(categoryId)?.id
                        ?: throw IllegalStateException("Tidak ditemukan kategori tujuan untuk memindahkan menu")
                    catalogDao.reassignProductsCategory(categoryId, targetId)
                }
                catalogDao.deleteCategoryById(categoryId)
            }
        }
    }

    override suspend fun saveModifierGroup(request: SaveModifierGroupRequest): Result<ModifierGroup> {
        val cleanName = request.name.trim()
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Nama grup opsi/topping wajib diisi"))
        }
        val cleanOptions = request.options.filter { it.name.trim().isNotBlank() }
        if (cleanOptions.isEmpty()) {
            return Result.failure(IllegalArgumentException("Minimal tambahkan 1 pilihan opsi/topping"))
        }

        return runCatching {
            database.withTransaction {
                val groupId = request.id ?: "mod-${UUID.randomUUID().toString().take(8)}"
                val groupEntity = ModifierGroupEntity(
                    id = groupId,
                    name = cleanName,
                    isRequired = request.isRequired,
                    minSelect = if (request.isRequired) 1 else 0,
                    maxSelect = if (request.isRequired) 1 else 0
                )
                catalogDao.upsertModifierGroup(groupEntity)
                catalogDao.deleteModifierOptionsForGroup(groupId)

                val optionEntities = cleanOptions.map { opt ->
                    ModifierOptionEntity(
                        id = opt.id?.takeIf { it.isNotBlank() } ?: "opt-${UUID.randomUUID().toString().take(8)}",
                        groupId = groupId,
                        name = opt.name.trim(),
                        priceDelta = opt.priceDelta.coerceAtLeast(0L),
                        cogs = opt.cogs.coerceAtLeast(0L),
                        isAvailable = true
                    )
                }
                catalogDao.upsertModifierOptions(optionEntities)

                ModifierGroup(
                    id = groupEntity.id,
                    name = groupEntity.name,
                    isRequired = groupEntity.isRequired,
                    minSelect = groupEntity.minSelect,
                    maxSelect = groupEntity.maxSelect,
                    options = optionEntities.map { opt ->
                        ModifierOption(
                            id = opt.id,
                            groupId = opt.groupId,
                            name = opt.name,
                            priceDelta = opt.priceDelta,
                            cogs = opt.cogs,
                            isAvailable = opt.isAvailable
                        )
                    }
                )
            }
        }
    }

    override suspend fun deleteModifierGroup(groupId: String): Result<Unit> {
        return runCatching {
            catalogDao.deleteModifierGroupById(groupId)
        }
    }

    override suspend fun saveProduct(request: SaveProductRequest): Result<Unit> {
        val cleanName = request.name.trim()
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Nama produk wajib diisi"))
        }
        if (request.price < 0L || request.cogs < 0L) {
            return Result.failure(IllegalArgumentException("Harga dan HPP tidak boleh negatif"))
        }

        return runCatching {
            database.withTransaction {
                val productId = request.id ?: "prd-${UUID.randomUUID().toString().take(8)}"
                val existing = request.id?.let { catalogDao.getProductById(it) }
                val cleanSku = request.sku.trim().ifBlank {
                    "SKU-${productId.takeLast(4).uppercase()}"
                }

                val productEntity = ProductEntity(
                    id = productId,
                    categoryId = request.categoryId,
                    sku = cleanSku,
                    name = cleanName,
                    description = request.description.trim(),
                    unit = request.unit.trim().ifBlank { "porsi" },
                    trackStock = request.trackStock,
                    isActive = request.isActive,
                    sortOrder = existing?.sortOrder ?: 100
                )
                catalogDao.upsertProduct(productEntity)

                val existingVariants = catalogDao.getVariantsForProduct(productId)
                val defaultVariant = existingVariants.firstOrNull { it.isDefault } ?: existingVariants.firstOrNull()
                if (defaultVariant == null) {
                    catalogDao.upsertVariant(
                        ProductVariantEntity(
                            id = "var-${UUID.randomUUID().toString().take(8)}",
                            productId = productId,
                            name = "Standard",
                            sku = "$cleanSku-S",
                            price = request.price,
                            cogs = request.cogs,
                            stock = request.stock.coerceAtLeast(0),
                            isDefault = true
                        )
                    )
                } else {
                    catalogDao.upsertVariant(
                        defaultVariant.copy(
                            price = request.price,
                            cogs = request.cogs,
                            stock = request.stock.coerceAtLeast(0)
                        )
                    )
                }

                catalogDao.deleteProductModifierCrossRefs(productId)
                if (request.modifierGroupIds.isNotEmpty()) {
                    catalogDao.upsertProductModifierCrossRefs(
                        request.modifierGroupIds.distinct().map { groupId ->
                            ProductModifierGroupCrossRef(productId = productId, modifierGroupId = groupId)
                        }
                    )
                }
            }
        }
    }

    override suspend fun toggleProductActive(productId: String, isActive: Boolean) {
        catalogDao.updateProductActive(productId, isActive)
    }

    override suspend fun updateVariantStock(variantId: String, stock: Int) {
        catalogDao.updateVariantStock(variantId, stock.coerceAtLeast(0))
    }

    override suspend fun deleteProduct(productId: String) {
        catalogDao.deleteProductById(productId)
    }

    override suspend fun updateStoreSettings(settings: StoreSettings) {
        settingsDao.upsertSettings(
            StoreSettingsEntity(
                id = 1,
                storeName = settings.storeName.trim().ifBlank { "Restoran Nusantara" },
                storeAddress = settings.storeAddress.trim(),
                storePhone = settings.storePhone.trim(),
                cashierName = settings.cashierName.trim().ifBlank { "Kasir Utama" },
                taxRatePercent = settings.taxRatePercent.coerceIn(0, 100),
                receiptFooter = settings.receiptFooter.trim(),
                printerName = settings.printerName.trim(),
                printerAddress = settings.printerAddress.trim(),
                printerPaperWidthMm = if (settings.printerPaperWidthMm == 80) 80 else 58
            )
        )
    }

    override suspend fun resetSampleCatalog() {
        SeedDataInitializer.resetSampleCatalog(database)
    }

    private fun ProductWithDetails.toDomain(): Product {
        return Product(
            id = product.id,
            categoryId = product.categoryId,
            categoryName = category?.name ?: "Lainnya",
            sku = product.sku,
            name = product.name,
            description = product.description,
            unit = product.unit,
            trackStock = product.trackStock,
            isActive = product.isActive,
            variants = variants.map { v ->
                ProductVariant(
                    id = v.id,
                    productId = v.productId,
                    name = v.name,
                    sku = v.sku,
                    price = v.price,
                    cogs = v.cogs,
                    stock = v.stock,
                    isDefault = v.isDefault
                )
            },
            modifierGroups = modifierGroups.map { it.toDomain() }
        )
    }

    private fun ModifierGroupWithOptions.toDomain(): ModifierGroup {
        return ModifierGroup(
            id = group.id,
            name = group.name,
            isRequired = group.isRequired,
            minSelect = group.minSelect,
            maxSelect = group.maxSelect,
            options = options.map { opt ->
                ModifierOption(
                    id = opt.id,
                    groupId = opt.groupId,
                    name = opt.name,
                    priceDelta = opt.priceDelta,
                    cogs = opt.cogs,
                    isAvailable = opt.isAvailable
                )
            }
        )
    }

    private fun OrderWithItems.toDomain(): Order {
        return Order(
            id = order.id,
            invoiceNumber = order.invoiceNumber,
            createdAtMillis = order.createdAtMillis,
            orderType = runCatching { OrderType.valueOf(order.orderType) }.getOrDefault(OrderType.DINE_IN),
            tableNumber = order.tableNumber,
            customerName = order.customerName,
            cashierName = order.cashierName,
            subtotal = order.subtotal,
            discountAmount = order.discountAmount,
            taxRatePercent = order.taxRatePercent,
            taxAmount = order.taxAmount,
            totalAmount = order.totalAmount,
            totalCogs = order.totalCogs,
            paymentMethod = runCatching { PaymentMethod.valueOf(order.paymentMethod) }.getOrDefault(PaymentMethod.CASH),
            paidAmount = order.paidAmount,
            changeAmount = order.changeAmount,
            paymentReference = order.paymentReference,
            notes = order.notes,
            items = items.map { itemWithMods ->
                OrderItem(
                    id = itemWithMods.item.id,
                    orderId = itemWithMods.item.orderId,
                    productId = itemWithMods.item.productId,
                    productName = itemWithMods.item.productName,
                    variantId = itemWithMods.item.variantId,
                    variantName = itemWithMods.item.variantName,
                    unitPrice = itemWithMods.item.unitPrice,
                    unitCogs = itemWithMods.item.unitCogs,
                    quantity = itemWithMods.item.quantity,
                    note = itemWithMods.item.note,
                    lineSubtotal = itemWithMods.item.lineSubtotal,
                    lineCogs = itemWithMods.item.lineCogs,
                    modifiers = itemWithMods.modifiers.map { mod ->
                        OrderItemModifier(
                            id = mod.id,
                            orderItemId = mod.orderItemId,
                            modifierGroupName = mod.modifierGroupName,
                            modifierOptionName = mod.modifierOptionName,
                            priceDelta = mod.priceDelta,
                            cogs = mod.cogs,
                            quantity = mod.quantity
                        )
                    }
                )
            }
        )
    }

    private fun StoreSettingsEntity.toDomain(): StoreSettings {
        return StoreSettings(
            id = id,
            storeName = storeName,
            storeAddress = storeAddress,
            storePhone = storePhone,
            cashierName = cashierName,
            taxRatePercent = taxRatePercent,
            receiptFooter = receiptFooter,
            printerName = printerName,
            printerAddress = printerAddress,
            printerPaperWidthMm = printerPaperWidthMm
        )
    }
}
