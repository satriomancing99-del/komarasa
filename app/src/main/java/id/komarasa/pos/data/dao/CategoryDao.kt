package id.komarasa.pos.data.dao

import androidx.room.*
import id.komarasa.pos.data.model.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    @Transaction
    suspend fun renameCategory(oldName: String, newName: String, productDao: ProductDao) {
        insertCategory(CategoryEntity(name = newName))
        productDao.updateProductCategories(oldName, newName)
        deleteCategory(CategoryEntity(name = oldName))
    }
}
