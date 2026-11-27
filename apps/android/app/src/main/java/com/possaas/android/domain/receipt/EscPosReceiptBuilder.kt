package com.possaas.android.domain.receipt

import com.possaas.android.domain.model.Order
import com.possaas.android.domain.model.OrderType
import com.possaas.android.domain.model.PaymentMethod
import com.possaas.android.domain.model.PricingCalculator
import com.possaas.android.domain.model.StoreSettings
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.time.ZoneId

object EscPosReceiptBuilder {

    private val ESC_INIT = byteArrayOf(0x1B, 0x40)
    private val ALIGN_LEFT = byteArrayOf(0x1B, 0x61, 0x00)
    private val ALIGN_CENTER = byteArrayOf(0x1B, 0x61, 0x01)
    private val BOLD_OFF = byteArrayOf(0x1B, 0x45, 0x00)
    private val BOLD_ON = byteArrayOf(0x1B, 0x45, 0x01)
    private val SIZE_NORMAL = byteArrayOf(0x1D, 0x21, 0x00)
    private val SIZE_DOUBLE_HEIGHT = byteArrayOf(0x1D, 0x21, 0x01)
    private val FEED_AND_CUT = byteArrayOf(0x0A, 0x0A, 0x0A, 0x1D, 0x56, 0x42, 0x00)

    fun columnsForPaperWidth(paperWidthMm: Int): Int = if (paperWidthMm == 80) 48 else 32

    fun buildReceiptBytes(
        order: Order,
        settings: StoreSettings,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): ByteArray {
        val width = columnsForPaperWidth(settings.printerPaperWidthMm)
        val divider = "-".repeat(width)
        val doubleDivider = "=".repeat(width)
        val out = ByteArrayOutputStream()
        out.write(ESC_INIT)
        out.write(ALIGN_CENTER)
        out.write(BOLD_ON)
        out.write(SIZE_DOUBLE_HEIGHT)
        out.writeLine(settings.storeName.ifBlank { "POS Kasir" })
        out.write(SIZE_NORMAL)
        out.write(BOLD_OFF)

        if (settings.storeAddress.isNotBlank()) {
            wrapText(settings.storeAddress, width).forEach { out.writeLine(it) }
        }
        if (settings.storePhone.isNotBlank()) {
            out.writeLine("Telp: ${settings.storePhone}")
        }

        out.write(ALIGN_LEFT)
        out.writeLine(doubleDivider)
        out.writeLine(formatRow("No", order.invoiceNumber, width))
        out.writeLine(formatRow("Waktu", ReceiptFormatter.formatDateTime(order.createdAtMillis, zoneId), width))
        out.writeLine(formatRow("Kasir", order.cashierName.ifBlank { "-" }, width))
        val orderDetail = buildString {
            append(order.orderType.label)
            if (order.orderType == OrderType.DINE_IN && order.tableNumber.isNotBlank()) {
                append(" (${order.tableNumber})")
            } else if (order.customerName.isNotBlank()) {
                append(" (${order.customerName})")
            }
        }
        out.writeLine(formatRow("Tipe", orderDetail, width))
        if (order.orderType == OrderType.DINE_IN && order.customerName.isNotBlank()) {
            out.writeLine(formatRow("Pelanggan", order.customerName, width))
        }
        out.writeLine(divider)

        for (item in order.items) {
            val title = if (item.variantName.isNotBlank() && item.variantName != "Standard") {
                "${item.productName} (${item.variantName})"
            } else {
                item.productName
            }
            out.write(BOLD_ON)
            wrapText(title, width).forEach { out.writeLine(it) }
            out.write(BOLD_OFF)

            val qtyPrice = "${item.quantity}x ${PricingCalculator.formatRupiah(item.unitPrice)}"
            val lineBaseTotal = PricingCalculator.formatRupiah(item.unitPrice * item.quantity)
            out.writeLine(formatRow(" $qtyPrice", lineBaseTotal, width))

            for (mod in item.modifiers) {
                val qtyPrefix = if (mod.quantity > 1) "${mod.quantity}x " else ""
                val modLabel = " + $qtyPrefix${mod.modifierOptionName}"
                val modPrice = if (mod.priceDelta > 0L) {
                    PricingCalculator.formatRupiah(mod.totalPriceDelta * item.quantity)
                } else {
                    ""
                }
                if (modPrice.isNotEmpty()) {
                    out.writeLine(formatRow(modLabel, modPrice, width))
                } else {
                    out.writeLine(modLabel)
                }
            }

            if (item.note.isNotBlank()) {
                wrapText("Catatan: ${item.note}", width - 1).forEach { out.writeLine(" $it") }
            }
        }

        out.writeLine(divider)
        out.writeLine(formatRow("Subtotal", PricingCalculator.formatRupiah(order.subtotal), width))
        if (order.discountAmount > 0L) {
            out.writeLine(formatRow("Diskon", "-${PricingCalculator.formatRupiah(order.discountAmount)}", width))
        }
        if (order.taxAmount > 0L) {
            out.writeLine(formatRow("Pajak (${order.taxRatePercent}%)", PricingCalculator.formatRupiah(order.taxAmount), width))
        }
        out.writeLine(doubleDivider)

        out.write(BOLD_ON)
        out.write(SIZE_DOUBLE_HEIGHT)
        out.writeLine(formatRow("TOTAL", PricingCalculator.formatRupiah(order.totalAmount), width))
        out.write(SIZE_NORMAL)
        out.write(BOLD_OFF)

        out.writeLine(divider)
        out.writeLine(formatRow("Bayar (${order.paymentMethod.label})", PricingCalculator.formatRupiah(order.paidAmount), width))
        if (order.paymentMethod == PaymentMethod.CASH) {
            out.writeLine(formatRow("Kembali", PricingCalculator.formatRupiah(order.changeAmount), width))
        }
        if (order.paymentReference.isNotBlank()) {
            out.writeLine(formatRow("Ref", order.paymentReference, width))
        }

        if (settings.receiptFooter.isNotBlank()) {
            out.writeLine(divider)
            out.write(ALIGN_CENTER)
            settings.receiptFooter.lines()
                .filter { it.isNotBlank() }
                .forEach { line ->
                    wrapText(line.trim(), width).forEach { out.writeLine(it) }
                }
        }

        out.write(FEED_AND_CUT)
        return out.toByteArray()
    }

