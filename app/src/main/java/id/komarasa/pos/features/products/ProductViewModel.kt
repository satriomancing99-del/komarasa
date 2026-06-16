package id.komarasa.pos.features.products

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.komarasa.pos.data.database.AppDatabase
import id.komarasa.pos.data.model.Product
import id.komarasa.pos.data.model.CategoryEntity
import id.komarasa.pos.data.model.AuditLog
import id.komarasa.pos.data.repository.PosRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject

class ProductViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PosRepository

    val productsFlow: StateFlow<List<Product>>
    val lowStockProductsFlow: StateFlow<List<Product>>
    val categoriesFlow: StateFlow<List<CategoryEntity>>

    var selectedCategory by mutableStateOf("All")
    var roleErrorMessage by mutableStateOf<String?>(null)

    init {
        val database = AppDatabase.getDatabase(application)
        repository = PosRepository(
            database.productDao(), database.transactionDao(), database.storeSettingsDao(),
            database.userDao(), database.categoryDao(), database.auditLogDao()
        )
        productsFlow = repository.allProducts.stateIn(
            scope = viewModelScope, started = SharingStarted.Eagerly, initialValue = emptyList()
        )
        lowStockProductsFlow = repository.lowStockProducts.stateIn(
            scope = viewModelScope, started = SharingStarted.Eagerly, initialValue = emptyList()
        )
        categoriesFlow = repository.allCategories.stateIn(
            scope = viewModelScope, started = SharingStarted.Eagerly, initialValue = emptyList()
        )
    }

    fun clearRoleError() { roleErrorMessage = null }

    private fun productToJson(p: Product) = JSONObject().apply {
        put("id", p.id); put("name", p.name); put("category", p.category)
        put("price", p.price); put("stock", p.stock); put("lowStockThreshold", p.lowStockThreshold)
    }.toString()

    fun addProduct(name: String, category: String, price: Long, stock: Int, threshold: Int, userRole: String, username: String): kotlinx.coroutines.Job {
        if (userRole != "ADMIN") {
            roleErrorMessage = "Akses Ditolak: Hanya Admin yang dapat menambah produk."
            return viewModelScope.launch {}
        }
        return viewModelScope.launch {
            val prod = Product(name = name, category = category, price = price, stock = stock, lowStockThreshold = threshold)
            repository.insertProduct(prod)
            repository.insertAuditLog(
                AuditLog(
                    timestamp = System.currentTimeMillis(), userId = null, username = username, role = userRole,
                    eventType = "ADD_PRODUCT", description = "Product '$name' added.", dataAfter = productToJson(prod)
                )
            )
        }
    }

    fun editProduct(id: Int, name: String, category: String, price: Long, stock: Int, threshold: Int, userRole: String, username: String): kotlinx.coroutines.Job {
        if (userRole != "ADMIN") {
            roleErrorMessage = "Akses Ditolak: Hanya Admin yang dapat mengubah produk."
            return viewModelScope.launch {}
        }
        return viewModelScope.launch {
            val oldProduct = repository.getProductById(id)
            val newProduct = Product(id = id, name = name, category = category, price = price, stock = stock, lowStockThreshold = threshold)
            repository.updateProduct(newProduct)
            
            if (oldProduct != null) {
                repository.insertAuditLog(
                    AuditLog(
                        timestamp = System.currentTimeMillis(), userId = null, username = username, role = userRole,
                        eventType = "EDIT_PRODUCT", description = "Product '$name' edited.",
                        dataBefore = productToJson(oldProduct), dataAfter = productToJson(newProduct)
                    )
                )
                if (oldProduct.price != price) {
                    repository.insertAuditLog(
                        AuditLog(
                            timestamp = System.currentTimeMillis(), userId = null, username = username, role = userRole,
                            eventType = "PRICE_CHANGE", description = "Price of product '$name' changed from ${oldProduct.price} to $price.",
                            dataBefore = oldProduct.price.toString(), dataAfter = price.toString()
                        )
                    )
                }
                if (oldProduct.stock != stock) {
                    repository.insertAuditLog(
                        AuditLog(
                            timestamp = System.currentTimeMillis(), userId = null, username = username, role = userRole,
                            eventType = "STOCK_CHANGE", description = "Stock of product '$name' changed from ${oldProduct.stock} to $stock.",
                            dataBefore = oldProduct.stock.toString(), dataAfter = stock.toString()
                        )
                    )
                }
            }
        }
    }

    fun deleteProduct(product: Product, userRole: String, username: String): kotlinx.coroutines.Job {
        if (userRole != "ADMIN") {
            roleErrorMessage = "Akses Ditolak: Hanya Admin yang dapat menghapus produk."
            return viewModelScope.launch {}
        }
        return viewModelScope.launch {
            repository.deleteProduct(product)
            repository.insertAuditLog(
                AuditLog(
                    timestamp = System.currentTimeMillis(), userId = null, username = username, role = userRole,
                    eventType = "DELETE_PRODUCT", description = "Product '${product.name}' deleted.", dataBefore = productToJson(product)
                )
            )
        }
    }

    fun addCategory(name: String, userRole: String) {
        if (userRole != "ADMIN") {
            roleErrorMessage = "Akses Ditolak: Hanya Admin yang dapat menambah kategori."
            return
        }
        viewModelScope.launch { repository.insertCategory(name) }
    }

    fun deleteCategory(name: String, userRole: String) {
        if (userRole != "ADMIN") {
            roleErrorMessage = "Akses Ditolak: Hanya Admin yang dapat menghapus kategori."
            return
        }
        viewModelScope.launch { repository.deleteCategory(name) }
    }

    fun renameCategory(oldName: String, newName: String, userRole: String) {
        if (userRole != "ADMIN") {
            roleErrorMessage = "Akses Ditolak: Hanya Admin yang dapat mengubah kategori."
            return
        }
        viewModelScope.launch { repository.renameCategory(oldName, newName) }
    }
}
