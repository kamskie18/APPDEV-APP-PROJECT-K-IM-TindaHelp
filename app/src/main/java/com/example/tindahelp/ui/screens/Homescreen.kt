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
import com.example.tindahelp.data.Product
import com.example.tindahelp.ui.components.*
import com.example.tindahelp.ui.theme.*
import com.example.tindahelp.viewmodel.AuthViewModel
import com.example.tindahelp.viewmodel.InventoryViewModel

@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    inventoryViewModel: InventoryViewModel,
    onNavigateInventory: () -> Unit,
    onNavigateOrder: () -> Unit,
    onNavigateMetrics: () -> Unit,
    onNavigateSuppliers: () -> Unit
) {
    val authState by authViewModel.state.collectAsState()
    val totalItems by inventoryViewModel.totalItems.collectAsState()
    val topProducts by inventoryViewModel.topSellingProducts.collectAsState()
    val lowStock by inventoryViewModel.lowStockProducts.collectAsState()

    val user = authState.currentUser
    val userName = user?.name ?: "User"
    val userId = user?.userId ?: "00000"

    var showLowStockBanner by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TindaTopBar(
                userName = userName,
                userId = userId,
                onSearchClick = {}
            )
        },
        containerColor = GreenBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(8.dp))

            // Low stock alert banner
            if (lowStock.isNotEmpty() && showLowStockBanner) {
                AlertBanner(
                    message = "An item or material is low on stock. Check Inventory Now!",
                    actionLabel = "Go Inventory",
                    onAction = onNavigateInventory,
                    onDismiss = { showLowStockBanner = false }
                )
                Spacer(Modifier.height(8.dp))
            }

            // Section title
            Text(
                text = "Home",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = GoldAccent
            )
            Spacer(Modifier.height(12.dp))

            // Navigation buttons
            DashboardNavButton(
                label = "Inventory",
                icon = Icons.Default.Inventory,
                onClick = onNavigateInventory
            )
            Spacer(Modifier.height(10.dp))
            DashboardNavButton(
                label = "Order",
                icon = Icons.Default.ShoppingCart,
                onClick = onNavigateOrder
            )
            Spacer(Modifier.height(10.dp))
            DashboardNavButton(
                label = "Metrics & Analytics",
                icon = Icons.Default.BarChart,
                onClick = onNavigateMetrics
            )
            Spacer(Modifier.height(10.dp))
            DashboardNavButton(
                label = "Suppliers",
                icon = Icons.Default.LocalShipping,
                onClick = onNavigateSuppliers
            )

            Spacer(Modifier.height(20.dp))

            // Top Selling Summary
            SectionHeader("Top Selling")
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Total Items", totalItems.toString(), "+8.00%", true, modifier = Modifier.weight(1f))
                StatCard("Inventory Turnover Ratio", "1:1", "+2.34%", true, modifier = Modifier.weight(1f))
            }

            Spacer(Modifier.height(16.dp))
            Text("TOP SELLING PRODUCTS", fontSize = 11.sp, color = SubText, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))

            if (topProducts.isEmpty()) {
                Text("No products yet. Add some in Inventory.", color = SubText, fontSize = 13.sp)
            } else {
                topProducts.take(5).forEach { product ->
                    TopSellingRow(product)
                    Spacer(Modifier.height(4.dp))
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun TopSellingRow(product: Product) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(GreenLight, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Inventory2, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = PositiveGreen, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(2.dp))
                    Text("${product.stock}", fontSize = 12.sp, color = SubText)
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SubText)
        }
    }
}
