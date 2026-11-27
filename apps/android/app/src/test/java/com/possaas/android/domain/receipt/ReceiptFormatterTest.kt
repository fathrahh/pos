package com.possaas.android.domain.receipt

import com.possaas.android.domain.model.Order
import com.possaas.android.domain.model.OrderItem
import com.possaas.android.domain.model.OrderItemModifier
import com.possaas.android.domain.model.OrderType
import com.possaas.android.domain.model.PaymentMethod
import com.possaas.android.domain.model.StoreSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class ReceiptFormatterTest {

    @Test
    fun formatInvoiceNumber_formatsDateAndPaddedSequence() {
        val zone = ZoneId.of("Asia/Jakarta")
        // 2026-11-27 12:00:00 UTC = 2026-11-27 19:00:00 WIB
        val millis = 1795780800000L
        val invoice = ReceiptFormatter.formatInvoiceNumber(millis, 7, zone)
        assertEquals("INV-20261127-0007", invoice)
    }

    @Test
    fun formatPlainText_includesStoreOrderItemsModifiersAndTotals() {
        val zone = ZoneId.of("Asia/Jakarta")
        val order = Order(
            id = "ord-1",
            invoiceNumber = "INV-20261127-0001",
            createdAtMillis = 1795780800000L,
            orderType = OrderType.DINE_IN,
            tableNumber = "Meja 04",
            customerName = "Budi",
            cashierName = "Sari",
            subtotal = 68_000L,
            discountAmount = 5_000L,
            taxRatePercent = 10,
            taxAmount = 6_300L,
            totalAmount = 69_300L,
            totalCogs = 25_000L,
            paymentMethod = PaymentMethod.CASH,
            paidAmount = 100_000L,
            changeAmount = 30_700L,
            paymentReference = "",
            notes = "",
            items = listOf(
                OrderItem(
                    id = "oi-1",
                    orderId = "ord-1",
                    productId = "prd-1",
                    productName = "Nasi Goreng Kampung",
                    variantId = "var-1",
                    variantName = "Porsi Jumbo",
                    unitPrice = 36_000L,
                    unitCogs = 14_500L,
                    quantity = 1,
                    note = "Tidak pakai acar",
                    lineSubtotal = 41_000L,
                    lineCogs = 16_700L,
                    modifiers = listOf(
                        OrderItemModifier(
                            id = "oim-1",
                            orderItemId = "oi-1",
                            modifierGroupName = "Tambahan Lauk",
                            modifierOptionName = "Telur Mata Sapi",
                            priceDelta = 5_000L,
                            cogs = 2_200L
                        )
                    )
                )
            )
        )
        val settings = StoreSettings(
            storeName = "Warung Nusantara",
            storeAddress = "Jl. Kemang Raya No. 14",
            storePhone = "0812-3456-7890",
            cashierName = "Sari",
            taxRatePercent = 10,
            receiptFooter = "Terima kasih!"
        )

        val receipt = ReceiptFormatter.formatPlainText(order, settings, lineWidth = 38, zoneId = zone)

        assertTrue(receipt.contains("Warung Nusantara"))
        assertTrue(receipt.contains("INV-20261127-0001"))
        assertTrue(receipt.contains("Dine In (Meja 04)"))
        assertTrue(receipt.contains("Nasi Goreng Kampung (Porsi Jumbo)"))
        assertTrue(receipt.contains("+ Telur Mata Sapi"))
        assertTrue(receipt.contains("Catatan: Tidak pakai acar"))
        assertTrue(receipt.contains("TOTAL"))
        assertTrue(receipt.contains("69.300"))
        assertTrue(receipt.contains("Kembali"))
        assertTrue(receipt.contains("30.700"))
        assertTrue(receipt.contains("Terima kasih!"))
    }
}
