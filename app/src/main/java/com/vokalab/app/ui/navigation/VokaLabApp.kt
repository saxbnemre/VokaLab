package com.vokalab.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.vokalab.app.data.repository.SessionState
import com.vokalab.app.di.AppContainer
import com.vokalab.app.model.User
import com.vokalab.app.model.UserRole
import com.vokalab.app.ui.auth.AuthUiState
import com.vokalab.app.ui.auth.AuthViewModel
import com.vokalab.app.ui.auth.LoginScreen
import com.vokalab.app.ui.auth.RegisterScreen
import com.vokalab.app.ui.auth.SplashScreen
import com.vokalab.app.ui.cart.CartScreen
import com.vokalab.app.ui.cart.CartViewModel
import com.vokalab.app.ui.cart.OrderViewModel
import com.vokalab.app.ui.cart.UserOrdersScreen
import com.vokalab.app.ui.catalog.CatalogScreen
import com.vokalab.app.ui.catalog.CatalogViewModel
import com.vokalab.app.ui.catalog.ProductDetailScreen
import com.vokalab.app.ui.profile.ProfileScreen
import com.vokalab.app.ui.profile.ProfileViewModel
import com.vokalab.app.ui.tools.CurrencyCompareScreen
import com.vokalab.app.ui.tools.CurrencyCompareViewModel
import com.vokalab.app.ui.tools.MusicDiscoveryScreen
import com.vokalab.app.ui.tools.MusicDiscoveryViewModel
import com.vokalab.app.ui.tools.TapBpmScreen
import com.vokalab.app.ui.tools.TapBpmViewModel
import com.vokalab.app.ui.tools.ToolsHubScreen

private data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun VokaLabApp(container: AppContainer) {
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.factory(container.authRepository)
    )
    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    when (val session = sessionState) {
        SessionState.Loading -> SplashScreen()
        is SessionState.Unauthenticated -> {
            AuthNavFlow(
                authViewModel = authViewModel,
                uiState = authUiState,
                sessionNotice = session.message
            )
        }
        is SessionState.Authenticated -> {
            when (session.user.role) {
                UserRole.ADMIN -> AdminShell(user = session.user, container = container)
                UserRole.USER -> UserShell(user = session.user, container = container)
            }
        }
    }
}

@Composable
private fun AuthNavFlow(
    authViewModel: AuthViewModel,
    uiState: AuthUiState,
    sessionNotice: String?
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                uiState = uiState,
                sessionNotice = sessionNotice,
                onLogin = authViewModel::login,
                onForgotPassword = authViewModel::sendPasswordReset,
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                onClearMessages = authViewModel::clearMessages
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                uiState = uiState,
                onRegister = authViewModel::register,
                onNavigateToLogin = { navController.popBackStack() },
                onClearMessages = authViewModel::clearMessages
            )
        }
    }
}

