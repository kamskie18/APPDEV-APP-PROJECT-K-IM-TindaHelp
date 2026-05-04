package com.example.tindahelp

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.tindahelp.ui.screens.*
import com.example.tindahelp.viewmodel.*

object Routes {
    const val LOGIN    = "login"
    const val REGISTER = "register"
    const val HOME     = "home"
    const val INVENTORY = "inventory"
    const val ORDER    = "order"
    const val METRICS  = "metrics"
    const val SUPPLIERS = "suppliers"
    const val SETTINGS = "settings"
    const val PROFILE  = "profile"
}

@Composable
fun TindaHelpApp(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    inventoryViewModel: InventoryViewModel,
    supplierViewModel: SupplierViewModel,
    orderViewModel: OrderViewModel
) {
    val authState by authViewModel.state.collectAsState()

    // Auto-navigate based on login state
    LaunchedEffect(authState.isLoggedIn) {
        if (authState.isLoggedIn) {
            navController.navigate(Routes.HOME) {
                popUpTo(Routes.LOGIN) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (authState.isLoggedIn) Routes.HOME else Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                authViewModel = authViewModel,
                inventoryViewModel = inventoryViewModel,
                onNavigateInventory = { navController.navigate(Routes.INVENTORY) },
                onNavigateOrder = { navController.navigate(Routes.ORDER) },
                onNavigateMetrics = { navController.navigate(Routes.METRICS) },
                onNavigateSuppliers = { navController.navigate(Routes.SUPPLIERS) }
            )
        }

        composable(Routes.INVENTORY) {
            InventoryScreen(
                authViewModel = authViewModel,
                inventoryViewModel = inventoryViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ORDER) {
            OrderScreen(
                authViewModel = authViewModel,
                inventoryViewModel = inventoryViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.METRICS) {
            MetricsScreen(
                authViewModel = authViewModel,
                inventoryViewModel = inventoryViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SUPPLIERS) {
            SuppliersScreen(
                authViewModel = authViewModel,
                supplierViewModel = supplierViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                onNavigateProfile = { navController.navigate(Routes.PROFILE) }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
