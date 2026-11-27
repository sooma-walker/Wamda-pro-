package com.wamdapro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wamdapro.app.data.model.ProductDto
import com.wamdapro.app.ui.WamdaViewModel
import com.wamdapro.app.ui.screens.*
import com.wamdapro.app.ui.theme.*

private enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("الرئيسية", Icons.Default.Home),
    CATEGORIES("التصنيفات", Icons.Default.GridView),
    ORDERS("طلباتي", Icons.Default.Inventory2),
    WALLET("المحفظة", Icons.Default.AccountBalanceWallet),
    ACCOUNT("حسابي", Icons.Default.Person)
}

private sealed class OverlayScreen {
    data object None : OverlayScreen()
    data class ProductDetail(val product: ProductDto) : OverlayScreen()
    data object Checkout : OverlayScreen()
    data object Auth : OverlayScreen()
    data object Notifications : OverlayScreen()
    data object SupportChat : OverlayScreen()
    data object Exchange : OverlayScreen()
}

class MainActivity : ComponentActivity() {

    private val viewModel: WamdaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WamdaTheme {
                    WamdaRootApp(vm = viewModel)
                }
            }
        }
    }
}

@Composable
private fun WamdaRootApp(vm: WamdaViewModel) {
    val state by vm.uiState.collectAsState()
    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var overlay by remember { mutableStateOf<OverlayScreen>(OverlayScreen.None) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage, state.successMessage) {
        val msg = state.errorMessage ?: state.successMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            vm.clearFeedback()
        }
    }

    Scaffold(
        containerColor = WamdaBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (overlay == OverlayScreen.None) {
                NavigationBar(containerColor = WamdaSurface, tonalElevation = 0.dp) {
                    MainTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                activeTab = tab
                                if (tab != MainTab.CATEGORIES) selectedCategoryId = null
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = WamdaPrimary,
                                selectedTextColor = WamdaPrimary,
                                unselectedIconColor = WamdaTextSecondary,
                                unselectedTextColor = WamdaTextSecondary,
                                indicatorColor = WamdaPrimary.copy(alpha = 0.14f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (val currentOverlay = overlay) {
                is OverlayScreen.ProductDetail -> ProductDetailScreen(
                    product = currentOverlay.product,
                    state = state,
                    onBack = { overlay = OverlayScreen.None },
                    onToggleFavorite = { vm.toggleFavorite(currentOverlay.product.id) },
                    onAddToCart = { v, q, inputs ->
                        vm.addToCart(currentOverlay.product, v, q, inputs)
                    },
                    onBuyNow = { v, q, inputs ->
                        vm.addToCart(currentOverlay.product, v, q, inputs)
                        overlay = OverlayScreen.Checkout
                    },
                    onSubmitReview = { rating, comment, done ->
                        vm.addProductReview(currentOverlay.product.id, rating, comment, done)
                    }
                )

                OverlayScreen.Checkout -> CheckoutScreen(
                    state = state,
                    onBack = { overlay = OverlayScreen.None },
                    onOpenAuth = { overlay = OverlayScreen.Auth },
                    onRemoveCartItem = { vm.removeFromCart(it) },
                    onVerifyCoupon = { vm.verifyCoupon(it) },
                    onSubmitOrder = { pm, proof, onCreated -> vm.submitOrder(pm, proof, onCreated) },
                    onOrderSuccess = {
                        overlay = OverlayScreen.None
                        activeTab = MainTab.ORDERS
                    }
                )

                OverlayScreen.Auth -> AuthScreen(
                    state = state,
                    vm = vm,
                    onBack = { overlay = OverlayScreen.None }
                )

                OverlayScreen.Notifications -> NotificationsScreen(
                    state = state,
                    vm = vm,
                    onBack = { overlay = OverlayScreen.None },
                    onOpenAuth = { overlay = OverlayScreen.Auth }
                )

                OverlayScreen.SupportChat -> SupportChatScreen(
                    state = state,
                    vm = vm,
                    onBack = { overlay = OverlayScreen.None },
                    onOpenAuth = { overlay = OverlayScreen.Auth }
                )

                OverlayScreen.Exchange -> ExchangeScreen(
                    state = state,
                    vm = vm,
                    onBack = { overlay = OverlayScreen.None },
                    onOpenAuth = { overlay = OverlayScreen.Auth }
                )

                OverlayScreen.None -> when (activeTab) {
                    MainTab.HOME -> HomeScreen(
                        state = state,
                        onRefresh = { vm.loadInitialData(silent = true) },
                        onCurrencyChange = { vm.setCurrency(it) },
                        onOpenAuth = { overlay = OverlayScreen.Auth },
                        onOpenCart = { overlay = OverlayScreen.Checkout },
                        onOpenNotifications = { overlay = OverlayScreen.Notifications },
                        onOpenExchange = { overlay = OverlayScreen.Exchange },
                        onOpenCategory = { catId ->
                            selectedCategoryId = catId
                            activeTab = MainTab.CATEGORIES
                        },
                        onOpenProduct = { overlay = OverlayScreen.ProductDetail(it) },
                        onToggleFavorite = { vm.toggleFavorite(it) }
                    )

                    MainTab.CATEGORIES -> CategoriesScreen(
                        state = state,
                        selectedCategoryId = selectedCategoryId,
                        onSelectCategory = { selectedCategoryId = it },
                        onOpenProduct = { overlay = OverlayScreen.ProductDetail(it) },
                        onToggleFavorite = { vm.toggleFavorite(it) }
                    )

                    MainTab.ORDERS -> OrdersScreen(
                        state = state,
                        onRefresh = { vm.refreshLiveSync() },
                        onOpenAuth = { overlay = OverlayScreen.Auth },
                        onOpenExchange = { overlay = OverlayScreen.Exchange },
                        onReportOrRefund = { id, type, reason, done -> vm.reportOrRefund(id, type, reason, done) }
                    )

                    MainTab.WALLET -> WalletScreen(
                        state = state,
                        onRefresh = { vm.loadInitialData(silent = true) },
                        onOpenAuth = { overlay = OverlayScreen.Auth },
                        onRedeemPoints = { vm.redeemPoints(it) },
                        onSubmitTopup = { amt, cur, method, proof, done ->
                            vm.submitWalletTopup(amt, cur, method, proof, done)
                        }
                    )

                    MainTab.ACCOUNT -> AccountScreen(
                        state = state,
                        vm = vm,
                        onOpenAuth = { overlay = OverlayScreen.Auth },
                        onOpenNotifications = { overlay = OverlayScreen.Notifications },
                        onOpenSupportChat = { overlay = OverlayScreen.SupportChat },
                        onOpenExchange = { overlay = OverlayScreen.Exchange }
                    )
                }
            }
        }
    }
}
