package com.example.tindahelp.data

import kotlinx.coroutines.flow.Flow

class TindaHelpRepository(private val db: TindaHelpDatabase) {

    // ── Users ──────────────────────────────────────────────────────────────────
    suspend fun getUserByEmail(email: String): User? = db.userDao().getUserByEmail(email)
    suspend fun insertUser(user: User) = db.userDao().insertUser(user)
    suspend fun updateUser(user: User) = db.userDao().updateUser(user)
    fun getUserById(id: Int): Flow<User?> = db.userDao().getUserById(id)

    // ── Products ───────────────────────────────────────────────────────────────
    fun getAllProducts(): Flow<List<Product>> = db.productDao().getAllProducts()
    fun getLowStockProducts(): Flow<List<Product>> = db.productDao().getLowStockProducts()
    fun getTopSellingProducts(): Flow<List<Product>> = db.productDao().getTopSellingProducts()
    fun getTotalItems(): Flow<Int> = db.productDao().getTotalItems()
    suspend fun insertProduct(product: Product) = db.productDao().insertProduct(product)
    suspend fun updateProduct(product: Product) = db.productDao().updateProduct(product)
    suspend fun deleteProduct(product: Product) = db.productDao().deleteProduct(product)

    // ── Suppliers ──────────────────────────────────────────────────────────────
    fun getAllSuppliers(): Flow<List<Supplier>> = db.supplierDao().getAllSuppliers()
    suspend fun insertSupplier(supplier: Supplier) = db.supplierDao().insertSupplier(supplier)
    suspend fun updateSupplier(supplier: Supplier) = db.supplierDao().updateSupplier(supplier)
    suspend fun deleteSupplier(supplier: Supplier) = db.supplierDao().deleteSupplier(supplier)

    // ── Orders ─────────────────────────────────────────────────────────────────
    fun getAllOrders(): Flow<List<Order>> = db.orderDao().getAllOrders()
    suspend fun insertOrder(order: Order) = db.orderDao().insertOrder(order)
    suspend fun updateOrder(order: Order) = db.orderDao().updateOrder(order)
    suspend fun deleteOrder(order: Order) = db.orderDao().deleteOrder(order)
}
