
package com.kirana.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val itemName: String,
    val purchaseRate: Double,
    val saleRate: Double,
    val quantity: Int,
    val purchaseDate: String,
    val category: String = ""
)
