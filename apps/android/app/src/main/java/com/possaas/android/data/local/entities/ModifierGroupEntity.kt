package com.possaas.android.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "modifier_groups")
data class ModifierGroupEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    @ColumnInfo(name = "is_required")
    val isRequired: Boolean,
    @ColumnInfo(name = "min_select")
    val minSelect: Int,
    @ColumnInfo(name = "max_select")
    val maxSelect: Int
)
