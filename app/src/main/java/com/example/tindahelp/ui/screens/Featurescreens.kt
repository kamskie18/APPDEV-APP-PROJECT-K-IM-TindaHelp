package com.example.tindahelp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.tindahelp.data.Supplier
import com.example.tindahelp.ui.components.*
import com.example.tindahelp.ui.theme.*
import com.example.tindahelp.viewmodel.AuthViewModel
import com.example.tindahelp.viewmodel.InventoryViewModel
import com.example.tindahelp.viewmodel.SupplierViewModel

// ─── Suppliers Screen ─────────────────────────────────────────────────────────

@Composable
fun SuppliersScreen(
    authViewModel: AuthViewModel,
    supplierViewModel: SupplierViewModel,
    onBack: () -> Unit
) {
    val authState by authViewModel.state.collectAsState()
    val suppliers by supplierViewModel.allSuppliers.collectAsState()
    val user = authState.currentUser

    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AddSupplierDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, contact, address ->
                supplierViewModel.addSupplier(name, contact, address)
                showAddDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TindaTopBar(
                userName = user?.name ?: "User",
                userId = user?.userId ?: "00000",
                onMenuClick = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = GreenPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Supplier", tint = White)
            }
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
            SectionHeader("Suppliers")
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            if (suppliers.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.LocalShipping, contentDescription = null, tint = SubText, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No suppliers yet.", color = SubText)
                        Text("Tap + to add a supplier.", color = SubText, fontSize = 13.sp)
                    }
                }
            } else {
                suppliers.forEach { supplier ->
                    SupplierCard(
                        supplier = supplier,
                        onDelete = { supplierViewModel.deleteSupplier(supplier) }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun SupplierCard(supplier: Supplier, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(GreenLight, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Business, contentDescription = null, tint = GreenPrimary)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(supplier.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(supplier.contact, fontSize = 13.sp, color = SubText)
                Text(supplier.address, fontSize = 12.sp, color = SubText)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertRedText)
            }
        }
    }
}

@Composable
fun AddSupplierDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Add Supplier", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(12.dp))
                if (error != null) Text(error!!, color = AlertRedText, fontSize = 13.sp)
                OutlinedTextField(value = name, onValueChange = { name = it; error = null }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Contact") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isBlank()) { error = "Name is required."; return@Button }
                            onConfirm(name.trim(), contact.trim(), address.trim())
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("Add") }
                }
            }
        }
    }
}

// ─── Metrics & Analytics Screen ───────────────────────────────────────────────

@Composable
fun MetricsScreen(
    authViewModel: AuthViewModel,
    inventoryViewModel: InventoryViewModel,
    onBack: () -> Unit
) {
    val authState by authViewModel.state.collectAsState()
    val totalItems by inventoryViewModel.totalItems.collectAsState()
    val topProducts by inventoryViewModel.topSellingProducts.collectAsState()
    val user = authState.currentUser

    Scaffold(
        topBar = {
            TindaTopBar(
                userName = user?.name ?: "User",
                userId = user?.userId ?: "00000",
                onMenuClick = onBack
            )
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
            SectionHeader("Product Sales Overview")
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            // Summary Cards
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = GreenPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Store, contentDescription = null, tint = White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("In-Store Orders", color = White, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("1,100", color = White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = GreenDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Online Orders", color = White, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("578", color = White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Period selector
            val periods = listOf("1D", "1W", "1M", "3M", "6M", "1Yr")
            var selectedPeriod by remember { mutableStateOf("1W") }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                periods.forEach { p ->
                    FilterChip(
                        selected = p == selectedPeriod,
                        onClick = { selectedPeriod = p },
                        label = { Text(p, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenPrimary,
                            selectedLabelColor = White
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Revenue
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Revenue", fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("\$17,203.98", fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        Spacer(Modifier.width(8.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = GreenLight),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("+7.6%", color = PositiveGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    // Simple bar chart visual
                    Text("Weekly trend (Mon-Sun)", fontSize = 12.sp, color = SubText)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val bars = listOf(0.4f, 0.6f, 0.5f, 0.8f, 1.0f, 0.7f, 0.3f)
                        val days = listOf("M", "T", "W", "T", "F", "S", "S")
                        bars.zip(days).forEach { (h, day) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .fillMaxHeight(h)
                                        .background(GreenPrimary, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(day, fontSize = 10.sp, color = SubText)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Top Selling Summary
            SectionHeader("Top Products", color = GreenDark)
            if (topProducts.isEmpty()) {
                Text("No products data yet.", color = SubText, fontSize = 13.sp)
            } else {
                topProducts.take(5).forEachIndexed { idx, product ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${idx + 1}", fontWeight = FontWeight.Bold, color = GreenPrimary, modifier = Modifier.width(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.name, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                Text("Stock: ${product.stock} | ₱${"%.2f".format(product.price)}", fontSize = 12.sp, color = SubText)
                            }
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = PositiveGreen)
                        }
                    }
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}
