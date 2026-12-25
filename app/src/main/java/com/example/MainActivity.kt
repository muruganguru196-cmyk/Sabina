package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.SabinaCatalog
import com.example.ui.SabinaViewModel
import com.example.ui.components.SabinaMonogramLogo
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ResellerCalculatorScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.Charcoal
import com.example.ui.theme.DustyPurple
import com.example.ui.theme.DustyPurpleContainer
import com.example.ui.theme.SabinaTheme

private object SabinaRoutes {
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val RESELL = "resell"
    const val ORDERS = "orders"
    const val CART = "cart"
    const val SEARCH = "search"
    const val WISHLIST = "wishlist"
    const val CHECKOUT = "checkout"
    const val PRODUCT = "product/{productId}"
    const val TRACKING = "tracking/{orderId}"

    fun product(productId: String) = "product/$productId"
    fun tracking(orderId: String) = "tracking/$orderId"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomTabs = listOf(
    BottomNavTab(SabinaRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab(SabinaRoutes.CATEGORIES, "Categories", Icons.Filled.Category, Icons.Outlined.Category),
    BottomNavTab(SabinaRoutes.RESELL, "Resell", Icons.Filled.Calculate, Icons.Outlined.Calculate),
    BottomNavTab(SabinaRoutes.ORDERS, "Orders", Icons.Filled.LocalShipping, Icons.Outlined.LocalShipping),
    BottomNavTab(SabinaRoutes.CART, "Bag", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SabinaTheme {
                SabinaApp()
            }
        }
    }
}

@Composable
fun SabinaApp(viewModel: SabinaViewModel = viewModel()) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val cartSummary by viewModel.cartSummary.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistIds.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val savedQuotes by viewModel.savedQuotes.collectAsStateWithLifecycle()
    val deliveryPincode by viewModel.deliveryPincode.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val priceFilter by viewModel.priceFilter.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val couponFeedback by viewModel.couponFeedback.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val checkoutForm by viewModel.checkoutForm.collectAsStateWithLifecycle()
    val lastPlacedOrder by viewModel.lastPlacedOrder.collectAsStateWithLifecycle()

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val topLevelRoutes = remember { bottomTabs.map { it.route }.toSet() }
    val showChrome = currentDestination?.route in topLevelRoutes

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (showChrome && useNavRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    header = {
                        SabinaMonogramLogo(
                            size = 40.dp,
                            modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                        )
                    }
                ) {
                    bottomTabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = {
                                NavTabIcon(
                                    tab = tab,
                                    selected = selected,
                                    cartCount = cartSummary.totalItemCount
                                )
                            },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("nav_${tab.route}")
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showChrome && !useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            bottomTabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        NavTabIcon(
                                            tab = tab,
                                            selected = selected,
                                            cartCount = cartSummary.totalItemCount
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = DustyPurple,
                                        selectedTextColor = DustyPurple,
                                        indicatorColor = DustyPurpleContainer,
                                        unselectedIconColor = Charcoal.copy(alpha = 0.65f),
                                        unselectedTextColor = Charcoal.copy(alpha = 0.65f)
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = SabinaRoutes.HOME,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(SabinaRoutes.HOME) {
                        HomeScreen(
                            products = filteredProducts,
                            wishlistIds = wishlistIds,
                            cartCount = cartSummary.totalItemCount,
                            deliveryPincode = deliveryPincode,
                            selectedCategoryId = selectedCategoryId,
                            priceFilter = priceFilter,
                            onSelectCategory = viewModel::selectCategory,
                            onSelectPriceFilter = viewModel::updatePriceFilter,
                            onUpdatePincode = viewModel::updatePincode,
                            onOpenSearch = { navController.navigate(SabinaRoutes.SEARCH) },
                            onOpenWishlist = { navController.navigate(SabinaRoutes.WISHLIST) },
                            onOpenCart = { navigateToTab(SabinaRoutes.CART) },
                            onOpenReseller = { navigateToTab(SabinaRoutes.RESELL) },
                            onProductClick = { navController.navigate(SabinaRoutes.product(it.id)) },
                            onToggleWishlist = viewModel::toggleWishlist,
                            onQuickAdd = { viewModel.addToCart(it) }
                        )
                    }

                    composable(SabinaRoutes.CATEGORIES) {
                        CategoriesScreen(
                            selectedCategoryId = selectedCategoryId,
                            sortOption = sortOption,
                            filteredProducts = filteredProducts,
                            wishlistIds = wishlistIds,
                            onSelectCategory = viewModel::selectCategory,
                            onSelectSort = viewModel::updateSort,
                            onOpenSearch = { navController.navigate(SabinaRoutes.SEARCH) },
                            onProductClick = { navController.navigate(SabinaRoutes.product(it.id)) },
                            onToggleWishlist = viewModel::toggleWishlist,
                            onQuickAdd = { viewModel.addToCart(it) }
                        )
                    }

                    composable(SabinaRoutes.RESELL) {
                        ResellerCalculatorScreen(
                            savedQuotes = savedQuotes,
                            onSaveQuote = viewModel::saveResellerQuote,
                            onDeleteQuote = viewModel::deleteResellerQuote
                        )
                    }

                    composable(SabinaRoutes.ORDERS) {
                        OrderTrackingScreen(
                            orders = orders,
                            onAdvanceStatus = viewModel::advanceOrderStatus,
                            onBrowseHome = { navigateToTab(SabinaRoutes.HOME) }
                        )
                    }

                    composable(
                        route = SabinaRoutes.TRACKING,
                        arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                    ) { backStack ->
                        val orderId = backStack.arguments?.getString("orderId")
                        OrderTrackingScreen(
                            orders = orders,
                            initialOrderId = orderId,
                            onAdvanceStatus = viewModel::advanceOrderStatus,
                            onBrowseHome = { navigateToTab(SabinaRoutes.HOME) }
                        )
                    }

                    composable(SabinaRoutes.CART) {
                        CartScreen(
                            items = cartItems,
                            summary = cartSummary,
                            couponFeedback = couponFeedback,
                            onUpdateQuantity = viewModel::updateCartQuantity,
                            onUpdateMargin = viewModel::updateCartMargin,
                            onRemoveItem = viewModel::removeFromCart,
                            onApplyCoupon = viewModel::applyCoupon,
                            onRemoveCoupon = viewModel::removeCoupon,
                            onProceedToCheckout = { navController.navigate(SabinaRoutes.CHECKOUT) },
                            onBrowseHome = { navigateToTab(SabinaRoutes.HOME) },
                            onProductClick = { navController.navigate(SabinaRoutes.product(it)) }
                        )
                    }

                    composable(SabinaRoutes.SEARCH) {
                        SearchScreen(
                            query = searchQuery,
                            recentSearches = recentSearches,
                            results = searchResults,
                            wishlistIds = wishlistIds,
                            onQueryChange = viewModel::updateSearchQuery,
                            onCommitSearch = viewModel::commitRecentSearch,
                            onBack = { navController.popBackStack() },
                            onProductClick = { navController.navigate(SabinaRoutes.product(it.id)) },
                            onToggleWishlist = viewModel::toggleWishlist,
                            onQuickAdd = { viewModel.addToCart(it) }
                        )
                    }

                    composable(SabinaRoutes.WISHLIST) {
                        WishlistScreen(
                            wishlistIds = wishlistIds,
                            onBack = { navController.popBackStack() },
                            onBrowseHome = {
                                navController.popBackStack()
                                navigateToTab(SabinaRoutes.HOME)
                            },
                            onProductClick = { navController.navigate(SabinaRoutes.product(it.id)) },
                            onToggleWishlist = viewModel::toggleWishlist,
                            onMoveToBag = { viewModel.addToCart(it) }
                        )
                    }

                    composable(
                        route = SabinaRoutes.PRODUCT,
                        arguments = listOf(navArgument("productId") { type = NavType.StringType })
                    ) { backStack ->
                        val productId = backStack.arguments?.getString("productId") ?: ""
                        val product = SabinaCatalog.getProductById(productId)
                        if (product != null) {
                            ProductDetailScreen(
                                product = product,
                                isWishlisted = wishlistIds.contains(product.id),
                                onBack = { navController.popBackStack() },
                                onToggleWishlist = { viewModel.toggleWishlist(product) },
                                onAddToCart = { size, margin ->
                                    viewModel.addToCart(product, size, margin)
                                },
                                onOpenCart = { navigateToTab(SabinaRoutes.CART) }
                            )
                        }
                    }

                    composable(SabinaRoutes.CHECKOUT) {
                        CheckoutScreen(
                            form = checkoutForm,
                            summary = cartSummary,
                            placedOrder = lastPlacedOrder,
                            onUpdateForm = viewModel::updateCheckoutForm,
                            onPlaceOrder = { viewModel.placeOrder {} },
                            onTrackOrder = { orderId ->
                                viewModel.clearLastPlacedOrder()
                                navController.navigate(SabinaRoutes.tracking(orderId)) {
                                    popUpTo(SabinaRoutes.HOME)
                                }
                            },
                            onDismissConfirmation = {
                                viewModel.clearLastPlacedOrder()
                                navigateToTab(SabinaRoutes.ORDERS)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavTabIcon(tab: BottomNavTab, selected: Boolean, cartCount: Int) {
    val iconVector = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (tab.route == SabinaRoutes.CART && cartCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = AntiqueGold,
                    contentColor = Charcoal
                ) {
                    Text(if (cartCount > 9) "9+" else "$cartCount")
                }
            }
        ) {
            Icon(iconVector, contentDescription = tab.label)
        }
    } else {
        Icon(iconVector, contentDescription = tab.label)
    }
}
