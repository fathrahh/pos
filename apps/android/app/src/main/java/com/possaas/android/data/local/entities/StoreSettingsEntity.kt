package com.possaas.android.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "store_settings")
data class StoreSettingsEntity(
    @PrimaryKey
    val id: Int = 1,
    @ColumnInfo(name = "store_name")
    val storeName: String,
    @ColumnInfo(name = "store_address")
    val storeAddress: String,
    @ColumnInfo(name = "store_phone")
    val storePhone: String,
    @ColumnInfo(name = "cashier_name")
    val cashierName: String,
    @ColumnInfo(name = "tax_rate_percent")
    val taxRatePercent: Int,
    @ColumnInfo(name = "receipt_footer")
    val receiptFooter: String,
    @ColumnInfo(name = "printer_name", defaultValue = "")
    val printerName: String = "",
    @ColumnInfo(name = "printer_address", defaultValue = "")
    val printerAddress: String = "",
    @ColumnInfo(name = "printer_paper_width_mm", defaultValue = "58")
    val printerPaperWidthMm: Int = 58
)
