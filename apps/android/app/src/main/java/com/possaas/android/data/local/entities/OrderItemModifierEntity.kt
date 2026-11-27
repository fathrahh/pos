package com.possaas.android.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "order_item_modifiers",
    foreignKeys = [
        ForeignKey(
            entity = OrderItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["order_item_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["order_item_id"])]
)
data class OrderItemModifierEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "order_item_id")
    val orderItemId: String,
    @ColumnInfo(name = "modifier_group_name")
    val modifierGroupName: String,
    @ColumnInfo(name = "modifier_option_name")
    val modifierOptionName: String,
    @ColumnInfo(name = "price_delta")
    val priceDelta: Long,
    val cogs: Long,
    @ColumnInfo(defaultValue = "1")
    val quantity: Int = 1
)
