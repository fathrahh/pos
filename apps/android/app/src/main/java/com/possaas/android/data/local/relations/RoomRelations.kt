package com.possaas.android.data.local.relations

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.possaas.android.data.local.entities.CategoryEntity
import com.possaas.android.data.local.entities.ModifierGroupEntity
import com.possaas.android.data.local.entities.ModifierOptionEntity
import com.possaas.android.data.local.entities.OrderEntity
import com.possaas.android.data.local.entities.OrderItemEntity
import com.possaas.android.data.local.entities.OrderItemModifierEntity
import com.possaas.android.data.local.entities.ProductEntity
import com.possaas.android.data.local.entities.ProductModifierGroupCrossRef
import com.possaas.android.data.local.entities.ProductVariantEntity

data class ModifierGroupWithOptions(
    @Embedded val group: ModifierGroupEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "group_id"
    )
    val options: List<ModifierOptionEntity>
)

data class ProductWithDetails(
    @Embedded val product: ProductEntity,
    @Relation(
        parentColumn = "category_id",
        entityColumn = "id"
    )
    val category: CategoryEntity?,
    @Relation(
        parentColumn = "id",
        entityColumn = "product_id"
    )
    val variants: List<ProductVariantEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        entity = ModifierGroupEntity::class,
        associateBy = Junction(
            value = ProductModifierGroupCrossRef::class,
            parentColumn = "product_id",
            entityColumn = "modifier_group_id"
        )
    )
    val modifierGroups: List<ModifierGroupWithOptions>
)

data class OrderItemWithModifiers(
    @Embedded val item: OrderItemEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "order_item_id"
    )
    val modifiers: List<OrderItemModifierEntity>
)

data class OrderWithItems(
    @Embedded val order: OrderEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "order_id",
        entity = OrderItemEntity::class
    )
    val items: List<OrderItemWithModifiers>
)
