package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AtelierDao {
    // Site Config
    @Query("SELECT * FROM site_config WHERE id = 1")
    fun observeSiteConfig(): Flow<SiteConfigEntity?>

    @Query("SELECT * FROM site_config WHERE id = 1")
    suspend fun getSiteConfig(): SiteConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSiteConfig(config: SiteConfigEntity)

    // Categories
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, id ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun getCategoryCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    // Brands & Designers
    @Query("SELECT * FROM brands ORDER BY name ASC")
    fun observeBrands(): Flow<List<BrandEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBrand(brand: BrandEntity): Long

    @Update
    suspend fun updateBrand(brand: BrandEntity)

    @Delete
    suspend fun deleteBrand(brand: BrandEntity)

    // Products
    @Query("SELECT * FROM products ORDER BY isFeatured DESC, createdAt DESC, id DESC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    @Query("UPDATE products SET isSaved = :saved WHERE id = :productId")
    suspend fun setProductSaved(productId: Long, saved: Boolean)

    @Query("UPDATE products SET isOnSale = :onSale, salePercentage = :percentage")
    suspend fun applyBulkSaleAll(onSale: Boolean, percentage: Int)

    @Query("UPDATE products SET isOnSale = :onSale, salePercentage = :percentage WHERE categoryId = :categoryId")
    suspend fun applyBulkSaleByCategory(categoryId: Long, onSale: Boolean, percentage: Int)

    // Admin Auth
    @Query("SELECT * FROM admin_auth WHERE id = 1")
    fun observeAdminAuth(): Flow<AdminAuthEntity?>

    @Query("SELECT * FROM admin_auth WHERE id = 1")
    suspend fun getAdminAuth(): AdminAuthEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdminAuth(auth: AdminAuthEntity)
}
