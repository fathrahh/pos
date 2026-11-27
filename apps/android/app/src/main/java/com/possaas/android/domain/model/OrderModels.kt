package com.possaas.android.domain.model

enum class OrderType(val label: String) {
    DINE_IN("Dine In"),
    TAKE_AWAY("Take Away"),
    DELIVERY("Delivery")
}

enum class PaymentMethod(val label: String) {
    CASH("Tunai"),
    QRIS("QRIS"),
    TRANSFER("Transfer / EDC")
}

data class SelectedModifier(
    val groupId: String,
    val groupName: String,
    val optionId: String,
    val optionName: String,
    val priceDelta: Long,
    val cogs: Long,
    val quantity: Int = 1
) {
    val totalPriceDelta: Long
        get() = priceDelta * quantity

    val totalCogs: Long
        get() = cogs * quantity
}

data class CartItem(
    val cartKey: String,
    val productId: String,
    val productName: String,
    val variantId: String,
    val variantName: String,
    val unitPrice: Long,
    val unitCogs: Long,
    val selectedModifiers: List<SelectedModifier>,
    val quantity: Int,
    val note: String = "",
    val trackStock: Boolean = true,
    val availableStock: Int = Int.MAX_VALUE
) {
    val modifierPricePerUnit: Long
        get() = selectedModifiers.sumOf { it.totalPriceDelta }

    val modifierCogsPerUnit: Long
        get() = selectedModifiers.sumOf { it.totalCogs }

    val effectiveUnitPrice: Long
        get() = unitPrice + modifierPricePerUnit

    val effectiveUnitCogs: Long
        get() = unitCogs + modifierCogsPerUnit

    val lineTotal: Long
        get() = effectiveUnitPrice * quantity

    val lineCogs: Long
        get() = effectiveUnitCogs * quantity
}

data class OrderTotals(
    val itemCount: Int,
    val subtotal: Long,
    val discountAmount: Long,
    val taxRatePercent: Int,
    val taxAmount: Long,
    val grandTotal: Long,
    val totalCogs: Long
) {
    val grossProfit: Long
        get() = (subtotal - discountAmount) - totalCogs
}

data class OrderItemModifier(
    val id: String,
    val orderItemId: String,
    val modifierGroupName: String,
    val modifierOptionName: String,
    val priceDelta: Long,
    val cogs: Long,
    val quantity: Int = 1
) {
    val totalPriceDelta: Long
        get() = priceDelta * quantity
}

data class OrderItem(
    val id: String,
    val orderId: String,
    val productId: String,
    val productName: String,
    val variantId: String,
    val variantName: String,
    val unitPrice: Long,
    val unitCogs: Long,
    val quantity: Int,
    val note: String,
    val lineSubtotal: Long,
    val lineCogs: Long,
    val modifiers: List<OrderItemModifier>
)

data class Order(
    val id: String,
    val invoiceNumber: String,
    val createdAtMillis: Long,
    val orderType: OrderType,
    val tableNumber: String,
    val customerName: String,
    val cashierName: String,
    val subtotal: Long,
    val discountAmount: Long,
    val taxRatePercent: Int,
    val taxAmount: Long,
    val totalAmount: Long,
    val totalCogs: Long,
    val paymentMethod: PaymentMethod,
    val paidAmount: Long,
    val changeAmount: Long,
    val paymentReference: String,
    val notes: String,
    val items: List<OrderItem>
)

data class StoreSettings(
    val id: Int = 1,
    val storeName: String = "Restoran Nusantara",
    val storeAddress: String = "Jl. Kemang Raya No. 14, Jakarta Selatan",
    val storePhone: String = "0812-3456-7890",
    val cashierName: String = "Kasir Utama",
    val taxRatePercent: Int = 0,
    val receiptFooter: String = "Terima kasih atas kunjungan Anda!\nSimpan struk ini sebagai bukti pembayaran.",
    val printerName: String = "",
    val printerAddress: String = "",
    val printerPaperWidthMm: Int = 58
) {
    val hasConfiguredPrinter: Boolean
        get() = printerAddress.isNotBlank()
}
