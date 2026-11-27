package com.possaas.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.possaas.android.data.local.entities.OrderEntity
import com.possaas.android.data.local.entities.OrderItemEntity
import com.possaas.android.data.local.entities.OrderItemModifierEntity
import com.possaas.android.data.local.relations.OrderWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {

    @Transaction
    @Query("SELECT * FROM orders ORDER BY created_at_millis DESC")
    fun observeOrdersWithItems(): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderWithItemsById(orderId: String): OrderWithItems?

    @Query("SELECT COUNT(*) FROM orders WHERE created_at_millis >= :startOfDayMillis")
    suspend fun countOrdersSince(startOfDayMillis: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrderItemModifiers(modifiers: List<OrderItemModifierEntity>)
}