@Composable
private fun UserShell(
    user: User,
    container: AppContainer
) {
    val navController = rememberNavController()

    val catalogViewModel: CatalogViewModel = viewModel(
        key = "catalog_${user.uid}",
        factory = CatalogViewModel.factory(container.productRepository)
    )
    val cartViewModel: CartViewModel = viewModel(
        key = "cart_${user.uid}",
        factory = CartViewModel.factory(
            uid = user.uid,
            cartRepository = container.cartRepository,
            orderRepository = container.orderRepository,
            productRepository = container.productRepository
        )
    )
    val orderViewModel: OrderViewModel = viewModel(
        key = "orders_${user.uid}",
        factory = OrderViewModel.factory(user.uid, container.orderRepository)
    )
    val profileViewModel: ProfileViewModel = viewModel(
        key = "profile_${user.uid}",
        factory = ProfileViewModel.factory(container.authRepository)
    )

    val cartUiState by cartViewModel.uiState.collectAsStateWithLifecycle()
    val cartBadgeCount = cartUiState.totalItemCount

    val tabs = listOf(
        BottomNavTab(Routes.USER_CATALOG, "Mağaza", Icons.Rounded.Storefront),
        BottomNavTab(Routes.USER_TOOLS, "Araçlar", Icons.Rounded.MusicNote),
        BottomNavTab(Routes.USER_CART, "Sepet", Icons.Rounded.ShoppingCart),
        BottomNavTab(Routes.USER_ORDERS, "Siparişler", Icons.AutoMirrored.Rounded.ReceiptLong),
        BottomNavTab(Routes.USER_PROFILE, "Profil", Icons.Rounded.Person)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = tabs.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopLevel(tab.route) },
                            icon = {
                                if (tab.route == Routes.USER_CART && cartBadgeCount > 0) {
                                    BadgedBox(badge = { Badge { Text(cartBadgeCount.toString()) } }) {
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(tab.icon, contentDescription = tab.label)
                                }
                            },
                            label = { Text(tab.label, maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.USER_CATALOG,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.USER_CATALOG) {
                CatalogScreen(
                    viewModel = catalogViewModel,
                    cartMessage = cartUiState.message,
                    onClearCartMessage = cartViewModel::clearMessages,
                    onProductClick = { productId ->
                        navController.navigate(Routes.productDetail(productId))
                    },
                    onQuickAddToCart = { product ->
                        cartViewModel.addToCart(product, 1)
                    }
                )
            }
            composable(
                route = Routes.USER_PRODUCT_DETAIL,
                arguments = listOf(navArgument("productId") { type = NavType.StringType })
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId").orEmpty()
                ProductDetailScreen(
                    productId = productId,
                    productRepository = container.productRepository,
                    cartMessage = cartUiState.message,
                    onClearCartMessage = cartViewModel::clearMessages,
                    onAddToCart = { product, qty ->
                        cartViewModel.addToCart(product, qty)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.USER_TOOLS) {
                ToolsHubScreen(
                    onOpenTapBpm = { navController.navigate(Routes.USER_TAP_BPM) },
                    onOpenMusicDiscovery = { navController.navigate(Routes.USER_MUSIC_DISCOVERY) },
                    onOpenCurrencyCompare = { navController.navigate(Routes.USER_CURRENCY) }
                )
            }
            composable(Routes.USER_TAP_BPM) {
                val bpmViewModel: TapBpmViewModel = viewModel()
                TapBpmScreen(
                    viewModel = bpmViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.USER_MUSIC_DISCOVERY) {
                val musicViewModel: MusicDiscoveryViewModel = viewModel(
                    factory = MusicDiscoveryViewModel.factory(container.musicBrainzRepository)
                )
                MusicDiscoveryScreen(
                    viewModel = musicViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.USER_CURRENCY) {
                val currencyViewModel: CurrencyCompareViewModel = viewModel(
                    factory = CurrencyCompareViewModel.factory(
                        currencyRepository = container.currencyRepository,
                        productRepository = container.productRepository
                    )
                )
                CurrencyCompareScreen(
                    viewModel = currencyViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.USER_CART) {
                CartScreen(
                    user = user,
                    viewModel = cartViewModel,
                    onNavigateToCatalog = { navigateTopLevel(Routes.USER_CATALOG) },
                    onNavigateToOrders = { navigateTopLevel(Routes.USER_ORDERS) }
                )
            }
            composable(Routes.USER_ORDERS) {
                UserOrdersScreen(
                    viewModel = orderViewModel,
                    onNavigateToCatalog = { navigateTopLevel(Routes.USER_CATALOG) }
                )
            }
            composable(Routes.USER_PROFILE) {
                ProfileScreen(user = user, viewModel = profileViewModel)
            }
        }
    }
}

@Composable
private fun AdminShell(
    user: User,
    container: AppContainer
) {
    val navController = rememberNavController()
    val profileViewModel: ProfileViewModel = viewModel(
        key = "admin_profile_${user.uid}",
        factory = ProfileViewModel.factory(container.authRepository)
    )

    val tabs = listOf(
        BottomNavTab(Routes.ADMIN_PRODUCTS, "Ürünler", Icons.Rounded.Inventory2),
        BottomNavTab(Routes.ADMIN_USERS, "Kullanıcılar", Icons.Rounded.Group),
        BottomNavTab(Routes.ADMIN_ORDERS, "Siparişler", Icons.AutoMirrored.Rounded.ReceiptLong),
        BottomNavTab(Routes.ADMIN_PROFILE, "Profil", Icons.Rounded.Person)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = tabs.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.ADMIN_PRODUCTS,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.ADMIN_PRODUCTS) { PlaceholderTabScreen("Admin Ürün Yönetimi") }
            composable(Routes.ADMIN_USERS) { PlaceholderTabScreen("Admin Kullanıcı Yönetimi") }
            composable(Routes.ADMIN_ORDERS) { PlaceholderTabScreen("Admin Sipariş Takibi") }
            composable(Routes.ADMIN_PROFILE) {
                ProfileScreen(user = user, viewModel = profileViewModel)
            }
        }
    }
}

@Composable
private fun PlaceholderTabScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
    }
}
