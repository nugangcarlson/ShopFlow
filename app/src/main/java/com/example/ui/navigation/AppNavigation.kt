package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import com.example.ui.components.FrostedBackground
import com.example.ui.screens.*
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.FrostedDarkBg
import com.example.ui.theme.GlowBlue
import com.example.ui.viewmodel.ShopViewModel

enum class NavTab(val title: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    NEW_SALE("New Sale", Icons.Default.ShoppingCart),
    PRODUCTS("Products", Icons.Default.Inventory2),
    SALES("History", Icons.AutoMirrored.Filled.ReceiptLong),
    DEBTS("Debts", Icons.Default.AccountBalanceWallet),
    REPORTS("Reports", Icons.Default.BarChart),
    MORE("Settings", Icons.Default.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(viewModel: ShopViewModel) {
    val store by viewModel.storeState.collectAsState()
    var currentTab by remember { mutableStateOf(NavTab.HOME) }
    var currentSubScreen by remember { mutableStateOf<SubScreen?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val uiMessage by viewModel.uiMessage.collectAsState()

    LaunchedEffect(uiMessage) {
        uiMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearUiMessage()
        }
    }

    FrostedBackground {
        if (store == null) {
            OnboardingScreen(
                onSetupComplete = { name, type, curr ->
                    viewModel.saveStore(name, type, curr) {}
                }
            )
        } else {
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = Color(0xCC0F172A),
                        contentColor = Color.White
                    ) {
                        NavTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = currentTab == tab && currentSubScreen == null,
                                onClick = {
                                    currentTab = tab
                                    currentSubScreen = null
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.title) },
                                label = { Text(tab.title) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AccentBlue,
                                    selectedTextColor = AccentBlue,
                                    indicatorColor = Color(0x333B82F6),
                                    unselectedIconColor = Color(0x80FFFFFF),
                                    unselectedTextColor = Color(0x80FFFFFF)
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentSubScreen) {
                        is SubScreen.Payment -> {
                            PaymentScreen(
                                viewModel = viewModel,
                                onBack = { currentSubScreen = null },
                                onSaleSuccess = { saleId ->
                                    currentSubScreen = SubScreen.SaleSuccess(saleId)
                                }
                            )
                        }
                        is SubScreen.SaleSuccess -> {
                            SaleSuccessScreen(
                                viewModel = viewModel,
                                onNewSale = {
                                    viewModel.clearCart()
                                    currentTab = NavTab.NEW_SALE
                                    currentSubScreen = null
                                },
                                onGoHome = {
                                    currentTab = NavTab.HOME
                                    currentSubScreen = null
                                }
                            )
                        }
                        null -> {
                            when (currentTab) {
                                NavTab.HOME -> DashboardScreen(
                                    viewModel = viewModel,
                                    onStartNewSale = { currentTab = NavTab.NEW_SALE },
                                    onGoToProducts = { currentTab = NavTab.PRODUCTS },
                                    onGoToSales = { currentTab = NavTab.SALES },
                                    onGoToDebts = { currentTab = NavTab.DEBTS }
                                )
                                NavTab.NEW_SALE -> NewSaleScreen(
                                    viewModel = viewModel,
                                    onProceedToPayment = {
                                        currentSubScreen = SubScreen.Payment
                                    }
                                )
                                NavTab.PRODUCTS -> ProductsScreen(viewModel = viewModel)
                                NavTab.SALES -> SalesHistoryScreen(viewModel = viewModel)
                                NavTab.DEBTS -> DebtsScreen(viewModel = viewModel)
                                NavTab.REPORTS -> ReportsScreen(viewModel = viewModel)
                                NavTab.MORE -> SettingsScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

sealed class SubScreen {
    object Payment : SubScreen()
    data class SaleSuccess(val saleId: Long) : SubScreen()
}
