package com.possaas.android.domain.receipt

import com.possaas.android.domain.model.Order
import com.possaas.android.domain.model.OrderType
import com.possaas.android.domain.model.PaymentMethod
import com.possaas.android.domain.model.PricingCalculator
import com.possaas.android.domain.model.StoreSettings
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object ReceiptFormatter {

    private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    private val invoiceDateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd", Locale.US)

    fun formatInvoiceNumber(epochMillis: Long, sequenceNumber: Int, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val dateStr = Instant.ofEpochMilli(epochMillis).atZone(zoneId).format(invoiceDateFormatter)
        val seqStr = sequenceNumber.coerceAtLeast(1).toString().padStart(4, '0')
        return "INV-$dateStr-$seqStr"
    }

    fun formatDateTime(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(epochMillis).atZone(zoneId).format(dateTimeFormatter)
    }

    fun formatPlainText(
        order: Order,
        settings: StoreSettings,
        lineWidth: Int = 38,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        val sb = StringBuilder()
        val divider = "-".repeat(lineWidth)
        val doubleDivider = "=".repeat(lineWidth)

        sb.appendLine(centerText(settings.storeName.ifBlank { "POS Kasir" }, lineWidth))
        if (settings.storeAddress.isNotBlank()) {
            wrapText(settings.storeAddress, lineWidth).forEach { sb.appendLine(centerText(it, lineWidth)) }
        }
        if (settings.storePhone.isNotBlank()) {
            sb.appendLine(centerText("Telp: ${settings.storePhone}", lineWidth))
        }
        sb.appendLine(doubleDivider)

        sb.appendLine(formatRow("No. Struk", order.invoiceNumber, lineWidth))
        sb.appendLine(formatRow("Tanggal", formatDateTime(order.createdAtMillis, zoneId), lineWidth))
        sb.appendLine(formatRow("Kasir", order.cashierName.ifBlank { "-" }, lineWidth))
        val orderDetail = buildString {
            append(order.orderType.label)
            if (order.orderType == OrderType.DINE_IN && order.tableNumber.isNotBlank()) {
                append(" (${order.tableNumber})")
            } else if (order.customerName.isNotBlank()) {
                append(" (${order.customerName})")
            }
        }
        sb.appendLine(formatRow("Tipe", orderDetail, lineWidth))
        if (order.orderType == OrderType.DINE_IN && order.customerName.isNotBlank()) {
            sb.appendLine(formatRow("Pelanggan", order.customerName, lineWidth))
        }
        sb.appendLine(divider)

        for (item in order.items) {
            val title = if (item.variantName.isNotBlank() && item.variantName != "Standard") {
                "${item.productName} (${item.variantName})"
            } else {
                item.productName
            }
            sb.appendLine(title)
            val qtyPrice = "${item.quantity} x ${PricingCalculator.formatRupiah(item.unitPrice)}"
            val lineBaseTotal = PricingCalculator.formatRupiah(item.unitPrice * item.quantity)
            sb.appendLine(formatRow("  $qtyPrice", lineBaseTotal, lineWidth))

            for (mod in item.modifiers) {
                val qtyPrefix = if (mod.quantity > 1) "${mod.quantity}x " else ""
                val modLabel = "  + $qtyPrefix${mod.modifierOptionName}"
                val modPrice = if (mod.priceDelta > 0L) {
                    PricingCalculator.formatRupiah(mod.totalPriceDelta * item.quantity)
                } else {
                    "Rp 0"
                }
                sb.appendLine(formatRow(modLabel, modPrice, lineWidth))
            }

            if (item.note.isNotBlank()) {
                sb.appendLine("  Catatan: ${item.note}")
            }
        }

        sb.appendLine(divider)
        sb.appendLine(formatRow("Subtotal", PricingCalculator.formatRupiah(order.subtotal), lineWidth))
        if (order.discountAmount > 0L) {
            sb.appendLine(formatRow("Diskon", "-${PricingCalculator.formatRupiah(order.discountAmount)}", lineWidth))
        }
        if (order.taxAmount > 0L) {
            sb.appendLine(formatRow("Pajak (${order.taxRatePercent}%)", PricingCalculator.formatRupiah(order.taxAmount), lineWidth))
        }
        sb.appendLine(doubleDivider)
        sb.appendLine(formatRow("TOTAL", PricingCalculator.formatRupiah(order.totalAmount), lineWidth))
        sb.appendLine(divider)

        sb.appendLine(formatRow("Pembayaran", order.paymentMethod.label, lineWidth))
        sb.appendLine(formatRow("Bayar", PricingCalculator.formatRupiah(order.paidAmount), lineWidth))
        if (order.paymentMethod == PaymentMethod.CASH) {
            sb.appendLine(formatRow("Kembali", PricingCalculator.formatRupiah(order.changeAmount), lineWidth))
        }
        if (order.paymentReference.isNotBlank()) {
            sb.appendLine(formatRow("Ref", order.paymentReference, lineWidth))
        }
        if (order.notes.isNotBlank()) {
            sb.appendLine("Catatan Order: ${order.notes}")
        }

        sb.appendLine(divider)
        settings.receiptFooter
            .lines()
            .filter { it.isNotBlank() }
            .forEach { line ->
                wrapText(line.trim(), lineWidth).forEach { wrapped ->
                    sb.appendLine(centerText(wrapped, lineWidth))
                }
            }
        return sb.toString()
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

    private fun centerText(text: String, width: Int): String {
        val trimmed = text.trim()
        if (trimmed.length >= width) return trimmed.take(width)
        val leftPad = (width - trimmed.length) / 2
        return " ".repeat(leftPad) + trimmed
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
