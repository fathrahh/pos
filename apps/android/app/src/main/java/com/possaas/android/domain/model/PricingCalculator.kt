package com.possaas.android.domain.model

import java.text.NumberFormat
import java.util.Locale

object PricingCalculator {

    private val idLocale = Locale.forLanguageTag("id-ID")

    fun calculateTotals(
        items: List<CartItem>,
        discountAmount: Long,
        taxRatePercent: Int
    ): OrderTotals {
        val subtotal = items.sumOf { it.lineTotal }
        val totalCogs = items.sumOf { it.lineCogs }
        val safeDiscount = discountAmount.coerceIn(0L, subtotal)
        val taxableBase = (subtotal - safeDiscount).coerceAtLeast(0L)
        val clampedTaxRate = taxRatePercent.coerceIn(0, 100)
        val taxAmount = if (clampedTaxRate > 0) {
            (taxableBase * clampedTaxRate + 50L) / 100L
        } else {
            0L
        }
        val grandTotal = taxableBase + taxAmount
        val itemCount = items.sumOf { it.quantity }

        return OrderTotals(
            itemCount = itemCount,
            subtotal = subtotal,
            discountAmount = safeDiscount,
            taxRatePercent = clampedTaxRate,
            taxAmount = taxAmount,
            grandTotal = grandTotal,
            totalCogs = totalCogs
        )
    }

    fun calculatePercentageDiscount(subtotal: Long, percent: Int): Long {
        if (subtotal <= 0L) return 0L
        val clamped = percent.coerceIn(0, 100)
        return (subtotal * clamped + 50L) / 100L
    }

    fun calculateCashChange(totalAmount: Long, paidAmount: Long): Long {
        return paidAmount - totalAmount
    }

    fun buildCartKey(
        productId: String,
        variantId: String,
        modifiers: List<SelectedModifier>,
        note: String
    ): String {
        val modKey = modifiers
            .filter { it.quantity > 0 }
            .sortedBy { it.optionId }
            .joinToString(",") { "${it.optionId}:${it.quantity}" }
        return "$productId|$variantId|$modKey|${note.trim()}"
    }

    fun validateModifierSelections(
        groups: List<ModifierGroup>,
        selectedByGroup: Map<String, Set<String>>
    ): List<String> {
        return validateModifierQuantities(
            groups = groups,
            quantitiesByGroup = selectedByGroup.mapValues { (_, ids) -> ids.associateWith { 1 } }
        )
    }

    fun validateModifierQuantities(
        groups: List<ModifierGroup>,
        quantitiesByGroup: Map<String, Map<String, Int>>
    ): List<String> {
        val errors = mutableListOf<String>()
        for (group in groups) {
            val totalUnits = quantitiesByGroup[group.id]?.values?.sum() ?: 0
            val minRequired = if (group.isRequired) maxOf(1, group.minSelect) else group.minSelect
            if (totalUnits < minRequired) {
                errors.add("${group.name}: pilih minimal $minRequired")
            }
            if (group.maxSelect > 0 && totalUnits > group.maxSelect) {
                errors.add("${group.name}: maksimal ${group.maxSelect} pilihan")
            }
        }
        return errors
    }

    fun suggestCashAmounts(totalAmount: Long): List<Long> {
        if (totalAmount <= 0L) return emptyList()
        val suggestions = linkedSetOf(totalAmount)
        val roundUp5k = ((totalAmount + 4_999L) / 5_000L) * 5_000L
        val roundUp10k = ((totalAmount + 9_999L) / 10_000L) * 10_000L
        val roundUp50k = ((totalAmount + 49_999L) / 50_000L) * 50_000L
        val roundUp100k = ((totalAmount + 99_999L) / 100_000L) * 100_000L
        listOf(roundUp5k, roundUp10k, roundUp50k, roundUp100k, 50_000L, 100_000L, 150_000L, 200_000L)
            .filter { it >= totalAmount }
            .sorted()
            .forEach { suggestions.add(it) }
        return suggestions.take(5)
    }

    fun formatRupiah(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(idLocale)
        return if (amount < 0L) {
            "-Rp ${formatter.format(-amount)}"
        } else {
            "Rp ${formatter.format(amount)}"
        }
    }
}
