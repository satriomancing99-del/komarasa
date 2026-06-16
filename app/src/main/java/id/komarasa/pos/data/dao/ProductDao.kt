package id.komarasa.pos.data.dao

import androidx.room.*
import id.komarasa.pos.data.model.Product
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Int): Product?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Update
    suspend fun updateProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    @Query("UPDATE products SET stock = stock - :quantity WHERE id = :id")
    suspend fun reduceStock(id: Int, quantity: Int)

    @Query("SELECT * FROM products WHERE stock <= lowStockThreshold")
    fun getLowStockProducts(): Flow<List<Product>>

    @Query("UPDATE products SET category = :newCategory WHERE category = :oldCategory")
    suspend fun updateProductCategories(oldCategory: String, newCategory: String)
}
