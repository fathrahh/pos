package com.possaas.android.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PricingCalculatorTest {

    @Test
    fun calculateTotals_computesSubtotalDiscountTaxAndCogsWithIntegerPrecision() {
        val items = listOf(
            CartItem(
                cartKey = "k1",
                productId = "prd-1",
                productName = "Signature Aren Latte",
                variantId = "var-1",
                variantName = "Large (Ice)",
                unitPrice = 30_000L,
                unitCogs = 11_200L,
                selectedModifiers = listOf(
                    SelectedModifier(
                        groupId = "mod-topping",
                        groupName = "Topping Minuman",
                        optionId = "opt-boba",
                        optionName = "Boba Brown Sugar",
                        priceDelta = 5_000L,
                        cogs = 1_500L
                    )
                ),
                quantity = 2
            ),
            CartItem(
                cartKey = "k2",
                productId = "prd-2",
                productName = "Nasi Goreng Kampung",
                variantId = "var-2",
                variantName = "Regular",
                unitPrice = 28_000L,
                unitCogs = 11_500L,
                selectedModifiers = emptyList(),
                quantity = 1
            )
        )

        // (30_000 + 5_000) * 2 + 28_000 = 98_000 subtotal
        // cogs: (11_200 + 1_500) * 2 + 11_500 = 36_900
        // discount = 8_000 -> taxable base = 90_000
        // tax 10% = 9_000 -> grandTotal = 99_000
        val totals = PricingCalculator.calculateTotals(
            items = items,
            discountAmount = 8_000L,
            taxRatePercent = 10
        )

        assertEquals(3, totals.itemCount)
        assertEquals(98_000L, totals.subtotal)
        assertEquals(8_000L, totals.discountAmount)
        assertEquals(9_000L, totals.taxAmount)
        assertEquals(99_000L, totals.grandTotal)
        assertEquals(36_900L, totals.totalCogs)
        assertEquals(53_100L, totals.grossProfit)
    }

    @Test
    fun calculateTotals_clampsDiscountToSubtotal() {
        val items = listOf(
            CartItem(
                cartKey = "k1",
                productId = "prd-1",
                productName = "Es Teh",
                variantId = "var-1",
                variantName = "Standard",
                unitPrice = 10_000L,
                unitCogs = 2_000L,
                selectedModifiers = emptyList(),
                quantity = 1
            )
        )

        val totals = PricingCalculator.calculateTotals(
            items = items,
            discountAmount = 50_000L,
            taxRatePercent = 10
        )

        assertEquals(10_000L, totals.discountAmount)
        assertEquals(0L, totals.taxAmount)
        assertEquals(0L, totals.grandTotal)
    }

    @Test
    fun validateModifierSelections_enforcesRequiredAndMaxSelect() {
        val groups = listOf(
            ModifierGroup(
                id = "mod-sugar",
                name = "Level Gula",
                isRequired = true,
                minSelect = 1,
                maxSelect = 1,
                options = listOf(
                    ModifierOption("opt-1", "mod-sugar", "Normal", 0L, 0L)
                )
            ),
            ModifierGroup(
                id = "mod-topping",
                name = "Topping",
                isRequired = false,
                minSelect = 0,
                maxSelect = 2,
                options = listOf(
                    ModifierOption("opt-a", "mod-topping", "A", 1_000L, 500L),
                    ModifierOption("opt-b", "mod-topping", "B", 1_000L, 500L),
                    ModifierOption("opt-c", "mod-topping", "C", 1_000L, 500L)
                )
            )
        )

        val missingRequired = PricingCalculator.validateModifierSelections(
            groups = groups,
            selectedByGroup = mapOf("mod-topping" to setOf("opt-a"))
        )
        assertEquals(1, missingRequired.size)
        assertTrue(missingRequired.first().contains("Level Gula"))

        val exceedsMax = PricingCalculator.validateModifierSelections(
            groups = groups,
            selectedByGroup = mapOf(
                "mod-sugar" to setOf("opt-1"),
                "mod-topping" to setOf("opt-a", "opt-b", "opt-c")
            )
        )
        assertEquals(1, exceedsMax.size)
        assertTrue(exceedsMax.first().contains("maksimal 2"))

        val valid = PricingCalculator.validateModifierSelections(
            groups = groups,
            selectedByGroup = mapOf(
                "mod-sugar" to setOf("opt-1"),
                "mod-topping" to setOf("opt-a", "opt-b")
            )
        )
        assertTrue(valid.isEmpty())
    }

    @Test
    fun suggestCashAmounts_startsWithExactTotalAndAscendingDenominations() {
        val suggestions = PricingCalculator.suggestCashAmounts(43_000L)
        assertTrue(suggestions.isNotEmpty())
        assertEquals(43_000L, suggestions.first())
        assertTrue(suggestions.zipWithNext().all { (a, b) -> a < b })
        assertTrue(suggestions.all { it >= 43_000L })
    }

    @Test
    fun calculateCashChange_returnsPositiveOrNegativeDifference() {
        assertEquals(7_000L, PricingCalculator.calculateCashChange(43_000L, 50_000L))
        assertEquals(-3_000L, PricingCalculator.calculateCashChange(43_000L, 40_000L))
    }
}
