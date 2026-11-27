package com.possaas.android.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "product_modifier_groups",
    primaryKeys = ["product_id", "modifier_group_id"],
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ModifierGroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["modifier_group_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["product_id"]),
        Index(value = ["modifier_group_id"])
    ]
)
data class ProductModifierGroupCrossRef(
    @ColumnInfo(name = "product_id")
    val productId: String,
    @ColumnInfo(name = "modifier_group_id")
    val modifierGroupId: String
)
