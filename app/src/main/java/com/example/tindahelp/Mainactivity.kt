package com.example.tindahelp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.tindahelp.data.TindaHelpDatabase
import com.example.tindahelp.data.TindaHelpRepository
import com.example.tindahelp.ui.theme.TindaHelpTheme
import com.example.tindahelp.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = TindaHelpDatabase.getDatabase(applicationContext)
        val repository = TindaHelpRepository(database)
        val factory = ViewModelFactory(repository)

        setContent {
            TindaHelpTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel(factory = factory)
                val inventoryViewModel: InventoryViewModel = viewModel(factory = factory)
                val supplierViewModel: SupplierViewModel = viewModel(factory = factory)
                val orderViewModel: OrderViewModel = viewModel(factory = factory)

                TindaHelpApp(
                    navController = navController,
                    authViewModel = authViewModel,
                    inventoryViewModel = inventoryViewModel,
                    supplierViewModel = supplierViewModel,
                    orderViewModel = orderViewModel
                )
            }
        }
    }
}
