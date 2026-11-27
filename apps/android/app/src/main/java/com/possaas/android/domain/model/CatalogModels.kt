package com.possaas.android.domain.model

data class Category(
    val id: String,
    val name: String,
    val sortOrder: Int,
    val isActive: Boolean = true
)

data class ProductVariant(
    val id: String,
    val productId: String,
    val name: String,
    val sku: String,
    val price: Long,
    val cogs: Long,
    val stock: Int,
    val isDefault: Boolean = false
)

data class ModifierOption(
    val id: String,
    val groupId: String,
    val name: String,
    val priceDelta: Long,
    val cogs: Long,
    val isAvailable: Boolean = true
)

data class ModifierGroup(
    val id: String,
    val name: String,
    val isRequired: Boolean,
    val minSelect: Int,
    val maxSelect: Int,
    val options: List<ModifierOption>
)

data class Product(
    val id: String,
    val categoryId: String,
    val categoryName: String,
    val sku: String,
    val name: String,
    val description: String = "",
    val unit: String = "porsi",
    val trackStock: Boolean = true,
    val isActive: Boolean = true,
    val variants: List<ProductVariant>,
    val modifierGroups: List<ModifierGroup> = emptyList()
) {
    val defaultVariant: ProductVariant
        get() = variants.firstOrNull { it.isDefault } ?: variants.first()

    val displayPrice: Long
        get() = variants.minOfOrNull { it.price } ?: 0L

    val totalStock: Int
        get() = variants.sumOf { it.stock }

    val hasMultipleVariants: Boolean
        get() = variants.size > 1

    val requiresCustomizationDialog: Boolean
        get() = hasMultipleVariants || modifierGroups.isNotEmpty()
}
