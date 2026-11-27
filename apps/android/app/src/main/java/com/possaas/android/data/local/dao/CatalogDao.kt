package com.possaas.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.possaas.android.data.local.entities.CategoryEntity
import com.possaas.android.data.local.entities.ModifierGroupEntity
import com.possaas.android.data.local.entities.ModifierOptionEntity
import com.possaas.android.data.local.entities.ProductEntity
import com.possaas.android.data.local.entities.ProductModifierGroupCrossRef
import com.possaas.android.data.local.entities.ProductVariantEntity
import com.possaas.android.data.local.relations.ModifierGroupWithOptions
import com.possaas.android.data.local.relations.ProductWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogDao {

    @Query("SELECT * FROM categories ORDER BY sort_order ASC, name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun countCategories(): Int

    @Query("SELECT * FROM categories WHERE id != :excludeCategoryId ORDER BY sort_order ASC, name ASC LIMIT 1")
    suspend fun getOtherCategory(excludeCategoryId: String): CategoryEntity?

    @Query("SELECT COUNT(*) FROM products WHERE category_id = :categoryId")
    suspend fun countProductsInCategory(categoryId: String): Int

    @Query("UPDATE categories SET name = :name WHERE id = :categoryId")
    suspend fun updateCategoryName(categoryId: String, name: String)

    @Query("UPDATE products SET category_id = :toCategoryId WHERE category_id = :fromCategoryId")
    suspend fun reassignProductsCategory(fromCategoryId: String, toCategoryId: String)

    @Query("DELETE FROM categories WHERE id = :categoryId")
    suspend fun deleteCategoryById(categoryId: String)

    @Transaction
    @Query("SELECT * FROM products ORDER BY sort_order ASC, name ASC")
    fun observeProductsWithDetails(): Flow<List<ProductWithDetails>>

    @Transaction
    @Query("SELECT * FROM modifier_groups ORDER BY name ASC")
    fun observeModifierGroups(): Flow<List<ModifierGroupWithOptions>>

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getProductById(productId: String): ProductEntity?

    @Query("SELECT * FROM product_variants WHERE id = :variantId LIMIT 1")
    suspend fun getVariantById(variantId: String): ProductVariantEntity?

    @Query("SELECT * FROM product_variants WHERE product_id = :productId")
    suspend fun getVariantsForProduct(productId: String): List<ProductVariantEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVariants(variants: List<ProductVariantEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVariant(variant: ProductVariantEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModifierGroups(groups: List<ModifierGroupEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModifierGroup(group: ModifierGroupEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModifierOptions(options: List<ModifierOptionEntity>)

    @Query("DELETE FROM modifier_options WHERE group_id = :groupId")
    suspend fun deleteModifierOptionsForGroup(groupId: String)

    @Query("DELETE FROM modifier_groups WHERE id = :groupId")
    suspend fun deleteModifierGroupById(groupId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProductModifierCrossRefs(refs: List<ProductModifierGroupCrossRef>)

    @Query("DELETE FROM product_modifier_groups WHERE product_id = :productId")
    suspend fun deleteProductModifierCrossRefs(productId: String)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteProductById(productId: String)

    @Query("UPDATE products SET is_active = :isActive WHERE id = :productId")
    suspend fun updateProductActive(productId: String, isActive: Boolean)

    @Query("UPDATE product_variants SET stock = :newStock WHERE id = :variantId")
    suspend fun updateVariantStock(variantId: String, newStock: Int)

    @Query("UPDATE product_variants SET stock = stock - :quantity WHERE id = :variantId AND stock >= :quantity")
    suspend fun decrementVariantStock(variantId: String, quantity: Int): Int

    @Query("DELETE FROM product_modifier_groups")
    suspend fun clearProductModifierCrossRefs()

    @Query("DELETE FROM modifier_options")
    suspend fun clearModifierOptions()

    @Query("DELETE FROM modifier_groups")
    suspend fun clearModifierGroups()

    @Query("DELETE FROM product_variants")
    suspend fun clearVariants()

    @Query("DELETE FROM products")
    suspend fun clearProducts()

    @Query("DELETE FROM categories")
    suspend fun clearCategories()
}
