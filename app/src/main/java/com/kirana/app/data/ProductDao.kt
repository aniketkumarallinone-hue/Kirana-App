
package com.kirana.app.data

import androidx.room.*

@Dao
interface ProductDao {

    @Insert
    suspend fun insert(product: ProductEntity)

    @Update
    suspend fun update(product: ProductEntity)

    @Delete
    suspend fun delete(product: ProductEntity)

    @Query("SELECT * FROM products ORDER BY id DESC")
    suspend fun getAllProducts(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE itemName LIKE '%' || :query || '%'")
    suspend fun searchProducts(query: String): List<ProductEntity>
}
