package com.possaas.android.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["order_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["order_id"])]
)
data class OrderItemEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "order_id")
    val orderId: String,
    @ColumnInfo(name = "product_id")
    val productId: String,
    @ColumnInfo(name = "product_name")
    val productName: String,
    @ColumnInfo(name = "variant_id")
    val variantId: String,
    @ColumnInfo(name = "variant_name")
    val variantName: String,
    @ColumnInfo(name = "unit_price")
    val unitPrice: Long,
    @ColumnInfo(name = "unit_cogs")
    val unitCogs: Long,
    val quantity: Int,
    val note: String,
    @ColumnInfo(name = "line_subtotal")
    val lineSubtotal: Long,
    @ColumnInfo(name = "line_cogs")
    val lineCogs: Long
)
