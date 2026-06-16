package id.komarasa.pos.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // "Food", "Beverage", "Snack", etc.
    val price: Long,
    val stock: Int,
    val lowStockThreshold: Int = 5,
    val isSynced: Boolean = false
)