    fun buildTestPageBytes(settings: StoreSettings): ByteArray {
        val width = columnsForPaperWidth(settings.printerPaperWidthMm)
        val divider = "-".repeat(width)
        val out = ByteArrayOutputStream()

        out.write(ESC_INIT)
        out.write(ALIGN_CENTER)
        out.write(BOLD_ON)
        out.write(SIZE_DOUBLE_HEIGHT)
        out.writeLine(settings.storeName.ifBlank { "Kasir POS" })
        out.write(SIZE_NORMAL)
        out.write(BOLD_OFF)
        out.writeLine("TES KONEKSI PRINTER BLUETOOTH")
        out.write(ALIGN_LEFT)
        out.writeLine(divider)
        out.writeLine(formatRow("Printer", settings.printerName.ifBlank { "-" }, width))
        out.writeLine(formatRow("Ukuran", "${settings.printerPaperWidthMm} mm ($width kolom)", width))
        out.writeLine(formatRow("Status", "TERHUBUNG OK", width))
        out.writeLine(divider)
        out.write(ALIGN_CENTER)
        out.writeLine("Siap mencetak struk restoran")
        out.write(FEED_AND_CUT)
        return out.toByteArray()
    }

    private fun ByteArrayOutputStream.writeLine(text: String) {
        val ascii = sanitizeForThermalPrinter(text)
        write(ascii.toByteArray(StandardCharsets.ISO_8859_1))
        write(0x0A)
    }

    private fun sanitizeForThermalPrinter(input: String): String {
        return input
            .replace('\u2014', '-')
            .replace('\u2013', '-')
            .replace('\u2022', '*')
            .replace('\u2018', '\'')
            .replace('\u2019', '\'')
            .replace('\u201C', '"')
            .replace('\u201D', '"')
            .map { ch -> if (ch.code in 32..126) ch else ' ' }
            .joinToString("")
    }

    private fun formatRow(left: String, right: String, width: Int): String {
        val cleanLeft = left.trimEnd()
        val cleanRight = right.trim()
        val spaces = width - cleanLeft.length - cleanRight.length
        return if (spaces >= 1) {
            cleanLeft + " ".repeat(spaces) + cleanRight
        } else {
            val maxLeft = (width - cleanRight.length - 1).coerceAtLeast(4)
            val truncatedLeft = if (cleanLeft.length > maxLeft) {
                cleanLeft.take(maxLeft - 1) + "."
            } else {
                cleanLeft
            }
            val remainingSpaces = (width - truncatedLeft.length - cleanRight.length).coerceAtLeast(1)
            truncatedLeft + " ".repeat(remainingSpaces) + cleanRight
        }
    }

    private fun wrapText(text: String, width: Int): List<String> {
        if (text.length <= width) return listOf(text)
        val result = mutableListOf<String>()
        var current = StringBuilder()
        for (word in text.split(" ")) {
            if (current.isEmpty()) {
                current.append(word)
            } else if (current.length + 1 + word.length <= width) {
                current.append(" ").append(word)
            } else {
                result.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) result.add(current.toString())
        return result
    }
}
