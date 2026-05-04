package com.example.tindahelp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.tindahelp.data.Product
import com.example.tindahelp.ui.components.*
import com.example.tindahelp.ui.theme.*
import com.example.tindahelp.viewmodel.AuthViewModel
import com.example.tindahelp.viewmodel.InventoryViewModel

@Composable
fun InventoryScreen(
    authViewModel: AuthViewModel,
    inventoryViewModel: InventoryViewModel,
    onBack: () -> Unit
) {
    val authState by authViewModel.state.collectAsState()
    val allProducts by inventoryViewModel.allProducts.collectAsState()
    val lowStockProducts by inventoryViewModel.lowStockProducts.collectAsState()

    val user = authState.currentUser
    val userName = user?.name ?: "User"
    val userId = user?.userId ?: "00000"

    var showAddDialog by remember { mutableStateOf(false) }
    var showViewAll by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AddProductDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, price, stock, group ->
                inventoryViewModel.addProduct(name, price, stock, group)
                showAddDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TindaTopBar(userName = userName, userId = userId, onMenuClick = onBack)
        },
        containerColor = GreenBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(8.dp))
            SectionHeader("Stock Alert")

            // Stock alert table
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = GreenPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Header row
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf("Order ID", "Date", "Qty", "Status").forEach { header ->
                            Text(header, fontWeight = FontWeight.Bold, color = White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        }
                    }
                    HorizontalDivider(color = GreenLight, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))
                    if (lowStockProducts.isEmpty()) {
                        Text("No low stock alerts", color = GreenLight, fontSize = 13.sp, modifier = Modifier.padding(vertical = 8.dp))
                    } else {
                        lowStockProducts.take(5).forEachIndexed { idx, product ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("P-${product.id}", color = White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                Text("-", color = White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                Text("${product.stock}", color = White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                Text("Low", color = AlertRed, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            SectionHeader("Inventory Monitor", color = GreenDark)

            // Action buttons
            Button(
                onClick = { showViewAll = !showViewAll },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenLight)
            ) { Text("View Inventory", color = GreenDark, fontWeight = FontWeight.SemiBold) }

            Spacer(Modifier.height(6.dp))

            listOf(
                "+" to "new item" to { showAddDialog = true },
                "+" to "new group" to {},
                "+" to "new order reminder" to {},
                "+" to "new inventory reminder" to {},
                "+" to "Re-Order" to {}
            ).forEach { (labelPair, action) ->
                val (prefix, label) = labelPair
                OutlinedButton(
                    onClick = action,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("$prefix $label", color = GreenDark) }
                Spacer(Modifier.height(4.dp))
            }

            // Inventory list
            if (showViewAll) {
                Spacer(Modifier.height(16.dp))
                Text("All Products", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                if (allProducts.isEmpty()) {
                    Text("No products added yet.", color = SubText, fontSize = 13.sp)
                } else {
                    allProducts.forEach { product ->
                        InventoryProductRow(product, onDelete = { inventoryViewModel.deleteProduct(product) })
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun InventoryProductRow(product: Product, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text("₱${"%.2f".format(product.price)} | Stock: ${product.stock}", fontSize = 12.sp, color = SubText)
                if (product.stock < 5) {
                    Text("⚠ Low Stock", fontSize = 11.sp, color = AlertRedText)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertRedText)
            }
        }
    }
}

@Composable
fun AddProductDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Int, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("General") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Add New Product", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(12.dp))

                if (error != null) Text(error!!, color = AlertRedText, fontSize = 13.sp)

                OutlinedTextField(value = name, onValueChange = { name = it; error = null }, label = { Text("Product Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = price, onValueChange = { price = it; error = null }, label = { Text("Price (₱)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = stock, onValueChange = { stock = it; error = null }, label = { Text("Stock Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = group, onValueChange = { group = it }, label = { Text("Group/Category") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)
                Spacer(Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val p = price.toDoubleOrNull()
                            val s = stock.toIntOrNull()
                            when {
                                name.isBlank() -> error = "Product name required."
                                p == null || p < 0 -> error = "Enter a valid price."
                                s == null || s < 0 -> error = "Enter a valid stock quantity."
                                else -> onConfirm(name.trim(), p, s, group.trim())
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("Add") }
                }
            }
        }
    }
}

// ─── Order/Product Browse Screen ───────────────────────────────────────────────

@Composable
fun OrderScreen(
    authViewModel: AuthViewModel,
    inventoryViewModel: InventoryViewModel,
    onBack: () -> Unit
) {
    val authState by authViewModel.state.collectAsState()
    val allProducts by inventoryViewModel.allProducts.collectAsState()

    val user = authState.currentUser
    val userName = user?.name ?: "User"
    val userId = user?.userId ?: "00000"

    var cart by remember { mutableStateOf(mapOf<Int, Int>()) } // productId -> qty
    var searchQuery by remember { mutableStateOf("") }

    val cartTotal = allProducts.filter { cart.containsKey(it.id) }
        .sumOf { (cart[it.id] ?: 0) * it.price }
    val cartCount = cart.values.sum()

    val filteredProducts = if (searchQuery.isBlank()) allProducts
    else allProducts.filter { it.name.contains(searchQuery, ignoreCase = true) }

    Scaffold(
        topBar = {
            TindaTopBar(userName = userName, userId = userId, onSearchClick = {}, onMenuClick = onBack)
        },
        bottomBar = {
            if (cartCount > 0) {
                BottomAppBar(containerColor = GreenPrimary) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("$cartCount Item${if (cartCount > 1) "s" else ""}", color = White, fontWeight = FontWeight.Medium)
                        Text("Total: ₱${"%.2f".format(cartTotal)}", color = White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        containerColor = GreenBackground
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("All Product", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = {}) { Icon(Icons.Default.FilterList, contentDescription = "Filter") }
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search products...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))

            if (filteredProducts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No products found.", color = SubText)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 80.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredProducts) { product ->
                        ProductCard(
                            name = product.name,
                            price = product.price,
                            onAdd = {
                                val current = cart[product.id] ?: 0
                                cart = cart + (product.id to current + 1)
                            }
                        )
                    }
                }
            }
        }
    }
}
