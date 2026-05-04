package com.example.tindahelp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tindahelp.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*

// ─── Auth ──────────────────────────────────────────────────────────────────────

data class AuthState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null,
    val currentUser: User? = null
)

class AuthViewModel(private val repo: TindaHelpRepository) : ViewModel() {
    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.update { it.copy(error = "Email and password cannot be empty.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val user = repo.getUserByEmail(email.trim().lowercase())
            if (user != null && user.passwordHash == hashPassword(password)) {
                _state.update { it.copy(isLoading = false, isLoggedIn = true, currentUser = user) }
            } else {
                _state.update { it.copy(isLoading = false, error = "Invalid email or password.") }
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _state.update { it.copy(error = "All fields are required.") }
            return
        }
        if (password.length < 6) {
            _state.update { it.copy(error = "Password must be at least 6 characters.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val existing = repo.getUserByEmail(email.trim().lowercase())
            if (existing != null) {
                _state.update { it.copy(isLoading = false, error = "Email already registered.") }
                return@launch
            }
            val newUser = User(
                userId = (10000..99999).random().toString(),
                name = name.trim(),
                email = email.trim().lowercase(),
                passwordHash = hashPassword(password)
            )
            repo.insertUser(newUser)
            val created = repo.getUserByEmail(newUser.email)
            _state.update { it.copy(isLoading = false, isLoggedIn = true, currentUser = created) }
        }
    }

    fun logout() {
        _state.update { AuthState() }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun updateProfile(user: User) {
        viewModelScope.launch {
            repo.updateUser(user)
            _state.update { it.copy(currentUser = user) }
        }
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

// ─── Inventory ─────────────────────────────────────────────────────────────────

class InventoryViewModel(private val repo: TindaHelpRepository) : ViewModel() {
    val allProducts: StateFlow<List<Product>> = repo.getAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockProducts: StateFlow<List<Product>> = repo.getLowStockProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topSellingProducts: StateFlow<List<Product>> = repo.getTopSellingProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalItems: StateFlow<Int> = repo.getTotalItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun addProduct(name: String, price: Double, stock: Int, group: String) {
        viewModelScope.launch {
            repo.insertProduct(Product(name = name, price = price, stock = stock, group = group))
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch { repo.updateProduct(product) }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch { repo.deleteProduct(product) }
    }
}

// ─── Supplier ──────────────────────────────────────────────────────────────────

class SupplierViewModel(private val repo: TindaHelpRepository) : ViewModel() {
    val allSuppliers: StateFlow<List<Supplier>> = repo.getAllSuppliers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addSupplier(name: String, contact: String, address: String) {
        viewModelScope.launch {
            repo.insertSupplier(Supplier(name = name, contact = contact, address = address))
        }
    }

    fun updateSupplier(supplier: Supplier) {
        viewModelScope.launch { repo.updateSupplier(supplier) }
    }

    fun deleteSupplier(supplier: Supplier) {
        viewModelScope.launch { repo.deleteSupplier(supplier) }
    }
}

// ─── Order ─────────────────────────────────────────────────────────────────────

class OrderViewModel(private val repo: TindaHelpRepository) : ViewModel() {
    val allOrders: StateFlow<List<Order>> = repo.getAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun placeOrder(productId: Int, productName: String, qty: Int, price: Double) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            repo.insertOrder(
                Order(
                    productId = productId,
                    productName = productName,
                    qty = qty,
                    date = date,
                    total = qty * price
                )
            )
        }
    }

    fun updateOrderStatus(order: Order, status: String) {
        viewModelScope.launch { repo.updateOrder(order.copy(status = status)) }
    }

    fun deleteOrder(order: Order) {
        viewModelScope.launch { repo.deleteOrder(order) }
    }
}

// ─── Factory ───────────────────────────────────────────────────────────────────

class ViewModelFactory(private val repo: TindaHelpRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java)      -> AuthViewModel(repo) as T
        modelClass.isAssignableFrom(InventoryViewModel::class.java) -> InventoryViewModel(repo) as T
        modelClass.isAssignableFrom(SupplierViewModel::class.java)  -> SupplierViewModel(repo) as T
        modelClass.isAssignableFrom(OrderViewModel::class.java)     -> OrderViewModel(repo) as T
        else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}
