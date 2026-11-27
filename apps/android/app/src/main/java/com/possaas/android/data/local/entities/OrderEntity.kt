package com.possaas.android.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "orders",
    indices = [
        Index(value = ["invoice_number"], unique = true),
        Index(value = ["created_at_millis"])
    ]
)
data class OrderEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "invoice_number")
    val invoiceNumber: String,
    @ColumnInfo(name = "created_at_millis")
    val createdAtMillis: Long,
    @ColumnInfo(name = "order_type")
    val orderType: String,
    @ColumnInfo(name = "table_number")
    val tableNumber: String,
    @ColumnInfo(name = "customer_name")
    val customerName: String,
    @ColumnInfo(name = "cashier_name")
    val cashierName: String,
    val subtotal: Long,
    @ColumnInfo(name = "discount_amount")
    val discountAmount: Long,
    @ColumnInfo(name = "tax_rate_percent")
    val taxRatePercent: Int,
    @ColumnInfo(name = "tax_amount")
    val taxAmount: Long,
    @ColumnInfo(name = "total_amount")
    val totalAmount: Long,
    @ColumnInfo(name = "total_cogs")
    val totalCogs: Long,
    @ColumnInfo(name = "payment_method")
    val paymentMethod: String,
    @ColumnInfo(name = "paid_amount")
    val paidAmount: Long,
    @ColumnInfo(name = "change_amount")
    val changeAmount: Long,
    @ColumnInfo(name = "payment_reference")
    val paymentReference: String,
    val notes: String
)
